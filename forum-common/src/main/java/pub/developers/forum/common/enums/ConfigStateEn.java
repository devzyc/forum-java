package pub.developers.forum.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 站点配置启用状态
 * 库中存量值沿用 WAIT/PASS/REJECT，仅语义收敛为启用/停用
 *
 * @author Qiangqiang.Bian
 * @create 2020/10/31
 * @desc
 **/
@Getter
@AllArgsConstructor
public enum ConfigStateEn {
    /**
     *
     */
    WAIT("WAIT", "未启用"),
    PASS("PASS", "启用"),
    REJECT("REJECT", "停用"),
    ;

    private String value;
    private String desc;

    public static ConfigStateEn getEntity(String value) {
        for (ConfigStateEn entity : values()) {
            if (entity.getValue().equalsIgnoreCase(value)) {
                return entity;
            }
        }

        return null;
    }

}
