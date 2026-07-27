package cn.caijiajia.textengine.chat.graph.engine.node.executor;

import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 节点执行器抽象基类。
 * <p>
 * 提供节点生命周期管理：进入节点 -> 执行 -> 退出/失败。
 * 子类只需实现 {@link #doExecute(FlowExecutionContext, CompiledNode)}。
 *
 * @author AI
 * @date 2026-05-07
 */
public abstract class AbstractFlowNodeExecutor implements FlowNodeExecutor {

    /** 节点实例记录服务 */
    @Autowired
    protected FlowNodeInstanceRecordService nodeInstanceRecordService;

    @Override
    public NodeExecuteResult execute(FlowExecutionContext context, CompiledNode node) {
        long start = System.currentTimeMillis();
        String nodeInstanceId = nodeInstanceRecordService.enterNode(context, context.getInstanceId(), node);
        context.bindCurrentNodeInstance(nodeInstanceId);
        try {
            NodeExecuteResult result = doExecute(context, node);
            result.setNodeInstanceId(nodeInstanceId);
            int timeCostMs = (int) (System.currentTimeMillis() - start);
            updateNodeStateBeforeExit(context, result, timeCostMs);
            nodeInstanceRecordService.exitNode(context, nodeInstanceId, result.getNodeStatus().getCode(), timeCostMs);
            return result;
        } catch (RuntimeException e) {
            String errorDetail = Optional.ofNullable(e.getMessage()).orElse(e.getClass().getSimpleName());
            int timeCostMs = (int) (System.currentTimeMillis() - start);
            nodeInstanceRecordService.failNode(context, nodeInstanceId, "FAILED", errorDetail, timeCostMs);
            throw e;
        }
    }

    /**
     * 节点退出前补齐运行状态，供节点实例落库使用。
     *
     * @param context    执行上下文
     * @param result     节点执行结果
     * @param timeCostMs 执行耗时
     */
    private void updateNodeStateBeforeExit(FlowExecutionContext context, NodeExecuteResult result, int timeCostMs) {
        if (context.getCurrentNodeState() == null) {
            context.setCurrentNodeState(NodeExecutionState.builder().build());
        }
        NodeExecutionState state = context.getCurrentNodeState();
        state.setNodeStatus(result.getNodeStatus());
        if (result.getEdgeLabel() != null && !result.getEdgeLabel().isEmpty()) {
            state.setEdgeTakenTo(result.getEdgeLabel());
        }
        state.setTurnTimeCosts(buildTurnTimeCosts(state.getTurnTimeCosts(), timeCostMs));
    }

    /**
     * 构建多轮耗时 JSON 数组字符串。
     *
     * @param currentValue 当前已记录的 JSON 数组字符串
     * @param timeCostMs   本轮耗时
     * @return 更新后的 JSON 数组字符串
     */
    private String buildTurnTimeCosts(String currentValue, int timeCostMs) {
        if (currentValue == null || currentValue.isEmpty() || "[]".equals(currentValue)) {
            return "[" + timeCostMs + "]";
        }
        if (currentValue.endsWith("]")) {
            return currentValue.substring(0, currentValue.length() - 1) + "," + timeCostMs + "]";
        }
        return "[" + timeCostMs + "]";
    }

    /**
     * 子类实现的节点执行逻辑。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果
     */
    protected abstract NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node);
}
