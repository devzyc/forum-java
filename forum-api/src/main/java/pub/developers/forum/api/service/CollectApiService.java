package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;

/**
 * 帖子收藏接口（与点赞 LikeApiService 互不相干）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
public interface CollectApiService {

    /**
     * 收藏帖子（需登录，允许收藏自己的帖子；重复收藏报 REPEAT_OPERATION）
     */
    ResultModel<Boolean> collect(Long postsId);

    /**
     * 取消收藏（需登录；未收藏报 OPERATION_DATA_NOT_EXIST）
     */
    ResultModel<Boolean> cancel(Long postsId);

    /**
     * 当前登录用户收藏的帖子列表滚动分页（offset + limit，按收藏时间倒序）
     */
    ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> pageUserCollected(ScrollPageRequest request);

}
