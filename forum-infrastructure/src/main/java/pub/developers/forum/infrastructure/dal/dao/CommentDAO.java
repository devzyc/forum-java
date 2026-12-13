package pub.developers.forum.infrastructure.dal.dao;

import org.apache.ibatis.annotations.Param;
import pub.developers.forum.infrastructure.dal.dataobject.CommentDO;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/5
 * @desc
 **/
public interface CommentDAO {

    CommentDO findByPrimaryKey(@Param("id") Long id);

    List<CommentDO> findByIds(@Param("ids") Set<Long> ids);

    void insert(CommentDO commentDO);

    void update(CommentDO commentDO);

    List<CommentDO> queryByPostsId(@Param("postsId") Long postsId);

    List<CommentDO> queryInReplyIds(@Param("commentIds") List<Long> commentIds);

    List<CommentDO> queryByReplyId(@Param("replyId") Long replyId);

    /**
     * 指定用户名下全部评论（含一级评论与回复），create_at 倒序，仅未删除
     */
    List<CommentDO> queryByUserId(@Param("userId") Long userId);

    /**
     * 指定用户在指定帖子下的全部评论（含一级评论与楼中楼），create_at 倒序，仅未删除
     */
    List<CommentDO> queryByPostsIdAndUserId(@Param("postsId") Long postsId, @Param("userId") Long userId);

    void deleteByPostsId(@Param("postsId") Long id);

    List<CommentDO> queryInIds(@Param("ids") Set<Long> ids);

    /**
     * 指定一级楼下的二级楼总数（不含已删除）
     */
    Long countByReplyId(@Param("replyId") Long replyId);

    /**
     * 指定一级楼下排序键（创建时间 + id 兜底）严格早于目标评论的二级楼数量（不含已删除）
     */
    Long countRepliesBefore(@Param("replyId") Long replyId,
                            @Param("targetId") Long targetId,
                            @Param("targetCreateAt") Date targetCreateAt);

    /**
     * 评论被点赞数 +1，仅未删除的评论生效，返回受影响行数
     */
    int increaseCommentLikeCount(@Param("id") Long id);

    /**
     * 评论被点赞数 -1（不小于 0），仅未删除的评论生效，返回受影响行数
     */
    int decreaseCommentLikeCount(@Param("id") Long id);
}
