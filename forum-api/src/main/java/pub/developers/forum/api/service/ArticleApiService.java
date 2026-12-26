package pub.developers.forum.api.service;

import pub.developers.forum.api.model.PageRequestModel;
import pub.developers.forum.api.model.PageResponseModel;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.AdminBooleanRequest;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.request.article.*;
import pub.developers.forum.api.response.article.ArticleInfoResponse;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
public interface ArticleApiService {

    ResultModel<PageResponseModel<ArticleUserPageResponse>> adminPage(PageRequestModel<ArticleAdminPageRequest> pageRequestModel);

    ResultModel<Long> saveArticle(ArticleSaveArticleRequest request);

    /**
     * 指定用户的文章列表滚动分页（offset + limit），发帖即生效
     */
    ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> authorPage(Long userId, ArticleScrollPageRequest request);

    /**
     * 指定用户点赞过的帖子列表滚动分页（offset + limit），按点赞时间倒序（最新点赞在前）
     */
    ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> userLikedPage(Long userId, ScrollPageRequest request);

    /**
     * 全站文章滚动分页列表（offset + limit），文章可来自任意用户；
     * request.tagId 非空时改为查该标签下的文章，标签不存在返回 TAG_NOT_EXIST
     */
    ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> getArticles(ArticleScrollPageRequest request);

    ResultModel<ArticleInfoResponse> info(Long id);

    ResultModel adminTop(AdminBooleanRequest booleanRequest);

    ResultModel adminOfficial(AdminBooleanRequest booleanRequest);

    ResultModel adminMarrow(AdminBooleanRequest booleanRequest);
}
