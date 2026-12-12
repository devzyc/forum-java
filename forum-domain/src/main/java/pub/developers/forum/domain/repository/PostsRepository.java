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
     * 批量查帖子全量实体（含 headImg 封面与作者信息），帖子不存在时不出现在结果里
     */
    List<Posts> queryPostsInIds(Set<Long> postsIds);

    List<Long> getAllIdByAuthorId(Long authorId);

    void increaseComments(Long id, Date updateAt);

    void decreaseComments(Long id, Date updateAt);

    void increaseViews(Long id, Date updateAt);

    void increaseLikeCount(Long id, Date updateAt);

    void decreaseLikeCount(Long id, Date updateAt);

    void delete(Long id);

    void update(BasePosts basePosts);
}
