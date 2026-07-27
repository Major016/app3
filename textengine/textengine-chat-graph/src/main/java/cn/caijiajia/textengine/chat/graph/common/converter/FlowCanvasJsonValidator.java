package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 画布 JSON 校验器。
 * <p>
 * 校验项：非空、flowCode、startNodeId 存在、无重复 nodeId、边的 source/target 有效。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowCanvasJsonValidator {

    /**
     * 校验画布 JSON 的完整性和合法性。
     *
     * @param canvasFlowJson 画布JSON对象
     * @throws IllegalArgumentException 校验失败时抛出
     */
    public void validate(CanvasFlowJson canvasFlowJson) {
        if (canvasFlowJson == null) {
            throw new IllegalArgumentException("画布 JSON 不能为空");
        }
        if (StringUtils.isBlank(canvasFlowJson.getFlowCode())) {
            throw new IllegalArgumentException("流程编码不能为空");
        }
        if (StringUtils.isBlank(canvasFlowJson.getStartNodeId())) {
            throw new IllegalArgumentException("开始节点ID不能为空");
        }

        Set<String> nodeIds = validateNodes(canvasFlowJson.getNodes());
        if (!nodeIds.contains(canvasFlowJson.getStartNodeId())) {
            throw new IllegalArgumentException("开始节点不存在: " + canvasFlowJson.getStartNodeId());
        }
        validateStartNode(canvasFlowJson);
        validateEdges(canvasFlowJson.getEdges(), nodeIds);
        validateNodeVariableTypes(canvasFlowJson);
    }

    /**
     * 校验开始节点——必须有且仅有一条出边，且类型必须为 DIRECT。
     *
     * @param canvasFlowJson 画布JSON对象
     */
    private void validateStartNode(CanvasFlowJson canvasFlowJson) {
        String startNodeId = canvasFlowJson.getStartNodeId();
        List<CanvasEdgeJson> edges = canvasFlowJson.getEdges();
        if (edges == null) {
            throw new IllegalArgumentException("开始节点缺少出边");
        }

        long startEdgeCount = edges.stream()
                .filter(e -> startNodeId.equals(e.getSource()))
                .count();
        if (startEdgeCount == 0) {
            throw new IllegalArgumentException("开始节点缺少出边: " + startNodeId);
        }
        if (startEdgeCount > 1) {
            throw new IllegalArgumentException("开始节点只能有一条出边: " + startNodeId);
        }

        boolean hasDirectEdge = edges.stream()
                .anyMatch(e -> startNodeId.equals(e.getSource())
                        && FlowEdgeType.DIRECT.getCode().equals(e.getType()));
        if (!hasDirectEdge) {
            throw new IllegalArgumentException("开始节点的出边必须是直连类型: " + startNodeId);
        }
    }

    /**
     * 校验节点列表并返回节点 ID 集合。
     *
     * @param nodes 节点列表
     * @return 节点 ID 集合
     */
    private Set<String> validateNodes(List<CanvasNodeJson> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            throw new IllegalArgumentException("节点列表不能为空");
        }

        Set<String> nodeIds = new HashSet<>();
        for (CanvasNodeJson node : nodes) {
            if (node == null) {
                throw new IllegalArgumentException("节点不能为空");
            }
            if (StringUtils.isBlank(node.getId())) {
                throw new IllegalArgumentException("节点ID不能为空");
            }
            if (node.getType() == null) {
                throw new IllegalArgumentException("节点类型不能为空: " + node.getId());
            }
            if (!nodeIds.add(node.getId())) {
                throw new IllegalArgumentException("节点ID重复: " + node.getId());
            }
        }
        return nodeIds;
    }

    /**
     * 校验边列表中的端点是否均为有效节点。
     *
     * @param edges   边列表
     * @param nodeIds 节点 ID 集合
     */
    private void validateEdges(List<CanvasEdgeJson> edges, Set<String> nodeIds) {
        if (edges == null) {
            return;
        }
        for (CanvasEdgeJson edge : edges) {
            if (edge == null) {
                throw new IllegalArgumentException("边不能为空");
            }
            String edgeRef = StringUtils.isNotBlank(edge.getId())
                    ? edge.getId()
                    : edge.getSource() + "->" + edge.getTarget();
            if (StringUtils.isBlank(edge.getSource()) || !nodeIds.contains(edge.getSource())) {
                throw new IllegalArgumentException("边源节点无效: " + edgeRef);
            }
            if (StringUtils.isBlank(edge.getTarget()) || !nodeIds.contains(edge.getTarget())) {
                throw new IllegalArgumentException("边目标节点无效: " + edgeRef);
            }
            if (edge.getType() == null) {
                throw new IllegalArgumentException("边类型不能为空: " + edgeRef);
            }
        }
    }

    /**
     * 校验节点中变量声明的 type 必填性。
     * <p>
     * START 节点的 inputs 和 FILL_SLOT 节点的 slots 中，
     * 每个 VariableDeclaration 必须显式声明 type。
     * </p>
     *
     * @param canvasFlowJson 画布JSON对象
     */
    private void validateNodeVariableTypes(CanvasFlowJson canvasFlowJson) {
        if (canvasFlowJson.getNodes() == null) {
            return;
        }
        for (CanvasNodeJson node : canvasFlowJson.getNodes()) {
            if (FlowNodeType.START.getCode().equals(node.getType())) {
                validateVariableDeclarations(node, "inputs", "开始节点入参");
            } else if (FlowNodeType.FILL_SLOT.getCode().equals(node.getType())) {
                validateVariableDeclarations(node, "slots", "信息收集节点槽位");
            }
        }
    }

    /**
     * 校验节点 config 中指定字段的变量声明列表是否均声明了 type。
     *
     * @param node       画布节点
     * @param fieldName  变量声明列表字段名（inputs 或 slots）
     * @param label      错误提示标签
     */
    private void validateVariableDeclarations(CanvasNodeJson node, String fieldName, String label) {
        if (node.getConfig() == null) {
            return;
        }
        JSONObject config = JSON.parseObject(JSON.toJSONString(node.getConfig()));
        if (config == null) {
            return;
        }
        JSONArray declarations = config.getJSONArray(fieldName);
        if (declarations == null || declarations.isEmpty()) {
            return;
        }
        for (int i = 0; i < declarations.size(); i++) {
            JSONObject decl = declarations.getJSONObject(i);
            if (decl == null) {
                continue;
            }
            String name = decl.getString("name");
            String type = decl.getString("type");
            if (StringUtils.isBlank(type)) {
                throw new IllegalArgumentException(
                        label + "必须声明 type: " + (StringUtils.isNotBlank(name) ? name : "第" + (i + 1) + "个参数"));
            }
        }
    }
}
