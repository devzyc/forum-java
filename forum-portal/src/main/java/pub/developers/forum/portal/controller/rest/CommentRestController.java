package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.comment.CommentCreateRequest;
import pub.developers.forum.api.request.comment.CommentScrollPageRequest;
import pub.developers.forum.api.response.comment.CommentAnchorContextResponse;
import pub.developers.forum.api.response.comment.CommentPageResponse;
import pub.developers.forum.api.response.comment.UserCommentPageResponse;
import pub.developers.forum.api.service.CommentApiService;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2020/11/17
 * @desc
 **/
@RestController
@RequestMapping("/comment-rest")
public class CommentRestController {

    @Resource
    private CommentApiService commentApiService;

    /**
     * 添加评论/回复；成功后返回新评论完整条目（与列表接口列表项同款结构），前端本地追加渲染即可，无需重拉全量列表
     */
    @PostMapping("/create")
    public ResultModel<CommentPageResponse> create(@RequestBody CommentCreateRequest createRequest) {
        return commentApiService.create(createRequest);
    }

    /**
     * 分页查询指定一级评论下的回复列表（offset + limit 滚动分页）
     * offset 默认 0、负数静默纠正为 0；limit 默认 10、上限 50；数据拉空返回空列表 + hasMore=false 不报错
     */
    @GetMapping("/{commentId}/replies")
    public ResultModel<ScrollPageResponseModel<CommentPageResponse>> pageReplies(
            @PathVariable("commentId") Long commentId,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return commentApiService.pageReplies(commentId, new CommentScrollPageRequest(offset, limit));
    }

    /**
     * 查询某条评论的锚定上下文（个人空间「我的评论」跳详情页锚定渲染用，offset + limit 滚动分页）
     * 目标是一级楼时 floor 即目标自己、replies 为空数组、targetIndex 为 null；目标是二级楼时 floor 为其归属一级楼，
     * replies 为该楼二级楼按时间正序（旧 → 新）从 offset 起连续 limit 条（排序口径与 /{commentId}/replies 完全一致，前端两段可直接拼接），
     * targetIndex 为目标在该楼二级楼全序列中的序号（从 0 计），前端据此把 offset 定到目标所在页页首
     * postsId 可选携带用于归属校验，不匹配返回 COMMENT_POSTS_NOT_EXIST；目标已删除/不存在统一返回 COMMENT_NOT_EXIST
     */
    @GetMapping("/{commentId}/context")
    public ResultModel<CommentAnchorContextResponse> context(
            @PathVariable("commentId") Long commentId,
            @RequestParam(required = false) Long postsId,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return commentApiService.context(commentId, postsId, new CommentScrollPageRequest(offset, limit));
    }

    /**
     * 分页查询指定用户的评论列表（含一级评论与回复，offset + limit 滚动分页，create_at 倒序）
     * 每条目随带所属帖子摘要 posts（标题/封面/作者，帖子已删除时为 null）与被回复人 respondent（仅回复条目有值，一级评论为 null）
     * 用户不存在返回 USER_NOT_EXIST；数据拉空返回空列表 + hasMore=false 不报错
     */
    @GetMapping("/user/{userId}")
    public ResultModel<ScrollPageResponseModel<UserCommentPageResponse>> pageByUser(
            @PathVariable("userId") Long userId,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return commentApiService.pageByUser(userId, new CommentScrollPageRequest(offset, limit));
    }

}
