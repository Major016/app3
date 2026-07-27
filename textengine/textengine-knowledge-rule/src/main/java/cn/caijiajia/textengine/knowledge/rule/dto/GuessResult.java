package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 猜你想问处理结果
 *
 * <p>当知识召回的所有知识点匹配度介于 A 值和 B 值之间时，进入猜你想问模式，
 * 取匹配度前 topK 的知识点，构建猜你想问交互。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuessResult {

    /**
     * 回答内容（猜你想问的引导文案 + 知识点列表）
     */
    private String answer;

    /**
     * 猜你想问的知识点选项列表
     */
    private List<KnowledgeItem> guessOptions;

    /**
     * 交互类型
     * 可选值: GUESS_QUESTION / GUESS_QUESTION_EMPTY / GUESS_QUESTION_ERROR
     */
    private String interactionType;
}
