package pub.developers.forum.infrastructure.dal.dao;

import org.apache.ibatis.annotations.Param;
import pub.developers.forum.infrastructure.dal.dataobject.UserDO;

import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/29
 * @desc
 **/
public interface UserDAO {

    void insert(UserDO userDO);

    UserDO get(@Param("id") Long id);

    UserDO getByEmail(@Param("email") String email);

    void update(UserDO userDO);

    List<UserDO> queryInIds(@Param("ids") Set<Long> ids);

    List<UserDO> queryOrderLastLoginTime();

    List<UserDO> query(UserDO userDO);

    /**
     * 用户发表的评论累计获赞数 +1
     */
    void increaseCommentLikeCount(@Param("id") Long id);

    /**
     * 用户发表的评论累计获赞数 -1（不小于 0）
     */
    void decreaseCommentLikeCount(@Param("id") Long id);

    /**
     * 刷新最后发帖或编辑帖子时间（不影响评论/点赞场景）
     */
    void updateLastPostAt(@Param("id") Long id, @Param("lastPostAt") java.util.Date lastPostAt);
}
