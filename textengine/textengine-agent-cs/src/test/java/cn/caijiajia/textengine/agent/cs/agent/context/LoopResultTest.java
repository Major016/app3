package cn.caijiajia.textengine.agent.cs.agent.context;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LoopResult 单元测试
 *
 * @author zhangshixi + claude
 * @date 2026-03-06
 */
class LoopResultTest {

    @Test
    void testFinalAnswer() {
        // Given
        String answer = "您的退款申请已提交，预计3-5个工作日到账。";

        // When
        LoopResult result = LoopResult.finalAnswer(answer);

        // Then
        assertTrue(result.isShouldExit());
        assertEquals(LoopResult.ExitType.FINAL_ANSWER, result.getExitType());
        assertEquals(answer, result.getAnswer());
        assertNull(result.getReason());
        assertNull(result.getSummary());
    }

    @Test
    void testUpgrade() {
        // Given
        String reason = "问题复杂度超出 L1 能力范围";
        String summary = "用户咨询复杂的账户安全问题，需要 L2 专家处理";

        // When
        LoopResult result = LoopResult.upgrade(reason, summary, null);

        // Then
        assertTrue(result.isShouldExit(), "升级后应该退出当前循环");
        assertEquals(LoopResult.ExitType.UPGRADE_TO_L2, result.getExitType());
        assertEquals(reason, result.getReason());
        assertEquals(summary, result.getSummary());
        assertNull(result.getAnswer());
    }

    @Test
    void testUpgradeWithAiAnswer() {
        // Given
        String reason = "问题复杂度超出 L1 能力范围";
        String summary = "用户咨询复杂的账户安全问题";
        String aiAnswer = "您的问题比较复杂，我已为您转接专属客服，请稍等...";

        // When
        LoopResult result = LoopResult.upgrade(reason, summary, aiAnswer);

        // Then
        assertTrue(result.isShouldExit());
        assertEquals(LoopResult.ExitType.UPGRADE_TO_L2, result.getExitType());
        assertEquals(aiAnswer, result.getAnswer());
    }

    @Test
    void testToHuman() {
        // Given
        String reason = "用户明确要求人工客服";

        // When
        LoopResult result = LoopResult.toHuman(reason, null);

        // Then
        assertTrue(result.isShouldExit());
        assertEquals(LoopResult.ExitType.TO_HUMAN, result.getExitType());
        assertEquals(reason, result.getReason());
        assertNull(result.getAnswer());
        assertNull(result.getSummary());
    }

    @Test
    void testOutOfScope() {
        // Given
        String reason = "用户咨询的问题与业务无关";

        // When
        LoopResult result = LoopResult.outOfScope(reason, null);

        // Then
        assertTrue(result.isShouldExit());
        assertEquals(LoopResult.ExitType.OUT_OF_SCOPE, result.getExitType());
        assertEquals(reason, result.getReason());
        assertNull(result.getAnswer());
        assertNull(result.getSummary());
    }

    @Test
    void testContinueLoop() {
        // When
        LoopResult result = LoopResult.continueLoop();

        // Then
        assertFalse(result.isShouldExit());
        assertEquals(LoopResult.ExitType.CONTINUE, result.getExitType());
        assertNull(result.getAnswer());
        assertNull(result.getReason());
        assertNull(result.getSummary());
    }

    @Test
    void testExitTypeEnum() {
        // 验证所有退出类型枚举值
        assertEquals(5, LoopResult.ExitType.values().length);

        assertNotNull(LoopResult.ExitType.FINAL_ANSWER);
        assertNotNull(LoopResult.ExitType.UPGRADE_TO_L2);
        assertNotNull(LoopResult.ExitType.TO_HUMAN);
        assertNotNull(LoopResult.ExitType.OUT_OF_SCOPE);
        assertNotNull(LoopResult.ExitType.CONTINUE);
    }

    @Test
    void testSettersAndGetters() {
        // Given
        LoopResult result = new LoopResult();

        // When
        result.setShouldExit(true);
        result.setExitType(LoopResult.ExitType.FINAL_ANSWER);
        result.setAnswer("测试答案");
        result.setReason("测试原因");
        result.setSummary("测试摘要");

        // Then
        assertTrue(result.isShouldExit());
        assertEquals(LoopResult.ExitType.FINAL_ANSWER, result.getExitType());
        assertEquals("测试答案", result.getAnswer());
        assertEquals("测试原因", result.getReason());
        assertEquals("测试摘要", result.getSummary());
    }

    @Test
    void testFinalAnswerWithEmptyString() {
        // Given
        String answer = "";

        // When
        LoopResult result = LoopResult.finalAnswer(answer);

        // Then
        assertTrue(result.isShouldExit());
        assertEquals(LoopResult.ExitType.FINAL_ANSWER, result.getExitType());
        assertEquals("", result.getAnswer());
    }

    @Test
    void testUpgradeWithLongSummary() {
        // Given
        String reason = "复杂问题";
        String summary = "用户咨询了一个非常复杂的问题，涉及多个业务领域，" +
                "包括账户安全、交易记录、退款流程等，需要 L2 专家进行综合分析和处理。" +
                "用户提供了详细的背景信息和具体诉求。";

        // When
        LoopResult result = LoopResult.upgrade(reason, summary, null);

        // Then
        assertTrue(result.isShouldExit(), "升级后应该退出当前循环");
        assertEquals(LoopResult.ExitType.UPGRADE_TO_L2, result.getExitType());
        assertEquals(reason, result.getReason());
        assertEquals(summary, result.getSummary());
        assertTrue(result.getSummary().length() > 50);
    }

    @Test
    void testUpgradeShouldExit() {
        // Given
        String reason = "需要L2专家处理";
        String summary = "复杂问题摘要";

        // When
        LoopResult result = LoopResult.upgrade(reason, summary, null);

        // Then
        assertTrue(result.isShouldExit(), "升级操作应该退出当前循环");
        assertEquals(LoopResult.ExitType.UPGRADE_TO_L2, result.getExitType());
    }
}
