package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.JsonBuildingVisitor;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JsonBuildingVisitor 单元测试。
 * <p>
 * 测试YAML转换为JSON definition_content的正确性。
 * <p>
 * JSON输出格式：
 * <pre>
 * {
 *   "schemaVersion": "1.0",
 *   "flowCode": "vasRefundFlow",
 *   "startNodeId": "n_start",
 *   "nodes": [{"id": "n_start", "type": "start", "name": "开始", "config": {...}}],
 *   "edges": [{"source": "n_start", "target": "n_reply_welcome", "type": "direct"}]
 * }
 * </pre>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class JsonBuildingVisitorTest {

    private static final String FLOW_CODE = "testFlow";

    /**
     * 解析 YAML 并遍历 Visitor。
     * <p>
     * 使用 FlowYamlConstructor 解析 YAML，然后遍历 visitor（无论校验是否通过）。
     *
     * @param yaml     YAML 字符串
     * @param visitors Visitor 数组
     * @return 解析后的 FlowDefinition
     */
    private FlowDefinition parseAndWalk(String yaml, FlowDefinitionVisitor... visitors) {
        // 每次解析创建新的 Constructor 实例（非线程安全）
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        Yaml yamlParser = new Yaml(constructor);
        FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
        if (definition == null) {
            definition = new FlowDefinition();
        }

        // 无论校验是否通过，都遍历 visitor
        definition.accept(visitors);

        return definition;
    }

    // ======================== 基础结构测试 ========================

    /**
     * 测试空YAML生成基础JSON结构。
     * <p>
     * 空YAML不满足校验规则（需要至少一个start节点），此处仅测试JSON结构生成。
     */
    @Test
    public void testEmptyYaml() {
        // Arrange - 使用最小有效流程
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        String json = visitor.getDefinitionContent();
        assertNotNull(json);

        JSONObject root = visitor.getRoot();
        assertTrue(root.containsKey("schemaVersion"));
        assertTrue(root.containsKey("flowCode"));
        assertTrue(root.containsKey("nodes"));
        assertTrue(root.containsKey("edges"));
        assertTrue(root.containsKey("startNodeId"));

        assertEquals("1.0", root.getString("schemaVersion"));
        assertEquals(FLOW_CODE, root.getString("flowCode"));
        assertEquals(2, visitor.getNodes().size());
        assertEquals(1, visitor.getEdges().size());
    }

    /**
     * 测试JSON输出格式正确。
     */
    @Test
    public void testJsonFormat() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        String json = visitor.getDefinitionContent();
        assertTrue(json.startsWith("{"));
        assertTrue(json.endsWith("}"));
        assertTrue(json.contains("\"schemaVersion\""));
        assertTrue(json.contains("\"flowCode\""));
        assertTrue(json.contains("\"nodes\""));
        assertTrue(json.contains("\"edges\""));
    }

    /**
     * 测试schemaVersion字段。
     */
    @Test
    public void testSchemaVersion() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject root = visitor.getRoot();
        assertEquals("1.0", root.getString("schemaVersion"));
    }

    /**
     * 测试flowCode字段。
     */
    @Test
    public void testFlowCode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        String customFlowCode = "vasRefundFlow";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(customFlowCode);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject root = visitor.getRoot();
        assertEquals(customFlowCode, root.getString("flowCode"));
    }

    // ======================== startNodeId测试 ========================

    /**
     * 测试startNodeId设置（第一个节点）。
     */
    @Test
    public void testStartNodeId() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject root = visitor.getRoot();
        assertEquals("start", root.getString("startNodeId"));
        assertEquals("start", visitor.getStartNodeId());
    }

    /**
     * 测试startNodeId为第一个节点的code。
     */
    @Test
    public void testStartNodeIdIsFirstNodeCode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_welcome\n" +
                "  - !<reply>\n" +
                "    code: n_welcome\n" +
                "    name: 欢迎\n" +
                "    type: config\n" +
                "    reply: 你好\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: n_end\n" +
                "        label: 结束\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        assertEquals("n_start", visitor.getStartNodeId());
    }

    // ======================== 节点转换测试 ========================

    /**
     * 测试start节点转换。
     */
    @Test
    public void testStartNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    inputs:\n" +
                "      - name: uid\n" +
                "        desc: 用户ID\n" +
                "        type: string\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(2, nodes.size());

        JSONObject node = nodes.getJSONObject(0);
        assertEquals("n_start", node.getString("id"));
        assertEquals("start", node.getString("type"));
        assertEquals("入口", node.getString("name"));

        // 验证inputs在config中
        assertTrue(node.containsKey("config"));
        JSONObject config = node.getJSONObject("config");
        assertTrue(config.containsKey("inputs"));
        JSONArray inputs = config.getJSONArray("inputs");
        assertEquals(1, inputs.size());
    }

    /**
     * 测试reply节点转换。
     */
    @Test
    public void testReplyNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_welcome\n" +
                "  - !<reply>\n" +
                "    code: n_welcome\n" +
                "    name: 欢迎\n" +
                "    type: llm\n" +
                "    prompt: 你好，有什么可以帮助您的？\n" +
                "    maxStayCount: 3\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: n_end\n" +
                "        label: 结束\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(3, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_welcome", node.getString("id"));
        assertEquals("reply", node.getString("type"));
        assertEquals("欢迎", node.getString("name"));

        // 验证其他属性在config中
        JSONObject config = node.getJSONObject("config");
        assertEquals("llm", config.getString("type"));
        assertEquals("你好，有什么可以帮助您的？", config.getString("prompt"));
        assertEquals(3, config.getInteger("maxStayCount").intValue());
    }

    /**
     * 测试callApi节点转换。
     */
    @Test
    public void testCallApiNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_query_order\n" +
                "  - !<callApi>\n" +
                "    code: n_query_order\n" +
                "    name: 查询订单\n" +
                "    service: rQueryOrder\n" +
                "    exceptionHandling: transferToHuman\n" +
                "    exceptionReply: 服务异常\n" +
                "    params:\n" +
                "      - param: uid\n" +
                "        mode: literal\n" +
                "        value: test\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 默认\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(3, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_query_order", node.getString("id"));
        assertEquals("callApi", node.getString("type"));
        assertEquals("查询订单", node.getString("name"));

        JSONObject config = node.getJSONObject("config");
        assertEquals("rQueryOrder", config.getString("service"));
        assertEquals("transferToHuman", config.getString("exceptionHandling"));
        assertTrue(config.containsKey("params"));
    }

    /**
     * 测试judgement节点转换。
     */
    @Test
    public void testJudgementNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_check_login\n" +
                "  - !<judgement>\n" +
                "    code: n_check_login\n" +
                "    name: 检查登录\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 已登录\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 未登录\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(3, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_check_login", node.getString("id"));
        assertEquals("judgement", node.getString("type"));
        assertEquals("检查登录", node.getString("name"));
    }

    /**
     * 测试fillSlot节点转换。
     */
    @Test
    public void testFillSlotNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_collect_info\n" +
                "  - !<fillSlot>\n" +
                "    code: n_collect_info\n" +
                "    name: 收集信息\n" +
                "    collectPrompt: 请提供退款原因\n" +
                "    slots:\n" +
                "      - name: refundReason\n" +
                "        desc: 退款原因\n" +
                "        type: string\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 默认\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(3, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_collect_info", node.getString("id"));
        assertEquals("fillSlot", node.getString("type"));

        JSONObject config = node.getJSONObject("config");
        JSONArray slots = config.getJSONArray("slots");
        assertEquals(1, slots.size());
    }

    /**
     * 测试subFlow节点转换。
     */
    @Test
    public void testSubFlowNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_call_query\n" +
                "  - !<subFlow>\n" +
                "    code: n_call_query\n" +
                "    name: 调用查询子流程\n" +
                "    subFlowCode: vasQueryOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 默认\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(3, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_call_query", node.getString("id"));
        assertEquals("subFlow", node.getString("type"));

        JSONObject config = node.getJSONObject("config");
        assertEquals("vasQueryOrder", config.getString("subFlowCode"));
    }

    /**
     * 测试return节点转换。
     */
    @Test
    public void testReturnNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n" +
                "    outputs:\n" +
                "      - name: result\n" +
                "        from: slotVars.result\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(2, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_end", node.getString("id"));
        assertEquals("return", node.getString("type"));

        JSONObject config = node.getJSONObject("config");
        assertTrue(config.containsKey("outputs"));
    }

    /**
     * 测试transferToHuman节点转换。
     */
    @Test
    public void testTransferToHumanNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_transfer\n" +
                "  - !<transferToHuman>\n" +
                "    code: n_transfer\n" +
                "    name: 转人工\n" +
                "    reply: 正在为您转接人工客服\n" +
                "    reason: 用户请求转人工\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(2, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_transfer", node.getString("id"));
        assertEquals("transferToHuman", node.getString("type"));

        JSONObject config = node.getJSONObject("config");
        assertEquals("正在为您转接人工客服", config.getString("reply"));
    }

    /**
     * 测试escalate节点转换。
     */
    @Test
    public void testEscalateNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_escalate\n" +
                "  - !<escalate>\n" +
                "    code: n_escalate\n" +
                "    name: 升级处理\n" +
                "    targetFlow: crisisHandle\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray nodes = visitor.getNodes();
        assertEquals(2, nodes.size());

        JSONObject node = nodes.getJSONObject(1);
        assertEquals("n_escalate", node.getString("id"));
        assertEquals("escalate", node.getString("type"));

        JSONObject config = node.getJSONObject("config");
        assertEquals("crisisHandle", config.getString("targetFlow"));
    }

    // ======================== 边转换测试 ========================

    /**
     * 测试direct边转换。
     */
    @Test
    public void testDirectEdge() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_next\n" +
                "  - !<return>\n" +
                "    code: n_next\n" +
                "    name: 下一个\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray edges = visitor.getEdges();
        assertEquals(1, edges.size());

        JSONObject edge = edges.getJSONObject(0);
        assertEquals("direct", edge.getString("type"));
        assertEquals("n_start", edge.getString("source"));
        assertEquals("n_next", edge.getString("target"));
        // edge不应该有id字段
        assertFalse(edge.containsKey("id"));
    }

    /**
     * 测试condition边转换。
     */
    @Test
    public void testConditionEdge() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_check\n" +
                "  - !<judgement>\n" +
                "    code: n_check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_welcome\n" +
                "        label: 已登录\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 默认\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_welcome\n" +
                "    name: 欢迎\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray edges = visitor.getEdges();
        assertEquals(3, edges.size());

        JSONObject edge = edges.getJSONObject(1);
        assertEquals("condition", edge.getString("type"));
        assertEquals("n_check", edge.getString("source"));
        assertEquals("n_welcome", edge.getString("target"));
        assertEquals("已登录", edge.getString("label"));
        assertEquals("vendorParam.isLoggedIn == '1'", edge.getString("expression"));
    }

    /**
     * 测试condition边默认分支（expression为null）。
     */
    @Test
    public void testConditionEdgeWithNullExpression() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_check\n" +
                "  - !<judgement>\n" +
                "    code: n_check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_fallback\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_fallback\n" +
                "    name: 默认\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray edges = visitor.getEdges();
        assertEquals(2, edges.size());

        JSONObject edge = edges.getJSONObject(1);
        assertEquals("condition", edge.getString("type"));
        assertEquals("n_check", edge.getString("source"));
        assertEquals("n_fallback", edge.getString("target"));
        assertTrue(edge.containsKey("expression"));
    }

    /**
     * 测试userSay边转换。
     */
    @Test
    public void testUserSayEdge() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_welcome\n" +
                "  - !<reply>\n" +
                "    code: n_welcome\n" +
                "    name: 欢迎\n" +
                "    type: llm\n" +
                "    prompt: 你好\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: n_next\n" +
                "        label: 用户确认\n" +
                "        examples:\n" +
                "          - 是的\n" +
                "          - 帮我退\n" +
                "          - 确认退款\n" +
                "  - !<return>\n" +
                "    code: n_next\n" +
                "    name: 下一个\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray edges = visitor.getEdges();
        assertEquals(2, edges.size());

        JSONObject edge = edges.getJSONObject(1);
        assertEquals("userSay", edge.getString("type"));
        assertEquals("n_welcome", edge.getString("source"));
        assertEquals("n_next", edge.getString("target"));
        assertEquals("用户确认", edge.getString("label"));

        JSONArray examples = edge.getJSONArray("examples");
        assertEquals(3, examples.size());
        assertEquals("是的", examples.getString(0));
        assertEquals("帮我退", examples.getString(1));
        assertEquals("确认退款", examples.getString(2));
    }

    /**
     * 测试边不包含id字段。
     */
    @Test
    public void testEdgeDoesNotHaveId() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONArray edges = visitor.getEdges();
        assertEquals(1, edges.size());
        JSONObject edge = edges.getJSONObject(0);
        // 确保edge没有id字段
        assertFalse(edge.containsKey("id"));
    }

    // ======================== 完整流程测试 ========================

    /**
     * 测试完整流程转换。
     */
    @Test
    public void testCompleteFlow() {
        // Arrange
        String yaml = "vendorParams:\n" +
                "  - name: uid\n" +
                "    desc: 用户ID\n" +
                "    type: string\n" +
                "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_check_login\n" +
                "  - !<judgement>\n" +
                "    code: n_check_login\n" +
                "    name: 检查登录\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_welcome\n" +
                "        label: 已登录\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: n_login_prompt\n" +
                "        label: 未登录\n" +
                "        expression: null\n" +
                "  - !<reply>\n" +
                "    code: n_welcome\n" +
                "    name: 欢迎\n" +
                "    type: llm\n" +
                "    prompt: 你好，有什么可以帮助您的？\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: n_end\n" +
                "        label: 结束\n" +
                "        examples:\n" +
                "          - 再见\n" +
                "  - !<reply>\n" +
                "    code: n_login_prompt\n" +
                "    name: 登录提示\n" +
                "    type: config\n" +
                "    reply: 请先登录\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject root = visitor.getRoot();

        // 验证根字段
        assertEquals("1.0", root.getString("schemaVersion"));
        assertEquals(FLOW_CODE, root.getString("flowCode"));
        assertEquals("n_start", root.getString("startNodeId"));

        // 验证nodes
        JSONArray nodes = visitor.getNodes();
        assertEquals(5, nodes.size());

        // 验证节点顺序和type
        assertEquals("start", nodes.getJSONObject(0).getString("type"));
        assertEquals("judgement", nodes.getJSONObject(1).getString("type"));
        assertEquals("reply", nodes.getJSONObject(2).getString("type"));
        assertEquals("reply", nodes.getJSONObject(3).getString("type"));
        assertEquals("return", nodes.getJSONObject(4).getString("type"));

        // 验证edges
        JSONArray edges = visitor.getEdges();
        assertEquals(4, edges.size());

        // 验证边的source字段正确
        assertEquals("n_start", edges.getJSONObject(0).getString("source"));
        assertEquals("n_check_login", edges.getJSONObject(1).getString("source"));
        assertEquals("n_check_login", edges.getJSONObject(2).getString("source"));
        assertEquals("n_welcome", edges.getJSONObject(3).getString("source"));

        // 验证JSON输出
        String json = visitor.getDefinitionContent();
        assertNotNull(json);
        assertTrue(json.length() > 100);
    }

    /**
     * 测试JSON输出可被正确解析。
     */
    @Test
    public void testJsonOutputIsParsable() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);
        String json = visitor.getDefinitionContent();

        // Assert - 解析JSON不应抛出异常
        JSONObject parsed = JSONObject.parseObject(json);
        assertNotNull(parsed);
        assertTrue(parsed.containsKey("schemaVersion"));
        assertTrue(parsed.containsKey("flowCode"));
        assertTrue(parsed.containsKey("startNodeId"));
        assertTrue(parsed.containsKey("nodes"));
        assertTrue(parsed.containsKey("edges"));
    }

    // ======================== 边界情况测试 ========================

    /**
     * 测试节点无出边（return节点）。
     */
    @Test
    public void testNodeWithoutEdges() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        assertEquals(2, visitor.getNodes().size());
        assertEquals(1, visitor.getEdges().size());
        assertEquals("n_start", visitor.getStartNodeId());
    }

    /**
     * 测试节点无属性（仅有code和name）。
     */
    @Test
    public void testNodeWithMinimalProps() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_check\n" +
                "  - !<judgement>\n" +
                "    code: n_check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 默认\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject node = visitor.getNodes().getJSONObject(1);
        assertEquals("n_check", node.getString("id"));
        assertEquals("judgement", node.getString("type"));
        assertEquals("检查", node.getString("name"));

        // config存在但为空
        JSONObject config = node.getJSONObject("config");
        assertNotNull(config);
        assertTrue(config.isEmpty());
    }

    /**
     * 测试多节点多边场景。
     */
    @Test
    public void testMultipleNodesAndEdges() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<reply>\n" +
                "    code: n1\n" +
                "    name: 节点1\n" +
                "    type: llm\n" +
                "    prompt: p1\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: n2\n" +
                "        label: l1\n" +
                "        examples: [a, b]\n" +
                "  - !<reply>\n" +
                "    code: n2\n" +
                "    name: 节点2\n" +
                "    type: llm\n" +
                "    prompt: p2\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: n3\n" +
                "        label: l2\n" +
                "        examples: [c, d]\n" +
                "  - !<return>\n" +
                "    code: n3\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        assertEquals(4, visitor.getNodes().size());
        assertEquals(3, visitor.getEdges().size());

        // 验证startNodeId
        assertEquals("n_start", visitor.getStartNodeId());

        // 验证边的source字段按顺序正确
        JSONArray edges = visitor.getEdges();
        assertEquals("n_start", edges.getJSONObject(0).getString("source"));
        assertEquals("n1", edges.getJSONObject(1).getString("source"));
        assertEquals("n2", edges.getJSONObject(2).getString("source"));
    }

    /**
     * 测试节点id字段映射（从code）。
     */
    @Test
    public void testNodeIdMapping() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: my_custom_id\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_end\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject node = visitor.getNodes().getJSONObject(0);
        assertEquals("my_custom_id", node.getString("id"));
        // code字段不应该存在于node中
        assertFalse(node.containsKey("code"));
    }

    /**
     * 测试边的target字段映射（从to）。
     */
    @Test
    public void testEdgeTargetMapping() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_target\n" +
                "  - !<return>\n" +
                "    code: n_target\n" +
                "    name: 目标\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject edge = visitor.getEdges().getJSONObject(0);
        assertEquals("n_target", edge.getString("target"));
        // to字段不应该存在于edge中
        assertFalse(edge.containsKey("to"));
    }

    /**
     * 测试边的type字段映射（从edgeType）。
     */
    @Test
    public void testEdgeTypeMapping() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: n_start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n_check\n" +
                "  - !<judgement>\n" +
                "    code: n_check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n_next\n" +
                "        label: 条件\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: n_end\n" +
                "        label: 默认\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: n_next\n" +
                "    name: 下一个\n" +
                "  - !<return>\n" +
                "    code: n_end\n" +
                "    name: 结束\n";
        JsonBuildingVisitor visitor = new JsonBuildingVisitor(FLOW_CODE);

        // Act
        parseAndWalk(yaml, visitor);

        // Assert
        JSONObject edge = visitor.getEdges().getJSONObject(1);
        assertEquals("condition", edge.getString("type"));
    }
}
