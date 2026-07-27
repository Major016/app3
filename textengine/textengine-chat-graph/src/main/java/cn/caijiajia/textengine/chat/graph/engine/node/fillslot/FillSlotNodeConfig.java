package cn.caijiajia.textengine.chat.graph.engine.node.fillslot;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.StayCountLimitedNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.VariableDeclaration;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 信息收集节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FillSlotNodeConfig extends BaseNodeConfig implements StayCountLimitedNodeConfig {

    /** 信息字段声明列表。 */
    private List<VariableDeclaration> slots;

    /** 收集提示语。 */
    private String collectPrompt;

    /** 最大停留次数。 */
    private Integer maxStayCount;
}
