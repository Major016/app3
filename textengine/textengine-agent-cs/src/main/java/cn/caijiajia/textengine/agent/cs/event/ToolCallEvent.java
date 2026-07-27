package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 工具调用事件
 *
 * <p>用于异步持久化工具调用记录到数据库</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Getter
public class ToolCallEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 工具调用记录实体
     */
    private final CsAgentToolCall toolCall;

    /**
     * 构造函数
     *
     * @param source   事件源
     * @param toolCall 工具调用记录实体
     */
    public ToolCallEvent(Object source, CsAgentToolCall toolCall) {
        super(source);
        this.toolCall = toolCall;
    }
}
