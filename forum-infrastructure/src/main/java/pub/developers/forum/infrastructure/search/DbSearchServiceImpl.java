package pub.developers.forum.infrastructure.search;

import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Component;
import pub.developers.forum.common.enums.SearchTypeEn;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.common.support.SafesUtil;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.entity.Search;
import pub.developers.forum.domain.service.SearchService;
import pub.developers.forum.infrastructure.AbstractPostsRepository;
import pub.developers.forum.infrastructure.dal.dao.SearchDAO;
import pub.developers.forum.infrastructure.dal.dataobject.SearchDO;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/2
 * @desc
 **/
@Component
public class DbSearchServiceImpl extends AbstractPostsRepository implements SearchService {

    @Resource
    private SearchDAO searchDAO;

    @Override
    public PageResult<Posts> pagePostsByOffset(Integer offset, Integer limit, String keyword) {
        // count = false：滚动分页不依赖 total，跳过 count 查询，避免深分页额外开销
        PageHelper.offsetPage(offset, limit, false);
        List<SearchDO> searchDOS = searchDAO.query(SearchDO.builder()
                .content(keyword)
                .title(keyword)
                .type(SearchTypeEn.POSTS.getValue())
                .build());

        List<Long> postsIds = new ArrayList<>();
        SafesUtil.ofList(searchDOS).forEach(searchDO -> postsIds.add(searchDO.getEntityId()));

        return basePagePostsByOffset(postsIds, null);
    }

    @Override
    public void deleteByPostsId(Long postsId) {
        searchDAO.delete(SearchTypeEn.POSTS.getValue(), postsId);
    }

    @Override
    public void save(Search search) {
        SearchDO searchDO = SearchDO.builder()
                .type(search.getType().getValue())
                .title(search.getTitle())
                .content(search.getContent())
                .entityId(search.getEntityId())
                .build();
        searchDO.initBase();

        searchDAO.insert(searchDO);
    }
}
