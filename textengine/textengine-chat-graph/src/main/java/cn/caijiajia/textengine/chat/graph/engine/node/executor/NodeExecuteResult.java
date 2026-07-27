package cn.caijiajia.textengine.chat.graph.engine.node.executor;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.context.FinishResult;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 节点执行结果。
 * <p>
 * 包含节点执行的状态信息和可选的执行日志列表。
 * 主循环在获取结果后统一串联日志记录。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeExecuteResult {

    /** 节点ID */
    private String nodeId;

    /** 节点类型 */
    private FlowNodeType nodeType;

    /** 节点状态 */
    private FlowNodeStatus nodeStatus;

    /** 回复文本 */
    private String replyText;

    /** 结束原因 */
    private FlowEndReason finishReason;

    /** 节点提供的结束结果扩展信息 */
    private FinishResult finishResult;

    /** 是否已完成 */
    private Boolean finished;

    /** 是否等待用户输入 */
    private Boolean waitingInput;

    /** 选择的出边标签 */
    private String edgeLabel;

    /** 节点实例ID */
    private String nodeInstanceId;

    /** 节点执行过程中产生的日志列表，由主循环统一提交 */
    @Builder.Default
    private List<FlowLogEvent> executionLogs = new ArrayList<>();

    /**
     * 创建节点完成结果（无回复）。
     *
     * @param nodeId   节点ID
     * @param nodeType 节点类型
     * @return 节点执行结果
     */
    public static NodeExecuteResult completed(String nodeId, FlowNodeType nodeType) {
        return NodeExecuteResult.builder()
                .nodeId(nodeId)
                .nodeType(nodeType)
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .finished(false)
                .waitingInput(false)
                .build();
    }

    /**
     * 创建节点完成结果（带回复）。
     *
     * @param nodeId   节点ID
     * @param nodeType 节点类型
     * @param replyText 回复文本
     * @return 节点执行结果
     */
    public static NodeExecuteResult completedWithReply(String nodeId, FlowNodeType nodeType, String replyText) {
        return NodeExecuteResult.builder()
                .nodeId(nodeId)
                .nodeType(nodeType)
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .replyText(replyText)
                .finished(false)
                .waitingInput(false)
                .build();
    }

    /**
     * 创建等待用户输入的节点执行结果。
     *
     * @param nodeId    节点ID
     * @param nodeType  节点类型
     * @param replyText 采集提示文本
     * @return 等待输入的执行结果
     */
    public static NodeExecuteResult waitingInput(String nodeId, FlowNodeType nodeType, String replyText) {
        return NodeExecuteResult.builder()
                .nodeId(nodeId)
                .nodeType(nodeType)
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .replyText(replyText)
                .waitingInput(true)
                .finished(false)
                .build();
    }

    /**
     * 创建流程结束结果（带回复文本）。
     *
     * @param nodeId       节点ID
     * @param nodeType     节点类型
     * @param finishReason 结束原因
     * @param replyText    回复文本
     * @return 结束的执行结果
     */
    public static NodeExecuteResult finished(String nodeId, FlowNodeType nodeType,
                                             FlowEndReason finishReason, String replyText) {
        return NodeExecuteResult.builder()
                .nodeId(nodeId)
                .nodeType(nodeType)
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .finishReason(finishReason)
                .replyText(replyText)
                .finished(true)
                .waitingInput(false)
                .build();
    }

    /**
     * 创建流程结束结果。
     *
     * @param nodeId       节点ID
     * @param nodeType     节点类型
     * @param finishReason 结束原因
     * @return 节点执行结果
     */
    public static NodeExecuteResult finished(String nodeId, FlowNodeType nodeType, FlowEndReason finishReason) {
        return NodeExecuteResult.builder()
                .nodeId(nodeId)
                .nodeType(nodeType)
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .finishReason(finishReason)
                .finished(true)
                .waitingInput(false)
                .build();
    }
}
