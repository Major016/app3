package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 导图交互结果
 *
 * <p>当知识召回匹配度高于 B 值且知识类型为 TREE 时，构建知识导图交互。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreeInteractionResult {

    /**
     * 回答内容（导图引导文案）
     */
    private String answer;

    /**
     * 导图节点列表（用户可选择的选项）
     */
    private List<TreeNode> treeNodes;

    /**
     * 交互类型
     * 固定值: BOT_KNOWLEDGE_MAP
     */
    private String interactionType;

    /**
     * 当前导图节点信息（JSON）
     * 包含: id, label
     */
    private String currentNodeJson;
}
