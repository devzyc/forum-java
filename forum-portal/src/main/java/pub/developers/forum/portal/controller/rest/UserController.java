package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.ScrollPageRequest;
import pub.developers.forum.api.request.article.ArticleScrollPageRequest;
import pub.developers.forum.api.response.article.ArticleUserPageResponse;
import pub.developers.forum.api.response.user.UserPageResponse;
import pub.developers.forum.api.service.ArticleApiService;
import pub.developers.forum.api.service.UserApiService;

import javax.annotation.Resource;

/**
 * 用户关注/粉丝查询接口（新接口不加 -rest 后缀；存量关注操作仍在 /user-rest）
 *
 * @author Qiangqiang.Bian
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserApiService userApiService;

    @Resource
    private ArticleApiService articleApiService;

    /**
     * 当前登录用户是否已关注指定用户（需登录，data 为 true/false）
     */
    @GetMapping("/has-follow/{followed}")
    public ResultModel<Boolean> hasFollow(@PathVariable("followed") Long followed) {
        return userApiService.hasFollow(followed);
    }

    /**
     * 指定用户的粉丝列表（关注 TA 的人，offset + limit 滚动分页，按关注时间倒序）
     * offset 默认 0、负数静默纠正为 0；limit 默认 10、上限 50，越界直接截断为 50
     */
    @GetMapping("/fans/{uid}")
    public ResultModel<ScrollPageResponseModel<UserPageResponse>> pageFans(
            @PathVariable("uid") Long uid,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return userApiService.pageFans(uid, new ScrollPageRequest(offset, limit));
    }

    /**
     * 指定用户的帖子时间线列表（offset + limit 滚动分页，时间倒序，最新在前）
     * 内部复用 authorPage；offset 默认 0、负数静默纠正为 0；limit 默认 10、上限 50
     */
    @GetMapping("/timeline-posts/{uid}")
    public ResultModel<ScrollPageResponseModel<ArticleUserPageResponse>> pageTimelinePosts(
            @PathVariable("uid") Long uid,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit) {
        return articleApiService.authorPage(uid, new ArticleScrollPageRequest(offset, limit));
    }
}
