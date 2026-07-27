package cn.caijiajia.textengine.chat.graph.engine.node.fillslot;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.fillslot.FillSlotNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectHelper;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * FillSlotNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class FillSlotNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private ParamCollectHelper paramCollectHelper;
    private LlmService llmService;
    private TemplateRenderer templateRenderer;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        llmService = Mockito.mock(LlmService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);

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
     * 验证首次进入 FILL_SLOT 节点时调用 LLM 提取参数。
     */
    @Test
    public void fillSlotShouldCallLlmOnFirstEntry() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供信息", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        executor.execute(context(), node);

        verify(llmService).extractParams(any());
    }

    /**
     * 验证未收齐参数时返回等待输入。
     */
    @Test
    public void fillSlotShouldReturnWaitingInputWhenNotAllFilled() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getWaitingInput());
        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
    }

    /**
     * 验证 LLM 提取成功后参数写入 slot 变量。
     */
    @Test
    public void fillSlotShouldWriteToSlotWhenLlmExtracts() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("name", "张三");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(extracted).durationMs(0L).build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertFalse(result.getWaitingInput());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证参数收齐完成时仍会持久化最终参数快照。
     */
    @Test
    public void fillSlotShouldPersistCollectedParamsWhenAllFilled() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("name", "张三");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(extracted).durationMs(0L).build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 3,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();
        FlowExecutionContext ctx = context();

        NodeExecuteResult result = executor.execute(ctx, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        CollectedParamsSnapshot persisted = JSON.parseObject(
                ctx.getCurrentNodeState().getCollectedParams(), CollectedParamsSnapshot.class);
        assertTrue(persisted.isAllFilled());
        assertEquals("张三", persisted.getParams().get(0).getValue());
    }

    /**
     * 验证超过停留次数后以 STAY_COUNT_EXCEEDED 结束。
     */
    @Test
    public void fillSlotShouldFinishWithStayCountExceeded() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        FlowExecutionContext ctx = contextWithStayCount(1);

        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
    }

    /**
     * 验证配置为空时直接 completed。
     */
    @Test
    public void fillSlotWithNullConfigShouldComplete() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertFalse(result.getWaitingInput());
        assertFalse(result.getFinished());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证配置中 slots 为空时直接 completed。
     */
    @Test
    public void fillSlotWithEmptySlotsShouldComplete() {
        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("提示", 3);
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
    }

    /**
     * 验证未收齐时使用 LLM reply 作为 waitingInput 的 replyText。
     */
    @Test
    public void fillSlotShouldUseLlmReplyAsWaitingInputText() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("name", "张三");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true)
                        .extracted(extracted)
                        .reply("请问您的年龄是？")
                        .durationMs(0L)
                        .build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供信息", 3,
                variableDecl("name", "姓名", "string"),
                variableDecl("age", "年龄", "integer"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getWaitingInput());
        // 应使用 LLM reply 而非模板渲染的采集提示
        assertEquals("请问您的年龄是？", result.getReplyText());
    }

    /**
     * 验证超限时二次 final 调用 LLM，并使用 final reply 作为 STAY_COUNT_EXCEEDED 回复文本。
     */
    @Test
    public void fillSlotShouldUseFinalReplyWhenStayCountExceeded() {
        // followUp 调用：返回空 extracted + reply
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true)
                        .extracted(new HashMap<>())
                        .reply("请问您的姓名是？")
                        .durationMs(0L)
                        .build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        // 已停留 1 次，maxStayCount=1，下一轮会超限
        FlowExecutionContext ctx = contextWithStayCount(1);

        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        // 两次调用：followUp + final，均返回相同 reply，最终应使用 reply
        assertEquals("请问您的姓名是？", result.getReplyText());
    }

    /**
     * 验证 final reply 为空时 fallback 到 followUp reply 作为 STAY_COUNT_EXCEEDED 回复文本。
     */
    @Test
    public void fillSlotShouldFallbackToFollowUpReplyWhenFinalReplyEmpty() {
        // 使用计数器模拟两次不同的 LLM 调用
        when(llmService.extractParams(any())).thenReturn(
                // followUp: 有 reply
                LlmResponse.builder().success(true)
                        .extracted(new HashMap<>())
                        .reply("请再说一遍您的姓名")
                        .durationMs(0L)
                        .build(),
                // final: 无 reply（空）
                LlmResponse.builder().success(true)
                        .extracted(new HashMap<>())
                        .reply(null)
                        .durationMs(0L)
                        .build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        FlowExecutionContext ctx = contextWithStayCount(1);

        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        // fallback 到 followUp reply
        assertEquals("请再说一遍您的姓名", result.getReplyText());
    }

    /**
     * 验证 final 调用补齐参数时会持久化 final 最新快照。
     */
    @Test
    public void fillSlotShouldPersistFinalSnapshotWhenFinalExtractsValue() {
        Map<String, Object> finalExtracted = new HashMap<>();
        finalExtracted.put("name", "李四");
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true)
                        .extracted(new HashMap<>())
                        .reply("请提供姓名")
                        .durationMs(0L)
                        .build(),
                LlmResponse.builder().success(true)
                        .extracted(finalExtracted)
                        .reply("已结束")
                        .durationMs(0L)
                        .build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();
        FlowExecutionContext ctx = contextWithStayCount(1);

        NodeExecuteResult result = executor.execute(ctx, node);

        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        CollectedParamsSnapshot persisted = JSON.parseObject(
                ctx.getCurrentNodeState().getCollectedParams(), CollectedParamsSnapshot.class);
        assertTrue(persisted.isAllFilled());
        assertEquals("李四", persisted.getParams().get(0).getValue());
    }

    /**
     * 验证 final 和 followUp 话术均为空时回退到采集提示模板。
     */
    @Test
    public void fillSlotShouldFallbackToRenderedPromptWhenLlmRepliesEmpty() {
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true)
                        .extracted(new HashMap<>())
                        .reply(null)
                        .durationMs(0L)
                        .build());
        when(templateRenderer.render(eq("请提供姓名"), any())).thenReturn("渲染后的采集提示");

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();
        FlowExecutionContext ctx = contextWithStayCount(1);

        NodeExecuteResult result = executor.execute(ctx, node);

        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        assertEquals("渲染后的采集提示", result.getReplyText());
    }

    /**
     * 验证超限时两次 extractParams 调用使用了不同的 userPrompt（followUp vs final）。
     */
    @Test
    public void fillSlotShouldDistinguishFollowUpAndFinalInPrompt() {
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true)
                        .extracted(new HashMap<>())
                        .reply("请提供信息")
                        .durationMs(0L)
                        .build());

        FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
        FillSlotNodeConfig config = buildConfig("请提供姓名", 1,
                variableDecl("name", "姓名", "string"));
        CompiledNode node = CompiledNode.builder()
                .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

        FlowExecutionContext ctx = contextWithStayCount(1);

        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);

        executor.execute(ctx, node);

        // 验证两次调用
        verify(llmService, Mockito.times(2)).extractParams(requestCaptor.capture());
        List<LlmRequest> capturedRequests = requestCaptor.getAllValues();

        // 第一次调用 userPrompt 包含 followUp
        String firstPrompt = capturedRequests.get(0).getUserPrompt();
        assertTrue("First call userPrompt should contain replyMode=follow_up",
                firstPrompt.contains("replyMode=follow_up"));

        // 第二次调用 userPrompt 包含 final
        String secondPrompt = capturedRequests.get(1).getUserPrompt();
        assertTrue("Second call userPrompt should contain replyMode=final",
                secondPrompt.contains("replyMode=final"));
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "paramCollectHelper", paramCollectHelper);
        return executor;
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

    private FlowExecutionContext contextWithStayCount(int stayCount) {
        FlowExecutionContext ctx = context();
        ctx.getCurrentNodeState().setStayCount(stayCount);
        return ctx;
    }

    private FillSlotNodeConfig buildConfig(String prompt, int maxStay, VariableDeclaration... slots) {
        FillSlotNodeConfig config = new FillSlotNodeConfig();
        config.setCollectPrompt(prompt);
        config.setMaxStayCount(maxStay);
        List<VariableDeclaration> slotList = new ArrayList<>();
        Collections.addAll(slotList, slots);
        config.setSlots(slotList);
        return config;
    }

    private VariableDeclaration variableDecl(String name, String desc, String type) {
        VariableDeclaration vd = new VariableDeclaration();
        vd.setName(name);
        vd.setDesc(desc);
        vd.setType(type);
        return vd;
    }
}
