package pub.developers.forum.infrastructure.dal.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostsDO extends BaseDO {

    private Long authorId;

    private String title;

    private String htmlContent;

    /**
     * 帖子图片图床 URL 列表，库里以 JSON 数组字符串存储（如 ["https://cdn.xxx.com/1.jpg"]），可空
     */
    private String images;

    /**
     * 腾讯云 COS 视频对象 Key（如 videos/xxx.mp4），可空
     */
    private String videoKey;

    private Long views;

    private Long likeCount;

    private Long comments;

    /**
     * @deprecated 论坛时代的帖子封面图，图文分离改造后已废弃：不再写入新值、不再下发，列与存量数据保留
     */
    @Deprecated
    private String postAvatar;

    private Boolean official;

    private Boolean top;

    private Long sort;

    private Boolean marrow;

    private Long commentId;
}
