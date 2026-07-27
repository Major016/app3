package cn.caijiajia.textengine.chat.graph.engine.context.node;

import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 子流程调用节点上下文。
 * <p>
 * 存储 sub_flow 节点执行过程中产生的中间状态：
 * - 父流程调用栈帧引用（用于子流程返回后恢复）
 * - 子流程实例作用域路径
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SubFlowNodeContext extends BaseNodeContext {

    /** 父流程调用栈帧引用 */
    private ExecutionFrame parentCallFrame;

    /** 子流程实例作用域路径 */
    private String subFlowInstanceScope;
}
