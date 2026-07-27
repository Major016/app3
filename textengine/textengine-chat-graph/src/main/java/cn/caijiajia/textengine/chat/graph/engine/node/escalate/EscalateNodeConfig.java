package cn.caijiajia.textengine.chat.graph.engine.node.escalate;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.transfer.TransferToHumanNodeConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 升级到目标流程节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EscalateNodeConfig extends BaseNodeConfig {

    /** 升级前回复内容。 */
    private String reply;

    /** 目标流程编码。 */
    private String targetFlow;

    /** 升级原因。 */
    private String reason;

    /** 升级携带参数。 */
    private List<TransferToHumanNodeConfig.HumanParam> params;
}
