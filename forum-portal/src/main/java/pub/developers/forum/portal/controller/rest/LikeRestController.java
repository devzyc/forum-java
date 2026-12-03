package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.*;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.service.LikeApiService;

import javax.annotation.Resource;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/1
 * @desc
 **/
@RestController
@RequestMapping("/like-rest")
public class LikeRestController {

    @Resource
    private LikeApiService likeApiService;

    @PostMapping("/like/{postsId}")
    public ResultModel like(@PathVariable Long postsId) {
        return likeApiService.like(postsId);
    }

    @PostMapping("/unlike/{postsId}")
    public ResultModel unlike(@PathVariable Long postsId) {
        return likeApiService.unlike(postsId);
    }

    /**
     * 点赞/取消点赞二合一：后端按当前用户实际点赞记录翻转，返回操作后状态与最新计数
     */
    @PostMapping("/toggle/{postsId}")
    public ResultModel toggle(@PathVariable Long postsId) {
        return likeApiService.toggle(postsId);
    }
}
