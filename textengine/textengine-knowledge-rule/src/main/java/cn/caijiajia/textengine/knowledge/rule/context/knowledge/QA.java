package cn.caijiajia.textengine.knowledge.rule.context.knowledge;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 知识问答路由携带的 payload
 * <p>
 * 用于 {@code T_QA} 路由策略，标识当前命中的知识点ID。
 * </p>
 *
 * @author claude
 * @since 2026-04-03
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class QA extends BaseKnowledge {

    /**
     * 回答
     */
    private String answer;

    private List<String> relatedQuestion;
}
