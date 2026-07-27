package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 知识点选项
 *
 * <p>猜你想问模式下，返回给用户的知识点选项条目。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeItem {

    /**
     * 知识点ID
     */
    private String qaId;

    /**
     * 知识点问题描述
     */
    private String question;

    /**
     * 知识点匹配度分数
     */
    private Float score;

    /**
     * 知识类型: QA / MULTI / ATLAS
     */
    private String knowledgeType;

    /**
     * 知识点问题描述
     */
    private String answer;

    /**
     * 计划ID
     */
    private String planId;

    /**
     * 节点ID
     */
    private String nodeId;

    /** 关联问题列表 */
    private List<String> relatedQuestion;

}
