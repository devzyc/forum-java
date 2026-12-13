package pub.developers.forum.domain.repository;

import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Comment;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/5
 * @desc
 **/
public interface CommentRepository {

    void save(Comment comment);

    Comment get(Long id);

    List<Comment> queryByPostsId(Long postsId);

    List<Comment> queryInReplyIds(Set<Long> replyIds);

    PageResult<Comment> pageByOffset(Integer offset, Integer limit, Long postsId);

    PageResult<Comment> pageRepliesByOffset(Integer offset, Integer limit, Long replyId);

    /**
     * 指定用户名下全部评论（含一级评论与回复）滚动分页（offset + limit），不做 count 查询，create_at 倒序
     */
    PageResult<Comment> pageByUserId(Integer offset, Integer limit, Long userId);

    /**
     * 指定用户在指定帖子下的全部评论（含一级评论与楼中楼），create_at 倒序，仅未删除；
     * 评论列表接口墓碑模式（帖子已被作者软删）的数据源
     */
    List<Comment> queryByPostsIdAndUserId(Long postsId, Long userId);

    void deleteByPostsId(Long postsId);

    List<Comment> queryInIds(Set<Long> ids);

    /**
     * 指定一级楼下的二级楼总数（不含已删除）
     */
    Long countByReplyId(Long replyId);

    /**
     * 指定一级楼下排序键（创建时间 + id 兜底）严格早于目标评论的二级楼数量，
     * 即目标在该楼二级楼全序列中的序号（从 0 计），锚定上下文接口的 targetIndex 取值来源
     */
    Long countRepliesBefore(Long replyId, Long targetId, Date targetCreateAt);

    /**
     * 评论被点赞数 +1；评论不存在或已删除时返回 false
     */
    boolean increaseCommentLikeCount(Long commentId);

    /**
     * 评论被点赞数 -1（不小于 0）；评论不存在或已删除时返回 false
     */
    boolean decreaseCommentLikeCount(Long commentId);
}
