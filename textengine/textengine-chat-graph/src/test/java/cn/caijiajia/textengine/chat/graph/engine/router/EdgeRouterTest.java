package cn.caijiajia.textengine.chat.graph.engine.router;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.expression.ConditionExpressionEvaluator;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 边路由器单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class EdgeRouterTest {

    /** 被测边路由器 */
    private final EdgeRouter router = new EdgeRouter();

    /**
     * 验证 DIRECT 边会直接路由到目标节点。
     */
    @Test
    public void nextShouldMoveToDirectTarget() {
        FlowExecutionContext context = contextAt("start", FlowNodeType.START);

        router.next(definitionWithEdges(edge("start", "reply", FlowEdgeType.DIRECT, null)), context);

        Assert.assertEquals("reply", context.getCurrentNodeCode());
        Assert.assertEquals(FlowNodeType.REPLY, context.getCurrentNodeType());
        Assert.assertEquals("reply", context.getCurrentFrame().getNodeCode());
    }

    /**
     * 验证路由时优先使用当前上下文节点，而不是节点执行结果中的 nodeId。
     * <p>
     * 子流程场景下，执行器可能已经把上下文切到子流程 START 节点，
     * 但 nodeResult 仍保留子流程调用节点的 ID。
     */
    @Test
    public void nextShouldRouteByCurrentContextNodeWhenNodeResultIdDiffers() {
        FlowExecutionContext context = contextAt("sub_start", FlowNodeType.START);

        router.next(definitionWithEdges(edge("sub_start", "reply", FlowEdgeType.DIRECT, null)), context);

        Assert.assertEquals("reply", context.getCurrentNodeCode());
        Assert.assertEquals(FlowNodeType.REPLY, context.getCurrentNodeType());
    }

    /**
     * 验证没有 DIRECT 时会选择 DEFAULT 兜底边。
     */
    @Test
    public void nextShouldFallbackToDefaultEdge() {
        FlowExecutionContext context = contextAt("reply", FlowNodeType.REPLY);

        router.next(definitionWithEdges(edge("reply", "return", FlowEdgeType.DEFAULT, null)), context);

        Assert.assertEquals("return", context.getCurrentNodeCode());
        Assert.assertEquals(FlowNodeType.RETURN, context.getCurrentNodeType());
    }

    /**
     * 验证无可用出边时流程标记结束，由主循环转换为隐式完成。
     */
    @Test
    public void nextShouldMarkFinishedWhenNoEdgeExists() {
        FlowExecutionContext context = contextAt("reply", FlowNodeType.REPLY);

        router.next(definitionWithEdges(), context);

        Assert.assertEquals(true, context.isFinished());
    }

    /**
     * 验证条件边按 Aviator 表达式求值路由到第一个匹配条件。
     */
    @Test
    public void nextShouldUseFirstMatchedConditionEdge() {
        ConditionExpressionEvaluator evaluator = new ConditionExpressionEvaluator();
        CompiledEdge adult = edge("judge", "adult", FlowEdgeType.CONDITION, null);
        adult.setCondition(evaluator.compileCondition("slot.age >= 18"));
        CompiledEdge minor = edge("judge", "minor", FlowEdgeType.CONDITION, null);
        minor.setCondition(evaluator.compileCondition("slot.age < 18"));
        FlowExecutionContext context = contextAt("judge", FlowNodeType.JUDGEMENT);
        context.getVariableContext().setSlotVariable("age", 20);

        router.next(definitionWithEdges(adult, minor), context);

        Assert.assertEquals("adult", context.getCurrentNodeCode());
    }

    /**
     * 验证所有条件不匹配时选择默认条件边。
     */
    @Test
    public void nextShouldUseDefaultConditionWhenNoConditionMatched() {
        ConditionExpressionEvaluator evaluator = new ConditionExpressionEvaluator();
        CompiledEdge adult = edge("judge", "adult", FlowEdgeType.CONDITION, null);
        adult.setCondition(evaluator.compileCondition("slot.age >= 18"));
        CompiledEdge defaultEdge = edge("judge", "unknown", FlowEdgeType.CONDITION, null);
        defaultEdge.setCondition(evaluator.compileCondition(null));
        FlowExecutionContext context = contextAt("judge", FlowNodeType.JUDGEMENT);
        context.getVariableContext().setSlotVariable("age", 16);

        router.next(definitionWithEdges(adult, defaultEdge), context);

        Assert.assertEquals("unknown", context.getCurrentNodeCode());
    }

    /**
     * 验证条件边和默认条件边共存时，非默认条件优先匹配。
     */
    @Test
    public void nextShouldPreferNonDefaultConditionOverDefault() {
        ConditionExpressionEvaluator evaluator = new ConditionExpressionEvaluator();
        CompiledEdge defaultEdge = edge("judge", "fallback", FlowEdgeType.CONDITION, null);
        defaultEdge.setCondition(evaluator.compileCondition(null));
        CompiledEdge matchEdge = edge("judge", "matched", FlowEdgeType.CONDITION, null);
        matchEdge.setCondition(evaluator.compileCondition("slot.status == 'ACTIVE'"));
        FlowExecutionContext context = contextAt("judge", FlowNodeType.JUDGEMENT);
        context.getVariableContext().setSlotVariable("status", "ACTIVE");

        router.next(definitionWithEdges(defaultEdge, matchEdge), context);

        Assert.assertEquals("matched", context.getCurrentNodeCode());
    }

    private FlowExecutionContext contextAt(String nodeCode, FlowNodeType nodeType) {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .definition(definitionWithEdges())
                .instanceId("FI001")
                .sessionId("S001")
                .flowCode("flow_demo")
                .flowName("演示流程")
                .flowVersion(1)
                .uid("U001")
                .build();
        context.pushFrame(ExecutionFrame.builder()
                .instanceId("FI001").flowCode("flow_demo").build());
        context.moveTo(nodeCode, nodeType);
        return context;
    }

    private CompiledFlowDefinition definitionWithEdges(CompiledEdge... edges) {
        Map<String, CompiledNode> nodeIndex = new HashMap<String, CompiledNode>();
        nodeIndex.put("start", node("start", FlowNodeType.START));
        nodeIndex.put("reply", node("reply", FlowNodeType.REPLY));
        nodeIndex.put("return", node("return", FlowNodeType.RETURN));
        nodeIndex.put("judge", node("judge", FlowNodeType.JUDGEMENT));
        nodeIndex.put("adult", node("adult", FlowNodeType.REPLY));
        nodeIndex.put("minor", node("minor", FlowNodeType.REPLY));
        nodeIndex.put("unknown", node("unknown", FlowNodeType.REPLY));
        nodeIndex.put("fallback", node("fallback", FlowNodeType.REPLY));
        nodeIndex.put("matched", node("matched", FlowNodeType.REPLY));
        nodeIndex.put("fillSlot1", node("fillSlot1", FlowNodeType.FILL_SLOT));
        nodeIndex.put("replyNode", node("replyNode", FlowNodeType.REPLY));

        Map<String, List<CompiledEdge>> outgoingEdgeIndex = new HashMap<String, List<CompiledEdge>>();
        for (CompiledEdge edge : edges) {
            outgoingEdgeIndex.computeIfAbsent(edge.getSource(),
                    key -> new ArrayList<CompiledEdge>()).add(edge);
        }
        return CompiledFlowDefinition.builder()
                .flowVersionId(100L)
                .flowCode("flow_demo")
                .flowName("演示流程")
                .version(1)
                .startNodeId("start")
                .nodeIndex(nodeIndex)
                .outgoingEdgeIndex(outgoingEdgeIndex)
                .build();
    }

    private CompiledNode node(String id, FlowNodeType type) {
        return CompiledNode.builder().id(id).type(type).name(id).build();
    }

    private CompiledEdge edge(String source, String target, FlowEdgeType type, String label) {
        return CompiledEdge.builder()
                .id(source + "_" + target)
                .source(source)
                .target(target)
                .type(type)
                .label(label)
                .build();
    }
}
