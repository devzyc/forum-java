package pub.developers.forum.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 滚动分页响应模型（offset + limit 场景）
 * <p>
 * hasMore：本次返回条数达到 limit 视为后面可能还有数据，前端据此决定是否继续拉取
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/2
 * @desc
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScrollPageResponseModel<T> implements Serializable {

    private List<T> list;

    private Boolean hasMore;

    public static <T> ScrollPageResponseModel<T> build(List<T> list, Boolean hasMore) {
        ScrollPageResponseModel<T> result = new ScrollPageResponseModel<>();
        result.setList(list);
        result.setHasMore(hasMore);

        return result;
    }

}
