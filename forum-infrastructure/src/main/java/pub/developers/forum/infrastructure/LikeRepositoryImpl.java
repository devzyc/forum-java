package pub.developers.forum.infrastructure;

import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.enums.FollowedTypeEn;
import pub.developers.forum.domain.entity.Like;
import pub.developers.forum.domain.repository.LikeRepository;
import pub.developers.forum.infrastructure.dal.dao.UserFollowDAO;
import pub.developers.forum.infrastructure.dal.dataobject.UserFollowDO;
import pub.developers.forum.infrastructure.transfer.LikeTransfer;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
@Repository
public class LikeRepositoryImpl implements LikeRepository {

    @Resource
    private UserFollowDAO userFollowDAO;

    @Override
    public void save(Like like) {
        UserFollowDO userFollowDO = LikeTransfer.toUserFollowDO(like);
        userFollowDO.initBase();

        userFollowDAO.insert(userFollowDO);
    }

    @Override
    public void delete(Long likeId) {
        userFollowDAO.delete(likeId);
    }

    @Override
    public Like get(Long postsId, Long userId) {
        List<UserFollowDO> userFollowDOS = userFollowDAO.query(UserFollowDO.builder()
                .follower(userId)
                .followed(postsId)
                .followedType(FollowedTypeEn.POSTS.getValue())
                .build());
        if (ObjectUtils.isEmpty(userFollowDOS)) {
            return null;
        }

        return LikeTransfer.toLike(userFollowDOS.get(0));
    }

    @Override
    public Set<Long> getLikedPostsIds(Long userId, Set<Long> postsIds) {
        if (ObjectUtils.isEmpty(postsIds)) {
            return Collections.emptySet();
        }

        return new HashSet<>(userFollowDAO.getFollowedIds(userId, FollowedTypeEn.POSTS.getValue(), postsIds));
    }

    @Override
    public List<Long> pageLikedPostIdsByOffset(Integer offset, Integer limit, Long userId) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);

        return userFollowDAO.pageLikedPostIds(userId, FollowedTypeEn.POSTS.getValue());
    }
}
