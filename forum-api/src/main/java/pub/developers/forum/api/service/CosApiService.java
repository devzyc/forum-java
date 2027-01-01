package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.response.cos.CosStsResponse;

/**
 * COS 临时凭证服务
 */
public interface CosApiService {

    ResultModel<CosStsResponse> getSts();
}
