package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 导图节点
 *
 * <p>知识导图交互结果中的树形节点，用于构建用户可选择的导图选项。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreeNode {

    /**
     * 节点ID
     */
    private String id;

    /**
     * 节点标签（显示文本）
     */
    private String label;

    /**
     * 根ID
     */
    private String rootId;

    /**
     * 对应的知识点ID
     */
    private String questionId;

    /**
     * 对应的知识点问题
     */
    private String question;
}
