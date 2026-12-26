package pub.developers.forum.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子热门口径（混排推荐用）
 * <p>
 * 运营可在后台配置 ARTICLE_HOT_RULE 指定当前口径，不配置时按天轮换，
 * 避免长期只用一种口径导致热门位看起来过于机械
 *
 * @author Qiangqiang.Bian
 * @create 2026/12/25
 * @desc
 **/
@Getter
@AllArgsConstructor
public enum ArticleHotRuleEn {

    /**
     * 点赞数优先
     */
    LIKE("LIKE", "点赞数优先"),

    /**
     * 评论数优先（讨论 / 吵架热度）
     */
    COMMENT("COMMENT", "评论数优先"),

    /**
     * 近期蹿升优先（互动量按发布时长衰减，新帖爆更占优）
     */
    TREND("TREND", "近期蹿升优先"),
    ;

    private String value;

    private String desc;

    public static ArticleHotRuleEn getEntity(String value) {
        for (ArticleHotRuleEn rule : values()) {
            if (rule.getValue().equalsIgnoreCase(value)) {
                return rule;
            }
        }
        return null;
    }

}
