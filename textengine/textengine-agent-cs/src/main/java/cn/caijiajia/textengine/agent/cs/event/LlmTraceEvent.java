package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * LLM 调用追踪事件
 *
 * <p>用于异步持久化 LLM 调用信息到数据库</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Getter
public class LlmTraceEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    /**
     * LLM 调用追踪记录实体
     */
    private final CsAgentLlmTrace llmTrace;

    /**
     * 构造函数
     *
     * @param source   事件源
     * @param llmTrace LLM 调用追踪记录实体
     */
    public LlmTraceEvent(Object source, CsAgentLlmTrace llmTrace) {
        super(source);
        this.llmTrace = llmTrace;
    }
}
