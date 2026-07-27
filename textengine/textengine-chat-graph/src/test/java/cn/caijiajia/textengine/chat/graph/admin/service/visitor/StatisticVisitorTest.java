package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.ApiDataDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.FlowStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.NodeRef;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.SlotVarDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.StructureStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VarReference;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.StatisticVisitor;
import org.junit.Before;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * StatisticVisitor 单元测试。
 * <p>
 * 测试统计收集访问者的四种统计类型收集功能。
 * <p>
 * 注意：解析过程内置校验，测试用例需要提供完整的流程配置。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class StatisticVisitorTest {

    private StatisticVisitor visitor;

    @Before
    public void setUp() {
        visitor = new StatisticVisitor();
    }

    /**
     * 解析 YAML 并遍历 Visitor。
     * <p>
     * 使用 FlowYamlConstructor 解析 YAML，然后遍历 visitor（无论校验是否通过）。
     *
     * @param yaml YAML 字符串
     * @return 校验错误列表（空表示校验通过）
     */
    private List<ValidationError> parseAndWalk(String yaml) {
        // 每次解析创建新的 Constructor 实例（非线程安全）
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        Yaml yamlParser = new Yaml(constructor);
        FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
        if (definition == null) {
            definition = new FlowDefinition();
        }

        // 收集校验错误
        List<ValidationError> errors = new ArrayList<>();
        errors.addAll(constructor.getErrors());
        errors.addAll(definition.validateProps());

        // 无论校验是否通过，都遍历 visitor
        definition.accept(visitor);

        return errors;
    }

    // ==================== STRUCTURE 统计测试 ====================

    @Test
    public void testStructureEmptyFlow() {
        // Arrange - 空流程会因为缺少start节点而校验失败
        String yaml = "";

        // Act - 返回错误列表
        List<ValidationError> errors = parseAndWalk(yaml);

        // Assert - 应该有校验错误
        assertFalse(errors.isEmpty());
    }

    @Test
    public void testStructureSingleNode() {
        // Arrange - 完整的最小流程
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
        FlowStatistics stats = visitor.getFlowStatistics();
        StructureStatistics structure = stats.getStructure();
        assertNotNull(structure);
        assertEquals(Integer.valueOf(2), structure.getNodeCount());
        assertEquals(Integer.valueOf(1), structure.getEdgeCount());
        assertEquals(Integer.valueOf(0), structure.getApiCount());
    }

    @Test
    public void testStructureWithCallApi() {
        // Arrange - callApi节点需要exceptionReply字段，reply节点需要userSay边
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
                "    exceptionReply: 查询失败\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: reply\n" +
                "        expression: null\n" +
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
        FlowStatistics stats = visitor.getFlowStatistics();
        StructureStatistics structure = stats.getStructure();
        assertNotNull(structure);
        assertEquals(Integer.valueOf(4), structure.getNodeCount());
        assertEquals(Integer.valueOf(3), structure.getEdgeCount());
        assertEquals(Integer.valueOf(1), structure.getApiCount());
    }

    // ==================== SLOT_VAR 统计测试 ====================

    @Test
    public void testSlotVarFromFillSlot() {
        // Arrange
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: collect\n" +
                "  - !<fillSlot>\n" +
                "    code: collect\n" +
                "    name: 收集信息\n" +
                "    collectPrompt: 请提供信息\n" +
                "    maxStayCount: 3\n" +
                "    slots:\n" +
                "      - name: refundReason\n" +
                "        type: string\n" +
                "        desc: 退款原因\n" +
                "      - name: refundAmount\n" +
                "        type: number\n" +
                "        desc: 退款金额\n" +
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
        FlowStatistics stats = visitor.getFlowStatistics();
        List<SlotVarDefinition> slotVars = stats.getSlotVars();
        assertEquals(2, slotVars.size());

        // 验证第一个槽位变量
        SlotVarDefinition slot1 = slotVars.get(0);
        assertEquals("slot.refundReason", slot1.getName());
        assertEquals("string", slot1.getType());
        assertEquals("退款原因", slot1.getDesc());

        // 验证 sourceNode 包含完整节点信息
        NodeRef src = slot1.getSourceNode();
        assertNotNull(src);
        assertEquals("collect", src.getCode());
        assertEquals("收集信息", src.getName());
        assertEquals("fillSlot", src.getType());
    }

    // ==================== API_DATA 统计测试 ====================

    @Test
    public void testApiDataFromCallApi() {
        // Arrange - callApi节点需要exceptionReply字段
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
                "    exceptionReply: 查询失败\n" +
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
        FlowStatistics stats = visitor.getFlowStatistics();
        List<ApiDataDefinition> apiDataList = stats.getApiDataList();
        assertEquals(1, apiDataList.size());

        ApiDataDefinition apiData = apiDataList.get(0);
        assertEquals("rQueryOrder", apiData.getServiceCode());

        // 验证 sourceNodes 包含完整节点信息
        List<NodeRef> sourceNodes = apiData.getSourceNodes();
        assertEquals(1, sourceNodes.size());
        NodeRef src = sourceNodes.get(0);
        assertEquals("query_order", src.getCode());
        assertEquals("查询订单", src.getName());
        assertEquals("callApi", src.getType());
    }

    @Test
    public void testApiDataMultipleApis() {
        // Arrange - callApi节点需要exceptionReply字段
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
                "    exceptionReply: 查询失败\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: n2\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: n2\n" +
                "    name: 执行退款\n" +
                "    service: wRefund\n" +
                "    exceptionReply: 退款失败\n" +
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
        FlowStatistics stats = visitor.getFlowStatistics();
        List<ApiDataDefinition> apiDataList = stats.getApiDataList();
        assertEquals(2, apiDataList.size());
    }

    // ==================== VAR_REF 统计测试 ====================

    @Test
    public void testVarRefFromCondition() {
        // Arrange - 修复孤立节点问题，让所有节点都有入边
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: api\n" +
                "  - !<callApi>\n" +
                "    code: api\n" +
                "    name: API\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 查询失败\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: check\n" +
                "        expression: null\n" +
                "  - !<judgement>\n" +
                "    code: check\n" +
                "    name: 检查\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: \"vendorParam.isLoggedIn == '1' && svc.rQueryOrder.output.count > 0\"\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert
        FlowStatistics stats = visitor.getFlowStatistics();
        List<VarReference> varRefs = stats.getVarReferences();

        // 应该包含 vendorParam.isLoggedIn 和 svc.rQueryOrder.output.count 的引用
        boolean hasVendorParamRef = false;
        boolean hasSvcRef = false;
        for (VarReference varRef : varRefs) {
            String varName = varRef.getVarName();
            if ("vendorParam.isLoggedIn".equals(varName)) {
                hasVendorParamRef = true;
                // readByNodes 应包含 check 节点
                boolean hasCheckReader = varRef.getReadByNodes().stream()
                        .anyMatch(n -> "check".equals(n.getCode()));
                assertTrue("vendorParam.isLoggedIn 应被 check 节点读取", hasCheckReader);
            }
            if ("svc.rQueryOrder.output.count".equals(varName)) {
                hasSvcRef = true;
            }
        }
        assertTrue("应该包含 vendorParam.isLoggedIn 引用", hasVendorParamRef);
        assertTrue("应该包含 svc.rQueryOrder.output.count 引用", hasSvcRef);
    }

    @Test
    public void testVarRefWriteFromCallApi() {
        // Arrange - callApi节点需要exceptionReply字段
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: query\n" +
                "  - !<callApi>\n" +
                "    code: query\n" +
                "    name: 查询\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 查询失败\n" +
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
        FlowStatistics stats = visitor.getFlowStatistics();
        List<VarReference> varRefs = stats.getVarReferences();

        // 应该包含 svc.rQueryOrder.output 的写入关系
        boolean hasWriteRef = false;
        for (VarReference varRef : varRefs) {
            String varName = varRef.getVarName();
            if ("svc.rQueryOrder.output".equals(varName)) {
                hasWriteRef = true;
                // writtenByNodes 应包含 query 节点
                boolean hasQueryWriter = varRef.getWrittenByNodes().stream()
                        .anyMatch(n -> "query".equals(n.getCode()));
                assertTrue("svc.rQueryOrder.output 应由 query 节点写入", hasQueryWriter);
                // 验证节点名称和类型
                NodeRef writer = varRef.getWrittenByNodes().stream()
                        .filter(n -> "query".equals(n.getCode()))
                        .findFirst().orElse(null);
                assertNotNull(writer);
                assertEquals("查询", writer.getName());
                assertEquals("callApi", writer.getType());
            }
        }
        assertTrue("应该包含 svc.rQueryOrder.output 写入关系", hasWriteRef);
    }

    @Test
    public void testVarRefFromVendor_Param() {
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

        // Act
        parseAndWalk(yaml);

        // Assert
        FlowStatistics stats = visitor.getFlowStatistics();
        List<VarReference> varRefs = stats.getVarReferences();

        // vendorParam.uid 的 writtenByNodes 应该包含 INPUT 节点
        boolean hasVendorParamRef = false;
        for (VarReference varRef : varRefs) {
            String varName = varRef.getVarName();
            if ("vendorParam.uid".equals(varName)) {
                hasVendorParamRef = true;
                // writtenByNodes 应包含 INPUT 节点
                boolean hasInputWriter = varRef.getWrittenByNodes().stream()
                        .anyMatch(n -> "INPUT".equals(n.getCode()));
                assertTrue("vendorParam.uid 应由 INPUT 节点写入", hasInputWriter);

                // 验证 INPUT 节点的名称和类型
                NodeRef inputNode = varRef.getWrittenByNodes().stream()
                        .filter(n -> "INPUT".equals(n.getCode()))
                        .findFirst().orElse(null);
                assertNotNull(inputNode);
                assertEquals("输入参数", inputNode.getName());
                assertEquals("INPUT", inputNode.getType());
            }
        }
        assertTrue("应该包含 vendorParam.uid 定义", hasVendorParamRef);
    }

    // ==================== 综合测试 ====================

    @Test
    public void testCompleteFlow() {
        // Arrange - 完整的流程示例，callApi节点需要exceptionReply字段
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
                "        to: query\n" +
                "  - !<callApi>\n" +
                "    code: query\n" +
                "    name: 查询订单\n" +
                "    service: rQueryOrder\n" +
                "    exceptionReply: 查询失败\n" +
                "    params:\n" +
                "      - param: uid\n" +
                "        mode: ref\n" +
                "        from: vendorParam.uid\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: collect\n" +
                "        expression: \"svc.rQueryOrder.output.count > 0\"\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<fillSlot>\n" +
                "    code: collect\n" +
                "    name: 收集退款信息\n" +
                "    collectPrompt: 请提供退款原因\n" +
                "    maxStayCount: 3\n" +
                "    slots:\n" +
                "      - name: refundReason\n" +
                "        type: string\n" +
                "        desc: 退款原因\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: refund\n" +
                "        expression: \"slot.refundReason != null\"\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<callApi>\n" +
                "    code: refund\n" +
                "    name: 执行退款\n" +
                "    service: wRefund\n" +
                "    exceptionReply: 退款失败\n" +
                "    edges:\n" +
                "      - !<condition>\n" +
                "        to: end\n" +
                "        expression: null\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";

        // Act
        parseAndWalk(yaml);

        // Assert - STRUCTURE
        FlowStatistics stats = visitor.getFlowStatistics();
        StructureStatistics structure = stats.getStructure();
        assertNotNull(structure);
        assertEquals(Integer.valueOf(5), structure.getNodeCount());
        assertEquals(Integer.valueOf(6), structure.getEdgeCount());
        assertEquals(Integer.valueOf(2), structure.getApiCount());

        // Assert - VENDOR_PARAM
        List<VendorParamDefinition> vendorParams = stats.getVendorParams();
        assertEquals(1, vendorParams.size());
        assertEquals("uid", vendorParams.get(0).getName());

        // Assert - SLOT_VAR
        List<SlotVarDefinition> slotVars = stats.getSlotVars();
        assertEquals(1, slotVars.size());
        assertEquals("slot.refundReason", slotVars.get(0).getName());
        assertNotNull(slotVars.get(0).getSourceNode());
        assertEquals("collect", slotVars.get(0).getSourceNode().getCode());
        assertEquals("收集退款信息", slotVars.get(0).getSourceNode().getName());
        assertEquals("fillSlot", slotVars.get(0).getSourceNode().getType());

        // Assert - API_DATA
        List<ApiDataDefinition> apiDataList = stats.getApiDataList();
        assertEquals(2, apiDataList.size());
        // 验证第一个API的 sourceNodes
        ApiDataDefinition api1 = apiDataList.get(0);
        assertEquals(1, api1.getSourceNodes().size());
        assertEquals("query", api1.getSourceNodes().get(0).getCode());
        assertEquals("查询订单", api1.getSourceNodes().get(0).getName());
        assertEquals("callApi", api1.getSourceNodes().get(0).getType());

        // Assert - VAR_REF
        List<VarReference> varRefs = stats.getVarReferences();
        assertFalse(varRefs.isEmpty());
    }

    // ==================== SUB_FLOW 节点测试 ====================

    /**
     * 测试 subFlow 节点的 inputsMapping 变量引用。
     */
    @Test
    public void testSubFlowNodeWithInputsMapping() {
        // Arrange - subFlow 节点通过 inputsMapping 引用变量
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: sub\n" +
                "  - !<subFlow>\n" +
                "    code: sub\n" +
                "    name: 调用子流程\n" +
                "    subFlowCode: childFlow\n" +
                "    inputsMapping:\n" +
                "      - name: orderId\n" +
                "        mode: ref\n" +
                "        from: vendorParam.orderId\n" +
                "      - name: amount\n" +
                "        mode: ref\n" +
                "        from: slot.refundAmount\n" +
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
        FlowStatistics stats = visitor.getFlowStatistics();
        List<VarReference> varRefs = stats.getVarReferences();

        // 应该包含 vendorParam.orderId 和 slot.refundAmount 的引用
        boolean hasVendorParamRef = false;
        boolean hasSlotRef = false;
        for (VarReference varRef : varRefs) {
            String varName = varRef.getVarName();
            if ("vendorParam.orderId".equals(varName)) {
                hasVendorParamRef = true;
                // readByNodes 应包含 sub 节点
                boolean hasSubReader = varRef.getReadByNodes().stream()
                        .anyMatch(n -> "sub".equals(n.getCode()));
                assertTrue("vendorParam.orderId 应被 sub 节点读取", hasSubReader);
            }
            if ("slot.refundAmount".equals(varName)) {
                hasSlotRef = true;
                // readByNodes 应包含 sub 节点
                boolean hasSubReader = varRef.getReadByNodes().stream()
                        .anyMatch(n -> "sub".equals(n.getCode()));
                assertTrue("slot.refundAmount 应被 sub 节点读取", hasSubReader);
            }
        }
        assertTrue("应该包含 vendorParam.orderId 引用", hasVendorParamRef);
        assertTrue("应该包含 slot.refundAmount 引用", hasSlotRef);
    }
}
