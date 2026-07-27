package cn.caijiajia.textengine.knowledge.rule.context.knowledge;

import cn.caijiajia.textengine.knowledge.rule.dto.TreeNode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 知识导图交互路由携带的 payload
 * <p>
 * 用于 {@code T_KG_TREE_QA} 路由策略，携带导图的根节点和当前交互节点。
 * </p>
 *
 * @author claude
 * @since 2026-04-03
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class KgTreeQA extends BaseKnowledge {


    /**
     * 当前交互节点（用户本轮正在浏览或选择的节点）
     */
    private TreeNode select;

    /**
     * 地图集内容
     */
    private String atlasContent;

    /**
     * 是否重入
     */
    private boolean reentry;
}
