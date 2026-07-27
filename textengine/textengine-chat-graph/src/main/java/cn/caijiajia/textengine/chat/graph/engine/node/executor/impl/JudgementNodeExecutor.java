package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import org.springframework.stereotype.Component;

/**
 * 判断节点执行器，不直接评估条件表达式，仅返回 completed。
 * <p>
 * 条件判断由 EdgeRouter 的 CONDITION 边处理。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class JudgementNodeExecutor extends AbstractFlowNodeExecutor {

    /**
     * 返回节点类型：判断。
     *
     * @return JUDGEMENT
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.JUDGEMENT;
    }

    /**
     * JUDGEMENT 节点不直接评估条件表达式，仅返回 completed。
     * 条件判断由 EdgeRouter 的 CONDITION 边处理。
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 完成结果，触发后续边路由
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        return NodeExecuteResult.completed(node.getId(), node.getType());
    }
}
