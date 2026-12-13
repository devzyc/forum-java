package pub.developers.forum.facade.impl;

import org.springframework.stereotype.Service;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.request.comment.CommentScrollPageRequest;
import pub.developers.forum.api.response.comment.CommentAnchorContextResponse;
import pub.developers.forum.api.response.comment.CommentPageListResponse;
import pub.developers.forum.api.response.comment.CommentPageResponse;
import pub.developers.forum.api.response.comment.UserCommentPageResponse;
import pub.developers.forum.api.service.CommentApiService;
import pub.developers.forum.app.manager.CommentManager;
import pub.developers.forum.common.support.CheckUtil;
import pub.developers.forum.facade.support.ResultModelUtil;
import pub.developers.forum.facade.validator.CommentValidator;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
@Service
public class CommentApiServiceImpl implements CommentApiService {

    @Resource
    private CommentManager commentManager;

    @Override
    public ResultModel<CommentPageResponse> create(CommentCreateRequest request) {
        CommentValidator.create(request);

        return ResultModelUtil.success(commentManager.create(request));
    }

    @Override
    public ResultModel<CommentPageListResponse> page(Long postsId, CommentScrollPageRequest request) {
        CheckUtil.checkParamToast(postsId, "postsId");

        return ResultModelUtil.success(commentManager.page(postsId, request.getOffset(), request.getLimit()));
    }

    @Override
    public ResultModel<ScrollPageResponseModel<CommentPageResponse>> pageReplies(Long commentId, CommentScrollPageRequest request) {
        CheckUtil.checkParamToast(commentId, "commentId");

        return ResultModelUtil.success(commentManager.pageReplies(commentId, request.getOffset(), request.getLimit()));
    }

    @Override
    public ResultModel<CommentAnchorContextResponse> context(Long commentId, Long postsId, CommentScrollPageRequest request) {
        CheckUtil.checkParamToast(commentId, "commentId");

        return ResultModelUtil.success(commentManager.context(commentId, postsId, request.getOffset(), request.getLimit()));
    }

    @Override
    public ResultModel<ScrollPageResponseModel<UserCommentPageResponse>> pageByUser(Long userId, CommentScrollPageRequest request) {
        CheckUtil.checkParamToast(userId, "userId");

        return ResultModelUtil.success(commentManager.pageByUser(userId, request.getOffset(), request.getLimit()));
    }
}
