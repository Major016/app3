package cn.caijiajia.textengine.chat.graph.engine.node.returnnode;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 返回节点配置，用于子流程输出变量。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReturnNodeConfig extends BaseNodeConfig {

    /** 输出变量列表。 */
    private List<OutputMapping> outputs;

    /**
     * 输出变量映射。
     *
     * @author TextEngine
     * @since 1.0
     */
    @Data
    public static class OutputMapping {

        /** 输出变量名称。 */
        private String name;

        /** 输出变量引用路径，格式为 source.path（如 slot.orderNo / svc.rVasOrderList.output.orderName）。 */
        private String from;
    }
}
