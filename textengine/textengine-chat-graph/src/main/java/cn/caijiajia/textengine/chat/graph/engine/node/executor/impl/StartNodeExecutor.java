package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import org.springframework.stereotype.Component;

/**
 * 开始节点执行器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class StartNodeExecutor extends AbstractFlowNodeExecutor {

    /**
     * 获取节点类型标识。
     *
     * @return 开始节点类型
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.START;
    }

    /**
     * 执行开始节点——仅标记节点完成，无实际业务逻辑。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果（已完成）
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        return NodeExecuteResult.completed(node.getId(), node.getType());
    }
}
