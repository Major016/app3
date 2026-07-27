package cn.caijiajia.textengine.knowledge.rule.context.knowledge;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 关键词匹配路由携带的 payload
 * <p>
 * 用于 {@code T_KEY_WORD} 路由策略，标识触发当前命中的关键词。
 * </p>
 *
 * @author claude
 * @since 2026-04-03
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class KeyWord extends BaseKnowledge {

    /**
     * 命中的关键词
     */
    private String keywordName;

    private String answer;

}
