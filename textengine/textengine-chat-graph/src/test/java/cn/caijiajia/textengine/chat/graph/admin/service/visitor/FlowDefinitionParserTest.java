package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.CallApiNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReplyNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.StartNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * FlowDefinitionParser 单元测试。
 * <p>
 * 测试YAML解析和Visitor回调的正确性。
 * <p>
 * 使用 FlowYamlConstructor 解析 YAML，然后校验并遍历。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
public class FlowDefinitionParserTest {

    /**
     * 解析 YAML 并遍历 Visitor。
     * <p>
     * 使用 FlowYamlConstructor 解析 YAML，然后校验并遍历。
     *
     * @param yaml     YAML 字符串
     * @param visitors Visitor 数组
     * @return 校验错误列表
     */
    private List<ValidationError> parseAndWalk(String yaml, FlowDefinitionVisitor... visitors) {
        List<ValidationError> errors = new ArrayList<>();

        try {
            // 每次解析创建新的 Constructor 实例（非线程安全）
            FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
            Yaml yamlParser = new Yaml(constructor);
            FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
            if (definition == null) {
                definition = new FlowDefinition();
            }

            // 收集校验错误
            errors.addAll(constructor.getErrors());
            errors.addAll(definition.validateProps());

            // 校验通过时遍历 visitor
            if (errors.isEmpty()) {
                definition.accept(visitors);
            }
        } catch (Exception e) {
            // 捕获解析异常，转为 ValidationError
            errors.add(ValidationError.error("yaml", "YAML解析错误: " + e.getMessage()));
        }

        return errors;
    }

    /**
     * 仅校验 YAML，不遍历 Visitor。
     *
     * @param yaml YAML 字符串
     * @return 校验错误列表
     */
    private List<ValidationError> validateOnly(String yaml) {
        List<ValidationError> errors = new ArrayList<>();

        try {
            FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
            Yaml yamlParser = new Yaml(constructor);
            FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
            if (definition == null) {
                definition = new FlowDefinition();
            }

            errors.addAll(constructor.getErrors());
            errors.addAll(definition.validateProps());
        } catch (Exception e) {
            // 捕获解析异常，转为 ValidationError
            errors.add(ValidationError.error("yaml", "YAML解析错误: " + e.getMessage()));
        }

        return errors;
    }

    // ======================== YAML解析测试 ========================

    @Test
    public void testEmptyYaml() {
        // Arrange - 空YAML会因为缺少start节点而校验失败
        String yaml = "";
        List<String> calls = new ArrayList<>();
        FlowDefinitionVisitor visitor = new TestVisitor(calls);

        // Act - 返回错误列表
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage() != null &&
                e.getMessage().contains("节点列表") &&
                "nodes".equals(e.getPath())));
    }

    @Test
    public void testVendorParams() {
        // Arrange - 需要完整的流程配置
        String yaml = "vendorParams:\n" +
                "  - name: uid\n" +
                "    desc: 用户ID\n" +
                "    type: string\n" +
                "  - name: phone\n" +
                "    desc: 手机号\n" +
                "    type: string\n" +
                "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertTrue(errors.isEmpty());
        assertTrue(calls.contains("enterFlow"));
        assertTrue(calls.stream().anyMatch(c -> c.startsWith("visitVendorParam:uid:")));
        assertTrue(calls.stream().anyMatch(c -> c.startsWith("visitVendorParam:phone:")));
        assertTrue(calls.contains("exitFlow"));
    }

    @Test
    public void testStartNode() {
        // Arrange - 完整的最小流程：start -> return
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertTrue(errors.isEmpty());
        assertTrue(calls.stream().anyMatch(c -> c.contains("enterNode:start")));
        assertTrue(calls.stream().anyMatch(c -> c.contains("visitEdge:direct")));
        assertTrue(calls.stream().anyMatch(c -> c.contains("exitNode:start")));
    }

    @Test
    public void testMultipleNodes() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查登录\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: welcome\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: login_prompt\n" +
                "        label: default\n" +
                "  - !<reply>\n" +
                "    code: welcome\n" +
                "    name: 欢迎\n" +
                "    type: llm\n" +
                "    prompt: 你好\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: end\n" +
                "        label: 结束\n" +
                "  - !<reply>\n" +
                "    code: login_prompt\n" +
                "    name: 登录提示\n" +
                "    type: config\n" +
                "    reply: 请先登录\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: end\n" +
                "        label: 结束\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertTrue(errors.isEmpty());
        int startEnter = calls.indexOf(calls.stream().filter(c -> c.contains("enterNode:start")).findFirst().orElse(""));
        int checkEnter = calls.indexOf(calls.stream().filter(c -> c.contains("enterNode:judgement:check")).findFirst().orElse(""));
        assertTrue(startEnter < checkEnter);
        assertTrue(calls.stream().anyMatch(c -> c.contains("visitEdge:direct")));
        assertTrue(calls.stream().anyMatch(c -> c.contains("visitEdge:condition")));
    }

    @Test
    public void testCallApiNode() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: query_order\n" +
                "  - !<callApi>\n" +
                "    code: query_order\n" +
                "    name: 查询订单\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 服务异常\n" +
                "    params:\n" +
                "      - name: uid\n" +
                "        mode: literal\n" +
                "        value: test123\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        label: default\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertTrue(errors.isEmpty());
        assertTrue(calls.stream().anyMatch(c -> c.contains("enterNode:callApi:query_order")));
        // 验证CallApiNode特化回调被调用
        assertTrue(calls.stream().anyMatch(c -> c.contains("visitCallApiNode:query_order")));
    }

    @Test
    public void testConditionEdge() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: check\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: yes\n" +
                "        label: 已登录\n" +
                "        expression: \"vendorParam.isLoggedIn == '1'\"\n" +
                "      - !<condition>\n" +
                "        to: no\n" +
                "        label: default\n" +
                "  - !<return>\n" +
                "    code: yes\n" +
                "    name: 是\n" +
                "  - !<return>\n" +
                "    code: no\n" +
                "    name: 否\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertTrue(errors.isEmpty());
        assertTrue(calls.stream().anyMatch(c -> c.contains("visitEdge:condition")));
        assertEquals(3, visitor.getEdgeCount()); // 1 direct + 2 condition
    }

    @Test
    public void testUserSayEdge() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: welcome\n" +
                "  - !<reply>\n" +
                "    code: welcome\n" +
                "    name: 欢迎\n" +
                "    type: llm\n" +
                "    prompt: 你好\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: end\n" +
                "        label: 用户确认\n" +
                "        examples: [是的, 帮我退]\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertTrue(errors.isEmpty());
        assertTrue(calls.stream().anyMatch(c -> c.contains("visitEdge:userSay")));
    }

    // ======================== 多Visitor支持测试 ========================

    @Test
    public void testMultipleVisitors() {
        // Arrange
        String yaml = "vendorParams:\n" +
                "  - name: uid\n" +
                "    desc: 用户ID\n" +
                "    type: string\n" +
                "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls1 = new ArrayList<>();
        List<String> calls2 = new ArrayList<>();
        TestVisitor visitor1 = new TestVisitor(calls1);
        TestVisitor visitor2 = new TestVisitor(calls2);

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor1, visitor2);

        // Assert
        assertTrue(errors.isEmpty());
        assertEquals(calls1, calls2);
    }

    // ======================== 异常处理测试 ========================

    @Test
    public void testInvalidYamlSyntax() {
        // Arrange
        String yaml = "invalid: [unclosed";
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertFalse(errors.isEmpty());
        // YAML语法错误，path应该是 "yaml"
        assertTrue(errors.stream().anyMatch(e ->
                e.getPath() != null &&
                "yaml".equals(e.getPath())));
    }

    @Test
    public void testNodeMissingTag() {
        // Arrange - 节点没有Tag（SnakeYAML会解析为普通Map，无法转为FlowNode）
        String yaml = "nodes:\n" +
                "  - code: start\n" +  // 没有 !<start> Tag
                "    name: 入口\n";
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert - SnakeYAML会报错或解析为null
        assertFalse(errors.isEmpty());
        // 没有Tag的节点解析失败或校验失败，path应包含 "nodes"
        assertTrue(errors.stream().anyMatch(e ->
                e.getPath() != null &&
                e.getPath().contains("nodes")));
    }


    @Test
    public void testUnknownNodeTag() {
        // 使用 !<end> 这个未注册的标签
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct1>\n" +
                "        to: end\n" +
                "  - !<end>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        List<ValidationError> errors = validateOnly(yaml);

        System.out.println("===== Errors: " + errors.size() + " =====");
        for (ValidationError e : errors) {
            System.out.println("  [ERROR] " + e.getMessage());
            System.out.println("     Path: " + e.getPath());
        }

        // 应该有错误，因为 !<end> 不是已注册的节点类型，且 !<direct1> 不是已注册的边类型
        assertFalse("未知标签应该产生错误", errors.isEmpty());
        // path 应该是行号格式 line:N
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage() != null &&
                e.getMessage().contains("end") &&
                e.getPath() != null &&
                e.getPath().startsWith("line:")));
    }

    // ======================== 校验测试 ========================

    @Test
    public void testValidationMissingStartNode() {
        // Arrange - 没有start节点
        String yaml = "nodes:\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage() != null &&
                e.getMessage().contains("start") &&
                "nodes".equals(e.getPath())));
    }

    @Test
    public void testValidationEdgeTargetNotFound() {
        // Arrange - 边目标节点不存在
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: not_exist\n";  // 目标节点不存在
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        List<ValidationError> errors = parseAndWalk(yaml, visitor);

        // Assert
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage() != null &&
                e.getMessage().contains("not_exist") &&
                e.getPath().contains(".edges[")));
    }

    @Test
    public void testValidateOnly() {
        // Arrange - 校验失败的情况
        String yaml = "nodes:\n" +
                "  - !<return>\n" +  // 没有start节点
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        List<ValidationError> errors = validateOnly(yaml);

        // Assert - 返回错误列表
        assertFalse(errors.isEmpty());
        // 没有start节点，path应该是 "nodes"
        assertTrue(errors.stream().anyMatch(e ->
                e.getMessage() != null &&
                e.getMessage().contains("start") &&
                "nodes".equals(e.getPath())));
    }

    @Test
    public void testValidateOnlyValid() {
        // Arrange - 校验通过的情况
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        List<ValidationError> errors = validateOnly(yaml);

        // Assert - 返回空列表
        assertTrue(errors.isEmpty());
    }

    // ==================== 测试辅助类 ====================

    /**
     * 测试用Visitor实现，记录所有调用。
     */
    private static class TestVisitor implements FlowDefinitionVisitor {

        private final List<String> calls;
        private FlowNode lastNode;
        private FlowEdge lastEdge;
        private int edgeCount = 0;

        public TestVisitor(List<String> calls) {
            this.calls = calls;
        }

        @Override
        public void enterFlow(FlowDefinition definition) {
            calls.add("enterFlow");
        }

        @Override
        public void visitVendorParam(VendorParamDefinition param) {
            calls.add("visitVendorParam:" + param.getName() + ":" + param.getDesc() + ":" + param.getType());
        }

        @Override
        public void enterNode(FlowNode node) {
            calls.add("enterNode:" + node.getNodeType().getCode() + ":" + node.getCode() + ":" + node.getName());
            this.lastNode = node;
        }

        @Override
        public void visitEdge(FlowEdge edge, FlowNode sourceNode) {
            calls.add("visitEdge:" + edge.getEdgeType().getCode() + ":" + sourceNode.getCode());
            this.lastEdge = edge;
            this.edgeCount++;
        }

        @Override
        public void exitNode(FlowNode node) {
            calls.add("exitNode:" + node.getCode());
        }

        @Override
        public void exitFlow(FlowDefinition definition) {
            calls.add("exitFlow");
        }

        // ==================== 节点特化回调 ====================

        @Override
        public void visitStartNode(StartNode node) {
            calls.add("visitStartNode:" + node.getCode());
        }

        @Override
        public void visitReplyNode(ReplyNode node) {
            calls.add("visitReplyNode:" + node.getCode());
        }

        @Override
        public void visitCallApiNode(CallApiNode node) {
            calls.add("visitCallApiNode:" + node.getCode());
        }

        public FlowNode getLastNode() {
            return lastNode;
        }

        public FlowEdge getLastEdge() {
            return lastEdge;
        }

        public int getEdgeCount() {
            return edgeCount;
        }
    }
}
