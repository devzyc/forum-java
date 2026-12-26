package pub.developers.forum.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子收藏（与帖子点赞 {@link Like} 严格区隔：收藏不限制自收藏、不维护点赞计数）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc 帖子收藏
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Collect extends BaseEntity {

    /**
     * 收藏的帖子ID
     */
    private Long postsId;

    /**
     * 收藏人ID
     */
    private Long userId;

}
