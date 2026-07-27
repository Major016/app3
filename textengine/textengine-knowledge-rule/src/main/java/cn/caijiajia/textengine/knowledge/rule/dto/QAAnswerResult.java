package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 问答答案结果
 *
 * <p>当知识召回匹配度高于 B 值且知识类型为 QA 时，查询对应问答答案。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QAAnswerResult {

    /**
     * 回答内容（经过占位符替换后的最终答案）
     */
    private String answer;

    /**
     * 知识点ID
     */
    private String qaId;

    /**
     * 知识类型: QA / MULTI / TREE
     */
    private String knowledgeType;
}
