package pub.developers.forum.facade.impl;

import org.springframework.stereotype.Service;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.service.SearchApiService;
import pub.developers.forum.api.vo.PostsVO;
import pub.developers.forum.app.manager.SearchManager;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.facade.support.ResultModelUtil;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/2
 * @desc
 **/
@Service
public class SearchApiServiceImpl implements SearchApiService {

    @Resource
    private SearchManager searchManager;

    @Override
    public ResultModel<ScrollPageResponseModel<PostsVO>> pagePostsSearch(String keyword, ScrollPageRequest request) {
        CheckUtil.checkParamToast(keyword, "keyword");

        return ResultModelUtil.success(searchManager.pagePostsSearch(keyword, request));
    }

}
