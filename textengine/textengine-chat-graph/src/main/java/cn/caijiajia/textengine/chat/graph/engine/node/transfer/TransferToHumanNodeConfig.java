package cn.caijiajia.textengine.chat.graph.engine.node.transfer;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 转人工节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TransferToHumanNodeConfig extends BaseNodeConfig {

    /** 转人工前回复内容。 */
    private String reply;

    /** 转人工原因。 */
    private String reason;

    /** 转人工携带参数。 */
    private List<HumanParam> params;

    /**
     * 转人工参数映射。
     *
     * @author TextEngine
     * @since 1.0
     */
    @Data
    public static class HumanParam {

        /** 参数名称。 */
        private String name;

        /** 参数来源路径。 */
        private String from;
    }
}
