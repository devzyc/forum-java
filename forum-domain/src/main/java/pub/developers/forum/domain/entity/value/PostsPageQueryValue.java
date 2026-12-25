package pub.developers.forum.domain.entity.value;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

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

}
