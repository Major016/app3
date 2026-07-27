package cn.caijiajia.textengine.knowledge.rule.event;

import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 规则引擎流程消息持久化事件
 *
 * <p>用于异步持久化 flow_message 记录，包括用户问题消息和机器人答案消息。</p>
 * <p>由 {@link FlowMessageEventPublisher} 发布，
 * 由 {@link FlowMessageEventListener} 异步监听处理。</p>
 *
 * @author claude
 * @since 2026-04-15
 */
@Getter
public class FlowMessageEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 待持久化的消息实体
     */
    private final FlowMessage message;

    /**
     * 构造函数
     *
     * @param source  事件源
     * @param message 待持久化的消息实体
     */
    public FlowMessageEvent(Object source, FlowMessage message) {
        super(source);
        this.message = message;
    }
}
