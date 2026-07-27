package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程异常类型枚举
 * 用于 ERROR 事件，表示异常已影响流程执行结果
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum FlowErrorType {

    LLM_FAILED("LLM_FAILED", "LLM调用失败"),
    SERVICE_FAILED("SERVICE_FAILED", "服务调用失败"),
    TEMPLATE_RENDER_FAILED("TEMPLATE_RENDER_FAILED", "模板解析失败"),
    JUDGEMENT_NO_MATCH("JUDGEMENT_NO_MATCH", "条件分支无匹配"),
    CALL_API_NO_MATCH("CALL_API_NO_MATCH", "API条件无匹配"),
    FILL_SLOT_NO_MATCH("FILL_SLOT_NO_MATCH", "信息收集条件无匹配"),
    FLOW_ERROR("FLOW_ERROR", "流程执行错误"),
    SUB_FLOW_NOT_FOUND("SUB_FLOW_NOT_FOUND", "子流程不存在"),
    ESCALATE_TARGET_NOT_FOUND("ESCALATE_TARGET_NOT_FOUND", "升级目标不存在"),
    CONDITION_EVAL_ERROR("CONDITION_EVAL_ERROR", "条件求值异常"),
    SYSTEM_ERROR("SYSTEM_ERROR", "系统异常"),
    ;

    private final String code;
    private final String desc;
}
