package cn.caijiajia.textengine.knowledge.rule.context.knowledge;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 猜你想问路由携带的 payload
 * <p>
 * 用于 {@code T_RECOMMEND_QUESTION} 路由策略，携带推荐展示的候选知识点ID列表。
 * </p>
 *
 * @author claude
 * @since 2026-04-03
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RecommendQuestion extends BaseKnowledge {

    /**
     * 推荐展示的知识点ID列表（按匹配度降序排列）
     */
    private List<String> questions;
}
