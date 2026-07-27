package cn.caijiajia.textengine.chat.graph.engine.node.subflow;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 子流程调用节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SubFlowNodeConfig extends BaseNodeConfig {

    /** 子流程编码。 */
    private String subFlowCode;

    /** 子流程入参映射列表。 */
    private List<ParamBinding> inputsMapping;
}
