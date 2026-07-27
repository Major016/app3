package cn.caijiajia.textengine.chat.graph.engine.node.param;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParam;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ParamCollectHelper 单元测试。
 * <p>
 * 覆盖 COLLECT 参数初始化、LLM 参数提取与回复、历史消息传递、失败降级等场景。
 * </p>
 *
 * @author AI
 * @since 2026-05-11
 */
public class ParamCollectHelperTest {

    private ParamCollectHelper paramCollectHelper;
    private LlmService llmService;
    private VariablePathResolver variablePathResolver;
    private TemplateRenderer templateRenderer;
    private LlmMessageBuilder llmMessageBuilder;

    @Before
    public void setUp() {
        llmService = Mockito.mock(LlmService.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        llmMessageBuilder = Mockito.mock(LlmMessageBuilder.class);

        paramCollectHelper = new ParamCollectHelper();
        ReflectionTestUtils.setField(paramCollectHelper, "llmService", llmService);
        ReflectionTestUtils.setField(paramCollectHelper, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(paramCollectHelper, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(paramCollectHelper, "llmMessageBuilder", llmMessageBuilder);

        when(templateRenderer.render(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(new HashMap<>()).durationMs(0L).build());
    }

    // ==================== 1. initFromCollectBindings slotKey ====================

    /**
     * 验证 COLLECT 参数的 slotKey 为参数名（b.getName()），而非 null。
     * 这使得 CALL_API 的 COLLECT 参数也能通过 slotKey 关联写入 slot 变量。
     */
    @Test
    public void initFromCollectBindingsShouldUseParamNameAsSlotKey() {
        List<ParamBinding> bindings = new ArrayList<>();
        ParamBinding collectBinding = new ParamBinding();
        collectBinding.setName("userName");
        collectBinding.setMode(ParamBindingMode.COLLECT);
        bindings.add(collectBinding);

        CollectedParamsSnapshot snapshot = paramCollectHelper.initFromCollectBindings(bindings);

        assertNotNull(snapshot);
        assertFalse(snapshot.isAllFilled());
        assertEquals(1, snapshot.getParams().size());
        CollectedParam param = snapshot.getParams().get(0);
        assertEquals("userName", param.getName());
        assertEquals("userName", param.getSlotKey());
    }

    // ==================== 2. extractAndUpdate returns LLM reply & writes slot ====================

    /**
     * 验证 COLLECT 参数的 type/desc/required 从 ParamBinding 传入快照。
     */
    @Test
    public void initFromCollectBindingsShouldUseBindingTypeDescRequired() {
        ParamBinding binding = new ParamBinding();
        binding.setName("age");
        binding.setMode(ParamBindingMode.COLLECT);
        binding.setType("integer");
        binding.setDesc("用户年龄");
        binding.setRequired(false);

        CollectedParamsSnapshot snapshot = paramCollectHelper.initFromCollectBindings(
                Collections.singletonList(binding));

        assertNotNull(snapshot);
        assertEquals(1, snapshot.getParams().size());
        CollectedParam param = snapshot.getParams().get(0);
        assertEquals("age", param.getName());
        assertEquals("integer", param.getType());
        assertEquals("用户年龄", param.getDesc());
        assertFalse(param.isRequired());
    }

    /**
     * 验证 ParamBinding 未声明 type/desc/required 时使用默认值。
     */
    @Test
    public void initFromCollectBindingsShouldUseDefaultsWhenNotDeclared() {
        ParamBinding binding = new ParamBinding();
        binding.setName("city");
        binding.setMode(ParamBindingMode.COLLECT);

        CollectedParamsSnapshot snapshot = paramCollectHelper.initFromCollectBindings(
                Collections.singletonList(binding));

        CollectedParam param = snapshot.getParams().get(0);
        assertEquals("string", param.getType());
        assertEquals("city", param.getDesc());
        assertTrue(param.isRequired());
    }

    // ==================== 3. extractAndUpdate returns LLM reply & writes slot ====================

    /**
     * 验证 LLM 成功提取参数时，返回 ParamCollectResult 带有 replyText 且 slot 写入变量。
     */
    @Test
    public void extractAndUpdateShouldReturnLlmReplyAndWriteSlot() {
        // 准备缺失参数快照
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("city")
                                .desc("城市")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("city")
                                .build()))
                .allFilled(false)
                .build();

        // 模拟 LLM 成功提取并返回 reply
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("city", "上海");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true)
                        .extracted(extracted)
                        .reply("好的，请问您想了解哪个城市？")
                        .durationMs(100L)
                        .build());

        VariableContext variableContext = createVariableContext();
        FlowExecutionContext context = createExecutionContext();

        ParamCollectResult result = paramCollectHelper.extractAndUpdate(
                snapshot, variableContext, "请提供城市信息", true, context, Constants.LLM_REPLY_MODE_FOLLOW_UP);

        assertNotNull(result);
        assertTrue(result.isLlmSuccess());
        assertEquals("好的，请问您想了解哪个城市？", result.getReplyText());
        assertTrue(result.getSnapshot().isAllFilled());
        assertEquals("上海", result.getSnapshot().getParams().get(0).getValue());
        assertEquals("FILLED", result.getSnapshot().getParams().get(0).getStatus());

        // 验证 slot 变量写入
        assertEquals("上海", variableContext.getSlotVariable("city"));
    }

    // ==================== 4. extractAndUpdate passes history messages & replyMode ====================

    /**
     * 验证 extractAndUpdate 通过 LlmMessageBuilder 传递历史消息，
     * 且 userPrompt 包含 replyMode 信息。
     */
    @Test
    public void extractAndUpdateShouldPassHistoryMessagesAndReplyMode() {
        // 模拟 LlmMessageBuilder 返回一条历史消息
        List<Map<String, String>> historyMessages = new ArrayList<>();
        Map<String, String> historyMsg = new HashMap<>();
        historyMsg.put("role", "user");
        historyMsg.put("content", "你好");
        historyMessages.add(historyMsg);
        when(llmMessageBuilder.buildRecentHistoryMessages(any(FlowExecutionContext.class), any()))
                .thenReturn(historyMessages);

        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("age")
                                .desc("年龄")
                                .type("integer")
                                .required(true)
                                .status("MISSING")
                                .slotKey("age")
                                .build()))
                .allFilled(false)
                .build();

        FlowExecutionContext context = createExecutionContext();
        VariableContext variableContext = createVariableContext();

        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);

        paramCollectHelper.extractAndUpdate(
                snapshot, variableContext, "请提供年龄", true, context, "final");

        verify(llmService).extractParams(requestCaptor.capture());
        LlmRequest capturedRequest = requestCaptor.getValue();

        // 验证历史消息独立传递，userPrompt 只包含任务、本轮输入和 replyMode 信息
        assertEquals(historyMessages, capturedRequest.getMessages());
        assertNotNull(capturedRequest.getUserPrompt());
        assertFalse("userPrompt should not duplicate history message",
                capturedRequest.getUserPrompt().contains("你好"));
        assertTrue("userPrompt should contain replyMode=final",
                capturedRequest.getUserPrompt().contains("replyMode=final"));
    }

    /**
     * 验证参数提取在本轮用户输入为空时仍调用 LLM，支持首轮进入采集节点即生成追问话术。
     */
    @Test
    public void extractAndUpdateShouldCallLlmWhenUserInputIsBlank() {
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("city")
                                .desc("城市")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("city")
                                .build()))
                .allFilled(false)
                .build();
        FlowExecutionContext context = createExecutionContext();
        context.setUserInput("");
        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);

        paramCollectHelper.extractAndUpdate(
                snapshot, createVariableContext(), "请提供城市", true, context, Constants.LLM_REPLY_MODE_FOLLOW_UP);

        verify(llmService).extractParams(requestCaptor.capture());
        assertEquals("", requestCaptor.getValue().getTemplateVariables().get("userInput"));
    }

    /**
     * 验证参数提取模板变量使用结构化 JSON 表达参数 key、type、desc、collected 和 value。
     */
    @Test
    public void extractAndUpdateShouldPassStructuredParamMetadata() {
        List<CollectedParam> params = new ArrayList<>();
        params.add(CollectedParam.builder()
                .name("city")
                .desc("城市")
                .type("string")
                .required(true)
                .status("MISSING")
                .slotKey("city")
                .build());
        params.add(CollectedParam.builder()
                .name("orderNo")
                .desc("订单号")
                .type("string")
                .required(true)
                .status("FILLED")
                .value("A001")
                .slotKey("orderNo")
                .build());
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(params)
                .allFilled(false)
                .build();
        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);

        paramCollectHelper.extractAndUpdate(
                snapshot, createVariableContext(), "按规则收集参数", true, createExecutionContext(), Constants.LLM_REPLY_MODE_FOLLOW_UP);

        verify(llmService).extractParams(requestCaptor.capture());
        Map<String, Object> variables = requestCaptor.getValue().getTemplateVariables();
        JSONArray missingParams = JSONArray.parseArray((String) variables.get("params"));
        JSONObject missingCity = missingParams.getJSONObject(0);
        assertEquals("city", missingCity.getString("key"));
        assertEquals("string", missingCity.getString("type"));
        assertEquals("城市", missingCity.getString("desc"));
        assertFalse(missingCity.getBooleanValue("collected"));
        assertNull(missingCity.get("value"));

        JSONArray collectedParams = JSONArray.parseArray((String) variables.get("collectedParams"));
        assertEquals(2, collectedParams.size());
        JSONObject collectedOrder = collectedParams.getJSONObject(1);
        assertEquals("orderNo", collectedOrder.getString("key"));
        assertEquals("string", collectedOrder.getString("type"));
        assertEquals("订单号", collectedOrder.getString("desc"));
        assertTrue(collectedOrder.getBooleanValue("collected"));
        assertEquals("A001", collectedOrder.getString("value"));
    }

    /**
     * 验证参数提取请求会携带当前帧的 vendorParam、slot 和 svc 根变量表。
     */
    @Test
    public void extractAndUpdateShouldPassRuntimeVariableRootMaps() {
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("name")
                                .desc("姓名")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("name")
                                .build()))
                .allFilled(false)
                .build();
        Map<String, Object> slotVariables = new HashMap<>();
        slotVariables.put("city", "杭州");
        slotVariables.put("selectedOrder", Collections.singletonMap("status", "PAID"));
        Map<String, Object> vendorParams = new HashMap<>();
        vendorParams.put("uid", "U001");
        vendorParams.put("userInfo", Collections.singletonMap("level", "VIP"));
        Map<String, Object> output = new HashMap<>();
        output.put("status", "PAID");
        output.put("items", Collections.singletonList(Collections.singletonMap("name", "会员")));
        Map<String, Object> serviceResult = new HashMap<>();
        serviceResult.put("output", output);
        Map<String, Object> svcVariables = new HashMap<>();
        svcVariables.put("orderService", serviceResult);
        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);

        paramCollectHelper.extractAndUpdate(snapshot,
                createVariableContext(slotVariables, vendorParams, svcVariables),
                "请提供姓名", true, createExecutionContext(), Constants.LLM_REPLY_MODE_FOLLOW_UP);

        verify(llmService).extractParams(requestCaptor.capture());
        Map<String, Object> variables = requestCaptor.getValue().getTemplateVariables();
        Map<?, ?> vendorParam = (Map<?, ?>) variables.get(Constants.EXPR_VAR_VENDOR_PARAM);
        Map<?, ?> slot = (Map<?, ?>) variables.get(Constants.EXPR_VAR_SLOT);
        Map<?, ?> svc = (Map<?, ?>) variables.get(Constants.EXPR_VAR_SVC);
        assertEquals("U001", vendorParam.get("uid"));
        assertEquals(Collections.singletonMap("level", "VIP"), vendorParam.get("userInfo"));
        assertEquals("杭州", slot.get("city"));
        assertEquals(Collections.singletonMap("status", "PAID"), slot.get("selectedOrder"));
        assertEquals(serviceResult, svc.get("orderService"));
        assertFalse(variables.containsKey("vendorParam.uid"));
        assertFalse(variables.containsKey("slot.city"));
        assertFalse(variables.containsKey("svc.orderService.output.status"));

        slotVariables.put("city", "上海");
        assertEquals("杭州", slot.get("city"));
    }

    // ==================== 5. extractAndUpdate failure with reply ====================

    /**
     * 验证 LLM 调用失败但有 reply 时，返回 llmSuccess=false 且 replyText 保留。
     */
    @Test
    public void extractAndUpdateShouldReturnFailureWithReplyWhenLlmFails() {
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("name")
                                .desc("姓名")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("name")
                                .build()))
                .allFilled(false)
                .build();

        // LLM 失败但有 reply
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(false)
                        .reply("抱歉，我暂时无法理解，请再说一遍")
                        .durationMs(50L)
                        .build());

        VariableContext variableContext = createVariableContext();
        FlowExecutionContext context = createExecutionContext();

        ParamCollectResult result = paramCollectHelper.extractAndUpdate(
                snapshot, variableContext, "请提供姓名", true, context, Constants.LLM_REPLY_MODE_FOLLOW_UP);

        assertNotNull(result);
        assertFalse(result.isLlmSuccess());
        assertEquals("抱歉，我暂时无法理解，请再说一遍", result.getReplyText());
        // 快照应保持未更新
        assertFalse(result.getSnapshot().isAllFilled());
        assertEquals("MISSING", result.getSnapshot().getParams().get(0).getStatus());
    }

    // ==================== 6. extractAndUpdate response null ====================

    /**
     * 验证 LLM 返回 null 响应时，llmSuccess=false 且 replyText 为 null。
     */
    @Test
    public void extractAndUpdateShouldReturnFailureWhenResponseIsNull() {
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("name")
                                .desc("姓名")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("name")
                                .build()))
                .allFilled(false)
                .build();

        when(llmService.extractParams(any())).thenReturn(null);

        VariableContext variableContext = createVariableContext();
        FlowExecutionContext context = createExecutionContext();

        ParamCollectResult result = paramCollectHelper.extractAndUpdate(
                snapshot, variableContext, "请提供姓名", true, context, Constants.LLM_REPLY_MODE_FOLLOW_UP);

        assertNotNull(result);
        assertFalse(result.isLlmSuccess());
        assertNull(result.getReplyText());
    }

    /**
     * 验证 LLM 响应成功但 extracted 为空时，仍按失败处理并保留 reply。
     */
    @Test
    public void extractAndUpdateShouldReturnFailureWithReplyWhenExtractedIsNull() {
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("name")
                                .desc("姓名")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("name")
                                .build()))
                .allFilled(false)
                .build();
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder()
                        .success(true)
                        .extracted(null)
                        .reply("请再说一次姓名")
                        .durationMs(0L)
                        .build());

        ParamCollectResult result = paramCollectHelper.extractAndUpdate(
                snapshot, createVariableContext(), "请提供姓名", true, createExecutionContext(), Constants.LLM_REPLY_MODE_FOLLOW_UP);

        assertNotNull(result);
        assertFalse(result.isLlmSuccess());
        assertEquals("请再说一次姓名", result.getReplyText());
        assertFalse(result.getSnapshot().isAllFilled());
        assertEquals("MISSING", result.getSnapshot().getParams().get(0).getStatus());
    }

    /**
     * 验证 LLM 返回空字符串时，不应把参数误判为已收集。
     */
    @Test
    public void extractAndUpdateShouldIgnoreBlankExtractedValue() {
        CollectedParamsSnapshot snapshot = CollectedParamsSnapshot.builder()
                .params(Collections.singletonList(
                        CollectedParam.builder()
                                .name("invoiceDate")
                                .desc("开票日期")
                                .type("string")
                                .required(true)
                                .status("MISSING")
                                .slotKey("invoiceDate")
                                .build()))
                .allFilled(false)
                .build();

        Map<String, Object> extracted = new HashMap<>();
        extracted.put("invoiceDate", "");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder()
                        .success(true)
                        .extracted(extracted)
                        .reply("请补充开票日期")
                        .durationMs(0L)
                        .build());

        ParamCollectResult result = paramCollectHelper.extractAndUpdate(
                snapshot, createVariableContext(), "请提供开票日期", true, createExecutionContext(), Constants.LLM_REPLY_MODE_FOLLOW_UP);

        assertNotNull(result);
        assertFalse(result.isLlmSuccess());
        assertEquals("请补充开票日期", result.getReplyText());
        assertFalse(result.getSnapshot().isAllFilled());
        assertEquals("MISSING", result.getSnapshot().getParams().get(0).getStatus());
        assertNull(result.getSnapshot().getParams().get(0).getValue());
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建带 slot 变量的 VariableContext。
     *
     * @return VariableContext 实例
     */
    private VariableContext createVariableContext() {
        return createVariableContext(new HashMap<>(), new HashMap<>(), new HashMap<>());
    }

    /**
     * 创建带指定运行时变量的 VariableContext。
     *
     * @param slotVariables 槽位变量
     * @param vendorParams  厂商参数
     * @param svcVariables  服务调用结果变量
     * @return VariableContext 实例
     */
    private VariableContext createVariableContext(Map<String, Object> slotVariables,
                                                   Map<String, Object> vendorParams,
                                                   Map<String, Object> svcVariables) {
        ArrayDeque<ExecutionFrame> frameStack = new ArrayDeque<>();
        ExecutionFrame frame = ExecutionFrame.builder()
                .slotVariables(slotVariables)
                .vendorParams(vendorParams)
                .svcVariables(svcVariables)
                .build();
        frameStack.addLast(frame);
        return new VariableContext(frameStack);
    }

    /**
     * 创建最小 FlowExecutionContext。
     *
     * @return FlowExecutionContext 实例
     */
    private FlowExecutionContext createExecutionContext() {
        FlowExecutionContext ctx = FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
        ctx.setUserInput("我想去上海");
        return ctx;
    }
}
