package pub.developers.forum.domain.repository;

import pub.developers.forum.domain.entity.Like;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
public interface LikeRepository {

    void save(Like like);

    void delete(Long likeId);

    Like get(Long postsId, Long userId);

}
