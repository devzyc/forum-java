package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.request.comment.CommentScrollPageRequest;
import pub.developers.forum.api.response.comment.CommentPageResponse;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/6
 * @desc
 **/
public interface CommentApiService {

    /**
     * 添加评论/回复，成功后返回新评论的完整条目（与列表接口列表项同款结构，前端可本地直接追加渲染）
     */
    ResultModel<CommentPageResponse> create(CommentCreateRequest request);

    /**
     * 分页查询指定帖子的一级评论（offset + limit 滚动分页），每条一级评论随带 replies（截断预览，全量走 pageReplies）
     */
    ResultModel<ScrollPageResponseModel<CommentPageResponse>> page(Long postsId, CommentScrollPageRequest request);

    /**
     * 分页查询指定一级评论下的回复列表（offset + limit 滚动分页）
     */
    ResultModel<ScrollPageResponseModel<CommentPageResponse>> pageReplies(Long commentId, CommentScrollPageRequest request);

}
