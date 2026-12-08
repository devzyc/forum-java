package pub.developers.forum.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论点赞（与文章点赞 {@link Like} 严格区隔：Like 记的是对文章的点赞，本类记的是对评论条目的点赞）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc 评论点赞
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentLike extends BaseEntity {

    /**
     * 被点赞的评论ID（一级评论与二级回复同表同口径）
     */
    private Long commentId;

    /**
     * 点赞人ID
     */
    private Long userId;

}
