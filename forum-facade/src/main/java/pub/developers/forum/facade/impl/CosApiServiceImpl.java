package pub.developers.forum.facade.impl;

import org.springframework.stereotype.Service;
import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.cos.CosStsResponse;
import pub.developers.forum.api.service.CosApiService;
import pub.developers.forum.app.manager.CosManager;
import pub.developers.forum.facade.support.ResultModelUtil;

import javax.annotation.Resource;

@Service
public class CosApiServiceImpl implements CosApiService {

    @Resource
    private CosManager cosManager;

    @Override
    public ResultModel<CosStsResponse> getSts() {
        return ResultModelUtil.success(cosManager.getSts());
    }
}
