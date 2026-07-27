package cn.caijiajia.textengine.chat.graph.engine.compile.domain;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 编译后的流程节点。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompiledNode {

    /** 节点ID */
    private String id;

    /** 节点类型 */
    private FlowNodeType type;

    /** 节点名称 */
    private String name;

    /** 节点强类型配置。 */
    private BaseNodeConfig config;

    /**
     * 按预期类型获取节点配置。
     *
     * @param configType 期望配置类型
     * @param <T> 配置泛型类型
     * @return 节点配置
     * @throws IllegalStateException 当实际配置类型不匹配时抛出
     */
    public <T extends BaseNodeConfig> T getConfigAs(Class<T> configType) {
        if (!configType.isInstance(config)) {
            throw new IllegalStateException("Node config type mismatch, nodeId=" + id
                    + ", expected=" + configType.getName()
                    + ", actual=" + (config == null ? "null" : config.getClass().getName()));
        }
        return configType.cast(config);
    }
}
