package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowErrorType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 流程结束结果。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinishResult {

    /** 结束时间 */
    private Date endTime;

    /** 结束原因 */
    private FlowEndReason endReason;

    /** 结束节点编码 */
    private String finishNodeCode;

    /** 结束节点名称 */
    private String finishNodeName;

    /** 结束附加信息 */
    @Builder.Default
    private String finishExtra = "{}";

    /** 转人工原因 */
    @Builder.Default
    private String transferReason = "";

    /** 升级目标 */
    @Builder.Default
    private String escalateTarget = "";

    /** 升级原因 */
    @Builder.Default
    private String escalateReason = "";

    /** 错误类型 */
    private FlowErrorType errorType;

    /** 错误详情 */
    @Builder.Default
    private String errorDetail = "";
}
