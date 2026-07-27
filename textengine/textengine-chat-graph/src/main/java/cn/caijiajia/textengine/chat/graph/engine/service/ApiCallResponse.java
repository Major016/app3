package cn.caijiajia.textengine.chat.graph.engine.service;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API 调用响应。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCallResponse {

    /** 是否调用成功 */
    private boolean success;

    /** 响应体，真实 API 调用成功时为统一响应 envelope.data，支持 Map（对象）或 List（数组） */
    private Object responseBody;

    /** 调用耗时（毫秒） */
    private Long durationMs;

    /** HTTP 状态码 */
    private Integer httpStatus;

    /** 错误类型（失败时） */
    private CallErrorType errorType;

    /** 错误信息（失败时） */
    private String errorMessage;
}
