package pub.developers.forum.api.response.like;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/3
 * @desc 点赞/取消点赞操作结果
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LikeToggleResponse implements Serializable {

    /**
     * 操作后当前用户是否处于已点赞状态
     */
    private Boolean isLiking;

    /**
     * 操作后该 posts 的最新点赞数
     */
    private Long likeCount;

}
