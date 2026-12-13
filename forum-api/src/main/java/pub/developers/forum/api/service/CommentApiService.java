package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.request.comment.CommentScrollPageRequest;
import pub.developers.forum.api.response.comment.CommentAnchorContextResponse;
import pub.developers.forum.api.response.comment.CommentPageListResponse;
import pub.developers.forum.api.response.comment.CommentPageResponse;
import pub.developers.forum.api.response.comment.UserCommentPageResponse;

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
     * 评论列表（offset + limit 滚动分页），每条一级评论随带 replies（截断预览，全量走 pageReplies）；
     * 帖子已被作者软删时进入墓碑模式（isPostsDeleted=true），comments 仅含登录用户本人的评论拍平条目
     */
    ResultModel<CommentPageListResponse> page(Long postsId, CommentScrollPageRequest request);

    /**
     * 分页查询指定一级评论下的回复列表（offset + limit 滚动分页）
     */
    ResultModel<ScrollPageResponseModel<CommentPageResponse>> pageReplies(Long commentId, CommentScrollPageRequest request);

    /**
     * 查询某条评论的锚定上下文（个人空间「我的评论」跳详情页锚定渲染用）
     * 目标是一级楼时 floor 即目标自己、replies 为空、targetIndex 为 null；目标是二级楼时 floor 为其归属一级楼，
     * replies 为该楼二级楼按时间正序（旧 → 新）从 offset 起的分页段，targetIndex 为目标在该楼二级楼全序列中的序号（从 0 计）
     * postsId 建议携带用于归属校验，不匹配返回 COMMENT_POSTS_NOT_EXIST；目标已删除/不存在统一返回 COMMENT_NOT_EXIST
     */
    ResultModel<CommentAnchorContextResponse> context(Long commentId, Long postsId, CommentScrollPageRequest request);

    /**
     * 分页查询指定用户名下的全部评论（含一级评论与回复，offset + limit 滚动分页，create_at 倒序）
     * 每条目随带所属帖子摘要 posts 与被回复人 respondent（仅回复条目有值，一级评论为 null）
     */
    ResultModel<ScrollPageResponseModel<UserCommentPageResponse>> pageByUser(Long userId, CommentScrollPageRequest request);

}
