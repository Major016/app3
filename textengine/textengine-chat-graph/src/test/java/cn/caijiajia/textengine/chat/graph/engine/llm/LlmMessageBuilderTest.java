package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationHistory;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * LLM 消息构造器测试。
 * <p>
 * 覆盖历史消息截取（先过滤再取尾部）、空内容跳过、角色归一化、边界条件等场景。
 *
 * @author AI
 * @since 2026-05-11
 */
public class LlmMessageBuilderTest {

    /** 消息 key — role */
    private static final String KEY_ROLE = Constants.LLM_MESSAGE_KEY_ROLE;

    /** 消息 key — content */
    private static final String KEY_CONTENT = Constants.LLM_MESSAGE_KEY_CONTENT;

    /** 被测消息构造器实例 */
    private LlmMessageBuilder messageBuilder;

    /**
     * 每个测试用例执行前初始化消息构造器。
     */
    @Before
    public void setUp() {
        messageBuilder = new LlmMessageBuilder();
    }

    // ==================== 最近 N 条历史 + 当前输入 ====================

    /**
     * 测试：保留最近 N 条非空历史消息，并追加当前用户输入。
     * <p>
     * 场景：历史有 4 条消息（user/assistant/user/assistant），
     * historySize=2，userInput="当前输入"。
     * 预期：保留最近 2 条历史 + 当前输入，共 3 条。
     */
    @Test
    public void buildRecentMessagesShouldKeepLatestTwoHistoryAndAppendUserInput() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "第一条用户消息"),
                msg(Constants.LLM_ROLE_ASSISTANT, "第一条助手回复"),
                msg(Constants.LLM_ROLE_USER, "第二条用户消息"),
                msg(Constants.LLM_ROLE_ASSISTANT, "第二条助手回复")
        );
        FlowExecutionContext context = context(history, "当前用户输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 2);

        assertEquals("应保留最近 2 条历史 + 当前输入", 3, messages.size());
        assertEquals("第二条用户消息", messages.get(0).get(KEY_CONTENT));
        assertEquals(Constants.LLM_ROLE_USER, messages.get(0).get(KEY_ROLE));
        assertEquals("第二条助手回复", messages.get(1).get(KEY_CONTENT));
        assertEquals(Constants.LLM_ROLE_ASSISTANT, messages.get(1).get(KEY_ROLE));
        assertEquals("当前用户输入", messages.get(2).get(KEY_CONTENT));
        assertEquals(Constants.LLM_ROLE_USER, messages.get(2).get(KEY_ROLE));
    }

    /**
     * 测试：先过滤空白消息再取尾部 N 条，空白不会挤占有效消息配额。
     * <p>
     * 场景：历史 [A, 空白, B]，historySize=2。如果先截断再过滤会只剩 B；
     * 正确的做法是先过滤出 [A, B]，再取尾部 2 条得到 [A, B]。
     */
    @Test
    public void buildRecentMessagesShouldFilterFirstThenTakeLastNAndNotLetBlankMessagesOccupyQuota() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "A"),
                msg(Constants.LLM_ROLE_ASSISTANT, ""),
                msg(Constants.LLM_ROLE_USER, "B")
        );
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 2);

        assertEquals("应保留 A、B + 当前输入共 3 条", 3, messages.size());
        assertEquals("A", messages.get(0).get(KEY_CONTENT));
        assertEquals("B", messages.get(1).get(KEY_CONTENT));
        assertEquals("当前输入", messages.get(2).get(KEY_CONTENT));
    }

    /**
     * 测试：historySize 超过实际历史条数时，返回全部历史 + 当前输入。
     */
    @Test
    public void buildRecentMessagesShouldReturnAllHistoryWhenHistorySizeExceeds() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "消息一"),
                msg(Constants.LLM_ROLE_ASSISTANT, "消息二")
        );
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 100);

        assertEquals(3, messages.size());
        assertEquals("消息一", messages.get(0).get(KEY_CONTENT));
        assertEquals("消息二", messages.get(1).get(KEY_CONTENT));
        assertEquals("当前输入", messages.get(2).get(KEY_CONTENT));
    }

    // ==================== 空 content 和空 userInput ====================

    /**
     * 测试：跳过 content 为空的历史消息。
     */
    @Test
    public void buildRecentMessagesShouldSkipEmptyContentInHistory() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, ""),
                msg(Constants.LLM_ROLE_ASSISTANT, "有效回复"),
                msg(Constants.LLM_ROLE_USER, null)
        );
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals("只保留非空历史 + 当前输入", 2, messages.size());
        assertEquals("有效回复", messages.get(0).get(KEY_CONTENT));
        assertEquals("当前输入", messages.get(1).get(KEY_CONTENT));
    }

    /**
     * 测试：当 userInput 为空时，不追加当前输入消息。
     */
    @Test
    public void buildRecentMessagesShouldSkipEmptyUserInput() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "历史消息")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals("userInput 为空时只保留历史", 1, messages.size());
        assertEquals("历史消息", messages.get(0).get(KEY_CONTENT));
    }

    /**
     * 测试：当历史全为空且 userInput 也为空时，返回空列表。
     */
    @Test
    public void buildRecentMessagesShouldReturnEmptyListWhenAllEmpty() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, ""),
                msg(Constants.LLM_ROLE_ASSISTANT, null)
        );
        FlowExecutionContext context = context(history, "");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertTrue("所有内容为空时应返回空列表", messages.isEmpty());
    }

    // ==================== historySize 边界 ====================

    /**
     * 测试：historySize 小于 0 时，不保留任何历史消息，只保留当前输入。
     */
    @Test
    public void buildRecentMessagesShouldOnlyKeepUserInputWhenHistorySizeNegative() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "历史消息一"),
                msg(Constants.LLM_ROLE_ASSISTANT, "历史消息二")
        );
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, -1);

        assertEquals("historySize < 0 时只保留当前输入", 1, messages.size());
        assertEquals("当前输入", messages.get(0).get(KEY_CONTENT));
        assertEquals(Constants.LLM_ROLE_USER, messages.get(0).get(KEY_ROLE));
    }

    /**
     * 测试：historySize 小于 0 且 userInput 为空时，返回空列表。
     */
    @Test
    public void buildRecentMessagesShouldReturnEmptyWhenNegativeHistoryAndNullInput() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "历史消息")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, -5);

        assertTrue("historySize < 0 且无输入时应为空", messages.isEmpty());
    }

    /**
     * 测试：historySize 为 null 时，使用默认值 {@link Constants#LLM_DEFAULT_HISTORY_SIZE}。
     * <p>
     * 场景：历史消息条数未超过默认值（10），应返回全部历史 + 当前输入。
     */
    @Test
    public void buildRecentMessagesShouldUseDefaultHistorySizeWhenNull() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "消息一"),
                msg(Constants.LLM_ROLE_ASSISTANT, "消息二")
        );
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, null);

        assertEquals("默认 historySize=10，2 条历史 + 1 条输入", 3, messages.size());
        assertEquals("消息一", messages.get(0).get(KEY_CONTENT));
        assertEquals("消息二", messages.get(1).get(KEY_CONTENT));
        assertEquals("当前输入", messages.get(2).get(KEY_CONTENT));
    }

    /**
     * 测试：historySize 为 null 且历史消息超过默认值时，
     * 实际只保留默认条数（{@link Constants#LLM_DEFAULT_HISTORY_SIZE}）。
     * <p>
     * 场景：构造 15 条有效历史消息，确认只保留最近 10 条。
     */
    @Test
    public void buildRecentMessagesShouldTruncateToDefaultWhenHistoryExceedsDefaultAndHistorySizeIsNull() {
        ConversationMessage[] msgs = new ConversationMessage[15];
        for (int i = 0; i < 15; i++) {
            msgs[i] = msg(Constants.LLM_ROLE_USER, "历史消息-" + i);
        }
        ConversationHistory history = createHistory(msgs);
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, null);

        assertEquals("默认截取 10 条历史 + 1 条输入 = 11", 11, messages.size());
        // 应保留索引 5-14 的 10 条历史
        assertEquals("历史消息-5", messages.get(0).get(KEY_CONTENT));
        assertEquals("历史消息-14", messages.get(9).get(KEY_CONTENT));
        assertEquals("当前输入", messages.get(10).get(KEY_CONTENT));
    }

    /**
     * 测试：historySize 为 null，历史中混杂空白时，
     * 先过滤再按默认条数截取，且空白不占配额。
     */
    @Test
    public void buildRecentMessagesShouldFilterAndTruncateWithDefaultWhenMixedWithBlanks() {
        // 构造 12 条有效 + 3 条空白混排 = 15 条原始，默认截取 10，应返回尾部 10 条有效
        ConversationMessage[] msgs = new ConversationMessage[15];
        msgs[0] = msg(Constants.LLM_ROLE_USER, "H-0");
        msgs[1] = msg(Constants.LLM_ROLE_ASSISTANT, "");   // 空白
        msgs[2] = msg(Constants.LLM_ROLE_USER, "H-2");
        msgs[3] = msg(Constants.LLM_ROLE_ASSISTANT, null); // 空白
        for (int i = 4; i < 15; i++) {
            msgs[i] = msg(Constants.LLM_ROLE_USER, "H-" + i);
        }
        ConversationHistory history = createHistory(msgs);
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, null);

        // 有效消息共 13 条 (H-0, H-2, H-4~H-14)，默认截取 10 条尾部 → H-5~H-14
        assertEquals("10 条历史 + 1 条输入", 11, messages.size());
        assertEquals("H-5", messages.get(0).get(KEY_CONTENT));
        assertEquals("H-14", messages.get(9).get(KEY_CONTENT));
        assertEquals("当前输入", messages.get(10).get(KEY_CONTENT));
    }

    /**
     * 测试：historySize 为 0 时，不保留历史，只保留当前输入。
     */
    @Test
    public void buildRecentMessagesShouldOnlyKeepInputWhenHistorySizeIsZero() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_USER, "历史消息")
        );
        FlowExecutionContext context = context(history, "当前输入");

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 0);

        assertEquals("historySize=0 时只保留当前输入", 1, messages.size());
        assertEquals("当前输入", messages.get(0).get(KEY_CONTENT));
    }

    // ==================== role 归一化 ====================

    /**
     * 测试：历史消息的 role 为空时，默认使用 user 角色。
     */
    @Test
    public void buildRecentMessagesShouldDefaultRoleToUserWhenRoleIsEmpty() {
        ConversationHistory history = createHistory(
                msg(null, "角色为空的消息"),
                msg("", "角色为空字符串的消息")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals(2, messages.size());
        assertEquals(Constants.LLM_ROLE_USER, messages.get(0).get(KEY_ROLE));
        assertEquals("角色为空的消息", messages.get(0).get(KEY_CONTENT));
        assertEquals(Constants.LLM_ROLE_USER, messages.get(1).get(KEY_ROLE));
        assertEquals("角色为空字符串的消息", messages.get(1).get(KEY_CONTENT));
    }

    /**
     * 测试：项目角色 {@code BOT} 归一化为 assistant。
     */
    @Test
    public void buildRecentMessagesShouldMapBotRoleToAssistant() {
        ConversationHistory history = createHistory(
                msg(Constants.MESSAGE_SOURCE_BOT, "机器人回复")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals(1, messages.size());
        assertEquals(Constants.LLM_ROLE_ASSISTANT, messages.get(0).get(KEY_ROLE));
        assertEquals("机器人回复", messages.get(0).get(KEY_CONTENT));
    }

    /**
     * 测试：项目角色 {@code USER} 归一化为 user。
     */
    @Test
    public void buildRecentMessagesShouldMapUserRoleToUser() {
        ConversationHistory history = createHistory(
                msg(Constants.MESSAGE_SOURCE_USER, "用户消息")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals(1, messages.size());
        assertEquals(Constants.LLM_ROLE_USER, messages.get(0).get(KEY_ROLE));
        assertEquals("用户消息", messages.get(0).get(KEY_CONTENT));
    }

    /**
     * 测试：大写 {@code ASSISTANT} 归一化为 assistant。
     */
    @Test
    public void buildRecentMessagesShouldMapUppercaseAssistantToAssistant() {
        ConversationHistory history = createHistory(
                msg("ASSISTANT", "大写的助手消息")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals(1, messages.size());
        assertEquals(Constants.LLM_ROLE_ASSISTANT, messages.get(0).get(KEY_ROLE));
    }

    /**
     * 测试：未知角色安全回退为 user，不抛异常。
     */
    @Test
    public void buildRecentMessagesShouldDefaultUnknownRoleToUser() {
        ConversationHistory history = createHistory(
                msg("tool", "工具返回"),
                msg("unknown_custom_role", "自定义角色消息")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals(2, messages.size());
        assertEquals(Constants.LLM_ROLE_USER, messages.get(0).get(KEY_ROLE));
        assertEquals("工具返回", messages.get(0).get(KEY_CONTENT));
        assertEquals(Constants.LLM_ROLE_USER, messages.get(1).get(KEY_ROLE));
        assertEquals("自定义角色消息", messages.get(1).get(KEY_CONTENT));
    }

    /**
     * 测试：OpenAI 标准 role 原样保留（system）。
     */
    @Test
    public void buildRecentMessagesShouldKeepOpenAISystemRoleAsIs() {
        ConversationHistory history = createHistory(
                msg(Constants.LLM_ROLE_SYSTEM, "系统提示")
        );
        FlowExecutionContext context = context(history, null);

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 10);

        assertEquals(1, messages.size());
        assertEquals(Constants.LLM_ROLE_SYSTEM, messages.get(0).get(KEY_ROLE));
    }

    // ==================== 上下文边界 ====================

    /**
     * 测试：context 为 null 时，返回空列表，不抛出空指针异常。
     */
    @Test
    public void buildRecentMessagesShouldReturnEmptyWhenContextIsNull() {
        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(null, 10);

        assertNotNull("不应返回 null", messages);
        assertTrue("context 为 null 时应返回空列表", messages.isEmpty());
    }

    /**
     * 测试：conversationHistory 为 null 时，仅包含当前输入。
     */
    @Test
    public void buildRecentMessagesShouldReturnOnlyInputWhenHistoryIsNull() {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .userInput("仅有输入")
                .build();

        List<Map<String, String>> messages = messageBuilder.buildRecentMessages(context, 5);

        assertEquals(1, messages.size());
        assertEquals("仅有输入", messages.get(0).get(KEY_CONTENT));
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建一条对话消息。
     *
     * @param role    消息角色
     * @param content 消息内容
     * @return 对话消息实例
     */
    private ConversationMessage msg(String role, String content) {
        return ConversationMessage.builder()
                .role(role)
                .content(content)
                .build();
    }

    /**
     * 创建包含指定消息列表的对话历史。
     *
     * @param msgs 消息数组
     * @return 对话历史实例
     */
    private ConversationHistory createHistory(ConversationMessage... msgs) {
        List<ConversationMessage> messageList = new ArrayList<>();
        for (ConversationMessage m : msgs) {
            messageList.add(m);
        }
        return ConversationHistory.builder()
                .messages(messageList)
                .build();
    }

    /**
     * 创建包含指定历史和用户输入的流程上下文。
     *
     * @param history   对话历史
     * @param userInput 用户输入
     * @return 流程执行上下文实例
     */
    private FlowExecutionContext context(ConversationHistory history, String userInput) {
        return FlowExecutionContext.builder()
                .conversationHistory(history)
                .userInput(userInput)
                .build();
    }
}
