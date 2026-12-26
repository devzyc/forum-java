package pub.developers.forum.domain.repository;

import pub.developers.forum.domain.entity.Collect;

import java.util.List;
import java.util.Set;

/**
 * 帖子收藏仓储
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
public interface CollectRepository {

    void save(Collect collect);

    void delete(Long collectId);

    /**
     * 查询某用户对某篇帖子的收藏记录，不存在返回 null
     */
    Collect get(Long postsId, Long userId);

    /**
     * 批量查询用户对一批帖子的收藏记录，返回已收藏的 postsId 集合
     */
    Set<Long> getCollectedPostsIds(Long userId, Set<Long> postsIds);

    /**
     * 指定用户收藏过的存活帖子 id（按收藏时间倒序 create_at DESC, id DESC，过滤已软删帖子）
     */
    List<Long> pageCollectedPostIdsByOffset(Integer offset, Integer limit, Long userId);

}
