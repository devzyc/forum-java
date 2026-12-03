package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.like.LikeToggleResponse;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
public interface LikeApiService {

    ResultModel<Long> like(Long postsId);

    ResultModel<Long> unlike(Long postsId);

    ResultModel<Boolean> isLiking(Long postsId);

    /**
     * 点赞/取消点赞二合一：后端按当前用户实际点赞记录翻转
     */
    ResultModel<LikeToggleResponse> toggle(Long postsId);

}
