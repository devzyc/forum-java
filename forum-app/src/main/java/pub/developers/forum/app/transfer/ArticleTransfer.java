package pub.developers.forum.app.transfer;

import pub.developers.forum.api.request.article.ArticleSaveArticleRequest;
import pub.developers.forum.api.response.article.ArticleInfoResponse;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.api.vo.TagVO;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Article;
import pub.developers.forum.domain.entity.Tag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
public class ArticleTransfer {

    public static ArticleInfoResponse toArticleInfoResponse(Article article) {
        return ArticleInfoResponse.builder()
                .authorAvatar(article.getAuthor().getAvatar())
                .authorId(article.getAuthor().getId())
                .authorNickname(article.getAuthor().getNickname())
                .comments(article.getComments())
                .createAt(article.getCreateAt())
                .updateAt(article.getUpdateAt())
                .id(article.getId())
                .htmlContent(article.getHtmlContent())
                // 无图恒为空数组下发，前端无需判空；postAvatar 已废弃不再下发
                .images(article.getImages() != null ? article.getImages() : Collections.emptyList())
                .marrow(article.getMarrow())
                .official(article.getOfficial())
                .tags(tags(article.getTags()))
                .title(article.getTitle())
                .top(article.getTop())
                .viewCount(article.getViews())
                .likeCount(article.getLikeCount())
                .build();
    }

    public static List<ArticleUserPageResponse> toArticleUserPageResponses(List<Article> articles) {
        return SafesUtil.ofList(articles).stream().map(article -> {
            return ArticleUserPageResponse.builder()
                    .authorAvatar(article.getAuthor().getAvatar())
                    .authorId(article.getAuthor().getId())
                    .authorNickname(article.getAuthor().getNickname())
                    .comments(article.getComments())
                    .createAt(article.getCreateAt())
                    .updateAt(article.getUpdateAt())
                    .id(article.getId())
                    .introduction(article.getHtmlContent())
                    // 无图恒为空数组下发，前端无需判空；postAvatar 已废弃不再下发
                    .images(article.getImages() != null ? article.getImages() : Collections.emptyList())
                    .marrow(article.getMarrow())
                    .official(article.getOfficial())
                    .tags(tags(article.getTags()))
                    .title(article.getTitle())
                    .top(article.getTop())
                    .viewCount(article.getViews())
                    .likeCount(article.getLikeCount())
                    .build();
        }).collect(Collectors.toList());
    }

    private static List<TagVO> tags(Set<Tag> tags) {
        return SafesUtil.ofSet(tags).stream().map(tag -> {
            return TagVO.builder()
                    .id(tag.getId())
                    .name(tag.getName())
                    .build();
        }).collect(Collectors.toList());
    }

    public static Article toArticle(ArticleSaveArticleRequest request, Set<Tag> selectTags, Boolean update, Long sort) {
        Article article = new Article();
        article.setId(request.getId());
        article.setHtmlContent(request.getHtmlContent());
        // postAvatar 已废弃：保存接口不再读取请求里的 postAvatar，也不再写入库（存量列保留）
        // images 保留 null 语义：编辑时不传则不更新该列（XML 按 null 跳过），新增时由底层落 NULL、读取归一为 []
        article.setImages(request.getImages());
        article.setVideoKey(request.getVideoKey() != null && !request.getVideoKey().trim().isEmpty()
                ? request.getVideoKey().trim() : null);
        article.setTags(selectTags);
        article.setTitle(request.getTitle());
        article.setAuthor(LoginUserContext.getUser());

        if (!update) {
            article.setViews(0L);
            article.setLikeCount(0L);
            article.setComments(0L);
            article.setMarrow(false);
            article.setOfficial(false);
            article.setSort(sort);
            article.setTop(false);
        }

        return article;
    }
}
