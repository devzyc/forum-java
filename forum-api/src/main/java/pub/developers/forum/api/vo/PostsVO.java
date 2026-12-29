package pub.developers.forum.api.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/20
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostsVO implements Serializable {

    private Boolean official;

    private Boolean top;

    private Boolean marrow;

    /**
     * @deprecated 论坛时代的帖子封面图，图文分离改造后已废弃，不再下发（恒为 null）
     */
    @Deprecated
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String postAvatar;

    /**
     * 帖子图片图床 URL 列表，数组顺序即展示顺序，第一张为封面；无图时恒为空数组 []（不返回 null、不省略字段）
     */
    private List<String> images;

    private Long id;

    private String title;

    private String introduction;

    private Long authorId;

    private String authorNickname;

    private String authorAvatar;

    private Date createAt;

    /**
     * 阅读数（浏览量）
     */
    private Long viewCount;

    private Long likeCount;

    private Long comments;

    private List<TagVO> tags;

    private SolutionVO solution;

}
