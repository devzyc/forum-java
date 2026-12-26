package pub.developers.forum.infrastructure;

import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;
import pub.developers.forum.domain.entity.Collect;
import pub.developers.forum.domain.repository.CollectRepository;
import pub.developers.forum.infrastructure.dal.dao.CollectDAO;
import pub.developers.forum.infrastructure.dal.dataobject.CollectDO;
import pub.developers.forum.infrastructure.transfer.CollectTransfer;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
@Repository
public class CollectRepositoryImpl implements CollectRepository {

    @Resource
    private CollectDAO collectDAO;

    @Override
    public void save(Collect collect) {
        CollectDO collectDO = CollectTransfer.toCollectDO(collect);
        collectDO.initBase();

        collectDAO.insert(collectDO);

        collect.setId(collectDO.getId());
    }

    @Override
    public void delete(Long collectId) {
        collectDAO.delete(collectId);
    }

    @Override
    public Collect get(Long postsId, Long userId) {
        return CollectTransfer.toCollect(collectDAO.queryByPostsAndUser(postsId, userId));
    }

    @Override
    public Set<Long> getCollectedPostsIds(Long userId, Set<Long> postsIds) {
        if (ObjectUtils.isEmpty(postsIds)) {
            return Collections.emptySet();
        }

        return new HashSet<>(collectDAO.getCollectedPostIds(userId, postsIds));
    }

    @Override
    public List<Long> pageCollectedPostIdsByOffset(Integer offset, Integer limit, Long userId) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);

        return collectDAO.pageCollectedPostIds(userId);
    }

}
