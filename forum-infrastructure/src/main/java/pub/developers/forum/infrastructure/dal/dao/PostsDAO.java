package pub.developers.forum.infrastructure.dal.dao;

import org.apache.ibatis.annotations.Param;
import pub.developers.forum.domain.entity.value.PostsPageQueryValue;
import pub.developers.forum.infrastructure.dal.dataobject.PostsDO;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
public interface PostsDAO {

    void insert(PostsDO postsDO);

    List<PostsDO> query(PostsDO postsDO);

    List<PostsDO> queryByValue(PostsPageQueryValue pageQueryValue);

    void update(PostsDO postsDO);

    PostsDO get(Long id);

    void increaseComments(@Param("id") Long id, @Param("updateAt") Date updateAt);

    void decreaseComments(@Param("id") Long id, @Param("updateAt") Date updateAt);

    void increaseViews(@Param("id") Long id, @Param("updateAt") Date updateAt);

    List<PostsDO> queryInIds(@Param("ids") Set<Long> ids);

    /**
     * 同 queryInIds 但不过滤软删（is_delete=1 也在结果内），仅供用户评论列表坍缩摘要使用
     */
    List<PostsDO> queryInIdsIncludeDeleted(@Param("ids") Set<Long> ids);

    void delete(Long id);

    void increaseLikeCount(@Param("id") Long id, @Param("updateAt") Date updateAt);

    void decreaseLikeCount(@Param("id") Long id, @Param("updateAt") Date updateAt);

    List<Long> getAllIdByAuthorId(@Param("authorId") Long authorId);

    /**
     * 指定作者在给定时间点之后发布的帖子（create_at 倒序）
     */
    List<PostsDO> queryAuthorRecent(@Param("authorId") Long authorId, @Param("since") Date since, @Param("limit") Integer limit);

    /**
     * 混排池基准序列：全站最新帖子（sort 升序 + create_at 倒序）
     * 只取编排必需的列，不查正文 longtext
     */
    List<PostsDO> queryFeedRows(@Param("limit") Integer limit);

    /**
     * 热门候选：时间窗口内的帖子按热度规则粗排
     * rule：LIKE（点赞数）/ COMMENT（评论数）/ TREND（近期蹿升）
     * 只取编排必需的列，不查正文 longtext
     */
    List<PostsDO> queryHotRows(@Param("since") Date since, @Param("rule") String rule, @Param("limit") Integer limit);
}
