package pub.developers.forum.infrastructure.dal.dao;

import org.apache.ibatis.annotations.Param;
import pub.developers.forum.infrastructure.dal.dataobject.CollectDO;

import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
public interface CollectDAO {

    void insert(CollectDO collectDO);

    CollectDO queryByPostsAndUser(@Param("postsId") Long postsId, @Param("userId") Long userId);

    void delete(@Param("id") Long id);

    /**
     * 批量查询某用户已收藏的帖子ID
     */
    List<Long> getCollectedPostIds(@Param("userId") Long userId, @Param("postsIds") Set<Long> postsIds);

    /**
     * 指定用户收藏的存活帖子 id（按收藏时间倒序，过滤已软删帖子）
     */
    List<Long> pageCollectedPostIds(@Param("userId") Long userId);

}
