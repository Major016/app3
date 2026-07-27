package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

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
public class FillSlotNodeConfig extends BaseNodeConfig {

    /** 信息字段声明列表。 */
    private List<VariableDeclaration> slots;

    /** 收集提示语。 */
    private String collectPrompt;

    /** 最大停留次数。 */
    private Integer maxStayCount;
}
