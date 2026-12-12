package pub.developers.forum.api.request.message;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pub.developers.forum.api.request.ScrollPageRequest;

/**
 * 站内信滚动分页请求（offset + limit + 消息类型）
 * <p>
 * offset/limit 归一化逻辑继承自 ScrollPageRequest
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/12
 * @desc
 **/
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MessageScrollPageRequest extends ScrollPageRequest {

    private String typeDesc;

    public MessageScrollPageRequest(String typeDesc, Integer offset, Integer limit) {
        super(offset, limit);
        this.typeDesc = typeDesc;
    }
}
