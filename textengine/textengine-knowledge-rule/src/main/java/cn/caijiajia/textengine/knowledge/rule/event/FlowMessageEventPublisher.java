package cn.caijiajia.textengine.knowledge.rule.event;

import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 规则引擎流程消息事件发布器
 *
 * <p>用于发布 {@link FlowMessageEvent}，实现消息持久化与主流程解耦。</p>
 * <p>发布后由 {@link FlowMessageEventListener} 在独立线程池中异步处理，不阻塞对话响应。</p>
 *
 * @author claude
 * @since 2026-04-15
 */
@Slf4j
@Component
public class FlowMessageEventPublisher {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * 发布消息持久化事件
     *
     * <p>事件将被异步监听器处理，持久化到 flow_message 表。
     * 发布失败不影响主流程，只记录日志。</p>
     *
     * @param message 待持久化的消息实体
     */
    public void publishFlowMessage(FlowMessage message) {
        try {
            log.debug("[FlowMessageEventPublisher] 发布消息事件: messageId={}, sessionId={}, source={}",
                    message.getMessageId(), message.getSessionId(), message.getSource());
            eventPublisher.publishEvent(new FlowMessageEvent(this, message));
        } catch (Exception e) {
            log.error("[FlowMessageEventPublisher] 发布消息事件失败: messageId={}, error={}",
                    message.getMessageId(), e.getMessage(), e);
            // 发布失败不影响主流程，只记录日志
        }
    }
}
