package pub.developers.forum.infrastructure;

import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.domain.entity.CommentLike;
import pub.developers.forum.domain.repository.CommentLikeRepository;
import pub.developers.forum.infrastructure.dal.dao.CommentLikeDAO;
import pub.developers.forum.infrastructure.dal.dataobject.CommentLikeDO;
import pub.developers.forum.infrastructure.transfer.CommentLikeTransfer;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
@Repository
public class CommentLikeRepositoryImpl implements CommentLikeRepository {

    @Resource
    private CommentLikeDAO commentLikeDAO;

    @Override
    public void save(CommentLike commentLike) {
        CommentLikeDO commentLikeDO = CommentLikeTransfer.toCommentLikeDO(commentLike);
        commentLikeDO.initBase();

        commentLikeDAO.insert(commentLikeDO);

        commentLike.setId(commentLikeDO.getId());
    }

    @Override
    public void delete(Long commentLikeId) {
        commentLikeDAO.delete(commentLikeId);
    }

    @Override
    public CommentLike get(Long commentId, Long userId) {
        return CommentLikeTransfer.toCommentLike(commentLikeDAO.queryByCommentAndUser(commentId, userId));
    }

    @Override
    public Set<Long> getLikedCommentIds(Long userId, Set<Long> commentIds) {
        if (ObjectUtils.isEmpty(commentIds)) {
            return Collections.emptySet();
        }

        return new HashSet<>(commentLikeDAO.getLikedCommentIds(userId, commentIds));
    }
}
