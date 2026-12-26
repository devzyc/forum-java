package pub.developers.forum.infrastructure;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Article;
import pub.developers.forum.domain.entity.Tag;
import pub.developers.forum.domain.entity.User;
import pub.developers.forum.domain.entity.value.PostsFeedRow;
import pub.developers.forum.domain.entity.value.PostsPageQueryValue;
import pub.developers.forum.domain.repository.ArticleRepository;
import pub.developers.forum.infrastructure.dal.dao.*;
import pub.developers.forum.infrastructure.dal.dataobject.*;
import pub.developers.forum.infrastructure.transfer.PostsTransfer;
import pub.developers.forum.infrastructure.transfer.TagTransfer;
import pub.developers.forum.infrastructure.transfer.UserTransfer;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Repository
public class ArticleRepositoryImpl implements ArticleRepository {

    @Resource
    private PostsDAO postsDAO;

    @Resource
    private TagPostsMappingDAO tagPostsMappingDAO;

    @Resource
    private TagDAO tagDAO;

    @Resource
    private UserDAO userDAO;

    @Override
    public void save(Article article) {
        PostsDO postsDO = PostsTransfer.toPostsDO(article);
        postsDO.setCreateAt(new Date());

        postsDAO.insert(postsDO);

        tagPostsMappingDAO.batchInsert(SafesUtil.ofSet(article.getTags()).stream().map(tag -> {
            TagPostsMappingDO tagPostsMappingDO = TagPostsMappingDO.builder()
                    .tagId(tag.getId())
                    .postsId(postsDO.getId())
                    .build();
            tagPostsMappingDO.initBase();
            return tagPostsMappingDO;
        }).collect(Collectors.toList()));

        article.setId(postsDO.getId());
    }

    @Override
    public Article get(Long id) {
        PostsDO postsDO = postsDAO.get(id);
        if (ObjectUtils.isEmpty(postsDO)) {
            return null;
        }

        UserDO userDO = userDAO.get(postsDO.getAuthorId());
        if (ObjectUtils.isEmpty(userDO)) {
            return null;
        }
        User user = UserTransfer.toUser(userDO);

        List<TagPostsMappingDO> tagPostsMappingDOS = tagPostsMappingDAO.query(TagPostsMappingDO.builder()
                .postsId(id)
                .build());
        Set<Long> tagIds = SafesUtil.ofList(tagPostsMappingDOS).stream()
                .map(TagPostsMappingDO::getTagId)
                .collect(Collectors.toSet());
        if (ObjectUtils.isEmpty(tagIds)) {
            return PostsTransfer.toArticle(postsDO, user, new ArrayList<>());
        }

        List<Tag> tags = TagTransfer.toTags(tagDAO.queryInIds(tagIds));

        return PostsTransfer.toArticle(postsDO, user, tags);
    }

    @Override
    public void update(Article article) {
        postsDAO.update(PostsTransfer.toPostsDO(article));

        List<TagPostsMappingDO> tagPostsMappingDOS = SafesUtil.ofSet(article.getTags()).stream().map(tag -> {
            TagPostsMappingDO tagPostsMappingDO = TagPostsMappingDO.builder()
                    .postsId(article.getId())
                    .tagId(tag.getId())
                    .build();
            tagPostsMappingDO.initBase();
            return tagPostsMappingDO;
        }).collect(Collectors.toList());
        tagPostsMappingDAO.batchInsert(tagPostsMappingDOS);
    }

    @Override
    public PageResult<Article> page(Integer pageNo, Integer pageSize, PostsPageQueryValue pageQueryValue) {
        PageHelper.startPage(pageNo, pageSize);

        List<PostsDO> postsDOS = postsDAO.queryByValue(pageQueryValue);
        PageInfo<PostsDO> pageInfo = new PageInfo<>(postsDOS);

        if (ObjectUtils.isEmpty(postsDOS)) {
            return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), new ArrayList<>());
        }

        List<Article> articles = assembleArticles(postsDOS);

        return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), articles);
    }

    @Override
    public PageResult<Article> pageByOffset(Integer offset, Integer limit, PostsPageQueryValue pageQueryValue) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);

        List<PostsDO> postsDOS = postsDAO.queryByValue(pageQueryValue);
        if (ObjectUtils.isEmpty(postsDOS)) {
            return PageResult.build(0L, 0, new ArrayList<>());
        }

        List<Article> articles = assembleArticles(postsDOS);

        return PageResult.build((long) articles.size(), articles.size(), articles);
    }

    private List<Article> assembleArticles(List<PostsDO> postsDOS) {
        Set<Long> userIds = SafesUtil.ofList(postsDOS).stream().map(PostsDO::getAuthorId).collect(Collectors.toSet());
        List<User> users = UserTransfer.toUsers(userDAO.queryInIds(userIds));

        Set<Long> postsIds = SafesUtil.ofList(postsDOS).stream().map(PostsDO::getId).collect(Collectors.toSet());
        List<TagPostsMappingDO> tagPostsMappingDOS = tagPostsMappingDAO.queryInPostsIds(postsIds);

        if (ObjectUtils.isEmpty(tagPostsMappingDOS)) {
            return PostsTransfer.toArticles(postsDOS, users, tagPostsMappingDOS, new ArrayList<>());
        }

        Set<Long> tagIds = SafesUtil.ofList(tagPostsMappingDOS).stream().map(TagPostsMappingDO::getTagId).collect(Collectors.toSet());
        List<Tag> tags = TagTransfer.toTags(tagDAO.queryInIds(tagIds));

        return PostsTransfer.toArticles(postsDOS, users, tagPostsMappingDOS, tags);
    }

    @Override
    public List<Article> listAuthorRecent(Long authorId, Date since, Integer limit) {
        if (ObjectUtils.isEmpty(authorId) || ObjectUtils.isEmpty(since) || ObjectUtils.isEmpty(limit) || limit <= 0) {
            return new ArrayList<>();
        }

        List<PostsDO> postsDOS = postsDAO.queryAuthorRecent(authorId, since, limit);
        if (ObjectUtils.isEmpty(postsDOS)) {
            return new ArrayList<>();
        }

        return assembleArticles(postsDOS);
    }

    @Override
    public List<PostsFeedRow> listFeedRows(Integer limit) {
        if (ObjectUtils.isEmpty(limit) || limit <= 0) {
            return new ArrayList<>();
        }

        return PostsTransfer.toFeedRows(postsDAO.queryFeedRows(limit));
    }

    @Override
    public List<PostsFeedRow> listHotRows(Date since, String rule, Integer limit) {
        if (ObjectUtils.isEmpty(since) || ObjectUtils.isEmpty(limit) || limit <= 0) {
            return new ArrayList<>();
        }

        return PostsTransfer.toFeedRows(postsDAO.queryHotRows(since, rule, limit));
    }

    @Override
    public List<Article> listInIdsOrdered(List<Long> ids) {
        if (ObjectUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }

        List<PostsDO> postsDOS = postsDAO.queryInIds(new HashSet<>(ids));
        if (ObjectUtils.isEmpty(postsDOS)) {
            return new ArrayList<>();
        }

        // 数据库 IN 查询不保证顺序，这里按入参 id 顺序重排，保证混排池的编排顺序不被打破
        Map<Long, Article> articleMap = new HashMap<>();
        for (Article article : assembleArticles(postsDOS)) {
            articleMap.put(article.getId(), article);
        }

        List<Article> ordered = new ArrayList<>();
        for (Long id : ids) {
            Article article = articleMap.get(id);
            if (!ObjectUtils.isEmpty(article)) {
                ordered.add(article);
            }
        }

        return ordered;
    }

}
