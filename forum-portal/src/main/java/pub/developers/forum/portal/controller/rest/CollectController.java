package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.api.service.CollectApiService;

import javax.annotation.Resource;

/**
 * 帖子收藏接口（不加 -rest 后缀；与点赞 /like-rest、/like 互不相干）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
@RestController
@RequestMapping("/collect")
public class CollectController {

    @Resource
    private CollectApiService collectApiService;

    /**
     * 当前登录用户收藏的帖子列表（offset + limit 滚动分页，按收藏时间倒序，最新收藏在前）
     * 需登录；已软删帖子不返回；数据拉空返回空列表 + hasMore=false 不报错
     */
    @GetMapping("/user")
    public ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> pageUserCollected(
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return collectApiService.pageUserCollected(new ScrollPageRequest(offset, limit));
    }

    /**
     * 收藏帖子（需登录，允许收藏自己的帖子）
     */
    @PostMapping("/{postsId}")
    public ResultModel<Boolean> collect(@PathVariable("postsId") Long postsId) {
        return collectApiService.collect(postsId);
    }

    /**
     * 取消收藏（需登录）
     */
    @PostMapping("/cancel/{postsId}")
    public ResultModel<Boolean> cancel(@PathVariable("postsId") Long postsId) {
        return collectApiService.cancel(postsId);
    }

}
