package cn.caijiajia.textengine.agent.cs.persitence.entity;

import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CsAgentMessage 实体类测试
 */
class CsAgentMessageTest {

    @Test
    void testCreateCsAgentMessage() {
        // Given
        CsAgentMessage message = new CsAgentMessage();

        // When
        message.setId(1L);
        message.setMessageId("msg_20260305_001");
        message.setSessionId("session123");
        message.setUserId("user001");
        message.setLevel("L1");
        message.setSkillName("退款流程");
        message.setUserMessage("我想退款");
        message.setAiResponse("好的，请问您的订单号是多少？");
        message.setExecTimeMs(1500L);
        message.setContext("{\"client_version\":\"iOS-3.2.1\",\"llm_model\":\"gpt-4\"}");
        message.setCreatedBy("SYS");
        message.setUpdatedBy("SYS");
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        // Then
        assertEquals(1L, message.getId().longValue());
        assertEquals("msg_20260305_001", message.getMessageId());
        assertEquals("session123", message.getSessionId());
        assertEquals("user001", message.getUserId());
        assertEquals("L1", message.getLevel());
        assertEquals("退款流程", message.getSkillName());
        assertEquals("我想退款", message.getUserMessage());
        assertEquals("好的，请问您的订单号是多少？", message.getAiResponse());
        assertEquals(1500L, message.getExecTimeMs().longValue());
        assertEquals("{\"client_version\":\"iOS-3.2.1\",\"llm_model\":\"gpt-4\"}", message.getContext());
        assertEquals("SYS", message.getCreatedBy());
        assertEquals("SYS", message.getUpdatedBy());
        assertNotNull(message.getCreatedAt());
        assertNotNull(message.getUpdatedAt());
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        CsAgentMessage message1 = new CsAgentMessage();
        message1.setId(1L);
        message1.setMessageId("msg_001");
        message1.setSessionId("session123");

        CsAgentMessage message2 = new CsAgentMessage();
        message2.setId(1L);
        message2.setMessageId("msg_001");
        message2.setSessionId("session123");

        // Then
        assertEquals(message1, message2);
        assertEquals(message1.hashCode(), message2.hashCode());
    }

    @Test
    void testToString() {
        // Given
        CsAgentMessage message = new CsAgentMessage();
        message.setId(1L);
        message.setMessageId("msg_001");
        message.setSessionId("session123");

        // When
        String toString = message.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("session123"));
    }

    @Test
    void testContextField() {
        // Given
        CsAgentMessage message = new CsAgentMessage();

        // When - 测试客户端信息
        String clientContext = "{\"client_version\":\"iOS-3.2.1\",\"device_id\":\"xxx\",\"os\":\"iOS 15.0\"}";
        message.setContext(clientContext);

        // Then
        assertEquals(clientContext, message.getContext());

        // When - 测试 LLM 参数
        String llmContext = "{\"llm_model\":\"gpt-4\",\"temperature\":0.7,\"max_tokens\":1000}";
        message.setContext(llmContext);

        // Then
        assertEquals(llmContext, message.getContext());

        // When - 测试实验标识
        String experimentContext = "{\"experiment\":\"A\",\"feature_flag\":\"new_refund_flow\"}";
        message.setContext(experimentContext);

        // Then
        assertEquals(experimentContext, message.getContext());

        // When - context 可以为空
        message.setContext(null);

        // Then
        assertNull(message.getContext());
    }
}
