package pub.developers.forum.domain.entity;

import lombok.Data;

import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Data
public class BasePosts extends BaseEntity {

    private User author;

    private String title;

    private String htmlContent;

    private Set<Tag> tags;

    private Long views;

    private Long likeCount;

    private Long comments;

    private Long authorId;

    private Boolean official;

    private Boolean top;

    private Long sort;

    private Boolean marrow;
}
