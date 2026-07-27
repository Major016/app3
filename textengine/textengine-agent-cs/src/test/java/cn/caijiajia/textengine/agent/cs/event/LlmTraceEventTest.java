package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LlmTraceEvent 单元测试
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
class LlmTraceEventTest {

    @Test
    void testCreateLlmTraceEvent() {
        // Given
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_001")
                .messageId("msg_001")
                .sessionId("session_123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(5)
                .reqHasSkill(false)
                .reqToolsCount(10)
                .isLastLoop(false)
                .respContent("我需要查询您的订单信息")
                .respHasTools(true)
                .respToolCount(1)
                .respToolNames("queryUserOrders")
                .execTimeMs(1200L)
                .isFinal(false)
                .isControl(false)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        Object source = this;

        // When
        LlmTraceEvent event = new LlmTraceEvent(source, llmTrace);

        // Then
        assertNotNull(event);
        assertEquals(source, event.getSource());
        assertEquals(llmTrace, event.getLlmTrace());
        assertEquals("llm_trace_001", event.getLlmTrace().getTraceId());
        assertEquals("deepseek-v3", event.getLlmTrace().getLlmModel());
    }

    @Test
    void testLlmTraceEventWithFinalAnswer() {
        // Given
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_002")
                .messageId("msg_002")
                .sessionId("session_123")
                .reactNum(2)
                .llmModel("deepseek-v3")
                .reqMsgCount(7)
                .reqHasSkill(true)
                .reqSkillName("退款流程")
                .reqToolsCount(5)
                .isLastLoop(true)
                .respContent("您的退款申请已提交，预计3-5个工作日到账。")
                .respHasTools(false)
                .respToolCount(0)
                .execTimeMs(800L)
                .promptTokens(500)
                .completionTokens(150)
                .totalTokens(650)
                .cachedTokens(300)
                .cacheCreationTokens(null)
                .isFinal(true)
                .isControl(false)
                .exitType("final_answer")
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);

        // Then
        assertNotNull(event);
        CsAgentLlmTrace eventTrace = event.getLlmTrace();
        assertTrue(eventTrace.getIsLastLoop());
        assertFalse(eventTrace.getRespHasTools());
        assertTrue(eventTrace.getIsFinal());
        assertEquals("final_answer", eventTrace.getExitType());
        assertEquals(Integer.valueOf(650), eventTrace.getTotalTokens());
        assertEquals(Integer.valueOf(300), eventTrace.getCachedTokens());
        assertNull(eventTrace.getCacheCreationTokens());
    }

    @Test
    void testLlmTraceEventWithControlTool() {
        // Given
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_003")
                .messageId("msg_003")
                .sessionId("session_123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(3)
                .reqHasSkill(false)
                .reqToolsCount(5)
                .isLastLoop(true)
                .respContent("这个问题需要升级处理")
                .respHasTools(true)
                .respToolCount(1)
                .respToolNames("escalateToL2")
                .execTimeMs(600L)
                .isFinal(false)
                .isControl(true)
                .exitType("upgrade")
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);

        // Then
        assertNotNull(event);
        CsAgentLlmTrace eventTrace = event.getLlmTrace();
        assertTrue(eventTrace.getRespHasTools());
        assertTrue(eventTrace.getIsControl());
        assertEquals("upgrade", eventTrace.getExitType());
        assertEquals("escalateToL2", eventTrace.getRespToolNames());
    }

    @Test
    void testLlmTraceEventWithError() {
        // Given
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_004")
                .messageId("msg_004")
                .sessionId("session_123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(3)
                .reqHasSkill(false)
                .reqToolsCount(5)
                .isLastLoop(false)
                .respContent(null)
                .respHasTools(false)
                .respToolCount(0)
                .execTimeMs(0L)
                .isFinal(false)
                .isFinal(false)
                .isControl(false)
                .errorMsg("LLM API 调用超时")
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);

        // Then
        assertNotNull(event);
        CsAgentLlmTrace eventTrace = event.getLlmTrace();
        assertNull(eventTrace.getRespContent());
        assertFalse(eventTrace.getRespHasTools());
        assertNotNull(eventTrace.getErrorMsg());
        assertEquals("LLM API 调用超时", eventTrace.getErrorMsg());
    }

    @Test
    void testLlmTraceEventWithNullTrace() {
        // Given
        Object source = this;

        // When
        LlmTraceEvent event = new LlmTraceEvent(source, null);

        // Then
        assertNotNull(event);
        assertEquals(source, event.getSource());
        assertNull(event.getLlmTrace());
    }

    @Test
    void testLlmTraceEventTimestamp() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_001")
                .sessionId("session_123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .createdAt(now)
                .build();

        // When
        LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);

        // Then
        assertTrue(event.getTimestamp() > 0);
        assertNotNull(event.getLlmTrace());
        assertEquals(now, event.getLlmTrace().getCreatedAt());
    }

    @Test
    void testLlmTraceEventWithCompleteTrace() {
        // Given
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .id(1L)
                .traceId("llm_trace_uuid_001")
                .messageId("msg_20260306_001")
                .sessionId("session_123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(5)
                .reqHasSkill(true)
                .reqSkillName("退款流程")
                .reqToolsCount(10)
                .isLastLoop(false)
                .respContent("我需要先查询用户的订单信息")
                .respHasTools(true)
                .respToolCount(1)
                .respToolNames("queryUserOrders")
                .execTimeMs(1200L)
                .promptTokens(500)
                .completionTokens(150)
                .totalTokens(650)
                .cachedTokens(0)
                .cacheCreationTokens(null)
                .isFinal(false)
                .isControl(false)
                .exitType(null)
                .errorMsg(null)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);

        // Then
        assertNotNull(event);
        CsAgentLlmTrace eventTrace = event.getLlmTrace();
        assertEquals(1L, eventTrace.getId().longValue());
        assertEquals("llm_trace_uuid_001", eventTrace.getTraceId());
        assertEquals("msg_20260306_001", eventTrace.getMessageId());
        assertEquals("session_123", eventTrace.getSessionId());
        assertEquals(1, eventTrace.getReactNum().intValue());
        assertEquals("deepseek-v3", eventTrace.getLlmModel());
        assertEquals(5, eventTrace.getReqMsgCount().intValue());
        assertTrue(eventTrace.getReqHasSkill());
        assertEquals("退款流程", eventTrace.getReqSkillName());
        assertEquals(10, eventTrace.getReqToolsCount().intValue());
        assertFalse(eventTrace.getIsLastLoop());
        assertEquals("我需要先查询用户的订单信息", eventTrace.getRespContent());
        assertTrue(eventTrace.getRespHasTools());
        assertEquals(1, eventTrace.getRespToolCount().intValue());
        assertEquals("queryUserOrders", eventTrace.getRespToolNames());
        assertEquals(1200L, eventTrace.getExecTimeMs().longValue());
        assertEquals(500, eventTrace.getPromptTokens().intValue());
        assertEquals(150, eventTrace.getCompletionTokens().intValue());
        assertEquals(650, eventTrace.getTotalTokens().intValue());
        assertFalse(eventTrace.getIsFinal());
        assertFalse(eventTrace.getIsControl());
    }

    @Test
    void testLlmTraceEventWithSkill() {
        // Given
        CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_005")
                .messageId("msg_005")
                .sessionId("session_123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(3)
                .reqHasSkill(true)
                .reqSkillName("账户管理")
                .reqToolsCount(8)
                .isLastLoop(false)
                .respContent("让我查询您的账户信息")
                .respHasTools(true)
                .respToolCount(1)
                .respToolNames("queryUserAccount")
                .execTimeMs(1000L)
                .isFinal(false)
                .isControl(false)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent event = new LlmTraceEvent(this, llmTrace);

        // Then
        assertNotNull(event);
        CsAgentLlmTrace eventTrace = event.getLlmTrace();
        assertTrue(eventTrace.getReqHasSkill());
        assertEquals("账户管理", eventTrace.getReqSkillName());
        assertEquals(Integer.valueOf(8), eventTrace.getReqToolsCount());
    }

    @Test
    void testLlmTraceEventWithCacheTokens() {
        // Given - 首次请求，创建缓存
        CsAgentLlmTrace firstCall = CsAgentLlmTrace.builder()
                .traceId("llm_trace_cache_001")
                .sessionId("session_cache")
                .reactNum(1)
                .llmModel("pub_qwen3.5-plus_bailian")
                .reqMsgCount(3)
                .execTimeMs(2000L)
                .promptTokens(5000)
                .completionTokens(200)
                .totalTokens(5200)
                .cachedTokens(0)
                .cacheCreationTokens(4800)
                .isFinal(false)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent firstEvent = new LlmTraceEvent(this, firstCall);

        // Then - 首次请求应有 cacheCreation，无 cached
        CsAgentLlmTrace firstTrace = firstEvent.getLlmTrace();
        assertEquals(Integer.valueOf(0), firstTrace.getCachedTokens());
        assertEquals(Integer.valueOf(4800), firstTrace.getCacheCreationTokens());

        // Given - 后续请求，命中缓存
        CsAgentLlmTrace secondCall = CsAgentLlmTrace.builder()
                .traceId("llm_trace_cache_002")
                .sessionId("session_cache")
                .reactNum(2)
                .llmModel("pub_qwen3.5-plus_bailian")
                .reqMsgCount(5)
                .execTimeMs(800L)
                .promptTokens(5200)
                .completionTokens(180)
                .totalTokens(5380)
                .cachedTokens(4800)
                .cacheCreationTokens(null)
                .isFinal(true)
                .exitType("final_answer")
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        LlmTraceEvent secondEvent = new LlmTraceEvent(this, secondCall);

        // Then - 后续请求应有 cached，无 cacheCreation
        CsAgentLlmTrace secondTrace = secondEvent.getLlmTrace();
        assertEquals(Integer.valueOf(4800), secondTrace.getCachedTokens());
        assertNull(secondTrace.getCacheCreationTokens());
    }
}
