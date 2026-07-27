package cn.caijiajia.textengine.chat.graph.engine.node.callapi;

import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ExceptionHandlingStrategy;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.config.StayCountLimitedNodeConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 调用外部服务节点配置。
 *
 * @author TextEngine
 * @since 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CallApiNodeConfig extends BaseNodeConfig implements StayCountLimitedNodeConfig {

    /** 服务标识。 */
    private String service;

    /** 异常处理策略。 */
    private ExceptionHandlingStrategy exceptionHandling;

    /** 异常回复内容。 */
    private String exceptionReply;

    /** 服务调用参数列表。 */
    private List<ParamBinding> params;

    /** 缺少参数时的采集提示。 */
    private String collectPrompt;

    /** 最大停留次数。 */
    private Integer maxStayCount;
}
