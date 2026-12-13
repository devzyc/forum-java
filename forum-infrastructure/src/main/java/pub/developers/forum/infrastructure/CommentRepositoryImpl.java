package pub.developers.forum.infrastructure;

import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Comment;
import pub.developers.forum.domain.repository.CommentRepository;
import pub.developers.forum.infrastructure.dal.dao.CommentDAO;
import pub.developers.forum.infrastructure.dal.dataobject.CommentDO;
import pub.developers.forum.infrastructure.transfer.CommentTransfer;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/5
 * @desc
 **/
@Repository
public class CommentRepositoryImpl implements CommentRepository {

    @Resource
    private CommentDAO commentDAO;

    @Override
    public void save(Comment comment) {
        CommentDO commentDO = CommentTransfer.toCommentDO(comment);

        commentDAO.insert(commentDO);

        comment.setId(commentDO.getId());
    }

    @Override
    public Comment get(Long id) {
        return CommentTransfer.toComment(commentDAO.findByPrimaryKey(id));
    }

    @Override
    public List<Comment> queryByPostsId(Long postsId) {
        return CommentTransfer.toComments(commentDAO.queryByPostsId(postsId));
    }

    @Override
    public List<Comment> queryInReplyIds(Set<Long> replyIds) {
        return CommentTransfer.toComments(commentDAO.queryInReplyIds(new ArrayList<>(replyIds)));
    }

    @Override
    public PageResult<Comment> pageByOffset(Integer offset, Integer limit, Long postsId) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);

        List<CommentDO> commentDOS = commentDAO.queryByPostsId(postsId);
        if (ObjectUtils.isEmpty(commentDOS)) {
            return PageResult.build(0L, 0, new ArrayList<>());
        }

        List<Comment> comments = CommentTransfer.toComments(commentDOS);

        return PageResult.build((long) comments.size(), comments.size(), comments);
    }

    @Override
    public PageResult<Comment> pageRepliesByOffset(Integer offset, Integer limit, Long replyId) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);

        List<CommentDO> commentDOS = commentDAO.queryByReplyId(replyId);
        if (ObjectUtils.isEmpty(commentDOS)) {
            return PageResult.build(0L, 0, new ArrayList<>());
        }

        List<Comment> comments = CommentTransfer.toComments(commentDOS);

        return PageResult.build((long) comments.size(), comments.size(), comments);
    }

    @Override
    public PageResult<Comment> pageByUserId(Integer offset, Integer limit, Long userId) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);

        List<CommentDO> commentDOS = commentDAO.queryByUserId(userId);
        if (ObjectUtils.isEmpty(commentDOS)) {
            return PageResult.build(0L, 0, new ArrayList<>());
        }

        List<Comment> comments = CommentTransfer.toComments(commentDOS);

        return PageResult.build((long) comments.size(), comments.size(), comments);
    }

    @Override
    public List<Comment> queryByPostsIdAndUserId(Long postsId, Long userId) {
        return CommentTransfer.toComments(commentDAO.queryByPostsIdAndUserId(postsId, userId));
    }

    @Override
    public void deleteByPostsId(Long postsId) {
        commentDAO.deleteByPostsId(postsId);
    }

    @Override
    public List<Comment> queryInIds(Set<Long> ids) {
        List<CommentDO> commentDOS = commentDAO.queryInIds(ids);
        return CommentTransfer.toComments(commentDOS);
    }

    @Override
    public Long countByReplyId(Long replyId) {
        return commentDAO.countByReplyId(replyId);
    }

    @Override
    public Long countRepliesBefore(Long replyId, Long targetId, Date targetCreateAt) {
        return commentDAO.countRepliesBefore(replyId, targetId, targetCreateAt);
    }

    @Override
    public boolean increaseCommentLikeCount(Long commentId) {
        return commentDAO.increaseCommentLikeCount(commentId) > 0;
    }

    @Override
    public boolean decreaseCommentLikeCount(Long commentId) {
        return commentDAO.decreaseCommentLikeCount(commentId) > 0;
    }
}
