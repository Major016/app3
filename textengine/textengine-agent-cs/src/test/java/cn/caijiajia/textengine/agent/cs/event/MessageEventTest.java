package cn.caijiajia.textengine.agent.cs.event;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MessageEvent 单元测试
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
class MessageEventTest {

    @Test
    void testCreateMessageEvent() {
        // Given
        CsAgentMessage message = CsAgentMessage.builder()
                .messageId("msg_001")
                .sessionId("session_123")
                .userId("user_456")
                .userMessage("我想退款")
                .aiResponse("好的，我来帮您处理退款")
                .level("L1")
                .execTimeMs(1200L)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        Object source = this;

        // When
        MessageEvent event = new MessageEvent(source, message);

        // Then
        assertNotNull(event);
        assertEquals(source, event.getSource());
        assertEquals(message, event.getMessage());
        assertEquals("msg_001", event.getMessage().getMessageId());
        assertEquals("session_123", event.getMessage().getSessionId());
        assertEquals(1200L, event.getMessage().getExecTimeMs().longValue());
    }

    @Test
    void testMessageEventWithNullMessage() {
        // Given
        Object source = this;

        // When
        MessageEvent event = new MessageEvent(source, null);

        // Then
        assertNotNull(event);
        assertEquals(source, event.getSource());
        assertNull(event.getMessage());
    }

    @Test
    void testMessageEventTimestamp() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        CsAgentMessage message = CsAgentMessage.builder()
                .messageId("msg_001")
                .sessionId("session_123")
                .createdAt(now)
                .build();

        // When
        MessageEvent event = new MessageEvent(this, message);

        // Then
        assertTrue(event.getTimestamp() > 0);
        assertNotNull(event.getMessage());
        assertEquals(now, event.getMessage().getCreatedAt());
    }

    @Test
    void testMessageEventWithCompleteMessage() {
        // Given
        CsAgentMessage message = CsAgentMessage.builder()
                .id(1L)
                .messageId("msg_20260306_001")
                .sessionId("session_123")
                .userId("user_456")
                .userMessage("我的订单什么时候能到？")
                .aiResponse("您的订单预计明天送达，请耐心等待。")
                .level("L1")
                .skillName("订单查询")
                .execTimeMs(1800L)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // When
        MessageEvent event = new MessageEvent(this, message);

        // Then
        assertNotNull(event);
        CsAgentMessage eventMessage = event.getMessage();
        assertEquals(Long.valueOf(1L), eventMessage.getId());
        assertEquals("msg_20260306_001", eventMessage.getMessageId());
        assertEquals("session_123", eventMessage.getSessionId());
        assertEquals("user_456", eventMessage.getUserId());
        assertEquals("我的订单什么时候能到？", eventMessage.getUserMessage());
        assertEquals("您的订单预计明天送达，请耐心等待。", eventMessage.getAiResponse());
        assertEquals("L1", eventMessage.getLevel());
        assertEquals("订单查询", eventMessage.getSkillName());
        assertEquals(1800L, eventMessage.getExecTimeMs().longValue());
    }
}
