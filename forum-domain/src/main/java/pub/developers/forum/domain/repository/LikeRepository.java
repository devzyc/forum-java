package pub.developers.forum.domain.repository;

import pub.developers.forum.domain.entity.Like;

import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
public interface LikeRepository {

    void save(Like like);

    void delete(Long likeId);

    Like get(Long postsId, Long userId);

    /**
     * 批量查询用户对一批 posts 的点赞记录，返回已点赞的 postsId 集合
     */
    Set<Long> getLikedPostsIds(Long userId, Set<Long> postsIds);

    /**
     * 指定用户点赞过的帖子 id 滚动分页（LIMIT + OFFSET，不做 count 查询），按点赞时间倒序返回，已软删帖子不计入
     */
    List<Long> pageLikedPostIdsByOffset(Integer offset, Integer limit, Long userId);

}
