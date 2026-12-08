package pub.developers.forum.infrastructure.transfer;

import pub.developers.forum.domain.entity.CommentLike;
import pub.developers.forum.infrastructure.dal.dataobject.CommentLikeDO;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
public class CommentLikeTransfer {

    public static CommentLikeDO toCommentLikeDO(CommentLike commentLike) {
        return CommentLikeDO.builder()
                .commentId(commentLike.getCommentId())
                .userId(commentLike.getUserId())
                .build();
    }

    public static CommentLike toCommentLike(CommentLikeDO commentLikeDO) {
        if (commentLikeDO == null) {
            return null;
        }

        CommentLike commentLike = CommentLike.builder()
                .commentId(commentLikeDO.getCommentId())
                .userId(commentLikeDO.getUserId())
                .build();
        commentLike.setId(commentLikeDO.getId());
        commentLike.setCreateAt(commentLikeDO.getCreateAt());
        commentLike.setUpdateAt(commentLikeDO.getUpdateAt());

        return commentLike;
    }
}
