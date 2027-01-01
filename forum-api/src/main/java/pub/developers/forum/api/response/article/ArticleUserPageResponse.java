package pub.developers.forum.api.response.article;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pub.developers.forum.api.vo.TagVO;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/1
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArticleUserPageResponse implements Serializable {

    private Long id;

    private Boolean official;

    private Boolean top;

    private Boolean marrow;

    private String title;

    private String introduction;

    /**
     * 帖子图片图床 URL 列表，数组顺序即展示顺序，第一张为封面；无图时恒为空数组 []（不返回 null、不省略字段）
     */
    private List<String> images;

    /**
     * MP4 CDN 播放地址：video_key 非空时拼接境外 CDN 域名返回，无视频时为空字符串
     */
    @Builder.Default
    private String playUrl = "";

    /**
     * @deprecated 论坛时代的帖子封面图，图文分离改造后已废弃，不再下发（恒为 null）
     */
    @Deprecated
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String postAvatar;

    private Long authorId;

    private String authorNickname;

    private String authorAvatar;

    private Date createAt;

    private Date updateAt;

    /**
     * 阅读数（浏览量）
     */
    private Long viewCount;

    private Long likeCount;

    private Long comments;

    /**
     * 当前登录用户是否已对该文章点赞（游客固定 false）
     */
    private Boolean isLiking;

    /**
     * 当前登录用户是否已收藏该帖子（游客固定 false）
     */
    private Boolean isCollected;

    /**
     * 条目来源标记：SELF（自己刚发的）/ HOT（热门推荐位）/ TIME（时间倒序位）；
     * 仅混排推荐接口（mixRecommend=true）下发，普通列表接口为 null
     */
    private String source;

    private List<TagVO> tags;

}
