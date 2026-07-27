package cn.caijiajia.textengine.chat.graph.engine.node.executor;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;

/**
 * 流程节点执行器接口。
 * <p>
 * 每种节点类型对应一个执行器实现。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface FlowNodeExecutor {

    /**
     * 获取节点类型标识。
     *
     * @return 节点类型
     */
    FlowNodeType nodeType();

    /**
     * 执行节点。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果
     */
    NodeExecuteResult execute(FlowExecutionContext context, CompiledNode node);
}
