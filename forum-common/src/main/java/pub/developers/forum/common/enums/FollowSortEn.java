package pub.developers.forum.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 关注列表排序方式
 */
@Getter
@AllArgsConstructor
public enum FollowSortEn {
    TIME("time", "desc", "按关注时间倒序"),
    NAME("name", "asc", "按昵称拼音字典序 A-Z"),
    ACTIVE("active", "desc", "按最后发帖或编辑帖子时间由近及远"),
    ;

    private String value;
    private String defaultOrder;
    private String desc;

    /**
     * 解析 order 入参：显式传 asc/desc（不区分大小写）时优先，否则回落当前 sort 的默认方向
     */
    public String resolveOrder(String order) {
        if (order != null) {
            String normalized = order.trim();
            if ("asc".equalsIgnoreCase(normalized)) {
                return "asc";
            }
            if ("desc".equalsIgnoreCase(normalized)) {
                return "desc";
            }
        }
        return defaultOrder;
    }

    /**
     * 解析 sort 入参：不传、空串或无法识别的值统一回落默认 TIME
     */
    public static FollowSortEn fromValue(String value) {
        if (value != null) {
            String normalized = value.trim();
            for (FollowSortEn sort : values()) {
                if (sort.getValue().equalsIgnoreCase(normalized)) {
                    return sort;
                }
            }
        }
        return TIME;
    }
}
