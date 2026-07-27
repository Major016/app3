package cn.caijiajia.textengine.knowledge.rule.context.enums;

import cn.caijiajia.textengine.knowledge.rule.context.msg.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一消息类型枚举
 * 按消息方向和来源分组：
 * - 客户端入站消息（用户发送）
 * - 服务端出站消息（机器人/人工/系统推送）
 * 每个枚举值绑定对应的 Payload Class（无 payload 的为 null）。
 *
 * @author chatbotflow
 * @since 2026-03-24
 */
@AllArgsConstructor
@Getter
public enum MessageType {

    // ========== 客户端入站消息（用户 → 服务端）==========
    /** 用户发送文本消息 */
    USER_TEXT("用户文本消息", UserTextPayload.class),

    /** 用户选择内容回复（快捷选项） */
    USER_SELECTION_REPLY("用户选择内容回复", UserSelectionReplyPayload.class),

    /** 用户词槽回复（词槽填充） */
    USER_FORM_REPLY("用户词槽回复", UserFormReplyPayload.class),

    /** 用户词槽回复（词槽填充） */
    USER_KNOWLEDGE_MAP_REPLY("用户知识导图回复", UserKnowledgeMapReplyPayload.class),

    // ========== 服务端出站消息（服务端 → 客户端）==========

    /** 机器人文本回复，支持富文本html */
    BOT_TEXT("机器人文本回复", BotTextPayload.class),

    /** 机器人选项回复（快捷选项列表） */
    BOT_OPTIONS("内容选择回复", BotOptionsPayload.class),

    /** 机器人表单回复（词槽收集表单） */
    BOT_FORM("词槽收集回复", BotFormPayload.class),

    /** 机器人知识导图回复 */
    BOT_KNOWLEDGE_MAP("知识导图回复", BotKnowledgeMapPayload.class),

    /** 机器人猜你想问回复 */
    BOT_RECOMMEND_QUESTION("猜你想问回复", BotRecommendQuestionPayload.class),
    ;

    private final String description;
    private final Class<?> payloadClass;

}
