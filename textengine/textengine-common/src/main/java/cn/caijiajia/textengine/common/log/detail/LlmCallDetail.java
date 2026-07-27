package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * LLM 调用日志详情。
 * <p>
 * 对应事件类型 {@code LLM_CALL}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmCallDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 调用用途。
     * 枚举：INTENT（意图识别）/ PARAM_EXTRACT（参数提取）/ REPLY（回复生成）
     */
    private String purpose;

    /**
     * 调用模型。
     */
    private String model;

    /**
     * LLM 请求内容
     */
    private String request;

    /**
     * LLM 回复内容；调用失败时可为空
     */
    private String response;

    /**
     * 单次调用是否成功
     */
    private Boolean success;

    /**
     * 当前调用尝试序号，从 1 开始
     */
    private Integer attempt;

    /**
     * 最大尝试次数
     */
    private Integer maxAttempts;

    /**
     * 调用失败时的错误类型；成功时为空
     */
    private String callErrorType;

    /**
     * 调用失败时的错误描述；成功时为空
     */
    private String errorMessage;
}
