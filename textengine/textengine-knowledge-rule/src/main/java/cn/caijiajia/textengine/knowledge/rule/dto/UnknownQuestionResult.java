package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 未知问处理结果
 *
 * <p>当知识召回的所有知识点匹配度均低于 A 值时，进入未知问模式，
 * 通过未知问模型识别 ACD，匹配对应回答。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnknownQuestionResult {

    /**
     * 回答内容
     */
    private String answer;

    /**
     * 未知问模型识别出的问题分类代码
     */
    private String acdCode;

    /**
     * 处理模式
     * 可选值: unknown_question（识别到ACD）/ fallback（兜底话术）/ error（处理异常）
     */
    private String mode;
}
