package pub.developers.forum.api.response.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 评论点赞 toggle 响应（与文章点赞 LikeToggleResponse 严格区隔）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentLikeToggleResponse implements Serializable {

    /**
     * 操作后当前用户是否处于已点赞该评论的状态
     */
    private Boolean isCommentLiked;

    /**
     * 操作后该评论的最新被点赞数
     */
    private Long commentLikeCount;

}
