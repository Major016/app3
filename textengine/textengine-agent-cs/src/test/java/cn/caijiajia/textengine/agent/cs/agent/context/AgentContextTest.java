package cn.caijiajia.textengine.agent.cs.agent.context;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AgentContext 单元测试
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
class AgentContextTest {

    @Test
    void testCreateAgentContext() {
        // Given
        String sessionId = "session_123";
        AgentLevel level = AgentLevel.L1;

        // When
        AgentContext context = new AgentContext();
        context.setSessionId(sessionId);
        context.setLevel(level);

        // Then
        assertEquals(sessionId, context.getSessionId());
        assertEquals(level, context.getLevel());
    }

    @Test
    void testMessageIdTracking() {
        // Given
        AgentContext context = new AgentContext();
        String messageId = "msg_20260306_001";

        // When
        context.setMessageId(messageId);

        // Then
        assertEquals(messageId, context.getMessageId());
    }

    @Test
    void testActiveSkillsManagement() {
        // Given
        AgentContext context = new AgentContext();
        Map<String, List<String>> activeSkills = new HashMap<>();
        activeSkills.put("退款流程", List.of("ref1", "ref2"));
        activeSkills.put("账户管理", List.of("ref3"));

        // When
        context.setActiveSkills(activeSkills);

        // Then
        assertEquals(activeSkills, context.getActiveSkills());
        assertEquals(2, context.getActiveSkills().size());
        assertTrue(context.getActiveSkills().containsKey("退款流程"));
        assertTrue(context.getActiveSkills().containsKey("账户管理"));
    }

    @Test
    void testClearActiveSkills() {
        // Given
        AgentContext context = new AgentContext();
        Map<String, List<String>> activeSkills = new HashMap<>();
        activeSkills.put("退款流程", List.of("ref1"));
        context.setActiveSkills(activeSkills);

        // When
        context.setActiveSkills(new HashMap<>());

        // Then
        assertNotNull(context.getActiveSkills());
        assertTrue(context.getActiveSkills().isEmpty());
    }

    @Test
    void testLlmTraceIdTracking() {
        // Given
        AgentContext context = new AgentContext();
        String llmTraceId = "llm_trace_uuid_001";

        // When
        context.setCurrentLlmTraceId(llmTraceId);

        // Then
        assertEquals(llmTraceId, context.getCurrentLlmTraceId());
    }

    @Test
    void testReactNumTracking() {
        // Given
        AgentContext context = new AgentContext();

        // When
        context.setCurrentReactNum(1);

        // Then
        assertEquals(Integer.valueOf(1), context.getCurrentReactNum());

        // When - 增加循环次数
        context.setCurrentReactNum(2);

        // Then
        assertEquals(Integer.valueOf(2), context.getCurrentReactNum());
    }

    @Test
    void testLevelUpgrade() {
        // Given
        AgentContext context = new AgentContext();
        context.setLevel(AgentLevel.L1);

        // When - 升级到 L2
        context.setLevel(AgentLevel.L2);

        // Then
        assertEquals(AgentLevel.L2, context.getLevel());
    }

    @Test
    void testCompleteContextSetup() {
        // Given
        AgentContext context = new AgentContext();
        Map<String, List<String>> activeSkills = new HashMap<>();
        activeSkills.put("退款流程", List.of("ref1"));

        // When - 设置完整上下文
        context.setSessionId("session_123");
        context.setLevel(AgentLevel.L1);
        context.setMessageId("msg_001");
        context.setActiveSkills(activeSkills);
        context.setCurrentLlmTraceId("llm_trace_001");
        context.setCurrentReactNum(1);

        // Then - 验证所有字段
        assertEquals("session_123", context.getSessionId());
        assertEquals(AgentLevel.L1, context.getLevel());
        assertEquals("msg_001", context.getMessageId());
        assertEquals(activeSkills, context.getActiveSkills());
        assertEquals("llm_trace_001", context.getCurrentLlmTraceId());
        assertEquals(Integer.valueOf(1), context.getCurrentReactNum());
    }

    @Test
    void testContextWithNullValues() {
        // Given
        AgentContext context = new AgentContext();

        // Then - 默认值应该为 null（除了构造函数初始化的集合）
        assertNull(context.getSessionId());
        assertNull(context.getLevel());
        assertNull(context.getMessageId());
        assertNull(context.getCurrentLlmTraceId());
        assertNull(context.getCurrentReactNum());
        assertNotNull(context.getChatMemory()); // 构造函数初始化
        assertNotNull(context.getAvailableTools()); // 构造函数初始化
        assertNotNull(context.getToolExecutionLogs()); // 构造函数初始化
        assertNotNull(context.getActiveSkills()); // 构造函数初始化为空 HashMap
    }

    @Test
    void testContextReuse() {
        // Given - 模拟上下文在多次循环中复用
        AgentContext context = new AgentContext();
        context.setSessionId("session_123");
        context.setLevel(AgentLevel.L1);

        // When - 第一次循环
        context.setMessageId("msg_001");
        context.setCurrentLlmTraceId("llm_trace_001");
        context.setCurrentReactNum(1);

        // Then
        assertEquals("msg_001", context.getMessageId());
        assertEquals("llm_trace_001", context.getCurrentLlmTraceId());
        assertEquals(Integer.valueOf(1), context.getCurrentReactNum());

        // When - 第二次循环，更新追踪信息
        context.setCurrentLlmTraceId("llm_trace_002");
        context.setCurrentReactNum(2);

        // Then - 会话信息保持不变，追踪信息更新
        assertEquals("session_123", context.getSessionId());
        assertEquals("msg_001", context.getMessageId());
        assertEquals("llm_trace_002", context.getCurrentLlmTraceId());
        assertEquals(Integer.valueOf(2), context.getCurrentReactNum());
    }

    @Test
    void testMultipleSkillsManagement() {
        // Given
        AgentContext context = new AgentContext();
        Map<String, List<String>> skills1 = new HashMap<>();
        skills1.put("skill1", List.of("ref1"));

        Map<String, List<String>> skills2 = new HashMap<>();
        skills2.put("skill2", List.of("ref2"));
        skills2.put("skill3", List.of("ref3", "ref4"));

        // When - 第一次设置
        context.setActiveSkills(skills1);

        // Then
        assertEquals(1, context.getActiveSkills().size());

        // When - 替换模式：完全替换
        context.setActiveSkills(skills2);

        // Then
        assertEquals(2, context.getActiveSkills().size());
        assertFalse(context.getActiveSkills().containsKey("skill1"));
        assertTrue(context.getActiveSkills().containsKey("skill2"));
        assertTrue(context.getActiveSkills().containsKey("skill3"));
    }
}
