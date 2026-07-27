package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 单次外部调用失败类型枚举
 * 用于 LLM_CALL / SERVICE_CALL 事件，表示单次调用失败原因
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum CallErrorType {

    LLM_TIMEOUT("LLM_TIMEOUT", "LLM超时"),
    LLM_HTTP_ERROR("LLM_HTTP_ERROR", "LLM HTTP错误"),
    LLM_BAD_RESPONSE("LLM_BAD_RESPONSE", "LLM响应异常"),
    LLM_RATE_LIMITED("LLM_RATE_LIMITED", "LLM限流"),
    LLM_REQUEST_ERROR("LLM_REQUEST_ERROR", "LLM请求异常"),
    SERVICE_TIMEOUT("SERVICE_TIMEOUT", "服务超时"),
    SERVICE_HTTP_ERROR("SERVICE_HTTP_ERROR", "服务HTTP错误"),
    SERVICE_BAD_RESPONSE("SERVICE_BAD_RESPONSE", "服务响应异常"),
    SERVICE_REQUEST_ERROR("SERVICE_REQUEST_ERROR", "服务请求异常"),
    ;

    private final String code;
    private final String desc;
}
