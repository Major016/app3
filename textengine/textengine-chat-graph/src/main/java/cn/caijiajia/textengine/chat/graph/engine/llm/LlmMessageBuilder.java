package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * LLM 消息构造器，负责从流程执行上下文中提取最近历史消息与当前用户输入，
 * 并转换为 OpenAI Chat Completions 格式的消息列表。
 * <p>
 * 核心规则：
 * <ul>
 *   <li>先过滤出 content 非空的全部有效历史，再从末尾截取最近 N 条；</li>
 *   <li>角色归一化：OpenAI 标准 role 原样保留，
 *       项目角色 {@code USER} → {@link Constants#LLM_ROLE_USER}，
 *       {@code BOT}/{@code ASSISTANT} → {@link Constants#LLM_ROLE_ASSISTANT}，
 *       空 role 默认 {@code user}，未知 role 安全回退为 {@code user}；</li>
 *   <li>historySize 为 null 使用 {@link Constants#LLM_DEFAULT_HISTORY_SIZE}，
 *       小于 0 视为 0（仅保留当前输入）。</li>
 * </ul>
 *
 * @author AI
 * @since 2026-05-11
 */
@Component
public class LlmMessageBuilder {

    /**
     * 构造最近 N 条非空历史消息，并追加当前用户输入作为最后一条消息。
     * <p>
     * 历史消息截取规则：
     * <ul>
     *   <li>若 historySize 为 null，使用 {@link Constants#LLM_DEFAULT_HISTORY_SIZE}；</li>
     *   <li>若 historySize 小于 0，视为 0 条历史，只保留当前用户输入；</li>
     *   <li>先过滤出 content 非空的全部历史消息，再取最后 N 条；
     *       这保证空白消息不会挤占有效消息的配额；</li>
     *   <li>历史消息的 role 经过归一化处理（详见
     *       {@link #normalizeRole(String)}）。</li>
     * </ul>
     *
     * @param context     流程执行上下文，包含 conversationHistory 和 userInput
     * @param historySize 期望保留的历史消息条数，可为 null
     * @return OpenAI 格式的消息列表，每条消息包含
     *         {@link Constants#LLM_MESSAGE_KEY_ROLE} 和
     *         {@link Constants#LLM_MESSAGE_KEY_CONTENT}
     */
    public List<Map<String, String>> buildRecentMessages(FlowExecutionContext context, Integer historySize) {
        List<Map<String, String>> messages = buildRecentHistoryMessages(context, historySize);
        if (context == null) {
            return messages;
        }

        // 追加当前用户输入
        addMessageIfNotEmpty(messages, Constants.LLM_ROLE_USER, context.getUserInput());
        return messages;
    }

    /**
     * 构造最近 N 条非空历史消息，不追加当前用户输入。
     * <p>
     * LLM 请求最终一条 user 消息需要同时承载任务和本轮输入，因此该方法用于构造最终任务消息之前的多轮历史。
     *
     * @param context     流程执行上下文，包含 conversationHistory
     * @param historySize 期望保留的历史消息条数，可为 null
     * @return OpenAI 格式的历史消息列表，每条消息包含 role 和 content
     */
    public List<Map<String, String>> buildRecentHistoryMessages(FlowExecutionContext context, Integer historySize) {
        List<Map<String, String>> messages = new ArrayList<>();
        if (context == null) {
            return messages;
        }

        // 从对话历史中提取有效消息（非空 content），再截取最近 N 条
        if (context.getConversationHistory() != null
                && context.getConversationHistory().getMessages() != null) {
            List<ConversationMessage> historyMessages = context.getConversationHistory().getMessages();
            List<ConversationMessage> validMessages = filterValidMessages(historyMessages);
            int effectiveSize = resolveHistorySize(historySize);
            int fromIndex = Math.max(0, validMessages.size() - effectiveSize);
            for (int i = fromIndex; i < validMessages.size(); i++) {
                ConversationMessage msg = validMessages.get(i);
                addMessage(messages, normalizeRole(msg.getRole()), msg.getContent());
            }
        }
        return messages;
    }

    /**
     * 从历史消息列表中过滤出 content 非空的全部有效消息。
     * <p>
     * 在原列表上进行一次遍历，排除 content 为 null 或空白的消息。
     *
     * @param historyMessages 原始历史消息列表
     * @return content 非空的 ConversationMessage 列表，保持原有顺序
     */
    private List<ConversationMessage> filterValidMessages(List<ConversationMessage> historyMessages) {
        List<ConversationMessage> valid = new ArrayList<>();
        for (ConversationMessage message : historyMessages) {
            if (message != null && StringUtils.isNotBlank(message.getContent())) {
                valid.add(message);
            }
        }
        return valid;
    }

    /**
     * 归一化消息角色为 OpenAI 协议标准值。
     * <p>
     * 映射规则：
     * <ul>
     *   <li>OpenAI 标准角色 {@code system}、{@code user}、{@code assistant}
     *       原样返回；</li>
     *   <li>项目用户角色 {@code USER}（{@link Constants#MESSAGE_SOURCE_USER}）
     *       映射为 {@link Constants#LLM_ROLE_USER}；</li>
     *   <li>项目机器人角色 {@code BOT}（{@link Constants#MESSAGE_SOURCE_BOT}）
     *       及 {@code ASSISTANT} 映射为
     *       {@link Constants#LLM_ROLE_ASSISTANT}；</li>
     *   <li>{@code null} 或空字符串默认返回
     *       {@link Constants#LLM_ROLE_USER}；</li>
     *   <li>其余未知角色安全回退为
     *       {@link Constants#LLM_ROLE_USER}，不抛异常以免阻塞主流程。</li>
     * </ul>
     *
     * @param role 原始角色字符串，可能为 null
     * @return 归一化后的 OpenAI 角色字符串，保证非空
     */
    private String normalizeRole(String role) {
        if (StringUtils.isBlank(role)) {
            return Constants.LLM_ROLE_USER;
        }
        String lower = role.trim().toLowerCase(Locale.ENGLISH);
        switch (lower) {
            case "system":
                return Constants.LLM_ROLE_SYSTEM;
            case "user":
                return Constants.LLM_ROLE_USER;
            case "assistant":
                return Constants.LLM_ROLE_ASSISTANT;
            case "bot":
                return Constants.LLM_ROLE_ASSISTANT;
            default:
                // 未知角色安全回退为 user，避免抛异常中断主流程
                return Constants.LLM_ROLE_USER;
        }
    }

    /**
     * 解析有效的历史消息截取条数。
     * <p>
     * 若 historySize 为 null，返回 {@link Constants#LLM_DEFAULT_HISTORY_SIZE}；
     * 若 historySize 小于 0，视为不保留历史，返回 0。
     *
     * @param historySize 外部传入的历史消息条数，可为 null
     * @return 有效的历史消息条数，非负
     */
    private int resolveHistorySize(Integer historySize) {
        if (historySize == null) {
            return Constants.LLM_DEFAULT_HISTORY_SIZE;
        }
        return Math.max(historySize, 0);
    }

    /**
     * 向消息列表中添加一条指定角色的消息。
     *
     * @param messages 目标消息列表
     * @param role     已归一化的消息角色
     * @param content  消息内容，保证非空
     */
    private void addMessage(List<Map<String, String>> messages, String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put(Constants.LLM_MESSAGE_KEY_ROLE, role);
        message.put(Constants.LLM_MESSAGE_KEY_CONTENT, content);
        messages.add(message);
    }

    /**
     * 当 content 不为空时，向消息列表中添加一条消息。
     * <p>
     * content 为空或空白时，该消息被跳过不添加。
     * 该方法仅用于追加当前用户输入，其 role 由调用方明确指定。
     *
     * @param messages 目标消息列表
     * @param role     消息角色
     * @param content  消息内容
     */
    private void addMessageIfNotEmpty(List<Map<String, String>> messages, String role, String content) {
        if (StringUtils.isBlank(content)) {
            return;
        }
        addMessage(messages, role, content);
    }
}
