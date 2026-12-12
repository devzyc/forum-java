package pub.developers.forum.api.request;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;

/**
 * 通用滚动分页请求（offset + limit）
 * <p>
 * offset 传入 null 或负数时静默纠正为 0；limit 默认 10、上限 50，超过 50 直接截断为 50，
 * 防止恶意拉取打满网络和内存
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/12
 * @desc
 **/
@Getter
@NoArgsConstructor
@EqualsAndHashCode
public class ScrollPageRequest implements Serializable {

    private static final Integer DEF_OFFSET = 0;
    private static final Integer DEF_LIMIT = 10;
    private static final Integer MAX_LIMIT = 50;

    private Integer offset = DEF_OFFSET;

    private Integer limit = DEF_LIMIT;

    public ScrollPageRequest(Integer offset, Integer limit) {
        setOffset(offset);
        setLimit(limit);
    }

    public void setOffset(Integer offset) {
        if (ObjectUtils.isEmpty(offset) || offset < 0) {
            this.offset = DEF_OFFSET;
        } else {
            this.offset = offset;
        }
    }

    public void setLimit(Integer limit) {
        if (ObjectUtils.isEmpty(limit) || limit <= 0) {
            this.limit = DEF_LIMIT;
        } else if (limit > MAX_LIMIT) {
            this.limit = MAX_LIMIT;
        } else {
            this.limit = limit;
        }
    }
}
