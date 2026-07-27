package cn.caijiajia.textengine.knowledge.rule.context.enums;

import cn.caijiajia.textengine.knowledge.rule.context.knowledge.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 知识召回路由策略枚举
 *
 * <p>与知识库召回接口返回的 intentionType / knowledgeType 命名保持一致，
 * 用于 KnowledgeRuleExecutor 内部路由决策。</p>
 * <p>每个枚举值绑定：</p>
 * <ul>
 *   <li>{@code description} - 中文描述，便于日志和排查</li>
 *   <li>{@code payloadClass} - 该路由策略对应的 payload 类型，null 表示无需携带额外数据</li>
 * </ul>
 *
 * @author claude
 * @since 2026-04-02
 */
@AllArgsConstructor
@Getter
public enum KnowledgeType {

    /**
     * 多轮对话（含多轮重入和经营计划）
     * <p>payload: {@link MultiTerm}，携带 qaId、bizKey、bizSerial</p>
     */
    T_MULTI_TERM("多轮对话", MultiTerm.class),

    /**
     * 关键词匹配路由
     * <p>payload: {@link KeyWord}，携带命中的 keyword</p>
     */
    T_KEY_WORD("关键词匹配", KeyWord.class),

    /**
     * 未知问模式（知识召回匹配度低于 A 值阈值）
     * <p>无需额外 payload</p>
     */
    T_NO_ANSWER("未知问", BaseKnowledge.class),

    /**
     * 猜你想问模式（知识召回匹配度介于 A 值和 B 值之间）
     * <p>payload: {@link RecommendQuestion}，携带 qaIdList</p>
     */
    T_RECOMMEND_QUESTION("猜你想问", RecommendQuestion.class),

    /**
     * 知识问答（知识召回匹配度高于 B 值，知识类型为 QA）
     * <p>payload: {@link QA}，携带命中的 qaId</p>
     */
    T_QA("知识问答", QA.class),

    /**
     * 知识导图交互（知识召回匹配度高于 B 值，知识类型为 TREE）
     * <p>payload: {@link KgTreeQA}，携带 root 和 current 两个 TreeNode</p>
     */
    T_KG_TREE_QA("知识导图交互", KgTreeQA.class),

    /**
     * 知识导图交互（知识召回匹配度高于 B 值，知识类型为 TREE）
     * <p>payload: {@link KgTreeQA}，携带 root 和 current 两个 TreeNode</p>
     */
    ACD_ANSWER("acd回答", null),
    ;

    private final String description;

    private final Class<?> payloadClass;

    /**
     * 根据知识类型字符串查找对应的路由策略。
     * 用于替换 KnowledgeRuleExecutor 中按字符串硬比较的逻辑。
     *
     * @param knowledgeType 知识召回返回的知识类型，如 "T_QA"、"T_MULTI_TERM"
     * @return 对应的路由策略；未匹配时返回 {@link #T_NO_ANSWER}
     */
    public static KnowledgeType fromKnowledgeType(String knowledgeType) {
        if (knowledgeType == null) {
            return T_NO_ANSWER;
        }
        for (KnowledgeType strategy : values()) {
            if (knowledgeType.equals(strategy.name())) {
                return strategy;
            }
        }
        return T_NO_ANSWER;
    }
}
