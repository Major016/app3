package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程边类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum EdgeType {

    USER_SAY("USER_SAY", "用户意图"),
    CONDITION("CONDITION", "条件分支"),
    DEFAULT("DEFAULT", "默认分支"),
    DIRECT("DIRECT", "直连"),
    ;

    private final String code;
    private final String desc;
}
