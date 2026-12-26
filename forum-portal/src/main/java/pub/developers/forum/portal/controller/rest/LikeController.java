package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.api.service.ArticleApiService;

import javax.annotation.Resource;

/**
 * 点赞相关新接口（不加 -rest 后缀；存量点赞操作仍在 /like-rest）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/26
 * @desc
 **/
@RestController
@RequestMapping("/like")
public class LikeController {

    @Resource
    private ArticleApiService articleApiService;

    /**
     * 获取指定用户点赞过的帖子列表（offset + limit 滚动分页，按点赞时间倒序，最新点赞在前）
     * offset 默认 0、负数静默纠正为 0；limit 默认 10、上限 50，越界直接截断为 50
     * 已软删帖子不返回；用户不存在返回 USER_NOT_EXIST；数据拉空返回空列表 + hasMore=false 不报错
     */
    @GetMapping("/user/{userId}")
    public ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> pageUserLiked(
            @PathVariable("userId") Long userId,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return articleApiService.userLikedPage(userId, new ScrollPageRequest(offset, limit));
    }
}
