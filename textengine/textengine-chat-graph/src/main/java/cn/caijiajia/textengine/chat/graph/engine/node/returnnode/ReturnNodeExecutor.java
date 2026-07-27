package cn.caijiajia.textengine.chat.graph.engine.node.returnnode;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.returnnode.ReturnNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.log.detail.SubFlowReturnDetail;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 返回节点执行器。
 * <p>
 * 当存在父帧（子流程调用场景）时，弹出子流程帧并恢复父帧位置，
 * 返回 completed 让主循环继续执行父流程后续节点。
 * 无父帧时标记整个流程正常结束。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class ReturnNodeExecutor extends AbstractFlowNodeExecutor {

    /** 变量路径解析器，用于解析 return.outputs 并写回父流程 slot。 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 获取节点类型标识。
     *
     * @return 返回节点类型
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.RETURN;
    }

    /**
     * 执行返回节点——检查帧栈，有父帧则弹帧回父流程，否则标记流程结束。
     * <p>
     * 子流程 RETURN 时：弹出当前子帧 → 标记子帧 COMPLETED →
     * 恢复父帧为栈顶 → moveTo 父帧当前节点（由主循环路由到 SUB_FLOW 后续节点）
     * <p>
     * 主流程 RETURN 时：直接 finished(COMPLETED)
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果（completed 或 finished）
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        ExecutionFrame currentFrame = context.getCurrentFrame();

        if (currentFrame != null && currentFrame.getParentNodeInstanceId() != null) {
            Map<String, Object> outputValues = resolveOutputs(context, node, currentFrame.getFlowCode());
            String subFlowCode = currentFrame.getDefinition() == null ? currentFrame.getFlowCode()
                    : currentFrame.getDefinition().getFlowCode();
            String subFlowName = currentFrame.getDefinition() == null ? ""
                    : currentFrame.getDefinition().getFlowName();
            String subFlowVersion = currentFrame.getDefinition() == null
                    || currentFrame.getDefinition().getVersion() == null
                    ? "" : String.valueOf(currentFrame.getDefinition().getVersion());
            ExecutionFrame subFrame = context.popFrame();
            if (subFrame != null) {
                subFrame.setFrameStatus(FrameStatus.COMPLETED);
            }

            ExecutionFrame parentFrame = context.getCurrentFrame();
            if (parentFrame != null) {
                String parentNodeInstanceId = parentFrame.getNodeInstanceId();
                writeOutputsToParentSlot(context, outputValues);
                context.moveTo(parentFrame.getNodeCode(), FlowNodeType.SUB_FLOW);
                if (parentNodeInstanceId != null && !parentNodeInstanceId.isEmpty()) {
                    context.bindCurrentNodeInstance(parentNodeInstanceId);
                }
            }

            NodeExecuteResult result = NodeExecuteResult.completed(node.getId(), node.getType());

            FlowLogEvent subFlowReturnLog = FlowLogEvent.builder()
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .nodeCode(node.getId())
                    .nodeName(node.getName())
                    .nodeType(node.getType().getCode())
                    .flowCode(subFlowCode)
                    .flowName(subFlowName)
                    .flowVersion(subFlowVersion)
                    .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                    .seqNo(0)
                    .logType(DebugLogType.SUB_FLOW_RETURN)
                    .title("子流程返回")
                    .durationMs(0)
                    .logDetail(new SubFlowReturnDetail())
                    .build();
            result.getExecutionLogs().add(subFlowReturnLog);

            return result;
        }

        return NodeExecuteResult.finished(node.getId(), node.getType(), FlowEndReason.COMPLETED);
    }

    /**
     * 解析子流程返回变量。
     *
     * @param context     执行上下文
     * @param node        返回节点
     * @param subFlowCode 子流程编码
     * @return 写回父流程的变量路径和值
     */
    private Map<String, Object> resolveOutputs(FlowExecutionContext context, CompiledNode node, String subFlowCode) {
        Map<String, Object> outputValues = new HashMap<>();
        if (node.getConfig() == null) {
            return outputValues;
        }
        ReturnNodeConfig config = node.getConfigAs(ReturnNodeConfig.class);
        if (config == null || config.getOutputs() == null || config.getOutputs().isEmpty()) {
            return outputValues;
        }
        List<ReturnNodeConfig.OutputMapping> outputs = config.getOutputs();
        for (ReturnNodeConfig.OutputMapping output : outputs) {
            if (output.getName() == null || output.getFrom() == null) {
                continue;
            }
            Object value = variablePathResolver.resolve(output.getFrom(), context.getVariableContext());
            if (value != null) {
                outputValues.put("slot." + subFlowCode + "." + output.getName(), value);
            }
        }
        return outputValues;
    }

    /**
     * 将子流程返回变量写入父流程 slot。
     *
     * @param context      执行上下文
     * @param outputValues 返回变量路径和值
     */
    private void writeOutputsToParentSlot(FlowExecutionContext context, Map<String, Object> outputValues) {
        if (outputValues == null || outputValues.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Object> entry : outputValues.entrySet()) {
            variablePathResolver.set(entry.getKey(), entry.getValue(), context.getVariableContext());
        }
    }
}
