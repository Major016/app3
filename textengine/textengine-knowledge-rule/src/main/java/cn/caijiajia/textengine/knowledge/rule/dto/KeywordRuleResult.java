package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 关键词规则匹配结果
 *
 * <p>封装 HEngine 规则引擎执行关键词匹配后的结果，包含命中的关键词名称和关联的知识点ID。</p>
 *
 * @author claude
 * @since 2026-04-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordRuleResult {

    /**
     * 命中的关键词名称
     */
    private String keyword;

    /**
     * 关联的知识点ID
     */
    private String qaId;


    private String answer;
}
