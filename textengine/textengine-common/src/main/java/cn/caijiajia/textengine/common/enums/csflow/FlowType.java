package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum FlowType {

    MAIN("MAIN", "主流程"),
    SUB("SUB", "子流程"),
    ;

    private final String code;
    private final String desc;
}
