package cn.caijiajia.textengine.agent.cs.agent.llm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LlmProvider 单元测试
 *
 * @author zhangshixi + claude
 * @since 2026-03-16
 */
class LlmProviderTest {

    @Test
    void testFromModelName_Qwen() {
        assertEquals(LlmProvider.QWEN, LlmProvider.fromModelName("pub_qwen3.5-plus_bailian"));
        assertEquals(LlmProvider.QWEN, LlmProvider.fromModelName("qwen-turbo"));
        assertEquals(LlmProvider.QWEN, LlmProvider.fromModelName("QWEN-MAX"));
    }

    @Test
    void testFromModelName_DeepSeek() {
        assertEquals(LlmProvider.DEEPSEEK, LlmProvider.fromModelName("deepseek-v3"));
        assertEquals(LlmProvider.DEEPSEEK, LlmProvider.fromModelName("pub_deepseek-chat_bailian"));
        assertEquals(LlmProvider.DEEPSEEK, LlmProvider.fromModelName("DEEPSEEK-R1"));
    }

    @Test
    void testFromModelName_Doubao() {
        assertEquals(LlmProvider.DOUBAO, LlmProvider.fromModelName("doubao-pro"));
        assertEquals(LlmProvider.DOUBAO, LlmProvider.fromModelName("pub_doubao-1.5-pro_huoshan"));
    }

    @Test
    void testFromModelName_Unknown() {
        assertEquals(LlmProvider.UNKNOWN, LlmProvider.fromModelName("gpt-4"));
        assertEquals(LlmProvider.UNKNOWN, LlmProvider.fromModelName("claude-3-opus"));
        assertEquals(LlmProvider.UNKNOWN, LlmProvider.fromModelName("unknown-model"));
    }

    @Test
    void testFromModelName_NullOrEmpty() {
        assertEquals(LlmProvider.UNKNOWN, LlmProvider.fromModelName(null));
        assertEquals(LlmProvider.UNKNOWN, LlmProvider.fromModelName(""));
    }

    @Test
    void testEnumValues() {
        LlmProvider[] values = LlmProvider.values();
        assertEquals(4, values.length);
    }

    @Test
    void testGetters() {
        assertEquals("qwen", LlmProvider.QWEN.getKeyword());
        assertEquals("阿里云千问", LlmProvider.QWEN.getDescription());

        assertEquals("deepseek", LlmProvider.DEEPSEEK.getKeyword());
        assertEquals("深度求索", LlmProvider.DEEPSEEK.getDescription());

        assertEquals("doubao", LlmProvider.DOUBAO.getKeyword());
        assertEquals("字节火山", LlmProvider.DOUBAO.getDescription());

        assertNull(LlmProvider.UNKNOWN.getKeyword());
        assertEquals("未知", LlmProvider.UNKNOWN.getDescription());
    }
}
