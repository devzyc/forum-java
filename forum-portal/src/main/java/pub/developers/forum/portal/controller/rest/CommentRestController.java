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
import pub.developers.forum.api.response.comment.CommentPageResponse;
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

}
