package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 规则引擎处理结果
 * <p>统一封装规则引擎执行结果，包含答案、交互类型、意图信息等核心字段，
 * 用于在 KnowledgeRuleExecutor 内部各处理方法之间传递结果。</p>
 * @param <T> the parameter of the class
 * @author claude
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessResult<T> {

    /**
     * 回答内容
     */
    private T answer;

    /**
     * 交互模块类型
     * 可选值: BOT_TEXT / BOT_OPTIONS / BOT_FORM / BOT_KNOWLEDGE_MAP / BOT_RECOMMEND_QUESTION
     */
    private String answerType;

    /**
     * 意图类型
     * 可选值: T_QA / T_MULTI_TERM / T_KEY_WORD / T_KG_TREE_QA / T_NO_ANSWER / T_RECOMMEND_QUESTION
     */
    private String intentionType;

    /**
     * 命中意图ID
     */
    private String intentionId;

    /**
     * 经营计划ID (flow_key)
     */
    private String flowKey;

    /**
     * 经营计划流水 (flow_serial)
     */
    private String flowSerial;

    /**
     * 经营计划输入项 (facts)
     */
    private String facts;

    private String messageId;
}
