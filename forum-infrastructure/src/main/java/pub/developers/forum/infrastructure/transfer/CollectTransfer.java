package pub.developers.forum.infrastructure.transfer;

import pub.developers.forum.domain.entity.Collect;
import pub.developers.forum.infrastructure.dal.dataobject.CollectDO;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
public class CollectTransfer {

    public static CollectDO toCollectDO(Collect collect) {
        return CollectDO.builder()
                .postsId(collect.getPostsId())
                .userId(collect.getUserId())
                .build();
    }

    public static Collect toCollect(CollectDO collectDO) {
        if (collectDO == null) {
            return null;
        }

        Collect collect = Collect.builder()
                .postsId(collectDO.getPostsId())
                .userId(collectDO.getUserId())
                .build();
        collect.setId(collectDO.getId());
        collect.setCreateAt(collectDO.getCreateAt());
        collect.setUpdateAt(collectDO.getUpdateAt());

        return collect;
    }
}
