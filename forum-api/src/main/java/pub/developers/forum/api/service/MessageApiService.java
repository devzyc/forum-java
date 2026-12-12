package pub.developers.forum.api.service;

import pub.developers.forum.api.model.ResultModel;
import pub.developers.forum.api.model.ScrollPageResponseModel;
import pub.developers.forum.api.request.message.MessageScrollPageRequest;
import pub.developers.forum.api.response.message.MessagePageResponse;

/**
 * @author Qiangqiang.Bian
 * @create 20/7/30
 * @desc
 **/
public interface MessageApiService {

    /**
     * 分页查询当前登录用户的站内信（offset + limit 滚动分页）
     */
    ResultModel<ScrollPageResponseModel<MessagePageResponse>> page(MessageScrollPageRequest request);

    ResultModel markIsRead(Long messageId);

    ResultModel<Long> countUnRead();

}
