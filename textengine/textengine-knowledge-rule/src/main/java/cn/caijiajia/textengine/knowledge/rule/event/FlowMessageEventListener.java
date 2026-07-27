package cn.caijiajia.textengine.knowledge.rule.event;

import cn.caijiajia.textengine.knowledge.rule.config.RuleConfiguration;
import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import cn.caijiajia.textengine.knowledge.rule.persistence.mapper.FlowMessageMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 规则引擎流程消息持久化事件监听器
 *
 * <p>统一监听 {@link FlowMessageEvent}，在独立线程池中异步持久化消息到 flow_message 表，
 * 不阻塞主流程对话响应。</p>
 *
 * <p>使用 {@code @Async("csRulePersistenceExecutor")} 指定专用线程池（由
 * {@link RuleConfiguration} 定义），
 * 与业务执行线程完全隔离。</p>
 *
 * <p>持久化失败只记录日志，不影响主流程，后续可按需扩展重试或死信队列机制。</p>
 *
 * @author claude
 * @since 2026-04-15
 */
@Slf4j
@Component
public class FlowMessageEventListener {

    @Autowired
    private FlowMessageMapper flowMessageMapper;

    /**
     * 异步处理流程消息持久化事件
     *
     * @param event 流程消息事件
     */
    @Async("csRulePersistenceExecutor")
    @EventListener
    public void handleFlowMessage(FlowMessageEvent event) {
        FlowMessage message = event.getMessage();
        try {
            log.info("[FlowMessageEventListener] 开始持久化消息: messageId={}, sessionId={}, source={}",
                    message.getMessageId(), message.getSessionId(), message.getSource());
            flowMessageMapper.save(message);
            log.info("[FlowMessageEventListener] 消息持久化成功: messageId={}, id={}",
                    message.getMessageId(), message.getId());
        } catch (Exception e) {
            log.error("[FlowMessageEventListener] 消息持久化失败: messageId={}, sessionId={}, error={}",
                    message.getMessageId(), message.getSessionId(), e.getMessage(), e);
            // 持久化失败不影响主流程，只记录日志
        }
    }
}
