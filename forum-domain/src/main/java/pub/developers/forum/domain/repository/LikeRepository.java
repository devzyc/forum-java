package pub.developers.forum.domain.repository;

import pub.developers.forum.domain.entity.Like;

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

}
