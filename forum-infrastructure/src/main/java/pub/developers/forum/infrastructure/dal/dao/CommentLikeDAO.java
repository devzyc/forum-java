package pub.developers.forum.infrastructure.dal.dao;

import org.apache.ibatis.annotations.Param;
import pub.developers.forum.infrastructure.dal.dataobject.CommentLikeDO;

import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
public interface CommentLikeDAO {

    void insert(CommentLikeDO commentLikeDO);

    CommentLikeDO queryByCommentAndUser(@Param("commentId") Long commentId, @Param("userId") Long userId);

    void delete(@Param("id") Long id);

    /**
     * 批量查询某用户已点赞的评论ID
     */
    List<Long> getLikedCommentIds(@Param("userId") Long userId, @Param("commentIds") Set<Long> commentIds);
}
