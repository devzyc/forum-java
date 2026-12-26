package pub.developers.forum.infrastructure.dal.dao;

import org.apache.ibatis.annotations.Param;
import pub.developers.forum.infrastructure.dal.dataobject.UserFollowDO;

import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 20/11/19
 * @desc
 **/
public interface UserFollowDAO {

    void insert(UserFollowDO userFollowDO);

    List<UserFollowDO> query(UserFollowDO userFollowDO);

    void delete(@Param("id") Long id);

    List<Long> getAllFollowerIds(@Param("follower") Long follower, @Param("type") String type);

    /**
     * 指定用户关注的目标用户 id（配合 PageHelper 分页；sort 取值 time/name/active）
     */
    List<Long> pageFollowedUserIds(@Param("follower") Long follower, @Param("type") String type, @Param("sort") String sort, @Param("order") String order);

    List<Long> getFollowedIds(@Param("follower") Long follower, @Param("type") String type, @Param("followedIds") Set<Long> followedIds);

    /**
     * 指定用户点赞过的帖子 id（按点赞记录 create_at DESC, id DESC 倒序，过滤已软删帖子）
     */
    List<Long> pageLikedPostIds(@Param("userId") Long userId, @Param("type") String type);
}
