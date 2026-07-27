package cn.caijiajia.textengine.chat.graph.engine.compile;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.converter.FlowCanvasJsonValidator;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.node.callapi.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.fillslot.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyType;
import cn.caijiajia.textengine.chat.graph.engine.node.subflow.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.transfer.TransferToHumanNodeConfig;
import cn.caijiajia.textengine.chat.graph.testsupport.FlowYamlTestUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 画布流程编译器单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class CanvasFlowCompilerTest {

    /** 被测画布流程编译器 */
    private CanvasFlowCompiler compiler;

    /**
     * 初始化编译器依赖。
     */
    @Before
    public void setUp() {
        compiler = new CanvasFlowCompiler();
        ReflectionTestUtils.setField(compiler, "validator", new FlowCanvasJsonValidator());
    }

    /**
     * 验证最小流程会被编译为节点索引和出边索引。
     */
    @Test
    public void compileShouldBuildNodeAndOutgoingEdgeIndexes() {
        CompiledFlowDefinition definition = compiler.compile(100L, validFlow());

        Assert.assertEquals(Long.valueOf(100L), definition.getFlowVersionId());
        Assert.assertEquals("flow_demo", definition.getFlowCode());
        Assert.assertEquals("start", definition.getStartNodeId());
        Assert.assertNotNull(definition.getNode("reply"));
        Assert.assertEquals(FlowNodeType.REPLY, definition.getNode("reply").getType());
        Assert.assertEquals(1, definition.getOutgoingEdges("start").size());
        Assert.assertEquals("reply", definition.getOutgoingEdges("start").get(0).getTarget());
    }

    /**
     * 验证开始节点没有出边时拒绝编译，避免引擎启动即隐式结束。
     */
    @Test(expected = IllegalArgumentException.class)
    public void compileShouldRejectWhenStartNodeHasNoOutgoingEdge() {
        CanvasFlowJson flow = validFlow();
        flow.setEdges(Collections.singletonList(
                edge("e2", "reply", "return", FlowEdgeType.DIRECT)));

        compiler.compile(100L, flow);
    }

    /**
     * 验证 Reply 节点配置被解析为 ReplyNodeConfig。
     */
    @Test
    public void compileShouldConvertReplyConfigToTypedConfig() {
        CanvasFlowJson flowJson = baseFlowJson();
        CanvasNodeJson reply = node("reply", FlowNodeType.REPLY);
        JSONObject config = new JSONObject();
        config.put("type", "config");
        config.put("reply", "已收到您的问题");
        config.put("maxStayCount", 2);
        reply.setConfig(config);
        flowJson.setNodes(Arrays.asList(node("start", FlowNodeType.START), reply));
        flowJson.setEdges(Collections.singletonList(
                edge("e1", "start", "reply", FlowEdgeType.DIRECT)));

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

        Assert.assertTrue(definition.getNode("reply").getConfig() instanceof ReplyNodeConfig);
        ReplyNodeConfig replyConfig = (ReplyNodeConfig) definition.getNode("reply").getConfig();
        Assert.assertEquals(ReplyType.CONFIG, replyConfig.getType());
        Assert.assertEquals("已收到您的问题", replyConfig.getReply());
        Assert.assertEquals(Integer.valueOf(2), replyConfig.getMaxStayCount());
    }

    /**
     * 验证 CallApi 节点配置被解析为 CallApiNodeConfig。
     */
    @Test
    public void compileShouldConvertCallApiConfigToTypedConfig() {
        CanvasFlowJson flowJson = baseFlowJson();
        CanvasNodeJson callApi = node("callApi", FlowNodeType.CALL_API);
        JSONObject config = new JSONObject();
        config.put("service", "orderQueryService");
        config.put("exceptionHandling", "transferToHuman");
        config.put("exceptionReply", "查询失败，已为您转人工");
        config.put("collectPrompt", "请提供订单号");
        config.put("maxStayCount", 3);
        JSONObject param = new JSONObject();
        param.put("name", "orderNo");
        param.put("mode", "ref");
        param.put("from", "slot.orderNo");
        config.put("params", Collections.singletonList(param));
        callApi.setConfig(config);
        flowJson.setNodes(Arrays.asList(node("start", FlowNodeType.START), callApi));
        flowJson.setEdges(Collections.singletonList(
                edge("e1", "start", "callApi", FlowEdgeType.DIRECT)));

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

        Assert.assertTrue(definition.getNode("callApi").getConfig() instanceof CallApiNodeConfig);
        CallApiNodeConfig apiConfig = (CallApiNodeConfig) definition.getNode("callApi").getConfig();
        Assert.assertEquals("orderQueryService", apiConfig.getService());
        Assert.assertEquals("查询失败，已为您转人工", apiConfig.getExceptionReply());
        Assert.assertEquals(1, apiConfig.getParams().size());
        ParamBinding binding = apiConfig.getParams().get(0);
        Assert.assertEquals("orderNo", binding.getName());
        Assert.assertEquals(ParamBindingMode.REF, binding.getMode());
        Assert.assertEquals("slot.orderNo", binding.getFrom());
    }

    /**
     * 验证 FillSlot 节点配置被解析为 FillSlotNodeConfig。
     */
    @Test
    public void compileShouldConvertFillSlotConfigToTypedConfig() {
        CanvasFlowJson flowJson = baseFlowJson();
        CanvasNodeJson fillSlot = node("fillSlot", FlowNodeType.FILL_SLOT);
        JSONObject slot = new JSONObject();
        slot.put("name", "city");
        slot.put("desc", "城市名称");
        slot.put("type", "string");
        JSONObject config = new JSONObject();
        config.put("slots", Collections.singletonList(slot));
        config.put("collectPrompt", "请问您所在城市是哪里");
        config.put("maxStayCount", 2);
        fillSlot.setConfig(config);
        flowJson.setNodes(Arrays.asList(node("start", FlowNodeType.START), fillSlot));
        flowJson.setEdges(Collections.singletonList(
                edge("e1", "start", "fillSlot", FlowEdgeType.DIRECT)));

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

        Assert.assertTrue(definition.getNode("fillSlot").getConfig() instanceof FillSlotNodeConfig);
        FillSlotNodeConfig slotConfig = (FillSlotNodeConfig) definition.getNode("fillSlot").getConfig();
        Assert.assertEquals("请问您所在城市是哪里", slotConfig.getCollectPrompt());
        Assert.assertEquals(1, slotConfig.getSlots().size());
        Assert.assertEquals("city", slotConfig.getSlots().get(0).getName());
    }

    /**
     * 验证条件边在编译期被预编译为 CompiledCondition。
     */
    @Test
    public void compileShouldCompileConditionEdge() {
        CanvasFlowJson flowJson = baseFlowJson();
        flowJson.setNodes(Arrays.asList(
                node("start", FlowNodeType.START),
                node("judge", FlowNodeType.JUDGEMENT),
                node("reply", FlowNodeType.REPLY)
        ));
        CanvasEdgeJson direct = edge("e1", "start", "judge", FlowEdgeType.DIRECT);
        CanvasEdgeJson condition = edge("e2", "judge", "reply", FlowEdgeType.CONDITION);
        condition.setExpression("slot.age >= 18");
        flowJson.setEdges(Arrays.asList(direct, condition));

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

        CompiledCondition compiledCondition =
                definition.getOutgoingEdges("judge").get(0).getCondition();
        Assert.assertNotNull(compiledCondition);
        Assert.assertFalse(compiledCondition.isDefaultCondition());
        Assert.assertEquals("slot.age >= 18", compiledCondition.getExpression());
        Assert.assertNotNull(compiledCondition.getCompiledExpression());
    }

    /**
     * 验证非法 Aviator 表达式导致编译失败。
     */
    @Test(expected = IllegalArgumentException.class)
    public void compileShouldRejectInvalidConditionExpression() {
        CanvasFlowJson flowJson = baseFlowJson();
        flowJson.setNodes(Arrays.asList(
                node("start", FlowNodeType.START),
                node("judge", FlowNodeType.JUDGEMENT),
                node("reply", FlowNodeType.REPLY)
        ));
        CanvasEdgeJson direct = edge("e1", "start", "judge", FlowEdgeType.DIRECT);
        CanvasEdgeJson condition = edge("e2", "judge", "reply", FlowEdgeType.CONDITION);
        condition.setExpression("slot.age >=");
        flowJson.setEdges(Arrays.asList(direct, condition));

        compiler.compile(1L, flowJson);
    }

    /**
     * 验证基于真实 YAML 的完整流程能编译为强类型定义。
     */
    @Test
    public void compileShouldConvertValidYamlToTypedFlowDefinition() {
        String configJson = FlowYamlTestUtils.loadVasL2RefundConfigJson();
        CanvasFlowJson flowJson = JSON.parseObject(configJson, CanvasFlowJson.class);

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

        Assert.assertEquals("vasL2Refund", definition.getFlowCode());
        Assert.assertEquals("start", definition.getStartNodeId());
        Assert.assertTrue(definition.getNode("queryOrderSub").getConfig()
                instanceof SubFlowNodeConfig);
        Assert.assertTrue(definition.getNode("guideCombinedProduct").getConfig()
                instanceof ReplyNodeConfig);
        Assert.assertTrue(definition.getNode("unmatchedToHuman").getConfig()
                instanceof TransferToHumanNodeConfig);

        SubFlowNodeConfig subFlowConfig = (SubFlowNodeConfig)
                definition.getNode("queryOrderSub").getConfig();
        Assert.assertEquals("vasQueryOrder", subFlowConfig.getSubFlowCode());
        Assert.assertEquals(0, subFlowConfig.getInputsMapping().size());

        ReplyNodeConfig replyConfig = (ReplyNodeConfig)
                definition.getNode("guideCombinedProduct").getConfig();
        Assert.assertEquals(ReplyType.CONFIG, replyConfig.getType());
        Assert.assertTrue(replyConfig.getReply().contains("联运产品"));

        TransferToHumanNodeConfig transferConfig = (TransferToHumanNodeConfig)
                definition.getNode("unmatchedToHuman").getConfig();
        Assert.assertEquals("未匹配到退款路径", transferConfig.getReason());
        Assert.assertEquals(3, transferConfig.getParams().size());

        List<CompiledEdge> checkSpecialProductEdges =
                definition.getOutgoingEdges("checkSpecialProduct");
        Assert.assertEquals(3, checkSpecialProductEdges.size());
        Assert.assertFalse(checkSpecialProductEdges.get(0).getCondition().isDefaultCondition());
        Assert.assertNotNull(checkSpecialProductEdges.get(0).getCondition().getCompiledExpression());
        Assert.assertTrue(checkSpecialProductEdges.get(2).getCondition().isDefaultCondition());
    }

    /**
     * 验证标准画布 JSON（无边 ID、expression/examples 字段）能正常编译。
     */
    @Test
    public void compileShouldHandleStandardCanvasJson() {
        String configJson = "{"
                + "\"startNodeId\":\"start\","
                + "\"flowCode\":\"vasInvoice\","
                + "\"nodes\":["
                + "{\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                + "{\"id\":\"queryOrderSub\",\"type\":\"subFlow\",\"config\":{\"subFlowCode\":\"vasQueryOrder\",\"inputsMapping\":[]}},"
                + "{\"id\":\"confirmInvoice\",\"type\":\"reply\",\"config\":{\"type\":\"config\",\"reply\":\"测试\"}},"
                + "{\"id\":\"thanksEnd\",\"type\":\"reply\",\"config\":{\"type\":\"config\",\"reply\":\"感谢\"}},"
                + "{\"id\":\"transferToHuman\",\"type\":\"transferToHuman\",\"config\":{\"reason\":\"用户要求\",\"params\":[]}}"
                + "],"
                + "\"edges\":["
                + "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"queryOrderSub\"},"
                + "{\"expression\":\"null\",\"source\":\"queryOrderSub\",\"label\":\"订单选定完成\",\"type\":\"condition\",\"target\":\"confirmInvoice\"},"
                + "{\"examples\":[],\"source\":\"confirmInvoice\",\"label\":\"用户确认\",\"type\":\"userSay\",\"target\":\"transferToHuman\"},"
                + "{\"examples\":[\"放弃\"],\"source\":\"confirmInvoice\",\"label\":\"用户放弃\",\"type\":\"userSay\",\"target\":\"thanksEnd\"}"
                + "]"
                + "}";

        CanvasFlowJson flowJson = JSON.parseObject(configJson, CanvasFlowJson.class);

        Assert.assertNull(flowJson.getEdges().get(0).getId());
        Assert.assertEquals("null", flowJson.getEdges().get(1).getExpression());

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);

        Assert.assertEquals("vasInvoice", definition.getFlowCode());
        Assert.assertEquals("start", definition.getStartNodeId());
        Assert.assertEquals(1, definition.getOutgoingEdges("queryOrderSub").size());
        Assert.assertTrue(definition.getOutgoingEdges("queryOrderSub").get(0)
                .getCondition().isDefaultCondition());
        Assert.assertEquals(2, definition.getOutgoingEdges("confirmInvoice").size());
        Assert.assertEquals("start->queryOrderSub",
                definition.getOutgoingEdges("start").get(0).getId());
        Assert.assertEquals("放弃",
                definition.getOutgoingEdges("confirmInvoice").get(1).getUserSay());
    }

    /**
     * 验证画布 JSON 中节点和边的 type 字段按枚举 code 值反序列化。
     */
    @Test
    public void parseShouldConvertNodeAndEdgeTypeByCode() {
        String configJson = "{"
                + "\"flowCode\":\"testFlow\","
                + "\"flowName\":\"测试流程\","
                + "\"startNodeId\":\"start\","
                + "\"nodes\":["
                + "{\"id\":\"start\",\"type\":\"start\"},"
                + "{\"id\":\"reply\",\"type\":\"reply\"}],"
                + "\"edges\":[{\"id\":\"e1\",\"source\":\"start\",\"target\":\"reply\",\"type\":\"direct\"}]"
                + "}";

        CanvasFlowJson flowJson = JSON.parseObject(configJson, CanvasFlowJson.class);

        Assert.assertEquals("start", flowJson.getNodes().get(0).getType());
        Assert.assertEquals("reply", flowJson.getNodes().get(1).getType());
        Assert.assertEquals("direct", flowJson.getEdges().get(0).getType());

        CompiledFlowDefinition definition = compiler.compile(1L, flowJson);
        Assert.assertEquals(FlowNodeType.START, definition.getNode("start").getType());
        Assert.assertEquals(FlowNodeType.REPLY, definition.getNode("reply").getType());
        Assert.assertEquals(FlowEdgeType.DIRECT,
                definition.getOutgoingEdges("start").get(0).getType());
    }

    private CanvasFlowJson validFlow() {
        return CanvasFlowJson.builder()
                .flowCode("flow_demo")
                .flowName("演示流程")
                .startNodeId("start")
                .nodes(Arrays.asList(
                        node("start", FlowNodeType.START),
                        node("reply", FlowNodeType.REPLY),
                        node("return", FlowNodeType.RETURN)
                ))
                .edges(Arrays.asList(
                        edge("e1", "start", "reply", FlowEdgeType.DIRECT),
                        edge("e2", "reply", "return", FlowEdgeType.DIRECT)
                ))
                .build();
    }

    private CanvasFlowJson baseFlowJson() {
        CanvasFlowJson flowJson = new CanvasFlowJson();
        flowJson.setFlowCode("testFlow");
        flowJson.setFlowName("测试流程");
        flowJson.setStartNodeId("start");
        return flowJson;
    }

    private CanvasNodeJson node(String id, FlowNodeType type) {
        CanvasNodeJson nodeJson = new CanvasNodeJson();
        nodeJson.setId(id);
        nodeJson.setType(type.getCode());
        nodeJson.setName(id);
        return nodeJson;
    }

    private CanvasEdgeJson edge(String id, String source, String target, FlowEdgeType type) {
        CanvasEdgeJson edgeJson = new CanvasEdgeJson();
        edgeJson.setId(id);
        edgeJson.setSource(source);
        edgeJson.setTarget(target);
        edgeJson.setType(type.getCode());
        return edgeJson;
    }
}
