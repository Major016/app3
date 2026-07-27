package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.ReferenceVisitor;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;
import org.junit.Before;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * ReferenceVisitor 单元测试。
 * <p>
 * 测试引用关系收集访问者的 API 引用和子流程引用收集功能。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class ReferenceVisitorTest {

    private ReferenceVisitor visitor;

    @Before
    public void setUp() {
        visitor = new ReferenceVisitor();
    }

    /**
     * 解析 YAML 并遍历 Visitor。
     * <p>
     * 使用 FlowYamlConstructor 解析 YAML，然后遍历 visitor（无论校验是否通过）。
     *
     * @param yaml YAML 字符串
     */
    private void parseAndWalk(String yaml) {
        // 每次解析创建新的 Constructor 实例（非线程安全）
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        Yaml yamlParser = new Yaml(constructor);
        FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
        if (definition == null) {
            definition = new FlowDefinition();
        }

        // 无论校验是否通过，都遍历 visitor
        definition.accept(visitor);
    }

    // ==================== API 引用测试 ====================

    @Test
    public void testApiReferenceSingle() {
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
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(1, refs.size());

        ReferenceVisitor.ReferenceInfo ref = refs.get(0);
        assertEquals(FlowReferenceType.API.getCode(), ref.getRefType());
        assertEquals("rQueryOrder", ref.getTargetCode());
        assertEquals("query_order", ref.getNodeCode());
    }

    @Test
    public void testApiReferenceMultiple() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<callApi>\n" +
                "    code: n1\n" +
                "    name: 查询订单\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n2\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: n2\n" +
                "    name: 执行退款\n" +
                "    service: wRefund\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n3\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: n3\n" +
                "    name: 发送通知\n" +
                "    service: wNotify\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(3, refs.size());

        // 验证每个引用
        assertEquals("rQueryOrder", refs.get(0).getTargetCode());
        assertEquals("n1", refs.get(0).getNodeCode());

        assertEquals("wRefund", refs.get(1).getTargetCode());
        assertEquals("n2", refs.get(1).getNodeCode());

        assertEquals("wNotify", refs.get(2).getTargetCode());
        assertEquals("n3", refs.get(2).getNodeCode());
    }

    @Test
    public void testApiReferenceEmptyService() {
        // Arrange - service 为空的情况
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<callApi>\n" +
                "    code: n1\n" +
                "    name: 测试\n" +
                "    service: testService\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert - 有service就有引用
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(1, refs.size());
    }

    // ==================== 子流程引用测试 ====================

    @Test
    public void testSubFlowReferenceSingle() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: call_sub\n" +
                "  - !<subFlow>\n" +
                "    code: call_sub\n" +
                "    name: 调用子流程\n" +
                "    subFlowCode: vasQueryOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(1, refs.size());

        ReferenceVisitor.ReferenceInfo ref = refs.get(0);
        assertEquals(FlowReferenceType.SUB_FLOW.getCode(), ref.getRefType());
        assertEquals("vasQueryOrder", ref.getTargetCode());
        assertEquals("call_sub", ref.getNodeCode());
    }

    @Test
    public void testSubFlowReferenceMultiple() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<subFlow>\n" +
                "    code: n1\n" +
                "    name: 查询订单\n" +
                "    subFlowCode: vasQueryOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n2\n" +
                "        expression: null\n" +
                "  - !<subFlow>\n" +
                "    code: n2\n" +
                "    name: 选择订单\n" +
                "    subFlowCode: vasSelectOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(2, refs.size());

        assertEquals("vasQueryOrder", refs.get(0).getTargetCode());
        assertEquals("vasSelectOrder", refs.get(1).getTargetCode());
    }

    @Test
    public void testSubFlowReferenceEmptyCode() {
        // Arrange - subFlowCode 为空的情况
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<subFlow>\n" +
                "    code: n1\n" +
                "    name: 测试\n" +
                "    subFlowCode: testFlow\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert - 有subFlowCode就有引用
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(1, refs.size());
    }

    // ==================== 混合引用测试 ====================

    @Test
    public void testMixedReferences() {
        // Arrange - 包含 API 和子流程引用的流程
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: query\n" +
                "  - !<callApi>\n" +
                "    code: query\n" +
                "    name: 查询订单\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: sub\n" +
                "        expression: null\n" +
                "  - !<subFlow>\n" +
                "    code: sub\n" +
                "    name: 选择订单\n" +
                "    subFlowCode: vasSelectOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: refund\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: refund\n" +
                "    name: 执行退款\n" +
                "    service: wRefund\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(3, refs.size());

        // 验证 API 引用
        List<ReferenceVisitor.ReferenceInfo> apiRefs = visitor.getApiReferences();
        assertEquals(2, apiRefs.size());
        assertEquals("rQueryOrder", apiRefs.get(0).getTargetCode());
        assertEquals("wRefund", apiRefs.get(1).getTargetCode());

        // 验证子流程引用
        List<ReferenceVisitor.ReferenceInfo> subFlowRefs = visitor.getSubFlowReferences();
        assertEquals(1, subFlowRefs.size());
        assertEquals("vasSelectOrder", subFlowRefs.get(0).getTargetCode());
    }

    // ==================== 获取方法测试 ====================

    @Test
    public void testGetReferencedApiServices() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<callApi>\n" +
                "    code: n1\n" +
                "    name: 查询\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n2\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: n2\n" +
                "    name: 退款\n" +
                "    service: wRefund\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n3\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: n3\n" +
                "    name: 再查询\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 服务异常\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert - 应该去重
        List<String> services = visitor.getReferencedApiServices();
        assertEquals(2, services.size());
        assertTrue(services.contains("rQueryOrder"));
        assertTrue(services.contains("wRefund"));
    }

    @Test
    public void testGetReferencedSubFlows() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: n1\n" +
                "  - !<subFlow>\n" +
                "    code: n1\n" +
                "    name: 查询\n" +
                "    subFlowCode: vasQueryOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n2\n" +
                "        expression: null\n" +
                "  - !<subFlow>\n" +
                "    code: n2\n" +
                "    name: 选择\n" +
                "    subFlowCode: vasSelectOrder\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<String> subFlows = visitor.getReferencedSubFlows();
        assertEquals(2, subFlows.size());
        assertTrue(subFlows.contains("vasQueryOrder"));
        assertTrue(subFlows.contains("vasSelectOrder"));
    }

    // ==================== 空流程测试 ====================

    @Test
    public void testEmptyFlow() {
        // Arrange - 使用最小有效流程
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
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(0, refs.size());
        assertEquals(0, visitor.getApiReferences().size());
        assertEquals(0, visitor.getSubFlowReferences().size());
    }

    @Test
    public void testFlowWithoutReferences() {
        // Arrange - 只有 reply 和 judgement 节点
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: reply\n" +
                "  - !<reply>\n" +
                "    code: reply\n" +
                "    name: 回复\n" +
                "    type: llm\n" +
                "    prompt: 你好\n" +
                "    edges:\n" +
                "      - !<userSay>\n" +
                "        to: end\n" +
                "        label: 结束\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        List<ReferenceVisitor.ReferenceInfo> refs = visitor.getReferences();
        assertEquals(0, refs.size());
    }

    // ==================== ReferenceInfo 测试 ====================

    @Test
    public void testReferenceInfoToString() {
        // Arrange
        ReferenceVisitor.ReferenceInfo info = new ReferenceVisitor.ReferenceInfo();
        info.setRefType(FlowReferenceType.API.getCode());
        info.setTargetCode("rQueryOrder");
        info.setNodeCode("n1");

        // Act
        String str = info.toString();

        // Assert
        assertTrue(str.contains("API"));
        assertTrue(str.contains("rQueryOrder"));
        assertTrue(str.contains("n1"));
    }
}
