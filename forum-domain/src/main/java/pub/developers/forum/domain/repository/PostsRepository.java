package pub.developers.forum.domain.repository;

import pub.developers.forum.domain.entity.BasePosts;
import pub.developers.forum.domain.entity.Posts;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
public interface PostsRepository {

    BasePosts get(Long id);

    List<BasePosts> queryInIds(Set<Long> postsIds);

    /**
     * 批量查帖子全量实体（含 postAvatar 封面与作者信息），帖子不存在时不出现在结果里
     */
    List<Posts> queryPostsInIds(Set<Long> postsIds);

    /**
     * 同 queryPostsInIds 但不过滤软删（is_delete=1 也在结果内），
     * 仅供用户评论列表给已删帖子回坍缩摘要使用，其余场景禁止调用
     */
    List<Posts> queryPostsInIdsIncludeDeleted(Set<Long> postsIds);

    List<Long> getAllIdByAuthorId(Long authorId);

    void increaseComments(Long id, Date updateAt);

    void decreaseComments(Long id, Date updateAt);

    void increaseViews(Long id, Date updateAt);

    void increaseLikeCount(Long id, Date updateAt);

    void decreaseLikeCount(Long id, Date updateAt);

    void delete(Long id);

    void update(BasePosts basePosts);
}
