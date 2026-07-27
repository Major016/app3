package cn.caijiajia.textengine.chat.graph.engine.compile;

import cn.caijiajia.textengine.chat.graph.common.converter.FlowCanvasJsonValidator;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.expression.ConditionExpressionEvaluator;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 画布流程编译器。
 * <p>
 * 将画布 JSON 编译为引擎可执行的 {@link CompiledFlowDefinition}，
 * 构建节点索引和出边索引，编译期完成节点配置类型化和条件表达式预编译。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class CanvasFlowCompiler {

    /** 画布 JSON 校验器 */
    @Autowired
    private FlowCanvasJsonValidator validator;

    /** 条件表达式求值器。 */
    private final ConditionExpressionEvaluator conditionExpressionEvaluator =
            new ConditionExpressionEvaluator();

    /**
     * 编译画布 JSON 为流程定义。
     *
     * @param flowVersionId 流程版本ID
     * @param canvasFlowJson 画布JSON对象
     * @return 编译后的流程定义
     */
    public CompiledFlowDefinition compile(Long flowVersionId, CanvasFlowJson canvasFlowJson) {
        validator.validate(canvasFlowJson);

        Map<String, CompiledNode> nodeIndex = new HashMap<String, CompiledNode>();
        for (CanvasNodeJson nodeJson : canvasFlowJson.getNodes()) {
            CompiledNode node = compileNode(nodeJson);
            nodeIndex.put(node.getId(), node);
        }

        Map<String, List<CompiledEdge>> outgoingEdgeIndex = new HashMap<String, List<CompiledEdge>>();
        if (canvasFlowJson.getEdges() != null) {
            for (CanvasEdgeJson edgeJson : canvasFlowJson.getEdges()) {
                CompiledEdge edge = compileEdge(edgeJson);
                outgoingEdgeIndex.computeIfAbsent(edge.getSource(), key -> new ArrayList<CompiledEdge>())
                        .add(edge);
            }
        }

        CompiledFlowDefinition definition = CompiledFlowDefinition.builder()
                .flowVersionId(flowVersionId)
                .flowCode(canvasFlowJson.getFlowCode())
                .flowName(canvasFlowJson.getFlowName())
                .startNodeId(canvasFlowJson.getStartNodeId())
                .nodeIndex(nodeIndex)
                .outgoingEdgeIndex(outgoingEdgeIndex)
                .build();
        validateStartEdge(definition);
        return definition;
    }

    /**
     * 编译单个节点。
     *
     * @param nodeJson 画布节点 JSON
     * @return 编译后的节点
     */
    private CompiledNode compileNode(CanvasNodeJson nodeJson) {
        FlowNodeType nodeType = FlowNodeType.fromCode(nodeJson.getType());
        return CompiledNode.builder()
                .id(nodeJson.getId())
                .type(nodeType)
                .name(nodeJson.getName())
                .config(compileNodeConfig(nodeJson, nodeType))
                .build();
    }

    /**
     * 编译节点配置为强类型对象。
     *
     * @param nodeJson 画布节点 JSON
     * @param nodeType 节点类型
     * @return 强类型节点配置
     */
    private BaseNodeConfig compileNodeConfig(CanvasNodeJson nodeJson, FlowNodeType nodeType) {
        return parseConfig(nodeJson, nodeType.getConfigClass());
    }

    /**
     * 将原始节点配置解析为指定类型。
     *
     * @param nodeJson 画布节点 JSON
     * @param configType 配置类型
     * @param <T> 配置泛型类型
     * @return 解析后的配置对象
     */
    private <T extends BaseNodeConfig> T parseConfig(CanvasNodeJson nodeJson, Class<T> configType) {
        Object rawConfig = nodeJson.getConfig();
        if (rawConfig == null) {
            return JSON.parseObject("{}", configType);
        }
        try {
            return JSON.parseObject(JSON.toJSONString(rawConfig), configType);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid node config, nodeId=" + nodeJson.getId()
                    + ", nodeType=" + nodeJson.getType(), ex);
        }
    }

    /**
     * 编译单条边。
     *
     * @param edgeJson 画布边 JSON
     * @return 编译后的边
     */
    private CompiledEdge compileEdge(CanvasEdgeJson edgeJson) {
        FlowEdgeType edgeType = FlowEdgeType.fromCode(edgeJson.getType());
        String edgeId = resolveEdgeId(edgeJson);
        String userSay = joinExamples(edgeJson.getExamples());
        CompiledEdge.CompiledEdgeBuilder builder = CompiledEdge.builder()
                .id(edgeId)
                .source(edgeJson.getSource())
                .target(edgeJson.getTarget())
                .type(edgeType)
                .label(edgeJson.getLabel())
                .userSay(userSay);
        if (FlowEdgeType.CONDITION.equals(edgeType)) {
            try {
                CompiledCondition compiledCondition =
                        conditionExpressionEvaluator.compileCondition(edgeJson.getExpression());
                builder.condition(compiledCondition);
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException(
                        "Invalid edge condition, edgeId=" + edgeId, ex);
            }
        }
        return builder.build();
    }

    /**
     * 解析边 ID，未提供时按 source→target 格式自动生成。
     *
     * @param edgeJson 画布边 JSON
     * @return 边 ID
     */
    private String resolveEdgeId(CanvasEdgeJson edgeJson) {
        if (StringUtils.isNotBlank(edgeJson.getId())) {
            return edgeJson.getId();
        }
        return edgeJson.getSource() + "->" + edgeJson.getTarget();
    }

    /**
     * 将用户说法示例列表拼接为逗号分隔的字符串。
     *
     * @param examples 示例列表
     * @return 拼接后的字符串，列表为空或 null 时返回 null
     */
    private String joinExamples(List<String> examples) {
        if (examples == null || examples.isEmpty()) {
            return null;
        }
        return String.join(",", examples);
    }

    /**
     * 校验开始节点是否有出边。
     *
     * @param definition 编译后的流程定义
     */
    private void validateStartEdge(CompiledFlowDefinition definition) {
        boolean hasRunnableEdge = definition.getOutgoingEdges(definition.getStartNodeId()).stream()
                .anyMatch(edge -> edge.getType() == FlowEdgeType.DIRECT
                        || edge.getType() == FlowEdgeType.DEFAULT);
        if (!hasRunnableEdge) {
            throw new IllegalArgumentException("开始节点缺少可执行出边: " + definition.getStartNodeId());
        }
    }
}
