package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.Data;

/**
 * 用户知识导图回复消息体
 *
 * @author chatbotflow
 * @since 2026-03-20
 */
@Data
public class UserKnowledgeMapReplyPayload {

    /**
     * 选项
     */
    private BotKnowledgeMapPayload.Node selectedOption;
}
