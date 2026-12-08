package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.comment.CommentLikeToggleResponse;
import pub.developers.forum.api.service.CommentLikeApiService;

import javax.annotation.Resource;

/**
 * 评论点赞（针对评论条目的点赞；文章点赞走 /like-rest，两者互不相干）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
@RestController
@RequestMapping("/comment-like")
public class CommentLikeController {

    @Resource
    private CommentLikeApiService commentLikeApiService;

    /**
     * 评论点赞/取消点赞二合一：后端按当前用户实际点赞记录翻转，返回操作后状态与最新评论被点赞数
     * 一级评论与二级回复同口径，均以 commentId 定位；需登录
     */
    @PostMapping("/toggle/{commentId}")
    public ResultModel<CommentLikeToggleResponse> toggle(@PathVariable("commentId") Long commentId) {
        return commentLikeApiService.toggle(commentId);
    }
}
