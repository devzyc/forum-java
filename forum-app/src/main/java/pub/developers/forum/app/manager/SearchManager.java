package pub.developers.forum.app.manager;

import org.springframework.stereotype.Component;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.vo.PostsVO;
import pub.developers.forum.common.model.PageResult;
import pub.developers.forum.domain.entity.Posts;
import pub.developers.forum.domain.service.SearchService;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/2
 * @desc
 **/
@Component
public class SearchManager extends AbstractPostsManager {

    @Resource
    private SearchService searchService;

    /**
     * 帖子搜索滚动分页（offset + limit）
     */
    public ScrollPageResponseModel<PostsVO> pagePostsSearch(String keyword, ScrollPageRequest request) {
        PageResult<Posts> pageResult = searchService.pagePostsByOffset(request.getOffset(), request.getLimit(), keyword);

        return scrollPostsVO(pageResult, request.getLimit());
    }
}
