package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.config.dto.ValidationError;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * FlowDefinitionWalker 单元测试。
 * <p>
 * 测试YAML解析和Visitor回调的正确性。
 * <p>
 * 注意：Walker内置校验，校验失败会抛出ValidationException，
 * 因此测试用例需要提供完整的流程配置。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class FlowDefinitionWalkerTest {

    private FlowDefinitionWalker walker;

    @Before
    public void setUp() {
        walker = new FlowDefinitionWalker();
    }

    // ======================== YAML解析测试 ========================

    @Test(expected = ValidationException.class)
    public void testEmptyYaml() {
        // Arrange - 空YAML会因为缺少start节点而校验失败
        String yaml = "";
        List<String> calls = new ArrayList<>();
        FlowDefinitionVisitor visitor = new TestVisitor(calls);

        // Act - 会抛出ValidationException
        walker.walk(yaml, visitor);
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
        walker.walk(yaml, visitor);

        // Assert
        assertTrue(calls.contains("enterFlow"));
        assertTrue(calls.contains("visitVendorParam:uid:用户ID:string"));
        assertTrue(calls.contains("visitVendorParam:phone:手机号:string"));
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
        walker.walk(yaml, visitor);

        // Assert
        assertTrue(calls.contains("enterNode:start:start:入口"));
        assertTrue(calls.contains("visitEdge:direct:start"));
        assertTrue(calls.contains("exitNode:start"));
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
                "        expression: null\n" +
                "  - !<reply>\n" +
                "    code: welcome\n" +
                "    name: 欢迎\n" +
                "    type: llm\n" +
                "    prompt: 你好\n" +
                "  - !<reply>\n" +
                "    code: login_prompt\n" +
                "    name: 登录提示\n" +
                "    type: config\n" +
                "    reply: 请先登录\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        walker.walk(yaml, visitor);

        // Assert
        int startEnter = calls.indexOf("enterNode:start:start:入口");
        int checkEnter = calls.indexOf("enterNode:judgement:check:检查登录");
        assertTrue(startEnter < checkEnter);
        assertTrue(calls.contains("visitEdge:direct:start"));
        assertTrue(calls.contains("visitEdge:condition:check"));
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
                "    params:\n" +
                "      - param: uid\n" +
                "        mode: ref\n" +
                "        from:\n" +
                "          source: vendorParam\n" +
                "          path: uid\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"true\"\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        walker.walk(yaml, visitor);

        // Assert
        assertTrue(calls.contains("enterNode:callApi:query_order:查询订单"));
        // 检查callApi节点的props中包含service
        Map<String, Object> callApiProps = visitor.getNodePropsByCode("query_order");
        assertNotNull(callApiProps);
        assertEquals("rQueryOrder", callApiProps.get("service"));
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
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: yes\n" +
                "    name: 是\n" +
                "  - !<return>\n" +
                "    code: no\n" +
                "    name: 否\n";
        List<String> calls = new ArrayList<>();
        TestVisitor visitor = new TestVisitor(calls);

        // Act
        walker.walk(yaml, visitor);

        // Assert
        assertTrue(calls.contains("visitEdge:condition:check"));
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
        walker.walk(yaml, visitor);

        // Assert
        assertTrue(calls.contains("visitEdge:userSay:welcome"));
        assertNotNull(visitor.getLastEdgeProps());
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
        walker.walk(yaml, visitor1, visitor2);

        // Assert
        assertEquals(calls1, calls2);
    }

    // ======================== 异常处理测试 ========================

    @Test(expected = YamlParseException.class)
    public void testInvalidYamlSyntax() {
        // Arrange
        String yaml = "invalid: [unclosed";
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        walker.walk(yaml, visitor);
    }

    @Test(expected = YamlParseException.class)
    public void testNodeMissingTag() {
        // Arrange - 节点没有Tag
        String yaml = "nodes:\n" +
                "  - code: start\n" +  // 没有 !<start> Tag
                "    name: 入口\n";
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        walker.walk(yaml, visitor);
    }

    @Test(expected = YamlParseException.class)
    public void testEdgeMissingTag() {
        // Arrange - 边没有Tag
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - to: next\n";  // 没有 !<direct> Tag
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        walker.walk(yaml, visitor);
    }

    // ======================== 校验测试 ========================

    @Test(expected = ValidationException.class)
    public void testValidationMissingStartNode() {
        // Arrange - 没有start节点
        String yaml = "nodes:\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        TestVisitor visitor = new TestVisitor(new ArrayList<>());

        // Act
        walker.walk(yaml, visitor);
    }

    @Test(expected = ValidationException.class)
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
        walker.walk(yaml, visitor);
    }

    @Test
    public void testValidateOnly() {
        // Arrange - 校验失败的情况
        String yaml = "nodes:\n" +
                "  - !<return>\n" +  // 没有start节点
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        List<ValidationError> errors = walker.validateOnly(yaml);

        // Assert - 返回错误列表，不抛出异常
        assertFalse(errors.isEmpty());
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
        List<ValidationError> errors = walker.validateOnly(yaml);

        // Assert - 返回空列表
        assertTrue(errors.isEmpty());
    }

    // ==================== 测试辅助类 ====================

    /**
     * 测试用Visitor实现，记录所有调用。
     */
    private static class TestVisitor implements FlowDefinitionVisitor {

        private final List<String> calls;
        private Map<String, Object> lastNodeProps;
        private Map<String, Object> lastEdgeProps;
        private int edgeCount = 0;
        private final java.util.Map<String, Map<String, Object>> nodePropsMap = new java.util.LinkedHashMap<>();

        public TestVisitor(List<String> calls) {
            this.calls = calls;
        }

        @Override
        public void enterFlow() {
            calls.add("enterFlow");
        }

        @Override
        public void visitVendorParam(String name, String desc, String type) {
            calls.add("visitVendorParam:" + name + ":" + desc + ":" + type);
        }

        @Override
        public void enterNode(String nodeType, String code, String name, Map<String, Object> props) {
            calls.add("enterNode:" + nodeType + ":" + code + ":" + name);
            this.lastNodeProps = props;
            if (code != null) {
                nodePropsMap.put(code, props);
            }
        }

        @Override
        public void visitEdge(String edgeType, String nodeCode, Map<String, Object> props) {
            calls.add("visitEdge:" + edgeType + ":" + nodeCode);
            this.lastEdgeProps = props;
            this.edgeCount++;
        }

        @Override
        public void exitNode(String nodeType, String code) {
            calls.add("exitNode:" + code);
        }

        @Override
        public void exitFlow() {
            calls.add("exitFlow");
        }

        public Map<String, Object> getLastNodeProps() {
            return lastNodeProps;
        }

        public Map<String, Object> getLastEdgeProps() {
            return lastEdgeProps;
        }

        public int getEdgeCount() {
            return edgeCount;
        }

        public Map<String, Object> getNodePropsByCode(String code) {
            return nodePropsMap.get(code);
        }
    }
}
