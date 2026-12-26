package pub.developers.forum.domain.entity.value;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/1
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostsPageQueryValue implements Serializable {

    private Long authorId;

    private String title;

    private Boolean official;

    private Boolean top;

    private Boolean marrow;

    /**
     * 1 => 未解决
     * 2 => 已解决
     */
    private Long commentId;

    /**
     * 标签 id，可选；非空时只查挂在对应标签下的帖子
     */
    private Long tagId;

    /**
     * 排除的帖子 id 集合，可选；非空时排除这些帖子
     * <p>
     * 混排推荐用：混排池已经吐过的帖子，池外兜底查询时靠它避免重复
     */
    private Set<Long> excludeIds;

}
