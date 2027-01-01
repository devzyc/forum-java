package pub.developers.forum.portal.controller.rest;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.cos.CosStsResponse;
import pub.developers.forum.api.service.CosApiService;

import javax.annotation.Resource;

/**
 * 腾讯云 COS 临时密钥接口
 * <p>
 * 仅限登录用户调用，返回项目统一 ResultModel 包装。
 */
@RestController
@RequestMapping("/api/cos")
public class CosStsController {

    @Resource
    private CosApiService cosApiService;

    @RequestMapping(value = "/sts", method = {RequestMethod.GET, RequestMethod.POST})
    public ResultModel<CosStsResponse> getSts() {
        return cosApiService.getSts();
    }
}
