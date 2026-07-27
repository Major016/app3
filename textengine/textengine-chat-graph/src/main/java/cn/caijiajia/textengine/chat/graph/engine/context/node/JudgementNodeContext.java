package cn.caijiajia.textengine.chat.graph.engine.context.node;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 条件判断节点上下文。
 * <p>
 * 存储 judgement 节点执行过程中产生的中间状态：
 * - 各条件表达式的求值结果
 * - 命中的出边目标节点
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class JudgementNodeContext extends BaseNodeContext {

    /** 各条件表达式求值结果 */
    private List<EdgeEvaluationResult> evaluationResults;

    /** 命中的出边目标节点编码 */
    private String matchedEdgeTarget;

    /**
     * 单条出边的求值结果。
     */
    @Data
    public static class EdgeEvaluationResult {

        /** 出边类型 */
        private FlowEdgeType edgeType;

        /** 目标节点编码 */
        private String targetNodeCode;

        /** 条件表达式 */
        private String expression;

        /** 求值结果 */
        private Boolean result;

        /** 是否命中（首个 result=true 的边为命中） */
        private Boolean matched;
    }
}
