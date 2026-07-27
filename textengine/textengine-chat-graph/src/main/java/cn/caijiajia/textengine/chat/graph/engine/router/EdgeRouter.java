package cn.caijiajia.textengine.chat.graph.engine.router;

import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.expression.ConditionExpressionEvaluator;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.ConditionEvalDetail;
import cn.caijiajia.textengine.common.log.detail.EdgeJumpDetail;
import cn.caijiajia.textengine.common.log.detail.IntentMatchDetail;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 边路由器。
 * <p>
 * 根据当前执行上下文选择下一条边，更新执行上下文中的当前节点位置。
 * 仅在节点完成时调用，节点返回 WAITING_INPUT 时不调用。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class EdgeRouter {

    /**
     * 路由结果。
     */
    public static class RouteResult {

        /**
         * 命中的边。
         */
        private final CompiledEdge selectedEdge;

        /**
         * 路由过程中产生的日志。
         */
        private final List<FlowLogEvent> logs;

        /**
         * 构造路由结果。
         *
         * @param selectedEdge 命中的边
         * @param logs 路由日志
         */
        public RouteResult(CompiledEdge selectedEdge, List<FlowLogEvent> logs) {
            this.selectedEdge = selectedEdge;
            this.logs = logs;
        }

        /**
         * 获取命中的边。
         *
         * @return 命中的边
         */
        public CompiledEdge getSelectedEdge() {
            return selectedEdge;
        }

        /**
         * 获取路由日志。
         *
         * @return 路由日志
         */
        public List<FlowLogEvent> getLogs() {
            return logs;
        }
    }

    /** 条件表达式求值器。 */
    private final ConditionExpressionEvaluator conditionExpressionEvaluator =
            new ConditionExpressionEvaluator();

    /**
     * 根据当前上下文路由到下一个节点。
     *
     * @param definition 编译后的流程定义
     * @param context    当前执行上下文
     */
    public RouteResult next(CompiledFlowDefinition definition, FlowExecutionContext context) {
        List<FlowLogEvent> logs = new ArrayList<FlowLogEvent>();
        String currentNodeCode = context.getCurrentNodeCode();
        List<CompiledEdge> outgoingEdges = definition.getOutgoingEdges(currentNodeCode);
        if (outgoingEdges.isEmpty()) {
            context.markFinished();
            return new RouteResult(null, logs);
        }

        CompiledEdge selectedEdge = selectEdge(outgoingEdges, context, logs);
        if (selectedEdge == null) {
            context.markFinished();
            return new RouteResult(null, logs);
        }

        CompiledNode targetNode = definition.getNode(selectedEdge.getTarget());
        if (targetNode == null) {
            throw new IllegalStateException("路由目标节点不存在: " + selectedEdge.getTarget());
        }
        FlowLogEvent edgeJumpLog = buildEdgeJumpLog(context, selectedEdge, targetNode);
        context.moveTo(targetNode.getId(), targetNode.getType());
        logs.add(edgeJumpLog);
        return new RouteResult(selectedEdge, logs);
    }

    /**
     * 选择下一条边。
     *
     * @param edges 当前节点出边列表
     * @param context 流程执行上下文
     * @return 命中的边
     */
    private CompiledEdge selectEdge(List<CompiledEdge> edges, FlowExecutionContext context, List<FlowLogEvent> logs) {
        CompiledEdge directEdge = selectDirectEdge(edges);
        if (directEdge != null) {
            return directEdge;
        }
        if (shouldRouteUserSay(edges, context)) {
            CompiledEdge userSayEdge = selectUserSayEdge(edges, context, logs);
            if (userSayEdge != null) {
                return userSayEdge;
            }
        }
        CompiledEdge conditionEdge = selectConditionEdge(edges, context, logs);
        if (conditionEdge != null) {
            return conditionEdge;
        }
        return selectDefaultEdge(edges);
    }

    /**
     * 选择 direct 边。
     *
     * @param edges 当前节点出边列表
     * @return 命中的 direct 边
     */
    private CompiledEdge selectDirectEdge(List<CompiledEdge> edges) {
        for (CompiledEdge edge : edges) {
            if (FlowEdgeType.DIRECT.equals(edge.getType())) {
                return edge;
            }
        }
        return null;
    }

    /**
     * 判断当前是否应执行用户说法路由。
     *
     * @param edges 当前节点出边列表
     * @param context 流程执行上下文
     * @return true 表示当前回复节点存在用户说法出边
     */
    private boolean shouldRouteUserSay(List<CompiledEdge> edges, FlowExecutionContext context) {
        if (context == null || !FlowNodeType.REPLY.equals(context.getCurrentNodeType())) {
            return false;
        }
        for (CompiledEdge edge : edges) {
            if (FlowEdgeType.USER_SAY.equals(edge.getType())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 选择 userSay 边。
     *
     * @param edges   当前节点出边列表
     * @param context 流程执行上下文
     * @return 命中的 userSay 边
     */
    private CompiledEdge selectUserSayEdge(List<CompiledEdge> edges, FlowExecutionContext context, List<FlowLogEvent> logs) {
        NodeExecutionState currentNodeState = context.getCurrentNodeState();
        if (currentNodeState == null || currentNodeState.getEdgeTakenTo() == null) {
            return null;
        }
        String edgeTakenTo = currentNodeState.getEdgeTakenTo();
        for (CompiledEdge edge : edges) {
            if (FlowEdgeType.USER_SAY.equals(edge.getType()) && edgeTakenTo.equals(edge.getTarget())) {
                logs.add(buildIntentMatchLog(context, edge, edgeTakenTo, "EXACT"));
                return edge;
            }
        }
        for (CompiledEdge edge : edges) {
            if (FlowEdgeType.USER_SAY.equals(edge.getType()) && edgeTakenTo.equals(edge.getLabel())) {
                logs.add(buildIntentMatchLog(context, edge, edgeTakenTo, "CONTAINS"));
                return edge;
            }
        }
        logs.add(buildIntentMatchLog(context, null, edgeTakenTo, "NONE"));
        return null;
    }

    /**
     * 选择 condition 边，非默认条件优先，默认条件最后兜底。
     *
     * @param edges 当前节点出边列表
     * @param context 流程执行上下文
     * @return 命中的 condition 边
     */
    private CompiledEdge selectConditionEdge(List<CompiledEdge> edges, FlowExecutionContext context, List<FlowLogEvent> logs) {
        CompiledEdge defaultConditionEdge = null;
        for (CompiledEdge edge : edges) {
            if (!FlowEdgeType.CONDITION.equals(edge.getType())) {
                continue;
            }
            CompiledCondition cond = edge.getCondition();
            if (cond != null && cond.isDefaultCondition()) {
                defaultConditionEdge = edge;
                continue;
            }
            boolean matched = conditionExpressionEvaluator.evaluate(cond, context.getVariableContext());
            logs.add(buildConditionEvalLog(context, edge, matched));
            if (matched) {
                return edge;
            }
        }
        if (defaultConditionEdge != null) {
            logs.add(buildConditionEvalLog(context, defaultConditionEdge, true));
        }
        return defaultConditionEdge;
    }

    /**
     * 选择 default 边。
     *
     * @param edges 当前节点出边列表
     * @return 命中的 default 边
     */
    private CompiledEdge selectDefaultEdge(List<CompiledEdge> edges) {
        for (CompiledEdge edge : edges) {
            if (FlowEdgeType.DEFAULT.equals(edge.getType())) {
                return edge;
            }
        }
        return null;
    }

    /**
     * 构建边跳转日志。
     *
     * @param context 当前执行上下文
     * @param edge 命中的边
     * @param targetNode 目标节点
     * @return 边跳转日志
     */
    private FlowLogEvent buildEdgeJumpLog(FlowExecutionContext context, CompiledEdge edge, CompiledNode targetNode) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(context.getCurrentNodeCode())
                .nodeName(resolveCurrentNodeName(context))
                .nodeType(resolveCurrentNodeType(context))
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.EDGE_JUMP)
                .title(resolveEdgeJumpTitle(edge, targetNode))
                .durationMs(0)
                .logDetail(EdgeJumpDetail.builder()
                        .edgeType(edge == null || edge.getType() == null ? "" : edge.getType().getCode())
                        .targetNodeCode(targetNode == null ? "" : targetNode.getId())
                        .targetNodeName(targetNode == null ? "" : targetNode.getName())
                        .build())
                .build();
    }

    /**
     * 构建条件评估日志。
     *
     * @param context 当前执行上下文
     * @param edge 条件边
     * @param matched 是否命中
     * @return 条件评估日志
     */
    private FlowLogEvent buildConditionEvalLog(FlowExecutionContext context, CompiledEdge edge, boolean matched) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(context.getCurrentNodeCode())
                .nodeName(resolveCurrentNodeName(context))
                .nodeType(resolveCurrentNodeType(context))
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.CONDITION_EVAL)
                .title(resolveConditionTitle(edge))
                .durationMs(0)
                .logDetail(ConditionEvalDetail.builder()
                        .matchLevel(matched ? "EXACT" : "NONE")
                        .build())
                .build();
    }

    /**
     * 构建意图匹配日志。
     *
     * @param context 当前执行上下文
     * @param edge 命中的边
     * @param matchedTo 匹配目标
     * @param matchLevel 匹配级别
     * @return 意图匹配日志
     */
    private FlowLogEvent buildIntentMatchLog(FlowExecutionContext context, CompiledEdge edge,
                                             String matchedTo, String matchLevel) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(context.getCurrentNodeCode())
                .nodeName(resolveCurrentNodeName(context))
                .nodeType(resolveCurrentNodeType(context))
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.INTENT_MATCH)
                .title(resolveIntentMatchTitle(context, edge, matchLevel))
                .durationMs(0)
                .logDetail(IntentMatchDetail.builder()
                        .matchLevel(matchLevel == null ? "NONE" : matchLevel)
                        .build())
                .build();
    }

    /**
     * 解析当前节点名称。
     *
     * @param context 当前执行上下文
     * @return 节点名称
     */
    private String resolveCurrentNodeName(FlowExecutionContext context) {
        if (context == null || context.getCurrentDefinition() == null || context.getCurrentNodeCode() == null) {
            return "";
        }
        CompiledNode node = context.getCurrentDefinition().getNode(context.getCurrentNodeCode());
        return node == null || node.getName() == null ? "" : node.getName();
    }

    /**
     * 解析当前节点类型。
     *
     * @param context 当前执行上下文
     * @return 节点类型
     */
    private String resolveCurrentNodeType(FlowExecutionContext context) {
        return context == null || context.getCurrentNodeType() == null ? "" : context.getCurrentNodeType().getCode();
    }

    /**
     * 解析边跳转标题。
     *
     * @param edge 命中的边
     * @param targetNode 目标节点
     * @return 边跳转标题
     */
    private String resolveEdgeJumpTitle(CompiledEdge edge, CompiledNode targetNode) {
        String edgeLabel = "";
        if (edge != null && edge.getLabel() != null && !edge.getLabel().isEmpty()) {
            edgeLabel = edge.getLabel();
        } else if (edge != null && FlowEdgeType.DIRECT.equals(edge.getType())) {
            edgeLabel = "直连";
        } else if (edge != null && FlowEdgeType.DEFAULT.equals(edge.getType())) {
            edgeLabel = "默认";
        }
        String targetName = targetNode == null || targetNode.getName() == null ? "" : targetNode.getName();
        return edgeLabel + " -> " + targetName;
    }

    /**
     * 解析条件评估标题。
     *
     * @param edge 条件边
     * @return 条件表达式标题
     */
    private String resolveConditionTitle(CompiledEdge edge) {
        if (edge == null || edge.getCondition() == null || edge.getCondition().getExpression() == null
                || edge.getCondition().getExpression().isEmpty()
                || edge.getCondition().isDefaultCondition()) {
            return "默认条件";
        }
        return edge.getCondition().getExpression();
    }

    /**
     * 解析意图匹配标题。
     *
     * @param context 当前执行上下文
     * @param edge 命中的边
     * @param matchLevel 匹配级别
     * @return 意图匹配标题
     */
    private String resolveIntentMatchTitle(FlowExecutionContext context, CompiledEdge edge, String matchLevel) {
        if ("NONE".equals(matchLevel) || edge == null) {
            return "未匹配";
        }
        String label = edge.getLabel() == null ? "" : edge.getLabel();
        String targetName = "";
        if (context != null && context.getCurrentDefinition() != null && edge.getTarget() != null) {
            CompiledNode targetNode = context.getCurrentDefinition().getNode(edge.getTarget());
            targetName = targetNode == null || targetNode.getName() == null ? "" : targetNode.getName();
        }
        return label + " -> " + targetName;
    }

}
