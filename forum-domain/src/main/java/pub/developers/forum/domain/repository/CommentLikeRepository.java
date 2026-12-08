package pub.developers.forum.domain.repository;

import pub.developers.forum.domain.entity.CommentLike;

import java.util.Set;

/**
 * 评论点赞仓储（与文章点赞 LikeRepository 严格区隔）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
public interface CommentLikeRepository {

    void save(CommentLike commentLike);

    void delete(Long commentLikeId);

    /**
     * 查询某用户对某条评论的点赞记录，不存在返回 null
     */
    CommentLike get(Long commentId, Long userId);

    /**
     * 批量查询用户对一批评论的点赞记录，返回已点赞的 commentId 集合
     */
    Set<Long> getLikedCommentIds(Long userId, Set<Long> commentIds);

}
