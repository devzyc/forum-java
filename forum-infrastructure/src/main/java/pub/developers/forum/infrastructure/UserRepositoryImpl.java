package pub.developers.forum.infrastructure;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.common.enums.FollowedTypeEn;
import pub.developers.forum.common.model.PageRequest;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.LogUtil;
import pub.developers.forum.domain.entity.Follow;
import pub.developers.forum.domain.entity.User;
import pub.developers.forum.domain.repository.UserRepository;
import pub.developers.forum.infrastructure.dal.dao.UserDAO;
import pub.developers.forum.infrastructure.dal.dao.UserFollowDAO;
import pub.developers.forum.infrastructure.dal.dataobject.UserDO;
import pub.developers.forum.infrastructure.dal.dataobject.UserFollowDO;
import pub.developers.forum.infrastructure.transfer.UserTransfer;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/8/3
 * @desc
 **/
@Slf4j
@Repository
public class UserRepositoryImpl implements UserRepository {

    @Resource
    private UserDAO userDAO;

    @Resource
    private UserFollowDAO userFollowDAO;

    @Override
    public PageResult<User> pageFollowerByOffset(Integer offset, Integer limit, Long uid, String sort, String order) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);
        List<Long> followedIds = userFollowDAO.pageFollowedUserIds(uid, FollowedTypeEn.USER.getValue(), sort, order);
        return pageUserByOffset(followedIds);
    }

    @Override
    public void updateLastPostAt(Long userId, java.util.Date lastPostAt) {
        userDAO.updateLastPostAt(userId, lastPostAt);
    }

    @Override
    public PageResult<User> pageFansByOffset(Integer offset, Integer limit, Long uid) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);
        List<UserFollowDO> userFollowDOS = userFollowDAO.query(UserFollowDO.builder()
                .followed(uid)
                .followedType(FollowedTypeEn.USER.getValue())
                .build());

        List<Long> followerIds = new ArrayList<>();
        if (!ObjectUtils.isEmpty(userFollowDOS)) {
            userFollowDOS.forEach(followDO -> followerIds.add(followDO.getFollower()));
        }

        return pageUserByOffset(followerIds);
    }

    @Override
    public PageResult<User> pageActive(PageRequest pageRequest) {
        PageHelper.startPage(pageRequest.getPageNo(), pageRequest.getPageSize());
        List<UserDO> userDOS = userDAO.queryOrderLastLoginTime();
        PageInfo<UserDO> pageInfo = new PageInfo<>(userDOS);
        if (ObjectUtils.isEmpty(userDOS)) {
            return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), new ArrayList<>());
        }

        return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), UserTransfer.toUsers(userDOS));
    }

    @Override
    public Follow getFollow(Long followed, Long follower) {
        List<UserFollowDO> followDOList = userFollowDAO.query(UserFollowDO.builder()
                .followed(followed)
                .followedType(FollowedTypeEn.USER.getValue())
                .follower(follower)
                .build());
        if (ObjectUtils.isEmpty(followDOList)) {
            return null;
        }

        return UserTransfer.toFollow(followDOList.get(0));
    }

    @Override
    public boolean follow(Long followed, Long follower) {
        UserFollowDO userFollowDO = UserFollowDO.builder()
                .followed(followed)
                .followedType(FollowedTypeEn.USER.getValue())
                .follower(follower)
                .build();
        userFollowDO.initBase();

        try {
            userFollowDAO.insert(userFollowDO);
            return true;
        } catch (DuplicateKeyException e) {
            LogUtil.info(log, "唯一键冲突，已存在关注关系，followed={}, follower={}", followed, follower);
            return false;
        }
    }

    @Override
    public void cancelFollow(Long followId) {
        userFollowDAO.delete(followId);
    }

    @Override
    public User get(Long id) {
        UserDO userDO = userDAO.get(id);

        return UserTransfer.toUser(userDO);
    }

    @Override
    public void save(User user) {
        UserDO userDO = UserTransfer.toUserDO(user);
        userDO.initBase();
        userDAO.insert(userDO);
        user.setId(userDO.getId());
    }

    @Override
    public User getByEmail(String email) {
        UserDO userDO = userDAO.getByEmail(email);

        return UserTransfer.toUser(userDO);
    }

    @Override
    public void update(User user) {
        userDAO.update(UserTransfer.toUserDO(user));
    }

    @Override
    public List<User> queryByIds(List<Long> ids) {
        return UserTransfer.toUsers(userDAO.queryInIds(new HashSet<>(ids)));
    }

    @Override
    public void increaseCommentLikeCount(Long userId) {
        userDAO.increaseCommentLikeCount(userId);
    }

    @Override
    public void decreaseCommentLikeCount(Long userId) {
        userDAO.decreaseCommentLikeCount(userId);
    }

    @Override
    public PageResult<User> page(PageRequest<User> pageRequest) {
        PageHelper.startPage(pageRequest.getPageNo(), pageRequest.getPageSize());

        UserDO userDO = UserTransfer.toUserDO(pageRequest.getFilter());
        List<UserDO> userDOList = userDAO.query(userDO);
        PageInfo<UserDO> pageInfo = new PageInfo<>(userDOList);

        if (ObjectUtils.isEmpty(userDOList)) {
            return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), new ArrayList<>());
        }

        List<Long> uids = new ArrayList<>();
        userDOList.forEach(userDO1 -> uids.add(userDO1.getId()));

        return pageUser(pageInfo, uids);
    }

    private PageResult<User> pageUser(PageInfo pageInfo, List<Long> uids) {
        return PageResult.build(pageInfo.getTotal(), pageInfo.getSize(), fetchUsersInOrder(uids));
    }

    private PageResult<User> pageUserByOffset(List<Long> uids) {
        List<User> users = fetchUsersInOrder(uids);
        int size = users.size();

        return PageResult.build((long) size, size, users);
    }

    /**
     * 按 uids 顺序拼装用户列表
     */
    private List<User> fetchUsersInOrder(List<Long> uids) {
        if (ObjectUtils.isEmpty(uids)) {
            return new ArrayList<>();
        }

        List<UserDO> userDOS = userDAO.queryInIds(new HashSet<>(uids));
        if (ObjectUtils.isEmpty(userDOS)) {
            return new ArrayList<>();
        }

        List<UserDO> userDOList = uids.stream().map(uid -> {
            for (UserDO userDO : userDOS) {
                if (userDO.getId().equals(uid)) {
                    return userDO;
                }
            }
            return null;
        }).filter(userDO -> !ObjectUtils.isEmpty(userDO)).collect(Collectors.toList());

        return UserTransfer.toUsers(userDOList);
    }

}
