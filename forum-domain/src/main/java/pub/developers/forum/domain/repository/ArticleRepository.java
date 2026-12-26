package pub.developers.forum.domain.repository;

import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Article;
import pub.developers.forum.domain.entity.value.PostsFeedRow;
import pub.developers.forum.domain.entity.value.PostsPageQueryValue;

import java.util.Date;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
public interface ArticleRepository {

    void save(Article article);

    Article get(Long id);

    void update(Article article);

    PageResult<Article> page(Integer pageNo, Integer pageSize, PostsPageQueryValue pageQueryValue);

    /**
     * 滚动分页（LIMIT + OFFSET），不做 count 查询
     */
    PageResult<Article> pageByOffset(Integer offset, Integer limit, PostsPageQueryValue pageQueryValue);

    /**
     * 指定作者在给定时间点之后发布的帖子（create_at 倒序，最多 limit 条）
     * <p>
     * 混排推荐用：查「当前用户自己刚发的帖子」置顶区
     */
    List<Article> listAuthorRecent(Long authorId, Date since, Integer limit);

    /**
     * 混排池基准序列：全站最新帖子（置顶权重升序 + 时间倒序）的轻量行，最多 limit 条
     * <p>
     * 只取编排必需的字段（不查正文 longtext），用于生成混排池
     */
    List<PostsFeedRow> listFeedRows(Integer limit);

    /**
     * 热门候选轻量行：时间窗口内按指定热度规则粗排的帖子，最多 limit 条
     * <p>
     * 只取编排必需的字段（不查正文 longtext），用于热门打分
     */
    List<PostsFeedRow> listHotRows(Date since, String rule, Integer limit);

    /**
     * 按给定的 id 顺序返回帖子（保持入参顺序，缺失的 id 自动跳过）
     * <p>
     * 混排推荐用：混排池只存 id + 来源标记，出参时按池子顺序回查
     */
    List<Article> listInIdsOrdered(List<Long> ids);
}
