package cn.caijiajia.textengine.chat.graph.engine.context.node;

/**
 * 节点上下文基类。
 * <p>
 * 各节点类型的执行中间状态数据的基类，供 NodeExecutionState 持有引用。
 * 节点配置信息不在此存储，应从 CompiledNode 的 config 获取。
 *
 * @author AI
 * @date 2026-05-08
 */
public abstract class BaseNodeContext {
}
