package pub.developers.forum.domain.entity.value;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 帖子轻量行（混排推荐池用）
 * <p>
 * 混排池一次要覆盖数千条帖子，只取编排必需的字段：
 * 主键、置顶权重、创建时间、浏览/点赞/评论三个热度指标。
 * 正文（html_content）是 longtext，池子阶段一律不查，避免把几千条正文塞进内存。
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/25
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostsFeedRow implements Serializable {

    /**
     * 帖子 id
     */
    private Long id;

    /**
     * 排序权重：默认 1000，后台运营置顶时置为 1（越小越靠前）
     */
    private Long sort;

    /**
     * 发布时间
     */
    private Date createAt;

    /**
     * 浏览量
     */
    private Long views;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 一级评论数
     */
    private Long comments;

}