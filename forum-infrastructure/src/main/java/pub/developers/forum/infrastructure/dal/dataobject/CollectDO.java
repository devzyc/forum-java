package pub.developers.forum.infrastructure.dal.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc 帖子收藏
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CollectDO extends BaseDO {

    /**
     * 收藏的帖子ID
     */
    private Long postsId;

    /**
     * 收藏人ID
     */
    private Long userId;

}
