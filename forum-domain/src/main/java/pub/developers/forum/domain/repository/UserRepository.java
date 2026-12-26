package pub.developers.forum.domain.repository;

import pub.developers.forum.common.model.PageRequest;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Follow;
import pub.developers.forum.domain.entity.User;

import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/7/31
 * @desc
 **/
public interface UserRepository {

    void save(User user);

    User get(Long id);

    User getByEmail(String email);

    void update(User user);

    List<User> queryByIds(List<Long> ids);

    PageResult<User> page(PageRequest<User> pageRequest);

    /**
     * 关注用户（followed_type=USER）；新插入成功返回 true，已存在关注关系（唯一键冲突）返回 false
     */
    boolean follow(Long followed, Long follower);

    /**
     * 指定用户的关注列表滚动分页（offset + limit，count 跳过；sort 取值 time/name/active）
     */
    PageResult<User> pageFollowerByOffset(Integer offset, Integer limit, Long uid, String sort, String order);

    /**
     * 刷新用户最后发帖/编辑帖子活跃时间（仅在发帖或编辑帖子成功时调用，评论点赞不影响）
     */
    void updateLastPostAt(Long userId, java.util.Date lastPostAt);

    /**
     * 指定用户的粉丝列表滚动分页（offset + limit，count 跳过）
     */
    PageResult<User> pageFansByOffset(Integer offset, Integer limit, Long uid);

    Follow getFollow(Long followed, Long follower);

    void cancelFollow(Long followId);

    PageResult<User> pageActive(PageRequest pageRequest);

    /**
     * 用户发表的评论累计获赞数 +1（评论被点赞时记到评论作者名下）
     */
    void increaseCommentLikeCount(Long userId);

    /**
     * 用户发表的评论累计获赞数 -1（不小于 0）
     */
    void decreaseCommentLikeCount(Long userId);
}
