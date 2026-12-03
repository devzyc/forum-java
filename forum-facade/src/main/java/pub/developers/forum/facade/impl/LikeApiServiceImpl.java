package pub.developers.forum.facade.impl;

import org.springframework.stereotype.Service;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.like.LikeToggleResponse;
import pub.developers.forum.api.service.LikeApiService;
import pub.developers.forum.app.manager.LikeManager;
import pub.developers.forum.facade.support.ResultModelUtil;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
@Service
public class LikeApiServiceImpl implements LikeApiService {

    @Resource
    private LikeManager likeManager;

    @Override
    public ResultModel<Long> like(Long postsId) {
        return ResultModelUtil.success(likeManager.like(postsId));
    }

    @Override
    public ResultModel<Long> unlike(Long postsId) {
        return ResultModelUtil.success(likeManager.unlike(postsId));
    }

    @Override
    public ResultModel<Boolean> isLiking(Long postsId) {
        return ResultModelUtil.success(likeManager.isLiking(postsId));
    }

    @Override
    public ResultModel<LikeToggleResponse> toggle(Long postsId) {
        return ResultModelUtil.success(likeManager.toggle(postsId));
    }

}
