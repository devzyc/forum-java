package pub.developers.forum.facade.impl;

import org.springframework.stereotype.Service;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.api.service.CollectApiService;
import pub.developers.forum.app.manager.ArticleManager;
import pub.developers.forum.app.manager.CollectManager;
import pub.developers.forum.facade.support.ResultModelUtil;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
@Service
public class CollectApiServiceImpl implements CollectApiService {

    @Resource
    private CollectManager collectManager;

    @Resource
    private ArticleManager articleManager;

    @Override
    public ResultModel<Boolean> collect(Long postsId) {
        return ResultModelUtil.success(collectManager.collect(postsId));
    }

    @Override
    public ResultModel<Boolean> cancel(Long postsId) {
        return ResultModelUtil.success(collectManager.cancel(postsId));
    }

    @Override
    public ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> pageUserCollected(ScrollPageRequest request) {
        return ResultModelUtil.success(articleManager.pageUserCollected(request));
    }

}
