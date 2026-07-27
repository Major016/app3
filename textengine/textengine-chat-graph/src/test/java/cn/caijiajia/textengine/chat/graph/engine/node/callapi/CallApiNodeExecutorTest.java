package cn.caijiajia.textengine.chat.graph.engine.node.callapi;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiServiceCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.callapi.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ExceptionHandlingStrategy;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectHelper;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * CallApiNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class CallApiNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private ParamCollectHelper paramCollectHelper;
    private ApiServiceCaller apiServiceCaller;
    private ApiServiceCache apiServiceCache;
    private VariablePathResolver variablePathResolver;
    private LlmService llmService;
    private TemplateRenderer templateRenderer;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        apiServiceCaller = Mockito.mock(ApiServiceCaller.class);
        apiServiceCache = Mockito.mock(ApiServiceCache.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);
        llmService = Mockito.mock(LlmService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);

        when(apiServiceCache.getRetryCount(any())).thenReturn(1);

        paramCollectHelper = new ParamCollectHelper();
        ReflectionTestUtils.setField(paramCollectHelper, "llmService", llmService);
        ReflectionTestUtils.setField(paramCollectHelper, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(paramCollectHelper, "templateRenderer", templateRenderer);

        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), eq("FI001"), any(CompiledNode.class)))
                .thenReturn("NI001");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(new HashMap<>()).durationMs(0L).build());
        when(templateRenderer.render(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * 验证 API 调用成功后写入 svc 变量并返回 completed。
     */
    @Test
    public void callApiShouldWriteSvcAndReturnCompletedOnSuccess() {
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("userId", "U001"))
                        .httpStatus(200).durationMs(50L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext context = context();
        NodeExecuteResult result = executor.execute(context, node);

        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, context.getCurrentNodeState().getReplyMode());
    }

    /**
     * 验证 API 调用失败时按 EXIT_FLOW 策略结束流程。
     */
    @Test
    public void callApiShouldFinishWithErrorExitFlowOnFailure() {
        when(apiServiceCaller.call(eq("badService"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(false)
                        .errorType(cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService",
                ExceptionHandlingStrategy.EXIT_FLOW, "服务异常", null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        FlowExecutionContext context = context();
        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
        assertEquals("服务异常", result.getReplyText());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, context.getCurrentNodeState().getReplyMode());
    }

    /**
     * 验证 API 调用失败时按 TRANSFER_TO_HUMAN 策略结束流程。
     */
    @Test
    public void callApiShouldFinishWithErrorTransferToHuman() {
        when(apiServiceCaller.call(eq("badService"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(false)
                        .errorType(cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService",
                ExceptionHandlingStrategy.TRANSFER_TO_HUMAN, "转人工", null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        FlowExecutionContext context = context();
        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, context.getCurrentNodeState().getReplyMode());
    }

    /**
     * 验证 REF/LITERAL 参数正确组装。
     */
    @Test
    public void callApiShouldResolveRefAndLiteralParams() {
        when(variablePathResolver.resolve(eq("slot.userName"), any())).thenReturn("张三");
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(new HashMap<>()).httpStatus(200).durationMs(0L).build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding refParam = new ParamBinding();
        refParam.setName("userName"); refParam.setMode(ParamBindingMode.REF); refParam.setFrom("slot.userName");
        ParamBinding literalParam = new ParamBinding();
        literalParam.setName("type"); literalParam.setMode(ParamBindingMode.LITERAL); literalParam.setValue("1");
        params.add(refParam);
        params.add(literalParam);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证配置为空时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void callApiWithNullConfigShouldFinishWithError() {
        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    /**
     * 验证 serviceCode 为空时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void callApiWithEmptyServiceCodeShouldFinishWithError() {
        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "paramCollectHelper", paramCollectHelper);
        ReflectionTestUtils.setField(executor, "apiServiceCaller", apiServiceCaller);
        ReflectionTestUtils.setField(executor, "apiServiceCache", apiServiceCache);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        return executor;
    }

    /**
     * 验证 API 调用失败且未配置异常策略时默认转人工。
     */
    @Test
    public void callApiShouldDefaultToTransferToHumanOnFailure() {
        when(apiServiceCaller.call(eq("badService"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(false)
                        .errorType(CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build(),
                ApiCallResponse.builder().success(false)
                        .errorType(CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService", null, "转人工 {{slot.name}}", null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
    }

    /**
     * 验证 API 首次调用失败时重试一次，重试成功则正常完成。
     */
    @Test
    public void callApiShouldRetryOnceBeforeFailureHandling() {
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any()))
                .thenReturn(ApiCallResponse.builder().success(false)
                        .errorType(CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build())
                .thenReturn(ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("userId", "U001"))
                        .httpStatus(200).durationMs(50L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证 COLLECT 参数提取时使用 LLM reply 作为追问话术并将值写入 slot。
     */
    @Test
    public void callApiCollectShouldUseLlmReplyAndWriteCollectedSlot() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("orderNo", "ORD001");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(extracted).reply("还需要手机号").build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding collectParam = new ParamBinding();
        collectParam.setName("orderNo");
        collectParam.setMode(ParamBindingMode.COLLECT);
        params.add(collectParam);
        ParamBinding collectMissing = new ParamBinding();
        collectMissing.setName("mobile");
        collectMissing.setMode(ParamBindingMode.COLLECT);
        params.add(collectMissing);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        config.setCollectPrompt("请提取参数");
        config.setMaxStayCount(3);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getWaitingInput());
        assertEquals("还需要手机号", result.getReplyText());
        assertEquals("ORD001", ctx.getVariableContext().getSlotVariable("orderNo"));
    }

    /**
     * 验证 API 调用成功后 svc 变量存储 {input, output} 结构。
     */
    @Test
    public void callApiSuccessShouldStoreInputAndOutputInSvc() {
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("userId", "U001"))
                        .httpStatus(200).durationMs(50L).build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding literalParam = new ParamBinding();
        literalParam.setName("type");
        literalParam.setMode(ParamBindingMode.LITERAL);
        literalParam.setValue("1");
        params.add(literalParam);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());

        // 验证 svc 变量存储 {input, output} 结构
        Object svcValue = ctx.getVariableContext().getSvcVariable("queryUser");
        assertNotNull(svcValue);
        assertTrue("svc value should be a Map", svcValue instanceof Map);
        Map<?, ?> svcMap = (Map<?, ?>) svcValue;
        assertTrue("svc should contain input key", svcMap.containsKey("input"));
        assertTrue("svc should contain output key", svcMap.containsKey("output"));
        assertEquals("U001", ((Map<?, ?>) svcMap.get("output")).get("userId"));
    }

    /**
     * 验证 API caller 第一次抛 RuntimeException、第二次成功：应调用 2 次并成功写 svc。
     */
    @Test
    public void callApiShouldRetryOnRuntimeExceptionAndSucceed() {
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("network error"))
                .thenReturn(ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("userId", "U001"))
                        .httpStatus(200).durationMs(50L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());

        // 验证 svc 变量写入
        Object svcValue = ctx.getVariableContext().getSvcVariable("queryUser");
        assertNotNull("svc variable should not be null", svcValue);
        assertTrue("svc value should be a Map", svcValue instanceof Map);
        Map<?, ?> svcMap = (Map<?, ?>) svcValue;
        assertTrue("svc should contain input key", svcMap.containsKey("input"));
        assertTrue("svc should contain output key", svcMap.containsKey("output"));
        assertEquals("U001", ((Map<?, ?>) svcMap.get("output")).get("userId"));

        // 验证 apiServiceCaller.call 被调用 2 次
        Mockito.verify(apiServiceCaller, Mockito.times(2)).call(eq("queryUser"), any(), any(), any(), any());
    }

    /**
     * 验证 API caller 连续抛 RuntimeException：应按默认 TRANSFER_TO_HUMAN 返回
     * ERROR_TRANSFER_TO_HUMAN，不向外抛。
     */
    @Test
    public void callApiShouldHandleDoubleRuntimeExceptionWithDefaultStrategy() {
        when(apiServiceCaller.call(eq("badService"), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("network error"));

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        // 不应抛出异常，应正常返回结束结果
        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
    }

    /**
     * 验证 API caller 返回 null：应按失败响应处理并进入重试/异常策略。
     * 默认策略为 TRANSFER_TO_HUMAN，应不抛 NPE。
     */
    @Test
    public void callApiShouldHandleNullResponseAsFailure() {
        when(apiServiceCaller.call(eq("badService"), any(), any(), any(), any())).thenReturn(null);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService", null, null, null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        // 不应抛出 NPE
        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
    }

    /**
     * 验证 COLLECT 参数从 NodeExecutionState.collectedParams 恢复，跨轮继续不丢值。
     * <p>
     * Round 1: LLM 提取 orderNo 但 mobile 未提取 → waitingInput，state 持久化快照。
     * Round 2: state 恢复快照可找回 orderNo，LLM 再提取 mobile → 参数收齐 → API 调用成功。
     * </p>
     */
    @Test
    public void callApiCollectShouldRestoreSnapshotAcrossRounds() {
        // Round 1: LLM extracts orderNo but not mobile
        Map<String, Object> round1Extracted = new HashMap<>();
        round1Extracted.put("orderNo", "ORD001");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(round1Extracted).reply("还需要手机号").build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding p1 = new ParamBinding();
        p1.setName("orderNo");
        p1.setMode(ParamBindingMode.COLLECT);
        params.add(p1);
        ParamBinding p2 = new ParamBinding();
        p2.setName("mobile");
        p2.setMode(ParamBindingMode.COLLECT);
        params.add(p2);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        config.setCollectPrompt("请提取参数");
        config.setMaxStayCount(3);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        // Round 1
        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult round1 = executor.execute(ctx, node);
        assertTrue("round 1 should be waitingInput", round1.getWaitingInput());
        assertEquals("还需要手机号", round1.getReplyText());
        assertEquals("ORD001", ctx.getVariableContext().getSlotVariable("orderNo"));

        // 验证状态中持久化了快照 JSON
        String round1SnapshotJson = ctx.getCurrentNodeState().getCollectedParams();
        assertNotNull("state.collectedParams should be persisted", round1SnapshotJson);
        assertFalse("collectedParams should not be empty", round1SnapshotJson.isEmpty());

        // Round 2: LLM now extracts mobile, API call succeeds
        Map<String, Object> round2Extracted = new HashMap<>();
        round2Extracted.put("mobile", "13800138000");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(round2Extracted).reply("查询中").build());
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("result", "ok"))
                        .httpStatus(200).durationMs(50L).build());

        NodeExecuteResult round2 = executor.execute(ctx, node);
        assertEquals("round 2 should be completed", FlowNodeStatus.COMPLETED, round2.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, ctx.getCurrentNodeState().getReplyMode());

        // 验证两轮采集的 slot 都已写入
        assertEquals("ORD001", ctx.getVariableContext().getSlotVariable("orderNo"));
        assertEquals("13800138000", ctx.getVariableContext().getSlotVariable("mobile"));

        // 验证 svc 写入
        Object svcValue = ctx.getVariableContext().getSvcVariable("queryUser");
        assertNotNull("svc variable should not be null", svcValue);
    }

    /**
     * 验证 CALL_API 超限时 replyMode=final 二次 LLM，final reply 优先。
     */
    @Test
    public void callApiStayCountExceededShouldUseFinalReplyPriority() {
        // followUp reply: "请补充信息", final reply: "已结束"
        when(llmService.extractParams(any()))
                .thenReturn(LlmResponse.builder().success(true).extracted(new HashMap<>()).reply("请补充信息").build())
                .thenReturn(LlmResponse.builder().success(true).extracted(new HashMap<>()).reply("已结束").build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding p1 = new ParamBinding();
        p1.setName("orderNo");
        p1.setMode(ParamBindingMode.COLLECT);
        params.add(p1);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        config.setCollectPrompt("请提取参数");
        // maxStayCount=1: stayCount 0→1, 1 >= 1 → exceeded
        config.setMaxStayCount(1);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        // final reply 优先
        assertEquals("已结束", result.getReplyText());
    }

    /**
     * 验证 CALL_API 超限时 final/followUp 都空，fallback 到 renderCollectPrompt。
     */
    @Test
    public void callApiStayCountExceededShouldFallbackToCollectPrompt() {
        // 两轮 LLM reply 都为空
        when(llmService.extractParams(any()))
                .thenReturn(LlmResponse.builder().success(true).extracted(new HashMap<>()).reply(null).build())
                .thenReturn(LlmResponse.builder().success(true).extracted(new HashMap<>()).reply(null).build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding p1 = new ParamBinding();
        p1.setName("orderNo");
        p1.setMode(ParamBindingMode.COLLECT);
        params.add(p1);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        config.setCollectPrompt("请提取参数");
        config.setMaxStayCount(1);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        // fallback 到 renderCollectPrompt（mock 返回原始模板文本）
        assertEquals("请提取参数", result.getReplyText());
    }

    /**
     * 验证 COLLECT 参数收齐后进入 API callParams，断言调用参数包含采集值。
     */
    @Test
    public void callApiShouldIncludeCollectedValuesInCallParams() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("orderNo", "ORD001");
        extracted.put("mobile", "13800138000");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(extracted).reply("查询中").build());
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(new HashMap<>()).httpStatus(200).durationMs(0L).build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding p1 = new ParamBinding();
        p1.setName("orderNo");
        p1.setMode(ParamBindingMode.COLLECT);
        params.add(p1);
        ParamBinding p2 = new ParamBinding();
        p2.setName("mobile");
        p2.setMode(ParamBindingMode.COLLECT);
        params.add(p2);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        config.setCollectPrompt("请提取参数");
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        executor.execute(ctx, node);

        // 验证 apiServiceCaller.call 的调用参数包含采集值
        Mockito.verify(apiServiceCaller).call(eq("queryUser"), Mockito.argThat((Map<String, Object> map) ->
                "ORD001".equals(map.get("orderNo")) && "13800138000".equals(map.get("mobile"))),
                any(), any(), any());
    }

    /**
     * 验证 svc {input, output} 测试增强：断言 input 包含实际参数值而非仅有 key。
     */
    @Test
    public void callApiSuccessShouldStoreInputActualValuesInSvc() {
        when(variablePathResolver.resolve(eq("slot.userName"), any())).thenReturn("张三");
        when(variablePathResolver.resolve(eq("slot.userId"), any())).thenReturn("UID123");
        when(apiServiceCaller.call(eq("queryUser"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true)
                        .responseBody(Collections.singletonMap("userId", "U001"))
                        .httpStatus(200).durationMs(50L).build());

        List<ParamBinding> params = new ArrayList<>();
        ParamBinding refParam = new ParamBinding();
        refParam.setName("userName");
        refParam.setMode(ParamBindingMode.REF);
        refParam.setFrom("slot.userName");
        params.add(refParam);
        ParamBinding literalParam = new ParamBinding();
        literalParam.setName("type");
        literalParam.setMode(ParamBindingMode.LITERAL);
        literalParam.setValue("1");
        params.add(literalParam);

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());

        // 验证 svc.input 中的实际参数值
        Object svcValue = ctx.getVariableContext().getSvcVariable("queryUser");
        assertNotNull(svcValue);
        Map<?, ?> svcMap = (Map<?, ?>) svcValue;
        Map<?, ?> inputMap = (Map<?, ?>) svcMap.get("input");
        assertNotNull("input map should not be null", inputMap);
        assertEquals("张三", inputMap.get("userName"));
        assertEquals("1", inputMap.get("type"));

        // 验证 output
        Map<?, ?> outputMap = (Map<?, ?>) svcMap.get("output");
        assertNotNull("output map should not be null", outputMap);
        assertEquals("U001", outputMap.get("userId"));
    }

    /**
     * 验证 exceptionReply 通过 TemplateRenderer 渲染后使用。
     * <p>
     * 重设 templateRenderer mock 为特定返回值，断言 replyText 是渲染后的结果。
     * </p>
     */
    @Test
    public void callApiExceptionReplyShouldBeRenderedByTemplateRenderer() {
        // 重设 templateRenderer mock，使其返回特定渲染结果
        Mockito.reset(templateRenderer);
        when(templateRenderer.render(any(), any())).thenReturn("RENDERED: 服务异常");

        when(apiServiceCaller.call(eq("badService"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(false)
                        .errorType(CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build(),
                ApiCallResponse.builder().success(false)
                        .errorType(CallErrorType.HTTP_ERROR)
                        .errorMessage("timeout").durationMs(0L).build());

        CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
        CallApiNodeConfig config = buildConfig("badService",
                ExceptionHandlingStrategy.EXIT_FLOW, "服务异常", null);
        CompiledNode node = CompiledNode.builder()
                .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
        // 断言渲染后的文本被使用
        assertEquals("RENDERED: 服务异常", result.getReplyText());

        // 验证 templateRenderer.render 被调用
        Mockito.verify(templateRenderer).render(eq("服务异常"), any());

        // 恢复 templateRenderer 的默认行为，避免影响后续测试
        Mockito.reset(templateRenderer);
        when(templateRenderer.render(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private FlowExecutionContext context() {
        FlowExecutionContext ctx = FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
        ctx.setUserInput("测试输入");
        ctx.setCurrentNodeState(NodeExecutionState.builder().stayCount(0).build());
        return ctx;
    }

    /**
     * 创建带 ExecutionFrame 的上下文，用于需要写入 slot/svc 变量的测试。
     */
    private FlowExecutionContext contextWithFrame() {
        FlowExecutionContext ctx = FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
        ctx.setUserInput("测试输入");
        ctx.pushFrame(ExecutionFrame.builder()
                .instanceId("FI001").flowCode("flow_demo").build());
        ctx.setCurrentNodeState(NodeExecutionState.builder().stayCount(0).build());
        return ctx;
    }

    private CallApiNodeConfig buildConfig(String service, ExceptionHandlingStrategy strategy,
                                          String exceptionReply, List<ParamBinding> params) {
        CallApiNodeConfig config = new CallApiNodeConfig();
        config.setService(service);
        config.setExceptionHandling(strategy);
        config.setExceptionReply(exceptionReply);
        config.setParams(params);
        return config;
    }
}
