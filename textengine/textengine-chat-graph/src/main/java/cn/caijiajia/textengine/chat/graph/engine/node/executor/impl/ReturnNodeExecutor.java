package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import org.springframework.stereotype.Component;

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
            ExecutionFrame subFrame = context.popFrame();
            if (subFrame != null) {
                subFrame.setFrameStatus(FrameStatus.COMPLETED);
            }

            ExecutionFrame parentFrame = context.getCurrentFrame();
            if (parentFrame != null) {
                context.moveTo(parentFrame.getNodeCode(), FlowNodeType.SUB_FLOW);
            }

            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        return NodeExecuteResult.finished(node.getId(), node.getType(), FlowEndReason.COMPLETED);
    }
}
