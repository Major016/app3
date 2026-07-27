package cn.caijiajia.textengine.chat.graph.engine.node.executor;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 节点执行器注册表（门面模式）。
 * <p>
 * 对外暴露 {@link #execute(FlowExecutionContext, CompiledNode)} 门面方法，
 * 内部根据节点类型路由到对应的执行器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowNodeExecutorRegistry {

    /** Spring 自动注入的所有节点执行器实例 */
    @Autowired
    private List<FlowNodeExecutor> executors;
    /** 节点类型 -> 执行器的映射表 */
    private final Map<FlowNodeType, FlowNodeExecutor> executorMap = new HashMap<>();

    /**
     * 初始化执行器映射表，将所有执行器按类型注册到 map 中。
     */
    @PostConstruct
    public void init() {
        for (FlowNodeExecutor executor : executors) {
            executorMap.put(executor.nodeType(), executor);
        }
    }

    /**
     * 执行节点（门面方法）。
     * <p>
     * 根据节点类型找到对应执行器并执行。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果
     * @throws IllegalArgumentException 找不到对应执行器时抛出
     */
    public NodeExecuteResult execute(FlowExecutionContext context, CompiledNode node) {
        FlowNodeExecutor executor = getExecutor(node.getType());
        return executor.execute(context, node);
    }

    /**
     * 根据节点类型获取对应的执行器。
     *
     * @param nodeType 节点类型
     * @return 匹配的节点执行器
     * @throws IllegalArgumentException 未找到对应执行器
     */
    private FlowNodeExecutor getExecutor(FlowNodeType nodeType) {
        FlowNodeExecutor executor = executorMap.get(nodeType);
        if (executor == null) {
            throw new IllegalArgumentException("未找到节点类型 [" + nodeType + "] 对应的执行器");
        }
        return executor;
    }
}
