package cn.caijiajia.textengine.agent.cs.persitence.entity;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CsAgentToolCall 实体类测试
 */
class CsAgentToolCallTest {

    @Test
    void testCreateCsAgentToolCall() {
        // Given
        CsAgentToolCall toolCall = new CsAgentToolCall();

        // When
        toolCall.setId(1L);
        toolCall.setTraceId("trace_20260306_session123_001");
        toolCall.setLlmTraceId("llm_trace_uuid_001");
        toolCall.setMessageId("msg_20260306_001");
        toolCall.setSessionId("session123");
        toolCall.setReactNum(1);
        toolCall.setToolName("queryUser");
        toolCall.setToolType("business");
        toolCall.setReqArgs("{\"userId\":\"user001\"}");
        toolCall.setRespResult("{\"orderId\":\"order123\"}");
        toolCall.setSuccess(true);
        toolCall.setErrorCode(null);
        toolCall.setErrorMsg(null);
        toolCall.setExecTimeMs(150L);
        toolCall.setRetryCount(0);
        toolCall.setCreatedBy("SYS");
        toolCall.setUpdatedBy("SYS");
        toolCall.setCreatedAt(LocalDateTime.now());
        toolCall.setUpdatedAt(LocalDateTime.now());

        // Then
        assertEquals(1L, toolCall.getId().longValue());
        assertEquals("trace_20260306_session123_001", toolCall.getTraceId());
        assertEquals("llm_trace_uuid_001", toolCall.getLlmTraceId());
        assertEquals("msg_20260306_001", toolCall.getMessageId());
        assertEquals("session123", toolCall.getSessionId());
        assertEquals(1, toolCall.getReactNum().intValue());
        assertEquals("queryUser", toolCall.getToolName());
        assertEquals("business", toolCall.getToolType());
        assertEquals("{\"userId\":\"user001\"}", toolCall.getReqArgs());
        assertEquals("{\"orderId\":\"order123\"}", toolCall.getRespResult());
        assertTrue(toolCall.getSuccess());
        assertNull(toolCall.getErrorCode());
        assertNull(toolCall.getErrorMsg());
        assertEquals(150L, toolCall.getExecTimeMs().longValue());
        assertEquals(0, toolCall.getRetryCount().intValue());
        assertEquals("SYS", toolCall.getCreatedBy());
        assertEquals("SYS", toolCall.getUpdatedBy());
        assertNotNull(toolCall.getCreatedAt());
        assertNotNull(toolCall.getUpdatedAt());
    }

    @Test
    void testCreateFailedCsAgentToolCall() {
        // Given
        CsAgentToolCall toolCall = new CsAgentToolCall();

        // When
        toolCall.setSuccess(false);
        toolCall.setErrorCode("TIMEOUT");
        toolCall.setErrorMsg("Connection timeout");
        toolCall.setRetryCount(3);

        // Then
        assertFalse(toolCall.getSuccess());
        assertEquals("TIMEOUT", toolCall.getErrorCode());
        assertEquals("Connection timeout", toolCall.getErrorMsg());
        assertEquals(3, toolCall.getRetryCount().intValue());
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        CsAgentToolCall toolCall1 = new CsAgentToolCall();
        toolCall1.setId(1L);
        toolCall1.setTraceId("trace_001");
        toolCall1.setSessionId("session123");

        CsAgentToolCall toolCall2 = new CsAgentToolCall();
        toolCall2.setId(1L);
        toolCall2.setTraceId("trace_001");
        toolCall2.setSessionId("session123");

        // Then
        assertEquals(toolCall1, toolCall2);
        assertEquals(toolCall1.hashCode(), toolCall2.hashCode());
    }
}
