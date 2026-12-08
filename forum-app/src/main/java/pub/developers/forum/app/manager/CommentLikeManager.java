package pub.developers.forum.app.manager;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pub.developers.forum.api.response.comment.CommentLikeToggleResponse;
import pub.developers.forum.app.support.IsLogin;
import pub.developers.forum.app.support.LoginUserContext;
import pub.developers.forum.common.enums.ErrorCodeEn;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.domain.entity.Comment;
import pub.developers.forum.domain.entity.CommentLike;
import pub.developers.forum.domain.repository.CommentLikeRepository;
import pub.developers.forum.domain.repository.CommentRepository;
import pub.developers.forum.domain.repository.UserRepository;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 评论点赞（针对评论条目的点赞；文章点赞走 LikeManager，两者互不相干）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
@Component
public class CommentLikeManager {

    @Resource
    private CommentLikeRepository commentLikeRepository;

    @Resource
    private CommentRepository commentRepository;

    @Resource
    private UserRepository userRepository;

    /**
     * 评论点赞/取消点赞二合一：后端按当前用户实际点赞记录翻转，加减全由后端计算。
     * 一级评论与二级回复同在 forum_comment 表，统一以 commentId 定位，无需区分层级。
     * 点赞数同时记到评论作者名下（forum_user.comment_like_count），用于后续筛选高质量评论用户。
     */
    @IsLogin
    @Transactional(rollbackFor = Exception.class)
    public CommentLikeToggleResponse toggle(Long commentId) {
        Long userId = LoginUserContext.getUser().getId();

        Comment comment = commentRepository.get(commentId);
        CheckUtil.isEmpty(comment, ErrorCodeEn.COMMENT_NOT_EXIST);

        long currentCount = comment.getCommentLikeCount() == null ? 0L : comment.getCommentLikeCount();

        CommentLike commentLike = commentLikeRepository.get(commentId, userId);

        // 已点赞 → 取消点赞：删记录、评论与作者两处计数各 -1
        if (commentLike != null) {
            commentLikeRepository.delete(commentLike.getId());
            commentRepository.decreaseCommentLikeCount(commentId);
            userRepository.decreaseCommentLikeCount(comment.getUserId());

            return CommentLikeToggleResponse.builder()
                    .isCommentLiked(Boolean.FALSE)
                    .commentLikeCount(Math.max(currentCount - 1, 0L))
                    .build();
        }

        // 未点赞 → 点赞：先拦自赞，再插记录、评论与作者两处计数各 +1
        // 取消点赞分支不拦：存量自赞记录必须允许取消
        CheckUtil.isTrue(Objects.equals(comment.getUserId(), userId), ErrorCodeEn.COMMENT_SELF_LIKE_NOT_ALLOWED);

        commentLikeRepository.save(CommentLike.builder()
                .commentId(commentId)
                .userId(userId)
                .build());
        // 记录已落库，计数更新必须命中未删除的评论，否则回滚
        CheckUtil.isFalse(commentRepository.increaseCommentLikeCount(commentId), ErrorCodeEn.COMMENT_NOT_EXIST);
        userRepository.increaseCommentLikeCount(comment.getUserId());

        return CommentLikeToggleResponse.builder()
                .isCommentLiked(Boolean.TRUE)
                .commentLikeCount(currentCount + 1)
                .build();
    }
}
