package pub.developers.forum.api.vo;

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

    private String headImg;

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
