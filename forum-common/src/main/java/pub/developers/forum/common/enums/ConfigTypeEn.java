package pub.developers.forum.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Qiangqiang.Bian
 * @create 2020/12/26
 * @desc
 **/
@Getter
@AllArgsConstructor
public enum ConfigTypeEn {

    /**
     * 首页轮播图
     */
    HOME_CAROUSEL("HOME_CAROUSEL", "首页轮播图"),

    /**
     * 侧边栏轮播图
     */
    SIDEBAR_CAROUSEL("SIDEBAR_CAROUSEL", "侧边栏轮播图"),

    /**
     * 帖子热门规则（混排推荐的热门口径，content 取 LIKE / COMMENT / TREND；不配置则按天轮换）
     */
    ARTICLE_HOT_RULE("ARTICLE_HOT_RULE", "帖子热门规则"),
    ;

    private String value;
    private String desc;

    public static ConfigTypeEn getEntity(String value) {
        for (ConfigTypeEn contentType : values()) {
            if (contentType.getValue().equals(value)) {
                return contentType;
            }
        }
        return null;
    }

}
