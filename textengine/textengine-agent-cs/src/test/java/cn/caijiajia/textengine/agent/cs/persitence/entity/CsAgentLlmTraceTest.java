package cn.caijiajia.textengine.agent.cs.persitence.entity;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CsAgentLlmTrace 实体类测试
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
class CsAgentLlmTraceTest {

    @Test
    void testCreateLlmTrace() {
        // Given
        CsAgentLlmTrace trace = new CsAgentLlmTrace();

        // When
        trace.setId(1L);
        trace.setTraceId("llm_trace_uuid_001");
        trace.setMessageId("msg_20260306_001");
        trace.setSessionId("session123");
        trace.setReactNum(1);
        trace.setLlmModel("deepseek-v3");
        trace.setReqMsgCount(5);
        trace.setReqHasSkill(true);
        trace.setReqSkillName("退款流程");
        trace.setReqToolsCount(10);
        trace.setIsLastLoop(false);
        trace.setRespContent("我需要先查询用户的订单信息");
        trace.setRespHasTools(true);
        trace.setRespToolCount(1);
        trace.setRespToolNames("queryUserOrders");
        trace.setExecTimeMs(1200L);
        trace.setPromptTokens(500);
        trace.setCompletionTokens(150);
        trace.setTotalTokens(650);
        trace.setIsFinal(false);
        trace.setIsControl(false);
        trace.setExitType(null);
        trace.setErrorMsg(null);
        trace.setCreatedBy("SYSTEM");
        trace.setUpdatedBy("SYSTEM");
        trace.setCreatedAt(LocalDateTime.now());
        trace.setUpdatedAt(LocalDateTime.now());

        // Then
        assertEquals(1L, trace.getId().longValue());
        assertEquals("llm_trace_uuid_001", trace.getTraceId());
        assertEquals("msg_20260306_001", trace.getMessageId());
        assertEquals("session123", trace.getSessionId());
        assertEquals(1, trace.getReactNum().intValue());
        assertEquals("deepseek-v3", trace.getLlmModel());
        assertEquals(5, trace.getReqMsgCount().intValue());
        assertTrue(trace.getReqHasSkill());
        assertEquals("退款流程", trace.getReqSkillName());
        assertEquals(10, trace.getReqToolsCount().intValue());
        assertFalse(trace.getIsLastLoop());
        assertEquals("我需要先查询用户的订单信息", trace.getRespContent());
        assertTrue(trace.getRespHasTools());
        assertEquals(1, trace.getRespToolCount().intValue());
        assertEquals("queryUserOrders", trace.getRespToolNames());
        assertEquals(1200L, trace.getExecTimeMs().longValue());
        assertEquals(500, trace.getPromptTokens().intValue());
        assertEquals(150, trace.getCompletionTokens().intValue());
        assertEquals(650, trace.getTotalTokens().intValue());
        assertFalse(trace.getIsFinal());
        assertFalse(trace.getIsControl());
        assertNull(trace.getExitType());
        assertNull(trace.getErrorMsg());
        assertEquals("SYSTEM", trace.getCreatedBy());
        assertEquals("SYSTEM", trace.getUpdatedBy());
        assertNotNull(trace.getCreatedAt());
        assertNotNull(trace.getUpdatedAt());
    }

    @Test
    void testLlmTraceWithToolCall() {
        // Given - LLM 调用了工具
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_uuid_002")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(3)
                .reqHasSkill(false)
                .reqToolsCount(5)
                .isLastLoop(false)
                .respContent("让我查询一下订单信息")
                .respHasTools(true)
                .respToolCount(1)
                .respToolNames("queryUserOrders")
                .execTimeMs(1000L)
                .isFinal(false)
                .isControl(false)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then
        assertTrue(trace.getRespHasTools());
        assertEquals(1, trace.getRespToolCount().intValue());
        assertFalse(trace.getIsFinal());
        assertFalse(trace.getIsControl());
    }

    @Test
    void testLlmTraceFinalAnswer() {
        // Given - LLM 返回最终答案
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_uuid_003")
                .sessionId("session123")
                .reactNum(2)
                .llmModel("deepseek-v3")
                .reqMsgCount(7)
                .reqHasSkill(true)
                .reqSkillName("退款流程")
                .reqToolsCount(5)
                .isLastLoop(true)
                .respContent("您好，我看到您有一笔订单可以退款...")
                .respHasTools(false)
                .respToolCount(0)
                .respToolNames(null)
                .execTimeMs(800L)
                .isFinal(true)
                .isControl(false)
                .exitType("final_answer")
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then
        assertFalse(trace.getRespHasTools());
        assertEquals(0, trace.getRespToolCount().intValue());
        assertTrue(trace.getIsFinal());
        assertEquals("final_answer", trace.getExitType());
        assertTrue(trace.getIsLastLoop());
    }

    @Test
    void testLlmTraceWithControlTool() {
        // Given - LLM 调用了控制流工具
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_uuid_004")
                .sessionId("session123")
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
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then
        assertTrue(trace.getRespHasTools());
        assertTrue(trace.getIsControl());
        assertEquals("upgrade", trace.getExitType());
        assertEquals("escalateToL2", trace.getRespToolNames());
    }

    @Test
    void testLlmTraceWithError() {
        // Given - LLM 调用失败
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_uuid_005")
                .sessionId("session123")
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
                .isControl(false)
                .errorMsg("LLM API 调用超时")
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then
        assertNull(trace.getRespContent());
        assertFalse(trace.getRespHasTools());
        assertNotNull(trace.getErrorMsg());
        assertEquals("LLM API 调用超时", trace.getErrorMsg());
    }

    @Test
    void testLlmTracePerformanceMetrics() {
        // Given - 测试性能指标
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_uuid_006")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .reqMsgCount(5)
                .reqToolsCount(10)
                .execTimeMs(1500L)
                .promptTokens(800)
                .completionTokens(200)
                .totalTokens(1000)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then
        assertEquals(1500L, trace.getExecTimeMs().longValue());
        assertEquals(800, trace.getPromptTokens().intValue());
        assertEquals(200, trace.getCompletionTokens().intValue());
        assertEquals(1000, trace.getTotalTokens().intValue());
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        CsAgentLlmTrace trace1 = CsAgentLlmTrace.builder()
                .id(1L)
                .traceId("llm_trace_001")
                .messageId("msg_001")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .createdAt(now)
                .build();

        CsAgentLlmTrace trace2 = CsAgentLlmTrace.builder()
                .id(1L)
                .traceId("llm_trace_001")
                .messageId("msg_001")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .createdAt(now)
                .build();

        // Then
        assertEquals(trace1, trace2);
        assertEquals(trace1.hashCode(), trace2.hashCode());
    }

    @Test
    void testToString() {
        // Given
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .id(1L)
                .traceId("llm_trace_001")
                .messageId("msg_001")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .build();

        // When
        String toString = trace.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("llm_trace_001"));
        assertTrue(toString.contains("deepseek-v3"));
    }

    // ========== 缓存 Token 字段测试 ==========

    @Test
    void testCachedTokensFields() {
        // Given - 通过 setter
        CsAgentLlmTrace trace = new CsAgentLlmTrace();
        trace.setCachedTokens(1024);
        trace.setCacheCreationTokens(2048);

        // Then
        assertEquals(Integer.valueOf(1024), trace.getCachedTokens());
        assertEquals(Integer.valueOf(2048), trace.getCacheCreationTokens());
    }

    @Test
    void testCachedTokensInBuilder() {
        // Given - 通过 builder
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_cache_001")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("qwen-plus")
                .reqMsgCount(3)
                .execTimeMs(1000L)
                .promptTokens(800)
                .completionTokens(200)
                .totalTokens(1000)
                .cachedTokens(512)
                .cacheCreationTokens(256)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then
        assertEquals(Integer.valueOf(512), trace.getCachedTokens());
        assertEquals(Integer.valueOf(256), trace.getCacheCreationTokens());
        assertEquals(Integer.valueOf(800), trace.getPromptTokens());
        assertEquals(Integer.valueOf(1000), trace.getTotalTokens());
    }

    @Test
    void testCachedTokensNullByDefault() {
        // Given
        CsAgentLlmTrace trace = CsAgentLlmTrace.builder()
                .traceId("llm_trace_null_cache")
                .sessionId("session123")
                .reactNum(1)
                .llmModel("deepseek-v3")
                .execTimeMs(500L)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // Then - 未设置时应为 null
        assertNull(trace.getCachedTokens());
        assertNull(trace.getCacheCreationTokens());
    }
}
