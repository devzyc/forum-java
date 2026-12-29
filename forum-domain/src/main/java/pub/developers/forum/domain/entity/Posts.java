package pub.developers.forum.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/20
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Posts extends BasePosts {

    /**
     * @deprecated 论坛时代的帖子封面图，图文分离改造后已废弃：查询不再下发，字段与存量数据保留不删
     */
    @Deprecated
    private String postAvatar;

    private Boolean official;

    private Boolean top;

    private Long sort;

    private Boolean marrow;

    /**
     * 最佳答案 ID
     */
    private Long solutionId;
}
