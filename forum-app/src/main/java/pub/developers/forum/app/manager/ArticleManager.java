package pub.developers.forum.app.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.api.model.PageRequestModel;
import pub.developers.forum.api.model.PageResponseModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.AdminBooleanRequest;
import pub.developers.forum.api.request.article.*;
import pub.developers.forum.api.response.article.ArticleInfoResponse;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.app.support.IsLogin;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.app.support.Pair;
import pub.developers.forum.app.transfer.ArticleTransfer;
import pub.developers.forum.common.enums.*;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.common.support.EventBus;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.*;
import pub.developers.forum.domain.entity.value.PostsPageQueryValue;
import pub.developers.forum.domain.repository.ArticleRepository;
import pub.developers.forum.domain.repository.LikeRepository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Slf4j
@Component
public class ArticleManager extends AbstractPostsManager {

    @Resource
    private ArticleRepository articleRepository;

    @Resource
    private LikeRepository likeRepository;

    private static final Long INIT_SORT = 1000L;

    /**
     * 单篇文章标签上限（tagIds + tagNames 合并后），防止批量制造空标签
     */
    private static final int MAX_TAG_COUNT = 20;

    @Resource
    private TagManager tagManager;

    @IsLogin
    @Transactional
    public Long saveArticle(ArticleSaveArticleRequest request) {
        // 创建
        if (ObjectUtils.isEmpty(request.getId())) {
            // 校验标签（已有 tagIds + 用户新敲文字标签 tagNames 合并解析）
            Set<Tag> selectTags = resolveTags(request.getTagIds(), request.getTagNames());

            Article article = ArticleTransfer.toArticle(request, selectTags, false, INIT_SORT);
            articleRepository.save(article);

            // 触发文章创建事件
            EventBus.emit(EventBus.Topic.ARTICLE_CREATE, article);

            return article.getId();
        }

        // 更新
        // 校验文章
        Article article = articleRepository.get(request.getId());
        CheckUtil.isEmpty(article, ErrorCodeEn.ARTICLE_NOT_EXIST);
        CheckUtil.isFalse(LoginUserContext.getUser().getId().equals(article.getAuthor().getId()), ErrorCodeEn.ARTICLE_NOT_EXIST);

        // 校验标签（已有 tagIds + 用户新敲文字标签 tagNames 合并解析）
        Set<Tag> selectTags = resolveTags(request.getTagIds(), request.getTagNames());

        // 删除旧标签关联关系
        tagRepository.deletePostsMapping(request.getId());

        Article oldArticle = article.copy();
        Article newArticle = ArticleTransfer.toArticle(request, selectTags, true, INIT_SORT);

        articleRepository.update(newArticle);

        // 触发文章更新事件
        EventBus.emit(EventBus.Topic.ARTICLE_UPDATE, Pair.build(oldArticle, newArticle));

        return request.getId();
    }

    /**
     * 指定用户的文章列表滚动分页（offset + limit）
     * 查他人仅返回审核通过的文章；登录用户查自己（userId 与登录态一致）额外带出待审核/被驳回的文章
     * offset/limit 已在 ArticleScrollPageRequest 中静默归一化；数据拉空直接返回空列表不报错
     */
    public ScrollPageResponseModel<ArticleUserPageResponse> authorPage(Long userId, ArticleScrollPageRequest request) {
        List<String> auditStates = new ArrayList<>();
        auditStates.add(AuditStateEn.PASS.getValue());

        User user = LoginUserContext.getUser();
        if (!ObjectUtils.isEmpty(user) && user.getId().equals(userId)) {
            auditStates.add(AuditStateEn.WAIT.getValue());
            auditStates.add(AuditStateEn.REJECT.getValue());
        }

        PostsPageQueryValue pageQueryValue = PostsPageQueryValue.builder()
                .auditStates(auditStates)
                .authorId(userId)
                .build();

        PageResult<Article> pageResult = articleRepository.pageByOffset(request.getOffset(), request.getLimit(), pageQueryValue);

        // 本次返回条数达到 limit 视为后面可能还有数据，已到末尾（含拉空）则为 false
        Boolean hasMore = SafesUtil.ofList(pageResult.getList()).size() >= request.getLimit();

        return ScrollPageResponseModel.build(ArticleTransfer.toArticleUserPageResponses(pageResult.getList()), hasMore);
    }

    /**
     * 全站文章滚动分页（offset + limit），文章可来自任意用户，仅吐审核通过的文章
     * offset/limit 已在 ArticleScrollPageRequest 中静默归一化；
     * 数据拉空直接返回空列表不报错，并发新增导致的条目重复由前端按 id 去重
     */
    public ScrollPageResponseModel<ArticleUserPageResponse> getArticles(ArticleScrollPageRequest request) {
        List<String> auditStates = new ArrayList<>();
        auditStates.add(AuditStateEn.PASS.getValue());

        PostsPageQueryValue pageQueryValue = PostsPageQueryValue.builder()
                .auditStates(auditStates)
                .build();

        PageResult<Article> pageResult = articleRepository.pageByOffset(request.getOffset(), request.getLimit(), pageQueryValue);

        // 本次返回条数达到 limit 视为后面可能还有数据，已到末尾（含拉空）则为 false
        Boolean hasMore = SafesUtil.ofList(pageResult.getList()).size() >= request.getLimit();

        List<ArticleUserPageResponse> responses = ArticleTransfer.toArticleUserPageResponses(pageResult.getList());

        // 口径与详情接口一致：登录用户返回真实点赞态（本页一次批量查库），游客/脏 token 恒 false 不查库
        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            SafesUtil.ofList(responses).forEach(response -> response.setIsLiking(Boolean.FALSE));
        } else {
            Set<Long> postsIds = new HashSet<>();
            SafesUtil.ofList(responses).forEach(response -> postsIds.add(response.getId()));
            Set<Long> likedPostsIds = likeRepository.getLikedPostsIds(loginUser.getId(), postsIds);
            SafesUtil.ofList(responses).forEach(response -> response.setIsLiking(likedPostsIds.contains(response.getId())));
        }

        return ScrollPageResponseModel.build(responses, hasMore);
    }

    @IsLogin(role = UserRoleEn.ADMIN)
    public PageResponseModel<ArticleUserPageResponse> adminPage(PageRequestModel<ArticleAdminPageRequest> pageRequestModel) {
        ArticleAdminPageRequest request = pageRequestModel.getFilter();

        PostsPageQueryValue pageQueryValue = PostsPageQueryValue.builder()
                .authorId(request.getUserId())
                .title(request.getTitle())
                .official(request.getOfficial())
                .marrow(request.getMarrow())
                .top(request.getTop())
                .build();
        if (!ObjectUtils.isEmpty(request.getAuditState()) && !ObjectUtils.isEmpty(AuditStateEn.getEntity(request.getAuditState()))) {
            List<String> auditStates = new ArrayList<>();
            auditStates.add(AuditStateEn.getEntity(request.getAuditState()).getValue());
            pageQueryValue.setAuditStates(auditStates);
        }

        return pageQuery(pageRequestModel, pageQueryValue);
    }

    @IsLogin(role = UserRoleEn.ADMIN)
    public void adminTop(AdminBooleanRequest booleanRequest) {
        BasePosts basePosts = postsRepository.get(booleanRequest.getId());
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.ARTICLE_NOT_EXIST);

        basePosts.setSort(booleanRequest.getIs() ? 1L : INIT_SORT);
        basePosts.setTop(booleanRequest.getIs());
        postsRepository.update(basePosts);
    }

    @IsLogin(role = UserRoleEn.ADMIN)
    public void adminOfficial(AdminBooleanRequest booleanRequest) {
        BasePosts basePosts = postsRepository.get(booleanRequest.getId());
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.ARTICLE_NOT_EXIST);

        basePosts.setOfficial(booleanRequest.getIs());
        postsRepository.update(basePosts);
    }

    @IsLogin(role = UserRoleEn.ADMIN)
    public void adminMarrow(AdminBooleanRequest booleanRequest) {
        BasePosts basePosts = postsRepository.get(booleanRequest.getId());
        CheckUtil.isEmpty(basePosts, ErrorCodeEn.ARTICLE_NOT_EXIST);

        basePosts.setMarrow(booleanRequest.getIs());
        postsRepository.update(basePosts);
    }

    /**
     * 文章详情：不做审核状态校验，只要文章存在即返回完整正文（htmlContent），游客同样可访问
     */
    public ArticleInfoResponse info(Long id) {
        Article article = articleRepository.get(id);
        CheckUtil.isEmpty(article, ErrorCodeEn.ARTICLE_NOT_EXIST);

        // 触发文章查看详情事件
        EventBus.emit(EventBus.Topic.POSTS_INFO, article);

        ArticleInfoResponse response = ArticleTransfer.toArticleInfoResponse(article);
        // 当前登录用户是否已点赞；游客未登录固定 false，不查库
        User loginUser = LoginUserContext.getUser();
        response.setIsLiking(ObjectUtils.isEmpty(loginUser)
                ? Boolean.FALSE
                : likeRepository.get(id, loginUser.getId()) != null);
        return response;
    }

    private PageResponseModel<ArticleUserPageResponse> pageQuery(PageRequestModel pageRequestModel, PostsPageQueryValue pageQueryValue) {
        PageResult<Article> pageResult = articleRepository.page(pageRequestModel.getPageNo(), pageRequestModel.getPageSize(), pageQueryValue);

        return PageResponseModel.build(pageResult.getTotal(), pageResult.getSize(), ArticleTransfer.toArticleUserPageResponses(pageResult.getList()));
    }

    private Set<Tag> resolveTags(Set<Long> tagIds, Set<String> tagNames) {
        // 合并已有标签 ID 与新文字标签解析出的 ID（新名按名复用或自动创建），去重
        Set<Long> mergedIds = new HashSet<>(SafesUtil.ofSet(tagIds));
        for (String name : SafesUtil.ofSet(tagNames)) {
            if (!ObjectUtils.isEmpty(name) && !name.trim().isEmpty()) {
                mergedIds.add(tagManager.resolveOrCreate(name.trim()).getId());
            }
        }

        CheckUtil.isTrue(mergedIds.size() > MAX_TAG_COUNT, ErrorCodeEn.TAG_COUNT_EXCEED_LIMIT);

        return checkTags(mergedIds);
    }

}
