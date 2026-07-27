package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 触发方式枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum TriggerType {

    MANUAL("MANUAL", "手动"),
    AUTO("AUTO", "自动"),
    SYSTEM("SYSTEM", "系统"),
    ;

    private final String code;
    private final String desc;
}
