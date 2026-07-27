package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 开始节点配置，声明流程入参。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StartNodeConfig extends BaseNodeConfig {

    /** 流程入参声明列表。 */
    private List<VariableDeclaration> inputs;
}
