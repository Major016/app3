package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 知识召回结果
 *
 * <p>封装知识库召回接口的返回数据，包含知识类型、知识点列表和匹配度信息。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeRecallResult {

    /**
     * 所有召回的知识点列表（按匹配度降序排列）
     */
    private List<KnowledgeItem> knowledgeItems;

    /**
     * 获取匹配度前 topK 的知识点
     *
     * @param topK 返回的知识点数量
     * @return 前 topK 知识点列表
     */
    public List<KnowledgeItem> getTopKnowledge(int topK) {
        if (knowledgeItems == null || knowledgeItems.isEmpty()) {
            return List.of();
        }
        return knowledgeItems.stream()
                .limit(topK)
                .toList();
    }

    /**
     * 获取所有召回知识点中的最高匹配度分数
     *
     * @return 最高分数；列表为空时返回 0.0
     */
    public KnowledgeItem getMaxItem() {
        if (knowledgeItems == null || knowledgeItems.isEmpty()) {
            return null;
        }
        return knowledgeItems.stream()
                .filter(Objects::nonNull)
                .max(Comparator.comparing(KnowledgeItem::getScore))
                .orElse(knowledgeItems.get(0));
    }

    /**
     * 获取所有召回知识点中的最高匹配度分数
     *
     * @return 最高分数；列表为空时返回 0.0
     */
    public KnowledgeItem getMinItem() {
        if (knowledgeItems == null || knowledgeItems.isEmpty()) {
            return null;
        }
        return knowledgeItems.stream()
                .filter(Objects::nonNull)
                .min(Comparator.comparing(KnowledgeItem::getScore))
                .orElse(knowledgeItems.get(0));
    }
}
