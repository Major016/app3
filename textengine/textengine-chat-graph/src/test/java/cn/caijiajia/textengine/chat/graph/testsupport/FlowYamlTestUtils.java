package cn.caijiajia.textengine.chat.graph.testsupport;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程 YAML 测试工具，用于把 PRD 风格 YAML 转换为编译器使用的 CanvasFlowJson。
 *
 * @author TextEngine
 * @since 1.0
 */
public final class FlowYamlTestUtils {

    /** 测试用二级退款流程 YAML 资源路径。 */
    private static final String VAS_L2_REFUND_RESOURCE = "/flows/vas-l2-refund.yaml";

    /**
     * 禁止实例化工具类。
     */
    private FlowYamlTestUtils() {
    }

    /**
     * 加载测试用二级退款流程 YAML 并转换为 CanvasFlowJson。
     *
     * @return 画布流程 JSON
     */
    public static CanvasFlowJson loadVasL2RefundCanvasFlowJson() {
        return yamlToCanvasFlowJson(loadResourceAsString(VAS_L2_REFUND_RESOURCE));
    }

    /**
     * 加载测试用二级退款流程 YAML 并转换为数据库 configContent JSON 字符串。
     *
     * @return 数据库 configContent JSON 字符串
     */
    public static String loadVasL2RefundConfigJson() {
        return yamlToConfigJson(loadResourceAsString(VAS_L2_REFUND_RESOURCE));
    }

    /**
     * 将 PRD 风格 YAML 转换为数据库 configContent JSON 字符串。
     *
     * @param yaml PRD 风格流程 YAML
     * @return 数据库 configContent JSON 字符串
     */
    public static String yamlToConfigJson(String yaml) {
        return JSON.toJSONString(yamlToCanvasFlowJson(yaml));
    }

    /**
     * 将 PRD 风格 YAML 转换为 CanvasFlowJson。
     *
     * @param yaml PRD 风格流程 YAML
     * @return 画布流程 JSON
     */
    public static CanvasFlowJson yamlToCanvasFlowJson(String yaml) {
        Map<String, Object> root = loadYamlAsMap(normalizeYamlTags(yaml));
        CanvasFlowJson canvasFlowJson = new CanvasFlowJson();
        canvasFlowJson.setSchemaVersion("test-yaml-v1");
        canvasFlowJson.setFlowCode(toStringValue(root.get("code")));
        canvasFlowJson.setFlowName(toStringValue(root.get("name")));

        List<CanvasNodeJson> nodes = new ArrayList<CanvasNodeJson>();
        List<CanvasEdgeJson> edges = new ArrayList<CanvasEdgeJson>();
        List<Map<String, Object>> yamlNodes = castMapList(root.get("nodes"));
        for (Map<String, Object> yamlNode : yamlNodes) {
            CanvasNodeJson node = toCanvasNode(yamlNode);
            nodes.add(node);
            if (FlowNodeType.START.getCode().equals(node.getType())) {
                canvasFlowJson.setStartNodeId(node.getId());
            }
            edges.addAll(toCanvasEdges(node.getId(), castMapList(yamlNode.get("edges"))));
        }
        canvasFlowJson.setNodes(nodes);
        canvasFlowJson.setEdges(edges);
        return canvasFlowJson;
    }

    /**
     * 将 YAML tag 行转换为普通 type 字段，便于 SnakeYAML 解析。
     *
     * @param yaml 原始 YAML
     * @return 去 tag 后的 YAML
     */
    private static String normalizeYamlTags(String yaml) {
        return yaml.replaceAll("(?m)^(\\s*)-\\s*!<([^>]+)>\\s*$", "$1- nodeType: $2");
    }

    /**
     * 将 YAML 字符串解析为 Map。
     *
     * @param yaml YAML 字符串
     * @return YAML 根 Map
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadYamlAsMap(String yaml) {
        return new Yaml().loadAs(yaml, LinkedHashMap.class);
    }

    /**
     * 将 YAML 节点转换为 CanvasNodeJson。
     *
     * @param yamlNode YAML 节点 Map
     * @return 画布节点 JSON
     */
    private static CanvasNodeJson toCanvasNode(Map<String, Object> yamlNode) {
        CanvasNodeJson node = new CanvasNodeJson();
        node.setId(toStringValue(yamlNode.get("code")));
        node.setName(toStringValue(yamlNode.get("name")));
        node.setType(toStringValue(yamlNode.get("nodeType")));
        node.setConfig(toNodeConfig(yamlNode));
        return node;
    }

    /**
     * 从 YAML 节点中抽取节点配置字段。
     *
     * @param yamlNode YAML 节点 Map
     * @return 节点配置 JSON 对象
     */
    private static JSONObject toNodeConfig(Map<String, Object> yamlNode) {
        JSONObject config = new JSONObject();
        for (Map.Entry<String, Object> entry : yamlNode.entrySet()) {
            String key = entry.getKey();
            if (!"nodeType".equals(key) && !"code".equals(key) && !"name".equals(key) && !"edges".equals(key)) {
                config.put(key, entry.getValue());
            }
        }
        return config;
    }

    /**
     * 将 YAML 边列表转换为 CanvasEdgeJson 列表。
     *
     * @param sourceNodeId 来源节点 ID
     * @param yamlEdges YAML 边列表
     * @return 画布边 JSON 列表
     */
    private static List<CanvasEdgeJson> toCanvasEdges(String sourceNodeId, List<Map<String, Object>> yamlEdges) {
        List<CanvasEdgeJson> edges = new ArrayList<CanvasEdgeJson>();
        for (int index = 0; index < yamlEdges.size(); index++) {
            Map<String, Object> yamlEdge = yamlEdges.get(index);
            CanvasEdgeJson edge = new CanvasEdgeJson();
            edge.setId(sourceNodeId + "_" + toStringValue(yamlEdge.get("to")) + "_" + index);
            edge.setSource(sourceNodeId);
            edge.setTarget(toStringValue(yamlEdge.get("to")));
            edge.setType(toStringValue(yamlEdge.get("nodeType")));
            edge.setLabel(toStringValue(yamlEdge.get("label")));
            edge.setExpression(toStringValue(yamlEdge.get("expression")));
            @SuppressWarnings("unchecked")
            List<String> examples = yamlEdge.get("userSay") != null
                    ? Collections.singletonList(toStringValue(yamlEdge.get("userSay")))
                    : null;
            edge.setExamples(examples);
            edges.add(edge);
        }
        return edges;
    }

    /**
     * 将对象安全转换为字符串。
     *
     * @param value 原始对象
     * @return 字符串值
     */
    private static String toStringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 将对象转换为 Map 列表。
     *
     * @param value 原始对象
     * @return Map 列表
     */
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> castMapList(Object value) {
        if (value == null) {
            return new ArrayList<Map<String, Object>>();
        }
        return (List<Map<String, Object>>) value;
    }

    /**
     * 读取 classpath 资源为字符串。
     *
     * @param resourcePath classpath 资源路径
     * @return 资源文本
     */
    private static String loadResourceAsString(String resourcePath) {
        InputStream inputStream = FlowYamlTestUtils.class.getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new IllegalStateException("Test resource not found: " + resourcePath);
        }
        try {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read test resource: " + resourcePath, ex);
        }
    }
}
