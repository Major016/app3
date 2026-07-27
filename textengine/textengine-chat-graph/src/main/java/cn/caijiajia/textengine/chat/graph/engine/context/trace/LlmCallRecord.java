package cn.caijiajia.textengine.chat.graph.engine.context.trace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * LLM调用记录。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmCallRecord {

    /** 序号 */
    private Integer seq;

    /** 重试次数 */
    @Builder.Default
    private Integer retryCount = 0;

    /** 场景 */
    private String scene;

    /** 模型 */
    private String model;

    /** 请求消息 */
    private String requestMessages;

    /** 响应内容 */
    private String responseContent;

    /** 解析结果 */
    private String parsedResult;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 耗时（毫秒） */
    private Integer timeCostMs;

    /** Token用量 */
    private String tokenUsage;

    /** 是否成功 */
    private Boolean success;

    /** 错误信息 */
    private String errorMessage;
}
