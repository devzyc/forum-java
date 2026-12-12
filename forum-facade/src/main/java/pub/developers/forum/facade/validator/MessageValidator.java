package pub.developers.forum.facade.validator;

import pub.developers.forum.api.request.message.MessageScrollPageRequest;
import pub.developers.forum.common.enums.MessageTypeEn;
import pub.developers.forum.common.support.CheckUtil;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/5
 * @desc
 **/
public class MessageValidator {

    public static void page(MessageScrollPageRequest request) {
        CheckUtil.checkParamToast(request, "request");
        CheckUtil.checkParamToast(request.getTypeDesc(), "typeDesc");
        CheckUtil.checkParamToast(MessageTypeEn.getEntityByDesc(request.getTypeDesc()), "不存在的消息类型");
    }
}
