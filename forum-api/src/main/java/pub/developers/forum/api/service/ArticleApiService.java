package pub.developers.forum.api.service;

import pub.developers.forum.api.model.PageRequestModel;
import pub.developers.forum.api.model.PageResponseModel;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.AdminBooleanRequest;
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
     * 指定用户的文章列表滚动分页（offset + limit）：
     * 查他人仅返回审核通过的文章；登录用户查自己（userId 与登录态一致）额外带出待审核/被驳回的文章
     */
    ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> authorPage(Long userId, ArticleScrollPageRequest request);

    /**
     * 全站文章滚动分页列表（offset + limit），文章可来自任意用户，仅返回审核通过的文章
     */
    ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> getArticles(ArticleScrollPageRequest request);

    ResultModel<ArticleInfoResponse> info(Long id);

    ResultModel adminTop(AdminBooleanRequest booleanRequest);

    ResultModel adminOfficial(AdminBooleanRequest booleanRequest);

    ResultModel adminMarrow(AdminBooleanRequest booleanRequest);
}
