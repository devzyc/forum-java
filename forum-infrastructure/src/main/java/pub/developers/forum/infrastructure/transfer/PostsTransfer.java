package pub.developers.forum.infrastructure.transfer;

import com.alibaba.fastjson.JSON;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.*;
import pub.developers.forum.domain.entity.value.PostsFeedRow;
import pub.developers.forum.infrastructure.dal.dataobject.PostsDO;
import pub.developers.forum.infrastructure.dal.dataobject.TagPostsMappingDO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
public class PostsTransfer {

    public static List<Posts> toPostsList(List<PostsDO> postsDOS
            , List<User> users
            , List<TagPostsMappingDO> tagPostsMappingDOS
            , List<Tag> tags) {
        List<Posts> res = new ArrayList<>();

        SafesUtil.ofList(postsDOS).forEach(postsDO -> {
            SafesUtil.ofList(users).forEach(user -> {
                if (!postsDO.getAuthorId().equals(user.getId())) {
                    return;
                }

                Posts posts = Posts.builder()
                        .marrow(postsDO.getMarrow())
                        .official(postsDO.getOfficial())
                        .sort(postsDO.getSort())
                        .top(postsDO.getTop())
                        .solutionId(postsDO.getCommentId())
                        .build();
                pickBasePosts(posts, postsDO, user, toTags(postsDO, tagPostsMappingDOS, tags));

                res.add(posts);
            });
        });

        return res;
    }

    public static List<Article> toArticles(List<PostsDO> postsDOS
            , List<User> users
            , List<TagPostsMappingDO> tagPostsMappingDOS
            , List<Tag> tags) {
        List<Article> articles = new ArrayList<>();

        SafesUtil.ofList(postsDOS).forEach(postsDO -> {
            SafesUtil.ofList(users).forEach(user -> {
                if (!postsDO.getAuthorId().equals(user.getId())) {
                    return;
                }

                articles.add(toArticle(postsDO, user, toTags(postsDO, tagPostsMappingDOS, tags)));
            });
        });

        return articles;
    }

    private static List<Tag> toTags(PostsDO postsDO, List<TagPostsMappingDO> tagPostsMappingDOS, List<Tag> tags) {
        List<Tag> tagList = new ArrayList<>();

        SafesUtil.ofList(tagPostsMappingDOS).forEach(tagPostsMappingDO -> {
            if (!tagPostsMappingDO.getPostsId().equals(postsDO.getId())) {
                return;
            }

            SafesUtil.ofList(tags).forEach(tag -> {
                if (tag.getId().equals(tagPostsMappingDO.getTagId())) {
                    tagList.add(tag);
                }
            });
        });

        return tagList;
    }

    /**
     * 转轻量行（混排池用）：只保留编排必需的字段，不带正文
     */
    public static List<PostsFeedRow> toFeedRows(List<PostsDO> postsDOS) {
        List<PostsFeedRow> rows = new ArrayList<>();

        SafesUtil.ofList(postsDOS).forEach(postsDO -> {
            rows.add(PostsFeedRow.builder()
                    .id(postsDO.getId())
                    .sort(postsDO.getSort())
                    .createAt(postsDO.getCreateAt())
                    .views(postsDO.getViews())
                    .likeCount(postsDO.getLikeCount())
                    .comments(postsDO.getComments())
                    .build());
        });

        return rows;
    }

    public static PostsDO toPostsDO(Article article) {
        PostsDO postsDO = PostsDO.builder()
                .commentId(0L)
                .marrow(article.getMarrow())
                .official(article.getOfficial())
                .sort(article.getSort())
                .top(article.getTop())
                .build();

        pickPostsDO(postsDO, article);

        return postsDO;
    }

    private static void pickPostsDO(PostsDO postsDO, BasePosts basePosts) {
        postsDO.initBase();
        postsDO.setId(basePosts.getId());
        postsDO.setLikeCount(basePosts.getLikeCount());
        postsDO.setAuthorId(basePosts.getAuthor().getId());
        postsDO.setComments(basePosts.getComments());
        postsDO.setHtmlContent(basePosts.getHtmlContent() != null ? basePosts.getHtmlContent() : "");
        // images 以 JSON 数组字符串落库；null 原样透传（编辑时不传则不更新该列，清空图片需显式传 []）
        postsDO.setImages(basePosts.getImages() != null ? JSON.toJSONString(basePosts.getImages()) : null);
        postsDO.setVideoKey(basePosts.getVideoKey());
        postsDO.setTitle(basePosts.getTitle());
        postsDO.setViews(basePosts.getViews());
    }

    public static Article toArticle(PostsDO postsDO, User user, List<Tag> tags) {
        Article article = Article.builder()
                .marrow(postsDO.getMarrow())
                .official(postsDO.getOfficial())
                .sort(postsDO.getSort())
                .top(postsDO.getTop())
                .build();

        pickBasePosts(article, postsDO, user, tags);

        return article;
    }

    public static List<BasePosts> toBasePostsList(List<PostsDO> postsDOs) {
        List<BasePosts> res = new ArrayList<>();

        if (ObjectUtils.isEmpty(postsDOs)) {
            return res;
        }

        SafesUtil.ofList(postsDOs).forEach(postsDO -> {
            res.add(toBasePosts(postsDO));
        });

        return res;
    }

    public static BasePosts toBasePosts(PostsDO postsDO) {
        if (ObjectUtils.isEmpty(postsDO)) {
            return null;
        }

        BasePosts basePosts = new BasePosts();

        pickBasePosts(basePosts, postsDO, null, new ArrayList<>());

        return basePosts;
    }

    private static void pickBasePosts(BasePosts basePosts, PostsDO postsDO, User user, List<Tag> tags) {
        basePosts.setTags(new HashSet<>(tags));
        basePosts.setAuthor(user);

        basePosts.setUpdateAt(postsDO.getUpdateAt());
        basePosts.setCreateAt(postsDO.getCreateAt());
        basePosts.setId(postsDO.getId());

        basePosts.setTitle(postsDO.getTitle());
        basePosts.setHtmlContent(postsDO.getHtmlContent());
        // 存量行 images 可能为 NULL/空串，统一解析为空列表，保证出参恒为数组
        basePosts.setImages(ObjectUtils.isEmpty(postsDO.getImages())
                ? new ArrayList<>()
                : JSON.parseArray(postsDO.getImages(), String.class));
        basePosts.setVideoKey(postsDO.getVideoKey());
        basePosts.setComments(postsDO.getComments());
        basePosts.setLikeCount(postsDO.getLikeCount());
        basePosts.setViews(postsDO.getViews());
        basePosts.setAuthorId(postsDO.getAuthorId());

        basePosts.setOfficial(postsDO.getOfficial());
        basePosts.setMarrow(postsDO.getMarrow());
        basePosts.setTop(postsDO.getTop());
        basePosts.setSort(postsDO.getSort());
    }

}
