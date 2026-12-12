package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.vo.PostsVO;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/2
 * @desc
 **/
public interface SearchApiService {

    /**
     * 帖子搜索滚动分页（offset + limit）
     */
    ResultModel<ScrollPageResponseModel<PostsVO>> pagePostsSearch(String keyword, ScrollPageRequest request);

}
