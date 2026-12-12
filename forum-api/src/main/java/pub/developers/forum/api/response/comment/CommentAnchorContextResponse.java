package pub.developers.forum.api.response.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author Qiangqiang.Bian
 * @create 2026/12/12
 * @desc 评论锚定上下文出参：个人空间「我的评论」跳详情页时一次性下发锚定区域渲染所需全部数据，
 * 前端据此高亮目标评论并围绕它上下翻页（上/下翻复用二楼回复分页接口，排序口径与本接口完全一致）
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentAnchorContextResponse implements Serializable {

    /**锚定区域所属一级楼条目（与评论列表一楼同款结构，replies 置空、回复总数随 replyCount 下发）：
     * 目标是二级楼时为其归属的一级楼；目标本身是一级楼时即目标自己（锚定区域只需要它这一条）*/
    private CommentPageResponse floor;

    /**二级楼分页段：目标所属楼按时间正序（旧 → 新）从 offset 起连续 limit 条，条目结构同评论列表回复条目且不再带各自的 replies；
     * 目标本身是一级楼时为空数组*/
    private List<CommentPageResponse> replies;

    /**该楼二级楼是否还有未取到的后续条目，取尽时为 false*/
    private Boolean hasMore;

    /**目标评论在该楼二级楼全序列中的序号（从 0 计，按与 replies 相同的排序口径：创建时间 + id 兜底）；
     * 前端靠它决定「目标落在哪一页」；目标本身是一级楼时为 null*/
    private Long targetIndex;

}
