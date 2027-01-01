package pub.developers.forum.app.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.api.model.PageRequestModel;
import pub.developers.forum.api.model.PageResponseModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.AdminBooleanRequest;
import pub.developers.forum.api.request.ScrollPageRequest;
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
import pub.developers.forum.domain.repository.CollectRepository;
import pub.developers.forum.domain.repository.LikeRepository;
import pub.developers.forum.domain.repository.UserRepository;

import javax.annotation.Resource;
import java.util.Date;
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

    @Resource
    private CollectRepository collectRepository;

    @Resource
    private UserRepository userRepository;

    private static final Long INIT_SORT = 1000L;

    /**
     * 单篇文章标签上限（tagIds + tagNames 合并后），防止批量制造空标签
     */
    private static final int MAX_TAG_COUNT = 20;

    @Resource
    private TagManager tagManager;

    @Resource
    private ArticleMixManager articleMixManager;

    @Resource
    private CosManager cosManager;

    @IsLogin
    @Transactional
    public Long saveArticle(ArticleSaveArticleRequest request) {
        // 创建
        if (ObjectUtils.isEmpty(request.getId())) {
            // 校验标签（已有 tagIds + 用户新敲文字标签 tagNames 合并解析）
            Set<Tag> selectTags = resolveTags(request.getTagIds(), request.getTagNames());

            Article article = ArticleTransfer.toArticle(request, selectTags, false, INIT_SORT);
            articleRepository.save(article);
            userRepository.updateLastPostAt(LoginUserContext.getUser().getId(), new Date());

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
        userRepository.updateLastPostAt(LoginUserContext.getUser().getId(), new Date());

        // 触发文章更新事件
        EventBus.emit(EventBus.Topic.ARTICLE_UPDATE, Pair.build(oldArticle, newArticle));

        return request.getId();
    }

    /**
     * 指定用户的文章列表滚动分页（offset + limit），发帖即生效
     * offset/limit 已在 ArticleScrollPageRequest 中静默归一化；数据拉空直接返回空列表不报错
     */
    public ScrollPageResponseModel<ArticleUserPageResponse> authorPage(Long userId, ArticleScrollPageRequest request) {
        PostsPageQueryValue pageQueryValue = PostsPageQueryValue.builder()
                .authorId(userId)
                .build();

        PageResult<Article> pageResult = articleRepository.pageByOffset(request.getOffset(), request.getLimit(), pageQueryValue);

        // 本次返回条数达到 limit 视为后面可能还有数据，已到末尾（含拉空）则为 false
        Boolean hasMore = SafesUtil.ofList(pageResult.getList()).size() >= request.getLimit();

        List<ArticleUserPageResponse> responses = ArticleTransfer.toArticleUserPageResponses(pageResult.getList());
        fillCollectState(responses);
        fillPlayUrl(pageResult.getList(), responses);

        return ScrollPageResponseModel.build(responses, hasMore);
    }

    /**
     * 指定用户点赞过的帖子列表滚动分页（offset + limit），按点赞时间倒序（最新点赞在前）
     * offset/limit 已在 ScrollPageRequest 中静默归一化；数据拉空返回空列表 + hasMore=false 不报错
     * 已软删帖子在点赞记录查询 SQL 中直接过滤，不占分页名额；hasMore 按 limit+1 多取一条口径判定
     */
    public ScrollPageResponseModel<ArticleUserPageResponse> userLikedPage(Long userId, ScrollPageRequest request) {
        CheckUtil.isEmpty(userRepository.get(userId), ErrorCodeEn.USER_NOT_EXIST);

        int limit = request.getLimit();
        List<Long> postIds = SafesUtil.ofList(likeRepository.pageLikedPostIdsByOffset(request.getOffset(), limit + 1, userId));

        Boolean hasMore = postIds.size() > limit;
        List<Long> pageIds = hasMore ? postIds.subList(0, limit) : postIds;

        // 按点赞记录顺序重排，保证返回顺序与点赞时间倒序一致
        List<Article> articles = articleRepository.listInIdsOrdered(pageIds);
        List<ArticleUserPageResponse> responses = ArticleTransfer.toArticleUserPageResponses(articles);

        // isLiking 口径与其他列表一致：当前登录用户是否已点赞
        fillLikeState(responses);
        fillCollectState(responses);
        fillPlayUrl(articles, responses);

        return ScrollPageResponseModel.build(responses, hasMore);
    }

    /**
     * 当前登录用户收藏的帖子列表滚动分页（offset + limit），按收藏时间倒序（最新收藏在前）
     * 需登录；已软删帖子在收藏记录查询 SQL 中直接过滤，不占分页名额；hasMore 按 limit+1 多取一条口径判定
     */
    @IsLogin
    public ScrollPageResponseModel<ArticleUserPageResponse> pageUserCollected(ScrollPageRequest request) {
        Long userId = LoginUserContext.getUser().getId();

        int limit = request.getLimit();
        List<Long> postIds = SafesUtil.ofList(collectRepository.pageCollectedPostIdsByOffset(request.getOffset(), limit + 1, userId));

        Boolean hasMore = postIds.size() > limit;
        List<Long> pageIds = hasMore ? postIds.subList(0, limit) : postIds;

        // 按收藏记录顺序重排，保证返回顺序与收藏时间倒序一致
        List<Article> articles = articleRepository.listInIdsOrdered(pageIds);
        List<ArticleUserPageResponse> responses = ArticleTransfer.toArticleUserPageResponses(articles);

        fillLikeState(responses);
        // 本人收藏列表内条目对当前用户恒已收藏，无需重复批量查库
        responses.forEach(response -> response.setIsCollected(Boolean.TRUE));
        fillPlayUrl(articles, responses);

        return ScrollPageResponseModel.build(responses, hasMore);
    }

    /**
     * 全站文章滚动分页列表（offset + limit），文章可来自任意用户；request.tagId 非空时改为查该标签下的文章
     * offset/limit 已在 ArticleScrollPageRequest 中静默归一化；
     * 数据拉空直接返回空列表不报错，并发新增导致的条目重复由前端按 id 去重
     * <p>
     * request.mixRecommend 为 true 且未指定 tagId 时走「热门 + 时间倒序」混排推荐流（见 {@link ArticleMixManager}），
     * 混排对所有分页生效；指定 tagId 时仍为该标签下的纯时间倒序
     */
    public ScrollPageResponseModel<ArticleUserPageResponse> getArticles(ArticleScrollPageRequest request) {
        // 标签不存在视为参数错误，与“标签存在但下面没帖子”的拉空口径区分开
        if (!ObjectUtils.isEmpty(request.getTagId())) {
            CheckUtil.isEmpty(tagRepository.get(request.getTagId()), ErrorCodeEn.TAG_NOT_EXIST);
        }

        // 混排推荐流：仅在未指定标签时生效，标签页保持纯时间倒序
        if (Boolean.TRUE.equals(request.getMixRecommend()) && ObjectUtils.isEmpty(request.getTagId())) {
            ScrollPageResponseModel<ArticleUserPageResponse> mixed = articleMixManager.page(request);
            fillLikeState(mixed.getList());
            fillCollectState(mixed.getList());
            return mixed;
        }

        PostsPageQueryValue pageQueryValue = PostsPageQueryValue.builder()
                .tagId(request.getTagId())
                .build();

        PageResult<Article> pageResult = articleRepository.pageByOffset(request.getOffset(), request.getLimit(), pageQueryValue);

        // 本次返回条数达到 limit 视为后面可能还有数据，已到末尾（含拉空）则为 false
        Boolean hasMore = SafesUtil.ofList(pageResult.getList()).size() >= request.getLimit();

        List<ArticleUserPageResponse> responses = ArticleTransfer.toArticleUserPageResponses(pageResult.getList());

        // 口径与详情接口一致：登录用户返回真实点赞态（本页一次批量查库），游客/脏 token 恒 false 不查库
        fillLikeState(responses);
        fillCollectState(responses);
        fillPlayUrl(pageResult.getList(), responses);

        return ScrollPageResponseModel.build(responses, hasMore);
    }

    /**
     * 填充视频播放地址：仅 video_key 非空的条目拼接 CDN 播放地址，其余恒为空字符串（按条目 id 匹配）
     */
    private void fillPlayUrl(List<Article> articles, List<ArticleUserPageResponse> responses) {
        List<Article> safeArticles = SafesUtil.ofList(articles);
        SafesUtil.ofList(responses).forEach(response -> {
            String videoKey = null;
            for (Article article : safeArticles) {
                if (article.getId().equals(response.getId())) {
                    videoKey = article.getVideoKey();
                    break;
                }
            }
            response.setPlayUrl(cosManager.buildPlayUrl(videoKey));
        });
    }

    /**
     * 填充当前登录用户的点赞态：游客 / 脏 token 恒 false 且不查库，登录用户本页一次批量查库
     */
    private void fillLikeState(List<ArticleUserPageResponse> responses) {
        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            SafesUtil.ofList(responses).forEach(response -> response.setIsLiking(Boolean.FALSE));
            return;
        }

        Set<Long> postsIds = new HashSet<>();
        SafesUtil.ofList(responses).forEach(response -> postsIds.add(response.getId()));
        Set<Long> likedPostsIds = likeRepository.getLikedPostsIds(loginUser.getId(), postsIds);
        SafesUtil.ofList(responses).forEach(response -> response.setIsLiking(likedPostsIds.contains(response.getId())));
    }

    /**
     * 填充当前登录用户的收藏态：游客 / 脏 token 恒 false 且不查库，登录用户本页一次批量查库
     */
    private void fillCollectState(List<ArticleUserPageResponse> responses) {
        User loginUser = LoginUserContext.getUser();
        if (ObjectUtils.isEmpty(loginUser)) {
            SafesUtil.ofList(responses).forEach(response -> response.setIsCollected(Boolean.FALSE));
            return;
        }

        Set<Long> postsIds = new HashSet<>();
        SafesUtil.ofList(responses).forEach(response -> postsIds.add(response.getId()));
        Set<Long> collectedPostsIds = collectRepository.getCollectedPostsIds(loginUser.getId(), postsIds);
        SafesUtil.ofList(responses).forEach(response -> response.setIsCollected(collectedPostsIds.contains(response.getId())));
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
     * 文章详情：只要文章存在即返回完整正文（htmlContent），游客同样可访问
     * 浏览量在响应返回前同步自增落库，响应下发自增后的最新值
     */
    public ArticleInfoResponse info(Long id) {
        Article article = articleRepository.get(id);
        CheckUtil.isEmpty(article, ErrorCodeEn.ARTICLE_NOT_EXIST);

        // 同步触发文章查看详情事件：浏览量落库自增完成后，响应才能拿到自增后的最新值
        EventBus.emitSync(EventBus.Topic.POSTS_INFO, article);

        ArticleInfoResponse response = ArticleTransfer.toArticleInfoResponse(article);
        // article 快照是自增前读出的旧值，响应统一下发自增后的最新值
        response.setViewCount(article.getViews() + 1);
        // 当前登录用户是否已点赞；游客未登录固定 false，不查库
        User loginUser = LoginUserContext.getUser();
        response.setIsLiking(ObjectUtils.isEmpty(loginUser)
                ? Boolean.FALSE
                : likeRepository.get(id, loginUser.getId()) != null);
        response.setIsCollected(ObjectUtils.isEmpty(loginUser)
                ? Boolean.FALSE
                : collectRepository.get(id, loginUser.getId()) != null);
        response.setPlayUrl(cosManager.buildPlayUrl(article.getVideoKey()));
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
