package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会话状态枚举。
 * <p>
 * 会话只有三种状态：等待用户输入（进行中）、已完成、异常。
 * 具体结束原因通过 {@link FinishReason} 区分。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@AllArgsConstructor
@Getter
public enum SessionStatus {

    /** 等待用户输入 */
    WAITING_INPUT("WAITING_INPUT", "等待用户输入"),

    /** 已完成 */
    COMPLETED("COMPLETED", "已完成"),

    /** 异常 */
    ERROR("ERROR", "异常"),
    ;

    private final String code;
    private final String desc;
}
