package pub.developers.forum.domain.entity;

import lombok.Data;

import java.util.List;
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

    /**
     * 帖子图片图床 URL 列表（顺序即展示顺序，最多 9 张），图文分离后正文不再携图；
     * 出参时恒为非 null（无图为空列表）
     */
    private List<String> images;

    /**
     * 腾讯云 COS 视频对象 Key，可空
     */
    private String videoKey;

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
