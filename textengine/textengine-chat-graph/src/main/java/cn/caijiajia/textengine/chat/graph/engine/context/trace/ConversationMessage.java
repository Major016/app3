package cn.caijiajia.textengine.chat.graph.engine.context.trace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 对话消息。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationMessage {

    /** 对话轮次号 */
    private Integer turnNo;

    /** 序号 */
    private Integer seqNo;

    /** 角色: user/assistant/system */
    private String role;

    /** 消息类型 */
    private String messageType;

    /** 消息内容 */
    private String content;

    /** 节点实例ID */
    private String nodeInstanceId;

    /** 节点编码 */
    private String nodeCode;

    /** 作用域路径 */
    private String scopePath;

    /** LLM场景 */
    private String llmScene;

    /** 创建时间 */
    private Date createdAt;
}
