package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.comment.CommentLikeToggleResponse;

/**
 * 评论点赞（针对评论条目的点赞，与文章点赞 LikeApiService 严格区隔）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
public interface CommentLikeApiService {

    /**
     * 评论点赞/取消点赞二合一：后端按当前用户实际点赞记录翻转，
     * 一级评论与二级回复同口径处理，均以 commentId 定位
     */
    ResultModel<CommentLikeToggleResponse> toggle(Long commentId);

}
