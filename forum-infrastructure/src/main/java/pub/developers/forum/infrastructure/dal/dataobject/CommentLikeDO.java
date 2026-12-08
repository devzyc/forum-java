package pub.developers.forum.infrastructure.dal.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc 评论点赞
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentLikeDO extends BaseDO {

    /**
     * 被点赞的评论ID
     */
    private Long commentId;

    /**
     * 点赞人ID
     */
    private Long userId;

}
