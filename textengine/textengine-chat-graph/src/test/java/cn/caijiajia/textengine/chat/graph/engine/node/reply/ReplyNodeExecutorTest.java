package cn.caijiajia.textengine.chat.graph.engine.node.reply;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPromptConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPurposeConfig;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceMapper;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyType;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ReplyNodeExecutor 单元测试。
 * <p>
 * 覆盖 CONFIG/LLM 回复、USER_SAY 意图分类与追问、
 * replyMode 判定的首次/续执行语义、跨请求恢复、状态隔离、消息构造异常等场景。
 *
 * @author AI
 * @since 2026-05-11
 */
public class ReplyNodeExecutorTest {

    /** 被测节点ID */
    private static final String NODE_ID = "reply1";

    /** 被测节点实例ID */
    private static final String NODE_INSTANCE_ID = "NI001";

    /** 流程实例ID */
    private static final String INSTANCE_ID = "FI001";

    /** Mock — LLM 服务 */
    private LlmService llmService;

    /** Mock — 模板渲染器 */
    private TemplateRenderer templateRenderer;

    /** Mock — LLM 消息构造器 */
    private LlmMessageBuilder llmMessageBuilder;

    /** Mock — 节点实例记录服务 */
    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    /** 配置中心 */
    private FlowConfigs flowConfigs;

    /** ReplyNodeExecutor 实例 */
    private ReplyNodeExecutor executor;

    /** 执行此方法前初始化所有 Mock 对象并注入 */
    @Before
    public void setUp() {
        llmService = Mockito.mock(LlmService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        llmMessageBuilder = Mockito.mock(LlmMessageBuilder.class);
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        flowConfigs = new FlowConfigs();

        executor = new ReplyNodeExecutor();
        ReflectionTestUtils.setField(executor, "llmService", llmService);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(executor, "llmMessageBuilder", llmMessageBuilder);
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "flowConfigs", flowConfigs);

        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), anyString(), any(CompiledNode.class)))
                .thenReturn(NODE_INSTANCE_ID);
    }

    // ==================== CONFIG 回复 ====================

    @Test
    public void configReplyShouldRenderTemplateVariables() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, "您好，{{slot.userName}}", null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        FlowExecutionContext context = emptyContext(null);

        when(templateRenderer.render(eq("您好，{{slot.userName}}"), any(VariableContext.class)))
                .thenReturn("您好，张三");

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("您好，张三", result.getReplyText());
        assertFalse(result.getFinished());
        assertFalse(result.getWaitingInput());
        verify(templateRenderer).render(eq("您好，{{slot.userName}}"), any(VariableContext.class));
    }

    @Test
    public void configReplyWithNullReplyShouldReturnEmpty() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, null, null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        FlowExecutionContext context = emptyContext(null);

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("", result.getReplyText());
    }

    // ==================== LLM 回复 ====================

    @Test
    @SuppressWarnings("unchecked")
    public void llmReplyShouldCallGenerateReplyWithMessagesFromBuilder() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "请回复用户", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        FlowExecutionContext context = emptyContext(null);

        String renderedPrompt = "请回复用户（已渲染）";
        when(templateRenderer.render(eq("请回复用户"), any(VariableContext.class)))
                .thenReturn(renderedPrompt);

        List<Map<String, String>> mockMessages = new ArrayList<>();
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put(Constants.LLM_MESSAGE_KEY_ROLE, Constants.LLM_ROLE_USER);
        userMsg.put(Constants.LLM_MESSAGE_KEY_CONTENT, "你好");
        mockMessages.add(userMsg);
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(mockMessages);

        LlmResponse llmResponse = LlmResponse.builder()
                .success(true).reply("你好，很高兴为您服务").build();
        when(llmService.generateReply(any(LlmRequest.class))).thenReturn(llmResponse);

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("你好，很高兴为您服务", result.getReplyText());
        verify(llmMessageBuilder).buildRecentHistoryMessages(eq(context), isNull());

        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);
        verify(llmService).generateReply(requestCaptor.capture());
        assertEquals(LlmPurpose.REPLY_GENERATION, requestCaptor.getValue().getPurpose());
        assertEquals(renderedPrompt, requestCaptor.getValue().getUserPrompt());
    }

    /**
     * 验证 LLM 回复请求会携带当前帧的 vendorParam、slot 和 svc 根变量表。
     */
    @Test
    public void llmReplyShouldPassRuntimeVariableRootMaps() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "请回复用户", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        Map<String, Object> slotVariables = new HashMap<>();
        slotVariables.put("city", "杭州");
        Map<String, Object> vendorParams = new HashMap<>();
        vendorParams.put("uid", "U001");
        Map<String, Object> svcVariables = new HashMap<>();
        svcVariables.put("orderService", Collections.singletonMap("output",
                Collections.singletonMap("status", "PAID")));
        FlowExecutionContext context = contextWithVariables(null, slotVariables, vendorParams, svcVariables);

        when(templateRenderer.render(eq("请回复用户"), any(VariableContext.class)))
                .thenReturn("请回复用户（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.generateReply(any(LlmRequest.class)))
                .thenReturn(LlmResponse.builder().success(true).reply("已回复").build());
        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);

        executor.execute(context, node);

        verify(llmService).generateReply(requestCaptor.capture());
        Map<String, Object> variables = requestCaptor.getValue().getTemplateVariables();
        Map<?, ?> vendorParam = (Map<?, ?>) variables.get(Constants.EXPR_VAR_VENDOR_PARAM);
        Map<?, ?> slot = (Map<?, ?>) variables.get(Constants.EXPR_VAR_SLOT);
        Map<?, ?> svc = (Map<?, ?>) variables.get(Constants.EXPR_VAR_SVC);
        assertEquals("U001", vendorParam.get("uid"));
        assertEquals("杭州", slot.get("city"));
        assertEquals(Collections.singletonMap("output", Collections.singletonMap("status", "PAID")),
                svc.get("orderService"));
        assertFalse(variables.containsKey("vendorParam.uid"));
        assertFalse(variables.containsKey("slot.city"));
        assertFalse(variables.containsKey("svc.orderService.output.status"));

        slotVariables.put("city", "上海");
        assertEquals("杭州", slot.get("city"));
    }

    @Test
    public void llmReplyFailureShouldReturnConfiguredFallbackAndTransferToHuman() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "降级prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        FlowExecutionContext context = emptyContext(null, "tenant_a");
        setFallbackReply("tenant_a", LlmPurpose.REPLY_GENERATION, "系统繁忙，正在为您转接人工客服");

        when(templateRenderer.render(eq("降级prompt"), any(VariableContext.class)))
                .thenReturn("降级prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(any(), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.generateReply(any(LlmRequest.class)))
                .thenThrow(new RuntimeException("LLM调用失败"));

        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("系统繁忙，正在为您转接人工客服", result.getReplyText());
    }

    // ==================== config 为 null ====================

    @Test
    public void nullConfigShouldReturnEmpty() {
        CompiledNode node = CompiledNode.builder()
                .id(NODE_ID).type(FlowNodeType.REPLY).name("回复").build();
        FlowExecutionContext context = emptyContext(null);

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("", result.getReplyText());
    }

    // ==================== 无 USER_SAY 出边 ====================

    @Test
    public void noUserSayEdgeShouldReturnCompletedWithReply() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "正常回复", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithoutEdge(NODE_ID);
        FlowExecutionContext context = contextWithDefinition(definition);

        when(templateRenderer.render(eq("正常回复"), any(VariableContext.class)))
                .thenReturn("正常回复（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(any(), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.generateReply(any(LlmRequest.class)))
                .thenReturn(LlmResponse.builder().success(true).reply("AI生成回复").build());

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("AI生成回复", result.getReplyText());
        assertFalse(result.getFinished());
        assertFalse(result.getWaitingInput());
    }

    // ==================== USER_SAY 出边 — 首次执行 ====================

    @Test
    public void userSayEdgeFirstExecutionShouldReturnWaitingInput() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, "您好，有什么可以帮您？", null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图-填槽", "fillSlot1");
        FlowExecutionContext context = contextWithDefinition(definition);

        when(templateRenderer.render(eq("您好，有什么可以帮您？"), any(VariableContext.class)))
                .thenReturn("您好，有什么可以帮您？");

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        assertEquals("您好，有什么可以帮您？", result.getReplyText());
        assertTrue(result.getWaitingInput());
        assertFalse(result.getFinished());

        NodeExecutionState state = context.getCurrentNodeState();
        assertNotNull("应设置 currentNodeState", state);
        assertEquals(Integer.valueOf(1), state.getStayCount());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, state.getReplyMode());
        assertEquals(FlowNodeStatus.WAITING_INPUT, state.getNodeStatus());
    }

    @Test
    public void firstVisitWithUserInputShouldStillReturnWaitingInput() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, "您好，请问有什么可以帮您？", null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("我要查订单");

        when(templateRenderer.render(eq("您好，请问有什么可以帮您？"), any(VariableContext.class)))
                .thenReturn("您好，请问有什么可以帮您？");

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        assertEquals("您好，请问有什么可以帮您？", result.getReplyText());
        assertTrue(result.getWaitingInput());
        verify(llmService, never()).classifyIntent(any(LlmRequest.class));

        NodeExecutionState state = context.getCurrentNodeState();
        assertNotNull(state);
        assertEquals(Integer.valueOf(1), state.getStayCount());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, state.getReplyMode());
    }

    /**
     * 验证首次等待后缓存 state（nodeStatus=WAITING_INPUT，stayCount=1），
     * 恢复后 userInput 非空 → 进入 classifyIntent，而非再次首次等待。
     */
    @Test
    public void firstWaitThenRestoreWithUserInputShouldEnterClassify() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("最新输入");

        // 模拟首次等待后的恢复状态：nodeStatus=WAITING_INPUT，stayCount=1
        NodeExecutionState restoredState = NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .nodeInstanceId(NODE_INSTANCE_ID)
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .stayCount(1)
                .build();
        context.setCurrentNodeState(restoredState);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(true).matchedTo(null).reply("追问").build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);

        NodeExecuteResult result = executor.execute(context, node);

        // 应进入 classifyIntent 而非再次首次等待
        verify(llmService).classifyIntent(any(LlmRequest.class));
        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        // stayCount 从 1 增加到 2
        assertEquals(Integer.valueOf(2), context.getCurrentNodeState().getStayCount());
    }

    // ==================== USER_SAY 出边 — 续执行 classifyIntent ====================

    @Test
    public void classifyIntentHitShouldReturnCompletedWithEdgeLabel() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图-填槽", "fillSlot1");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("我要填写信息");

        NodeExecutionState state = waitingState(1);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(true).matchedTo("fillSlot1").reply("好的，请填写信息").build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("fillSlot1", result.getEdgeLabel());
        assertFalse(result.getFinished());
        assertFalse(result.getWaitingInput());
        assertEquals(Integer.valueOf(2), context.getCurrentNodeState().getStayCount());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, context.getCurrentNodeState().getReplyMode());
        verify(llmService).classifyIntent(any(LlmRequest.class));
    }

    @Test
    public void classifyIntentMissShouldReturnWaitingInputWithFollowUp() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("随便聊聊");

        NodeExecutionState state = waitingState(1);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(true).matchedTo(null).reply("不太明白，请再说说？").build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        assertEquals("不太明白，请再说说？", result.getReplyText());
        assertTrue(result.getWaitingInput());
        assertEquals(Integer.valueOf(2), context.getCurrentNodeState().getStayCount());
        // 应保持 replyMode
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP,
                context.getCurrentNodeState().getReplyMode());
        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);
        verify(llmService).classifyIntent(requestCaptor.capture());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, requestCaptor.getValue().getTemplateVariables().get("replyMode"));
    }

    @Test
    public void classifyIntentMissWithNullReplyShouldFallbackToGeneratedReply() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "兜底prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("test");

        NodeExecutionState state = waitingState(1);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("兜底prompt"), any(VariableContext.class)))
                .thenReturn("兜底prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(true).matchedTo(null).reply(null).build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);
        when(llmService.generateReply(any(LlmRequest.class)))
                .thenReturn(LlmResponse.builder().success(true).reply("AI兜底追问").build());

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        assertEquals("AI兜底追问", result.getReplyText());
    }

    // ==================== USER_SAY 出边 — 超过最大停留次数 ====================

    @Test
    public void exceedMaxStayCountShouldReturnFinished() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", 3);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("随便聊聊");

        NodeExecutionState state = waitingState(2);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(true).matchedTo(null).reply("还是没听懂，转人工处理").build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);

        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        assertEquals("还是没听懂，转人工处理", result.getReplyText());
        assertFalse(result.getWaitingInput());
        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);
        verify(llmService).classifyIntent(requestCaptor.capture());
        assertEquals("final", requestCaptor.getValue().getTemplateVariables().get("replyMode"));
    }

    @Test
    public void nullMaxStayCountShouldUseDefault() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setUserInput("随便聊聊");

        NodeExecutionState state = waitingState(2);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(true).matchedTo(null).reply("追问").build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);

        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
    }

    // ==================== USER_SAY 出边 — classifyIntent 失败 ====================

    @Test
    public void classifyIntentFailureShouldReturnErrorTransferToHuman() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition, "tenant_a");
        context.setUserInput("测试");
        setFallbackReply("tenant_a", LlmPurpose.INTENT_CLASSIFICATION, "意图识别失败，正在转接人工");

        NodeExecutionState state = waitingState(1);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        LlmResponse classifyResponse = LlmResponse.builder()
                .success(false).errorMessage("LLM调用失败").reply("很抱歉，暂时无法处理").build();
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(classifyResponse);

        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("意图识别失败，正在转接人工", result.getReplyText());
    }

    @Test
    public void classifyIntentExceptionShouldReturnErrorTransferToHuman() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition, "tenant_a");
        context.setUserInput("测试");
        setFallbackReply("tenant_a", LlmPurpose.INTENT_CLASSIFICATION, "暂时无法识别您的诉求，正在转接人工");

        NodeExecutionState state = waitingState(1);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt-已渲染");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.classifyIntent(any(LlmRequest.class)))
                .thenThrow(new RuntimeException("网络中断"));

        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("暂时无法识别您的诉求，正在转接人工", result.getReplyText());
    }

    // ==================== USER_SAY 出边 — 消息构造异常 ====================

    @Test
    public void buildMessagesExceptionInClassifyShouldReturnErrorTransferToHuman() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition, "tenant_a");
        context.setUserInput("测试");
        setFallbackReply("tenant_a", LlmPurpose.INTENT_CLASSIFICATION, "系统暂时无法识别，正在转接人工");

        NodeExecutionState state = waitingState(1);
        context.setCurrentNodeState(state);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt-已渲染");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenThrow(new RuntimeException("消息构造失败"));

        NodeExecuteResult result = executor.execute(context, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("系统暂时无法识别，正在转接人工", result.getReplyText());
        verify(llmService, never()).classifyIntent(any(LlmRequest.class));
    }

    // ==================== 状态隔离与生命周期 ====================

    /**
     * 验证 moveTo 后 currentNodeState 被清除，旧 Reply state 不污染新节点。
     */
    @Test
    public void moveToShouldClearCurrentNodeState() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, "首次回复", null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);

        // 模拟：先在一个 Reply 节点等待，然后路由到下一个非 Reply 节点
        NodeExecutionState oldState = waitingState(2);
        context.setCurrentNodeState(oldState);
        // moveTo 应清除 state
        context.moveTo("otherNode", FlowNodeType.JUDGEMENT);

        assertNull("moveTo 应清除 currentNodeState", context.getCurrentNodeState());
    }

    /**
     * 验证 replyMode 不匹配时创建新 state，不复用旧 state 的 stayCount。
     */
    @Test
    public void mismatchedReplyModeShouldCreateNewState() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, "首次回复", null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);

        // 模拟脏 state：nodeStatus 不是 WAITING_INPUT，stayCount=5
        NodeExecutionState dirtyState = NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .replyMode("OTHER_MODE")
                .stayCount(5)
                .build();
        context.setCurrentNodeState(dirtyState);

        when(templateRenderer.render(eq("首次回复"), any(VariableContext.class)))
                .thenReturn("首次回复-已渲染");

        NodeExecuteResult result = executor.execute(context, node);

        // 应视为首次（丢弃旧 state），stayCount 重置为 0
        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        NodeExecutionState newState = context.getCurrentNodeState();
        assertEquals(Integer.valueOf(1), newState.getStayCount());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, newState.getReplyMode());
    }

    /**
     * 验证 nodeStatus 不匹配时也不复用旧 state。
     */
    @Test
    public void waitingReplyModeWithoutWaitingNodeStatusShouldCreateNewState() {
        ReplyNodeConfig config = replyConfig(ReplyType.CONFIG, "首次回复", null, null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);

        // replyMode 匹配但 nodeStatus 不匹配
        NodeExecutionState dirtyState = NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .nodeStatus(FlowNodeStatus.COMPLETED)  // 不是 WAITING_INPUT
                .stayCount(3)
                .build();
        context.setCurrentNodeState(dirtyState);

        when(templateRenderer.render(eq("首次回复"), any(VariableContext.class)))
                .thenReturn("首次回复-已渲染");

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        NodeExecutionState newState = context.getCurrentNodeState();
        assertEquals(Integer.valueOf(1), newState.getStayCount());
    }

    /**
     * 验证缓存状态的节点实例与当前节点实例不一致时，不复用旧 state。
     */
    @Test
    public void mismatchedNodeInstanceShouldReuseWaitingStateByNodeCode() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setCurrentNodeInstanceId("NI_CURRENT");
        context.setUserInput("最新输入");

        NodeExecutionState dirtyState = NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .nodeInstanceId("NI_OLD")
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .stayCount(2)
                .build();
        context.setCurrentNodeState(dirtyState);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(LlmResponse.builder()
                .success(true).matchedTo("targetA").reply("命中").build());

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("targetA", result.getEdgeLabel());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, context.getCurrentNodeState().getReplyMode());
        verify(llmService).classifyIntent(any(LlmRequest.class));
    }

    /**
     * 验证缓存状态的节点实例与当前节点实例一致时，可以继续分类。
     */
    @Test
    public void matchedNodeInstanceShouldReuseWaitingState() {
        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setCurrentNodeInstanceId("NI_CURRENT");
        context.setUserInput("最新输入");

        NodeExecutionState restoredState = NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .nodeInstanceId("NI_CURRENT")
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .stayCount(1)
                .build();
        context.setCurrentNodeState(restoredState);

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(LlmResponse.builder()
                .success(true).matchedTo("targetA").reply("命中").build());

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("targetA", result.getEdgeLabel());
        verify(llmService).classifyIntent(any(LlmRequest.class));
    }

    /**
     * 验证真实节点进入生命周期不会覆盖恢复出的等待状态。
     * <p>
     * 重入流程时，缓存 state 的 nodeStatus 必须保持 WAITING_INPUT，
     * ReplyNodeExecutor 才能识别为续执行并进入 classifyIntent。
     */
    @Test
    public void resumedWaitingStateShouldSurviveEnterNodeAndEnterClassify() {
        FlowNodeInstanceMapper flowNodeInstanceMapper = Mockito.mock(FlowNodeInstanceMapper.class);
        FlowNodeInstanceRecordService realRecordService = new FlowNodeInstanceRecordService();
        ReflectionTestUtils.setField(realRecordService, "flowNodeInstanceMapper", flowNodeInstanceMapper);
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", realRecordService);

        ReplyNodeConfig config = replyConfig(ReplyType.LLM, null, "意图分类prompt", null);
        CompiledNode node = compiledNode(NODE_ID, config);
        CompiledFlowDefinition definition = definitionWithUserSayEdge(NODE_ID, "意图A", "targetA");
        FlowExecutionContext context = contextWithDefinition(definition);
        context.setCurrentNodeInstanceId(NODE_INSTANCE_ID);
        context.setUserInput("我要办理业务");
        context.setCurrentNodeState(NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .nodeInstanceId(NODE_INSTANCE_ID)
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .stayCount(1)
                .build());

        when(templateRenderer.render(eq("意图分类prompt"), any(VariableContext.class)))
                .thenReturn("意图分类prompt（已渲染）");
        when(llmMessageBuilder.buildRecentHistoryMessages(eq(context), isNull()))
                .thenReturn(new ArrayList<>());
        when(llmService.classifyIntent(any(LlmRequest.class))).thenReturn(LlmResponse.builder()
                .success(true).matchedTo("targetA").reply("命中").build());

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("targetA", result.getEdgeLabel());
        assertEquals(Integer.valueOf(2), context.getCurrentNodeState().getStayCount());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, context.getCurrentNodeState().getReplyMode());
        verify(llmService).classifyIntent(any(LlmRequest.class));
        verify(llmService, never()).generateReply(any(LlmRequest.class));
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建处于 USER_SAY 等待状态的 NodeExecutionState。
     *
     * @param stayCount 当前停留次数
     * @return 等待状态的 NodeExecutionState
     */
    private NodeExecutionState waitingState(int stayCount) {
        return NodeExecutionState.builder()
                .flowInstanceId(INSTANCE_ID)
                .nodeInstanceId(NODE_INSTANCE_ID)
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .stayCount(stayCount)
                .build();
    }

    private ReplyNodeConfig replyConfig(ReplyType type, String reply, String prompt, Integer maxStayCount) {
        ReplyNodeConfig config = new ReplyNodeConfig();
        config.setType(type);
        config.setReply(reply);
        config.setPrompt(prompt);
        config.setMaxStayCount(maxStayCount);
        return config;
    }

    /**
     * 设置指定租户和 purpose 的兜底回复配置。
     *
     * @param tenantCode    租户编码
     * @param purpose       LLM 调用用途
     * @param fallbackReply 兜底回复话术
     */
    private void setFallbackReply(String tenantCode, LlmPurpose purpose, String fallbackReply) {
        LlmPromptConfig promptConfig = new LlmPromptConfig();
        Map<String, LlmPurposeConfig> purposeConfigs = new HashMap<>();
        purposeConfigs.put(purpose.getCode(), LlmPurposeConfig.builder()
                .fallbackReply(fallbackReply)
                .build());
        promptConfig.getPurposeConfigs().put(tenantCode, purposeConfigs);
        ReflectionTestUtils.setField(flowConfigs, "llmPromptConfig", promptConfig);
    }

    private CompiledNode compiledNode(String nodeId, ReplyNodeConfig config) {
        return CompiledNode.builder()
                .id(nodeId).type(FlowNodeType.REPLY).name("回复节点").config(config).build();
    }

    private CompiledFlowDefinition definitionWithoutEdge(String nodeId) {
        return CompiledFlowDefinition.builder()
                .outgoingEdgeIndex(Map.of(nodeId, List.of())).build();
    }

    private CompiledFlowDefinition definitionWithUserSayEdge(String sourceNodeId,
                                                              String label,
                                                              String targetNodeId) {
        CompiledEdge edge = CompiledEdge.builder()
                .id("edge_to_" + targetNodeId)
                .source(sourceNodeId)
                .target(targetNodeId)
                .type(FlowEdgeType.USER_SAY)
                .label(label)
                .userSay("用户说法")
                .build();
        return CompiledFlowDefinition.builder()
                .outgoingEdgeIndex(Map.of(sourceNodeId, List.of(edge)))
                .build();
    }

    private FlowExecutionContext contextWithDefinition(CompiledFlowDefinition definition) {
        return contextWithDefinition(definition, null);
    }

    /**
     * 创建包含流程定义和租户编码的执行上下文。
     *
     * @param definition 编译后的流程定义
     * @param tenantCode 租户编码
     * @return 执行上下文
     */
    private FlowExecutionContext contextWithDefinition(CompiledFlowDefinition definition, String tenantCode) {
        return FlowExecutionContext.builder()
                .instanceId(INSTANCE_ID).sessionId("S001")
                .currentNodeInstanceId(NODE_INSTANCE_ID)
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .tenantCode(tenantCode)
                .definition(definition)
                .build();
    }

    private FlowExecutionContext emptyContext(CompiledFlowDefinition definition) {
        return emptyContext(definition, null);
    }

    /**
     * 创建空流程执行上下文。
     *
     * @param definition 编译后的流程定义
     * @param tenantCode 租户编码
     * @return 执行上下文
     */
    private FlowExecutionContext emptyContext(CompiledFlowDefinition definition, String tenantCode) {
        return FlowExecutionContext.builder()
                .instanceId(INSTANCE_ID).sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .tenantCode(tenantCode)
                .definition(definition)
                .build();
    }

    /**
     * 创建带运行时变量帧的执行上下文。
     *
     * @param definition    编译后的流程定义
     * @param slotVariables 槽位变量
     * @param vendorParams  厂商参数
     * @param svcVariables  服务调用结果变量
     * @return 执行上下文
     */
    private FlowExecutionContext contextWithVariables(CompiledFlowDefinition definition,
                                                       Map<String, Object> slotVariables,
                                                       Map<String, Object> vendorParams,
                                                       Map<String, Object> svcVariables) {
        ArrayDeque<ExecutionFrame> frameStack = new ArrayDeque<>();
        frameStack.addLast(ExecutionFrame.builder()
                .slotVariables(slotVariables)
                .vendorParams(vendorParams)
                .svcVariables(svcVariables)
                .build());
        return FlowExecutionContext.builder()
                .instanceId(INSTANCE_ID).sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .definition(definition)
                .frameStack(frameStack)
                .build();
    }
}
