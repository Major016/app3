package cn.caijiajia.textengine.agent.cs.agent.context;

import lombok.Data;

/**
 * ReAct 循环结果
 *
 * <p>封装 ReAct 循环的退出条件和结果信息</p>
 *
 * <p>退出类型：</p>
 * <ul>
 *   <li>FINAL_ANSWER: 正常结束，LLM 给出最终答案</li>
 *   <li>UPGRADE: 升级到 L2 专家级别</li>
 *   <li>TO_HUMAN: 转人工客服</li>
 *   <li>OUT_OF_SCOPE: 问题超出范围</li>
 *   <li>CONTINUE: 继续循环（未结束）</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Data
public class LoopResult {
    /**
     * 是否应该退出循环
     */
    private boolean shouldExit;

    /**
     * 退出类型
     */
    private ExitType exitType;

    /**
     * 退出原因（用于 UPGRADE、TO_HUMAN、OUT_OF_SCOPE）
     */
    private String reason;

    /**
     * 最终答案（用于 FINAL_ANSWER）
     */
    private String answer;

    /**
     * 摘要信息（用于 UPGRADE，传递给 L2）
     */
    private String summary;

    /**
     * 退出类型枚举
     */
    public enum ExitType {
        /**
         * 正常结束，给出最终答案
         */
        FINAL_ANSWER,

        /**
         * 升级到 L2 专家级别
         */
        UPGRADE_TO_L2,

        /**
         * 转人工客服
         */
        TO_HUMAN,

        /**
         * 问题超出范围
         */
        OUT_OF_SCOPE,

        /**
         * 清除 SKILL 并回复用户
         */
        CLEAR_SKILL,

        /**
         * 继续循环（未结束）
         */
        CONTINUE
    }

    /**
     * 创建最终答案结果
     *
     * @param answer 最终答案
     * @return LoopResult
     */
    public static LoopResult finalAnswer(String answer) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.FINAL_ANSWER);
        result.setAnswer(answer);
        return result;
    }

    /**
     * 创建升级结果
     *
     * <p>升级到 L2 后，终止当前循环，返回升级提示消息</p>
     * <p>下一轮对话时，系统会检测到会话级别为 L2，使用 L2 能力处理</p>
     *
     * @param reason  升级原因
     * @param summary 问题摘要
     * @param answer  AI 回复文本
     * @return LoopResult
     */
    public static LoopResult upgrade(String reason, String summary, String answer) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);  // 退出当前循环
        result.setExitType(ExitType.UPGRADE_TO_L2);
        result.setReason(reason);
        result.setSummary(summary);
        result.setAnswer(answer);
        return result;
    }

    /**
     * 创建转人工结果
     *
     * @param reason 转人工原因
     * @param answer AI 回复文本
     * @return LoopResult
     */
    public static LoopResult toHuman(String reason, String answer) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.TO_HUMAN);
        result.setReason(reason);
        result.setAnswer(answer);
        return result;
    }

    /**
     * 创建超出范围结果
     *
     * @param reason 超出范围原因
     * @param answer AI 回复文本
     * @return LoopResult
     */
    public static LoopResult outOfScope(String reason, String answer) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.OUT_OF_SCOPE);
        result.setReason(reason);
        result.setAnswer(answer);
        return result;
    }

    /**
     * 创建清除 SKILL 结果
     *
     * @param answer AI 回复文本
     * @return LoopResult
     */
    public static LoopResult clearSkill(String answer) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.CLEAR_SKILL);
        result.setAnswer(answer);
        return result;
    }

    /**
     * 创建继续循环结果
     *
     * @return LoopResult
     */
    public static LoopResult continueLoop() {
        LoopResult result = new LoopResult();
        result.setShouldExit(false);
        result.setExitType(ExitType.CONTINUE);
        return result;
    }
}
