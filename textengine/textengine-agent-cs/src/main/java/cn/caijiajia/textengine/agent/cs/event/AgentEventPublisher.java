package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Agent 事件发布器
 *
 * <p>用于发布 Agent 相关的事件，实现异步持久化</p>
 *
 * <p>支持的事件类型：</p>
 * <ul>
 *   <li>MessageEvent - 对话消息事件</li>
 *   <li>ToolCallEvent - 工具调用事件</li>
 *   <li>LlmTraceEvent - LLM 调用追踪事件</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
@Slf4j
@Component
public class AgentEventPublisher {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * 发布对话消息事件
     *
     * <p>事件将被异步监听器处理，持久化到数据库</p>
     *
     * @param message 对话消息实体
     */
    public void publishMessage(CsAgentMessage message) {
        try {
            log.debug("发布对话消息事件: messageId={}, sessionId={}",
                    message.getMessageId(), message.getSessionId());

            MessageEvent event = new MessageEvent(this, message);
            eventPublisher.publishEvent(event);

            log.debug("对话消息事件发布成功: messageId={}", message.getMessageId());
        } catch (Exception e) {
            log.error("发布对话消息事件失败: messageId={}, error={}",
                    message.getMessageId(), e.getMessage(), e);
            // 发布失败不影响主流程，只记录日志
        }
    }

    /**
     * 发布 LLM 调用追踪事件
     *
     * <p>事件将被异步监听器处理，持久化到数据库</p>
     *
     * @param llmTrace LLM 调用追踪记录实体
     */
    public void publishLlmTrace(CsAgentLlmTrace llmTrace) {
        try {
            log.debug("发布 LLM 追踪事件: traceId={}, sessionId={}, reactNum={}",
                    llmTrace.getTraceId(), llmTrace.getSessionId(), llmTrace.getReactNum());

            LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);
            eventPublisher.publishEvent(event);

            log.debug("LLM 追踪事件发布成功: traceId={}", llmTrace.getTraceId());
        } catch (Exception e) {
            log.error("发布 LLM 追踪事件失败: traceId={}, error={}",
                    llmTrace.getTraceId(), e.getMessage(), e);
            // 发布失败不影响主流程，只记录日志
        }
    }

    /**
     * 发布工具调用事件
     *
     * <p>事件将被异步监听器处理，持久化到数据库</p>
     *
     * @param toolCall 工具调用记录实体
     */
    public void publishToolCall(CsAgentToolCall toolCall) {
        try {
            log.debug("发布工具调用事件: traceId={}, toolName={}, sessionId={}",
                    toolCall.getTraceId(), toolCall.getToolName(), toolCall.getSessionId());

            ToolCallEvent event = new ToolCallEvent(this, toolCall);
            eventPublisher.publishEvent(event);

            log.debug("工具调用事件发布成功: traceId={}", toolCall.getTraceId());
        } catch (Exception e) {
            log.error("发布工具调用事件失败: traceId={}, error={}",
                    toolCall.getTraceId(), e.getMessage(), e);
            // 发布失败不影响主流程，只记录日志
        }
    }
}
