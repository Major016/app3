package cn.caijiajia.textengine.knowledge.rule.context.knowledge;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Map;

/**
 * 多轮对话知识召回结果携带的 payload
 * <p>
 * 用于 {@code T_MULTI_TERM} 路由策略，标识当前命中的多轮对话知识点及关联业务信息。
 * </p>
 *
 * @author claude
 * @since 2026-04-03
 */
@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MultiTerm extends BaseKnowledge {

    /**
     * 经营计划key
     */
    private String flowKey;

    /**
     * 经营计划流水号
     */
    private String flowSerial;

    /**
     * 经营计划facts
     */
    private Map<String, Object> facts;

    /**
     * 重入标识
     */
    private boolean reentry;
}
