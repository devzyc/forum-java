package pub.developers.forum.api.enums;

/**
 * 帖子列表条目来源标记（仅混排推荐接口下发，普通列表接口不下发）
 * <p>
 * SELF：当前登录用户自己刚发的帖子（置顶区）
 * HOT：热门推荐位
 * TIME：时间倒序位（含后台运营置顶帖）
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/25
 * @desc
 **/
public enum FeedSourceEn {

    /**
     * 自己刚发的帖子
     */
    SELF("SELF", "自己刚发的帖子"),

    /**
     * 热门推荐位
     */
    HOT("HOT", "热门推荐位"),

    /**
     * 时间倒序位
     */
    TIME("TIME", "时间倒序位"),
    ;

    private String value;

    private String desc;

    FeedSourceEn(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public static FeedSourceEn getEntity(String value) {
        for (FeedSourceEn source : values()) {
            if (source.getValue().equals(value)) {
                return source;
            }
        }
        return null;
    }

}
