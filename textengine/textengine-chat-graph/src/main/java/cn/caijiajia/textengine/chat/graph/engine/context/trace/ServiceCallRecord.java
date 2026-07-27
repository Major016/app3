package cn.caijiajia.textengine.chat.graph.engine.context.trace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 服务调用记录。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCallRecord {

    /** 序号 */
    private Integer seq;

    /** 服务编码 */
    private String serviceCode;

    /** 请求方法 */
    private String method;

    /** 请求URL */
    private String url;

    /** 请求体 */
    private String requestBody;

    /** 响应体 */
    private String responseBody;

    /** HTTP状态码 */
    private Integer httpStatus;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 耗时（毫秒） */
    private Integer timeCostMs;

    /** 重试次数 */
    @Builder.Default
    private Integer retryCount = 0;

    /** 是否成功 */
    private Boolean success;

    /** 错误信息 */
    private String errorMessage;
}
