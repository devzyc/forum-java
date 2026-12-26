package pub.developers.forum.api.request.article;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;

/**
 * 文章滚动分页请求（offset + limit）
 * <p>
 * offset 传入负数时静默纠正为 0；limit 默认 10、上限 50，超过 50 直接截断为 50，
 * 防止恶意拉取打满网络和内存
 * <p>
 * tagId 可选：传入时只查挂在该标签下的文章，为 null 查全站
 * <p>
 * mixRecommend 可选：传入 true 时走「热门 + 时间倒序」混排推荐流（仅在未传 tagId 时生效），
 * 为 null / false 时保持纯时间倒序的老行为；两种模式的所有分页都是混排口径，不存在只有首屏混排的情况
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/2
 * @desc
 **/
@Getter
@NoArgsConstructor
public class ArticleScrollPageRequest implements Serializable {

    private static final Integer DEF_OFFSET = 0;
    private static final Integer DEF_LIMIT = 10;
    private static final Integer MAX_LIMIT = 50;

    private Integer offset = DEF_OFFSET;

    private Integer limit = DEF_LIMIT;

    /**
     * 标签 id，可选；非空时只查挂在该标签下的文章
     */
    private Long tagId;

    /**
     * 是否混排推荐，可选，默认 false
     * true：热门推荐 + 时间倒序混排；false：纯时间倒序
     */
    private Boolean mixRecommend = Boolean.FALSE;

    public ArticleScrollPageRequest(Integer offset, Integer limit) {
        setOffset(offset);
        setLimit(limit);
    }

    public void setOffset(Integer offset) {
        if (ObjectUtils.isEmpty(offset) || offset < 0) {
            this.offset = DEF_OFFSET;
        } else {
            this.offset = offset;
        }
    }

    public void setLimit(Integer limit) {
        if (ObjectUtils.isEmpty(limit) || limit <= 0) {
            this.limit = DEF_LIMIT;
        } else if (limit > MAX_LIMIT) {
            this.limit = MAX_LIMIT;
        } else {
            this.limit = limit;
        }
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    /**
     * 混排开关做静默归一化：null 一律按 false 处理，不报错
     */
    public void setMixRecommend(Boolean mixRecommend) {
        this.mixRecommend = ObjectUtils.isEmpty(mixRecommend) ? Boolean.FALSE : mixRecommend;
    }
}
