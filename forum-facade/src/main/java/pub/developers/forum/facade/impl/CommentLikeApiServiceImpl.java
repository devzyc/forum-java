package pub.developers.forum.facade.impl;

import org.springframework.stereotype.Service;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.comment.CommentLikeToggleResponse;
import pub.developers.forum.api.service.CommentLikeApiService;
import pub.developers.forum.app.manager.CommentLikeManager;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.facade.support.ResultModelUtil;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/8
 * @desc
 **/
@Service
public class CommentLikeApiServiceImpl implements CommentLikeApiService {

    @Resource
    private CommentLikeManager commentLikeManager;

    @Override
    public ResultModel<CommentLikeToggleResponse> toggle(Long commentId) {
        CheckUtil.checkParamToast(commentId, "commentId");

        return ResultModelUtil.success(commentLikeManager.toggle(commentId));
    }
}
