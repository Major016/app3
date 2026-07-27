package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 服务调用日志详情。
 * <p>
 * 对应事件类型 {@code SERVICE_CALL}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCallDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 服务请求体（JSON）
     */
    private String request;

    /**
     * 服务编码。
     */
    private String serviceCode;

    /**
     * 服务名称。
     */
    private String serviceName;

    /**
     * 请求方法。
     */
    private String method;

    /**
     * 请求地址。
     */
    private String url;

    /**
     * 服务响应体（JSON）；调用失败时可为空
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

    /**
     * HTTP 状态码。
     */
    private Integer httpStatus;
}
