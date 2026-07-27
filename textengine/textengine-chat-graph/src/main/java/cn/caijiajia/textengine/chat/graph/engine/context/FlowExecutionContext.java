package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.InstanceType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationHistory;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Map;

/**
 * 流程执行上下文。
 * <p>
 * 实例信息、当前执行位置和执行栈均直接维护在 Context 内，避免额外中间状态对象。
 *
 * @author AI
 * @date 2026-05-08
 */
@Getter
public class FlowExecutionContext {

    /** 编译后的流程定义 */
    private final CompiledFlowDefinition definition;

    /** 流程实例ID */
    private final String instanceId;

    /** 会话ID */
    private final String sessionId;
    /** 流程编码 */
    private final String flowCode;
    /** 流程名称 */
    private final String flowName;
    /** 流程版本 */
    private final Integer flowVersion;
    /** 流程级别 */
    private final String flowLevel;
    /** 用户ID */
    private final String uid;
    /** 实例类型 */
    private final InstanceType instanceType;
    /** 关联实例ID */
    private final String relatedInstanceId;
    /** 租户编码 */
    private final String tenantCode;
    /** 实例开始时间 */
    private final Date startTime;

    /** 当前节点编码 */
    private String currentNodeCode;
    /** 当前节点类型 */
    private FlowNodeType currentNodeType;
    /** 当前节点实例ID */
    @Setter
    private String currentNodeInstanceId;
    /** 实例级日志序号 */
    private Integer logSeqNo;
    /** 流程是否已结束 */
    private boolean finished;

    /** 执行栈帧，栈顶为当前活跃 scope */
    private final Deque<ExecutionFrame> frameStack;
    /** 变量上下文 Facade */
    private final VariableContext variableContext;

    /** 当前用户输入 */
    @Setter
    private String userInput;

    /** 对话历史 */
    private final ConversationHistory conversationHistory;

    /** 当前节点执行状态 */
    @Setter
    private NodeExecutionState currentNodeState;

    /** 结束结果 */
    private FinishResult finishResult;

    @Builder
    private FlowExecutionContext(CompiledFlowDefinition definition,
                                 String instanceId,
                                 String sessionId,
                                 String flowCode,
                                 String flowName,
                                 Integer flowVersion,
                                 String flowLevel,
                                 String uid,
                                 InstanceType instanceType,
                                 String relatedInstanceId,
                                 String tenantCode,
                                 Date startTime,
                                 String userInput,
                                 Deque<ExecutionFrame> frameStack,
                                 ConversationHistory conversationHistory,
                                 String currentNodeCode,
                                 FlowNodeType currentNodeType,
                                 String currentNodeInstanceId,
                                 Integer logSeqNo,
                                 boolean finished) {
        this.definition = definition;
        this.instanceId = instanceId;
        this.sessionId = sessionId;
        this.flowCode = flowCode;
        this.flowName = flowName;
        this.flowVersion = flowVersion;
        this.flowLevel = flowLevel;
        this.uid = uid;
        this.instanceType = instanceType;
        this.relatedInstanceId = relatedInstanceId;
        this.tenantCode = tenantCode;
        this.startTime = startTime;
        this.userInput = userInput;
        this.frameStack = frameStack == null ? new ArrayDeque<>() : frameStack;
        this.variableContext = new VariableContext(this.frameStack);
        this.conversationHistory = conversationHistory == null
                ? ConversationHistory.builder().build() : conversationHistory;
        this.currentNodeCode = currentNodeCode;
        this.currentNodeType = currentNodeType;
        this.currentNodeInstanceId = currentNodeInstanceId;
        this.logSeqNo = logSeqNo == null ? 0 : logSeqNo;
        this.finished = finished;
    }

    /**
     * 获取下一个实例级日志序号。
     *
     * @return 下一个日志序号
     */
    public int nextLogSeqNo() {
        this.logSeqNo = this.logSeqNo == null ? 1 : this.logSeqNo + 1;
        return this.logSeqNo;
    }

    /**
     * 获取当前帧对应的流程定义。
     * <p>
     * 子流程场景下，当前帧的 definition 可能与根流程不同，
     * 因此优先从当前帧获取 definition，确保节点和出边查找正确。
     * 帧栈为空时降级使用根流程 definition。
     *
     * @return 当前帧对应的编译后流程定义
     */
    public CompiledFlowDefinition getCurrentDefinition() {
        ExecutionFrame currentFrame = getCurrentFrame();
        if (currentFrame != null && currentFrame.getDefinition() != null) {
            return currentFrame.getDefinition();
        }
        return this.definition;
    }

    /**
     * 移动到指定节点。
     * <p>
     * 更新当前节点编码和类型，并同步更新栈顶帧的节点编码。
     * 同时清除 currentNodeState，防止前一节点的执行状态污染新节点。
     *
     * @param nodeCode 目标节点编码
     * @param nodeType 目标节点类型
     */
    public void moveTo(String nodeCode, FlowNodeType nodeType) {
        this.currentNodeCode = nodeCode;
        this.currentNodeType = nodeType;
        this.currentNodeInstanceId = null;
        this.currentNodeState = null;
        ExecutionFrame currentFrame = getCurrentFrame();
        if (currentFrame != null) {
            currentFrame.setNodeCode(nodeCode);
            currentFrame.setNodeInstanceId(null);
        }
    }

    /**
     * 绑定当前节点实例 ID。
     * <p>
     * 节点进入后必须保证 Context、NodeExecutionState 和栈顶 ExecutionFrame 指向同一个节点实例，
     * 否则节点执行期间写入的日志、消息和续执行状态会出现归属不一致。
     *
     * @param nodeInstanceId 当前节点实例 ID
     */
    public void bindCurrentNodeInstance(String nodeInstanceId) {
        String previousNodeInstanceId = this.currentNodeInstanceId;
        this.currentNodeInstanceId = nodeInstanceId;
        if (this.currentNodeState != null) {
            String stateNodeInstanceId = this.currentNodeState.getNodeInstanceId();
            if (stateNodeInstanceId == null || stateNodeInstanceId.isEmpty()
                    || stateNodeInstanceId.equals(previousNodeInstanceId)) {
                this.currentNodeState.setNodeInstanceId(nodeInstanceId);
            }
        }
        ExecutionFrame currentFrame = getCurrentFrame();
        if (currentFrame != null) {
            currentFrame.setNodeInstanceId(nodeInstanceId);
        }
    }

    /**
     * 标记流程实例为已结束。
     */
    public void markFinished() {
        this.finished = true;
    }

    /**
     * 获取当前执行栈顶帧。
     *
     * @return 栈顶的 ExecutionFrame，栈为空时返回 null
     */
    public ExecutionFrame getCurrentFrame() {
        return frameStack.peekLast();
    }

    /**
     * 将执行帧压入栈顶。
     *
     * @param frame 待压入的执行帧
     */
    public void pushFrame(ExecutionFrame frame) {
        frameStack.addLast(frame);
    }

    /**
     * 弹出栈顶的执行帧。
     *
     * @return 被弹出的 ExecutionFrame，栈为空时返回 null
     */
    public ExecutionFrame popFrame() {
        return frameStack.pollLast();
    }

    /**
     * 结束流程并设置结束结果。
     * <p>
     * 同时标记 finished 为 true。
     *
     * @param result 结束结果信息
     */
    public void finish(FinishResult result) {
        this.finishResult = result;
        this.finished = true;
    }

    /**
     * 转换为等待用户输入的执行结果。
     * <p>
     * 当流程执行到需等待输入的节点（如 reply 节点）时调用此方法构造响应。
     *
     * @param nodeResult 节点执行结果
     * @return 等待用户输入的 FlowExecuteResult
     */
    public FlowExecuteResult toWaitingResult(NodeExecuteResult nodeResult) {
        return FlowExecuteResult.builder()
                .instanceId(instanceId)
                .flowVersionId(definition.getFlowVersionId())
                .replyText(nodeResult.getReplyText())
                .waitingInput(true)
                .needsInput(true)
                .waitingForIntent(FlowNodeType.REPLY.equals(nodeResult.getNodeType())
                        && FlowNodeStatus.WAITING_INPUT.equals(nodeResult.getNodeStatus()))
                .finished(false)
                .build();
    }

    /**
     * 转换为最终执行结果。
     * <p>
     * 流程结束时调用此方法构造包含结束原因和回复文本的最终结果。
     *
     * @param replyText 回复文本
     * @return 最终执行结果
     */
    public FlowExecuteResult toResult(String replyText) {
        FlowEndReason reason = finishResult == null ? null : finishResult.getEndReason();
        return FlowExecuteResult.builder()
                .instanceId(instanceId)
                .flowVersionId(definition.getFlowVersionId())
                .finishReason(reason)
                .replyText(replyText)
                .waitingInput(false)
                .finished(true)
                .finishResult(finishResult)
                .build();
    }
}
