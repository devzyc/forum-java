package pub.developers.forum.api.response.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentPageResponse implements Serializable {

    private Long id;

    private Date createAt;

    private String content;

    private Long replyId;

    /**评论人*/
    private Commentator commentator;

    /**被回复人*/
    private Commentator respondent;

    /**回复列表*/
    private List<CommentPageResponse> replies;

    /**一级评论下的回复总数（含未随 replies 下发的部分，一级评论专用，回复条目恒为 null）；
     * replies 截断预览时前端据此展示“查看全部回复”入口并跳转回复分页子接口*/
    private Long replyCount;

    /**该评论条目被点赞数（一级评论与二级回复同口径；与文章点赞数 likeCount 无关）*/
    private Long commentLikeCount;

    /**当前登录用户是否已对该评论条目点赞（游客固定 false）*/
    private Boolean isCommentLiked;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Commentator {
        private Long id;
        private String nickname;
        private String avatar;
    }

}
