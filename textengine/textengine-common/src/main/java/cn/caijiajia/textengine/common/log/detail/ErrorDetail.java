package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 异常日志详情。
 * <p>
 * 对应事件类型 {@code ERROR}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 流程异常类型枚举。
     * 枚举见 FlowErrorType
     */
    private String flowErrorType;

    /**
     * 错误描述
     */
    private String errorMessage;

    /**
     * 堆栈摘要。
     */
    private String stackTrace;
}
