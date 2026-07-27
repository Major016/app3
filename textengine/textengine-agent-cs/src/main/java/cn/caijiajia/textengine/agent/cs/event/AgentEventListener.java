package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import cn.caijiajia.textengine.agent.cs.persistence.mapper.CsAgentMessageMapper;
import cn.caijiajia.textengine.agent.cs.persistence.mapper.CsAgentLlmTraceMapper;
import cn.caijiajia.textengine.agent.cs.persistence.mapper.CsAgentToolCallMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Agent 事件监听器
 *
 * <p>统一监听 Agent 相关的所有事件，异步持久化到数据库</p>
 * <p>使用 @Async 注解，在独立的线程池中执行，不阻塞主流程</p>
 *
 * <p>监听的事件类型：</p>
 * <ul>
 *   <li>MessageEvent - 对话消息事件</li>
 *   <li>ToolCallEvent - 工具调用事件</li>
 *   <li>LlmTraceEvent - LLM 调用追踪事件</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Slf4j
@Component
public class AgentEventListener {

    @Autowired
    private CsAgentMessageMapper messageMapper;

    @Autowired
    private CsAgentToolCallMapper toolCallMapper;

    @Autowired
    private CsAgentLlmTraceMapper llmTraceMapper;

    /**
     * 处理对话消息事件
     *
     * <p>异步持久化对话消息到数据库</p>
     *
     * @param event 对话消息事件
     */
    @Async("csAgentPersistenceExecutor")
    @EventListener
    public void handleMessage(MessageEvent event) {
        CsAgentMessage message = event.getMessage();

        try {
            log.info("开始持久化对话消息: messageId={}, sessionId={}",
                    message.getMessageId(), message.getSessionId());

            // 持久化到数据库
            messageMapper.save(message);

            log.info("对话消息持久化成功: messageId={}, id={}",
                    message.getMessageId(), message.getId());

        } catch (Exception e) {
            log.error("对话消息持久化失败: messageId={}, sessionId={}, error={}",
                    message.getMessageId(), message.getSessionId(), e.getMessage(), e);
            // 持久化失败不影响主流程，只记录日志
            // 后续可以考虑重试机制或死信队列
        }
    }

    /**
     * 处理工具调用事件
     *
     * <p>异步持久化工具调用记录到数据库</p>
     *
     * @param event 工具调用事件
     */
    @Async("csAgentPersistenceExecutor")
    @EventListener
    public void handleToolCall(ToolCallEvent event) {
        CsAgentToolCall toolCall = event.getToolCall();

        try {
            log.info("开始持久化工具调用: traceId={}, toolName={}, sessionId={}",
                    toolCall.getTraceId(), toolCall.getToolName(), toolCall.getSessionId());

            // 持久化到数据库
            toolCallMapper.save(toolCall);

            log.info("工具调用持久化成功: traceId={}, id={}",
                    toolCall.getTraceId(), toolCall.getId());

        } catch (Exception e) {
            log.error("工具调用持久化失败: traceId={}, toolName={}, sessionId={}, error={}",
                    toolCall.getTraceId(), toolCall.getToolName(), toolCall.getSessionId(), e.getMessage(), e);
            // 持久化失败不影响主流程，只记录日志
            // 后续可以考虑重试机制或死信队列
        }
    }

    /**
     * 处理 LLM 调用追踪事件
     *
     * <p>异步持久化 LLM 调用信息到数据库</p>
     *
     * @param event LLM 追踪事件
     */
    @Async("csAgentPersistenceExecutor")
    @EventListener
    public void handleLlmTrace(LlmTraceEvent event) {
        CsAgentLlmTrace llmTrace = event.getLlmTrace();

        try {
            log.info("开始持久化 LLM 追踪: traceId={}, sessionId={}, reactNum={}",
                    llmTrace.getTraceId(), llmTrace.getSessionId(), llmTrace.getReactNum());

            // 持久化到数据库
            llmTraceMapper.save(llmTrace);

            log.info("LLM 追踪持久化成功: traceId={}, id={}",
                    llmTrace.getTraceId(), llmTrace.getId());

        } catch (Exception e) {
            log.error("LLM 追踪持久化失败: traceId={}, sessionId={}, error={}",
                    llmTrace.getTraceId(), llmTrace.getSessionId(), e.getMessage(), e);
            // 持久化失败不影响主流程，只记录日志
            // 后续可以考虑重试机制或死信队列
        }
    }
}
