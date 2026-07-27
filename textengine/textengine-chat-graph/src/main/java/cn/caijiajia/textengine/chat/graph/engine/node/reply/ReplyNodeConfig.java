package cn.caijiajia.textengine.chat.graph.engine.node.reply;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.StayCountLimitedNodeConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 机器人回复节点配置，支持固定回复和 LLM prompt 回复。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReplyNodeConfig extends BaseNodeConfig implements StayCountLimitedNodeConfig {

    /** 回复类型。 */
    private ReplyType type;

    /** 固定回复内容。 */
    private String reply;

    /** LLM prompt 内容。 */
    private String prompt;

    /** 最大停留次数。 */
    private Integer maxStayCount;
}
