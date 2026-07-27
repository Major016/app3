package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 对话消息事件
 *
 * <p>用于异步持久化对话消息到数据库</p>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Getter
public class MessageEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    /**
     * 对话消息实体
     */
    private final CsAgentMessage message;

    /**
     * 构造函数
     *
     * @param source  事件源
     * @param message 对话消息实体
     */
    public MessageEvent(Object source, CsAgentMessage message) {
        super(source);
        this.message = message;
    }
}
