package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.*;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.article.ArticleSaveArticleRequest;
import pub.developers.forum.api.request.article.ArticleScrollPageRequest;
import pub.developers.forum.api.request.comment.CommentScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleInfoResponse;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.api.response.comment.CommentPageListResponse;
import pub.developers.forum.api.service.ArticleApiService;
import pub.developers.forum.api.service.CommentApiService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@RestController
@RequestMapping("/article-rest")
public class ArticleRestController {

    @Resource
    private ArticleApiService articleApiService;

    @Resource
    private CommentApiService commentApiService;

    @PostMapping("/save")
    public ResultModel<Long> save(@RequestBody ArticleSaveArticleRequest articleRequest) {
        return articleApiService.saveArticle(articleRequest);
    }

    @PostMapping("/{id}")
    public ResultModel<ArticleInfoResponse> get(@PathVariable("id") Long id) {
        return articleApiService.info(id);
    }

    /**
     * 获取全站文章列表 REST API（滚动分页 offset + limit），文章可来自任意用户
     * tagId 可选：传入时只返回挂在该标签下的文章；标签不存在返回 TAG_NOT_EXIST
     * offset 默认 0、负数静默纠正为 0；limit 默认 10、上限 50，越界直接截断为 50
     * mixRecommend 可选：传入 true 且不传 tagId 时走「热门 + 时间倒序」混排推荐流，
     * 对所有分页生效（首屏起就是混排，不存在只有第一页混排的情况）；条目会额外下发 source 标记
     * 数据拉空时返回空列表不报错；并发新增导致的重复条目由前端按 id 自行去重
     */
    @GetMapping("/articles")
    public ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> getArticles(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) Boolean mixRecommend) {
        ArticleScrollPageRequest request = new ArticleScrollPageRequest(offset, limit);
        request.setTagId(tagId);
        request.setMixRecommend(mixRecommend);
        return articleApiService.getArticles(request);
    }

    /**
     * 获取指定帖子的评论列表 REST API（offset + limit 滚动分页，仅分一级评论）
     * offset 默认 0、负数静默纠正为 0；limit 默认 10、上限 50，越界直接截断为 50
     * 每楼随带 replies 回复预览（前 5 条，时间正序）与 replyCount 回复总数；更多回复走 GET /comment-rest/{commentId}/replies
     * 数据拉空时返回空列表 + hasMore=false 不报错；并发新增导致的重复条目由前端按 id 自行去重
     * 帖子已被作者软删时进入墓碑模式：isPostsDeleted=true，list 仅含登录用户本人写过的评论拍平条目
     */
    @GetMapping("/comments/{articleId}")
    public ResultModel<CommentPageListResponse> getArticleComments(
            @PathVariable("articleId") Long articleId,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return commentApiService.page(articleId, new CommentScrollPageRequest(offset, limit));
    }
}
