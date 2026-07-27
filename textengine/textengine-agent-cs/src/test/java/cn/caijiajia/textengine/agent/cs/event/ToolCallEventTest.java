package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ToolCallEvent 单元测试
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
class ToolCallEventTest {

    @Test
    void testCreateToolCallEvent() {
        // Given
        CsAgentToolCall toolCall = CsAgentToolCall.builder()
                .traceId("trace_001")
                .llmTraceId("llm_trace_001")
                .sessionId("session_123")
                .toolName("queryUserOrders")
                .toolType("business")
                .reqArgs("{\"userId\":\"user_456\"}")
                .respResult("{\"orders\":[{\"orderId\":\"order_001\"}]}")
                .success(true)
                .execTimeMs(150L)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        Object source = this;

        // When
        ToolCallEvent event = new ToolCallEvent(source, toolCall);

        // Then
        assertNotNull(event);
        assertEquals(source, event.getSource());
        assertEquals(toolCall, event.getToolCall());
        assertEquals("trace_001", event.getToolCall().getTraceId());
        assertEquals("queryUserOrders", event.getToolCall().getToolName());
    }

    @Test
    void testToolCallEventWithFailedTool() {
        // Given
        CsAgentToolCall toolCall = CsAgentToolCall.builder()
                .traceId("trace_002")
                .llmTraceId("llm_trace_002")
                .sessionId("session_123")
                .toolName("queryUserOrders")
                .toolType("business")
                .reqArgs("{\"userId\":\"user_456\"}")
                .success(false)
                .errorCode("TIMEOUT")
                .errorMsg("Connection timeout")
                .execTimeMs(5000L)
                .retryCount(3)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        ToolCallEvent event = new ToolCallEvent(this, toolCall);

        // Then
        assertNotNull(event);
        CsAgentToolCall eventToolCall = event.getToolCall();
        assertFalse(eventToolCall.getSuccess());
        assertEquals("TIMEOUT", eventToolCall.getErrorCode());
        assertEquals("Connection timeout", eventToolCall.getErrorMsg());
        assertEquals(Integer.valueOf(3), eventToolCall.getRetryCount());
        assertEquals(Long.valueOf(5000L), eventToolCall.getExecTimeMs());
    }

    @Test
    void testToolCallEventWithControlTool() {
        // Given
        CsAgentToolCall toolCall = CsAgentToolCall.builder()
                .traceId("trace_003")
                .llmTraceId("llm_trace_003")
                .sessionId("session_123")
                .toolName("escalateToL2")
                .toolType("control")
                .reqArgs("{\"reason\":\"问题复杂\",\"summary\":\"需要专家处理\"}")
                .respResult("CONTROL_FLOW_SIGNAL:ESCALATE_TO_L2")
                .success(true)
                .execTimeMs(10L)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        // When
        ToolCallEvent event = new ToolCallEvent(this, toolCall);

        // Then
        assertNotNull(event);
        CsAgentToolCall eventToolCall = event.getToolCall();
        assertEquals("escalateToL2", eventToolCall.getToolName());
        assertEquals("control", eventToolCall.getToolType());
        assertTrue(eventToolCall.getSuccess());
    }

    @Test
    void testToolCallEventWithNullToolCall() {
        // Given
        Object source = this;

        // When
        ToolCallEvent event = new ToolCallEvent(source, null);

        // Then
        assertNotNull(event);
        assertEquals(source, event.getSource());
        assertNull(event.getToolCall());
    }

    @Test
    void testToolCallEventTimestamp() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        CsAgentToolCall toolCall = CsAgentToolCall.builder()
                .traceId("trace_001")
                .sessionId("session_123")
                .toolName("queryUserOrders")
                .createdAt(now)
                .build();

        // When
        ToolCallEvent event = new ToolCallEvent(this, toolCall);

        // Then
        assertTrue(event.getTimestamp() > 0);
        assertNotNull(event.getToolCall());
        assertEquals(now, event.getToolCall().getCreatedAt());
    }

    @Test
    void testToolCallEventWithCompleteToolCall() {
        // Given
        CsAgentToolCall toolCall = CsAgentToolCall.builder()
                .id(1L)
                .traceId("trace_20260306_001")
                .llmTraceId("llm_trace_uuid_001")
                .messageId("msg_20260306_001")
                .sessionId("session_123")
                .reactNum(1)
                .toolName("queryUserOrders")
                .toolType("business")
                .reqArgs("{\"userId\":\"user_456\",\"status\":\"pending\"}")
                .respResult("{\"orders\":[{\"orderId\":\"order_001\",\"status\":\"pending\"}]}")
                .success(true)
                .errorCode(null)
                .errorMsg(null)
                .execTimeMs(150L)
                .retryCount(0)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // When
        ToolCallEvent event = new ToolCallEvent(this, toolCall);

        // Then
        assertNotNull(event);
        CsAgentToolCall eventToolCall = event.getToolCall();
        assertEquals(1L, eventToolCall.getId().longValue());
        assertEquals("trace_20260306_001", eventToolCall.getTraceId());
        assertEquals("llm_trace_uuid_001", eventToolCall.getLlmTraceId());
        assertEquals("msg_20260306_001", eventToolCall.getMessageId());
        assertEquals("session_123", eventToolCall.getSessionId());
        assertEquals(1, eventToolCall.getReactNum().intValue());
        assertEquals("queryUserOrders", eventToolCall.getToolName());
        assertEquals("business", eventToolCall.getToolType());
        assertTrue(eventToolCall.getSuccess());
        assertEquals(150L, eventToolCall.getExecTimeMs().longValue());
        assertEquals(0, eventToolCall.getRetryCount().intValue());
    }
}
