package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程级别枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum FlowLevel {

    SMART("SMART", "智能"),
    EXCLUSIVE("EXCLUSIVE", "专属"),
    ;

    private final String code;
    private final String desc;
}
