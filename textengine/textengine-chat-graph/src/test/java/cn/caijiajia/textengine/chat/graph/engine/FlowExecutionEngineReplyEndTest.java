package cn.caijiajia.textengine.chat.graph.engine;

import cn.caijiajia.textengine.chat.graph.common.converter.FlowCanvasJsonValidator;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.CanvasFlowCompiler;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowContextManage;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowTestCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationHistory;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.FlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.FlowNodeExecutorRegistry;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.start.StartNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.router.EdgeRouter;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.log.service.FlowNodeInstanceLogService;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

/**
 * FlowExecutionEngine 回复叶子节点结束测试。
 *
 * @author AI
 * @since 2026-05-15
 */
public class FlowExecutionEngineReplyEndTest {

    /** 流程编码。 */
    private static final String FLOW_CODE = "replyEndFlow";

    /** 流程版本号。 */
    private static final long FLOW_VERSION_ID = 1L;

    /** 叶子回复内容。 */
    private static final String FINAL_REPLY = "流程已经结束";

    /** 首次追问内容。 */
    private static final String ASK_REPLY = "您确认要办理吗？";

    /** 确认后回复内容。 */
    private static final String CONFIRMED_REPLY = "已为您转接人工客服";

    /** 流程画布 JSON。 */
    private static final String FLOW_JSON = "{\"startNodeId\":\"start\",\"schemaVersion\":\"1.0\","
            + "\"nodes\":[{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
            + "{\"name\":\"结束回复\",\"id\":\"replyEnd\",\"type\":\"reply\","
            + "\"config\":{\"type\":\"config\",\"reply\":\"流程已经结束\"}}],"
            + "\"flowCode\":\"replyEndFlow\",\"edges\":["
            + "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"replyEnd\"}]}";

    /** 生产重入流程画布 JSON。 */
    private static final String RESUME_FLOW_JSON = "{\"startNodeId\":\"start\",\"schemaVersion\":\"1.0\","
            + "\"nodes\":[{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
            + "{\"name\":\"确认\",\"id\":\"ask\",\"type\":\"reply\","
            + "\"config\":{\"type\":\"config\",\"reply\":\"您确认要办理吗？\"}},"
            + "{\"name\":\"转人工\",\"id\":\"transfer\",\"type\":\"reply\","
            + "\"config\":{\"type\":\"config\",\"reply\":\"已为您转接人工客服\"}}],"
            + "\"flowCode\":\"replyEndFlow\",\"edges\":["
            + "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"ask\"},"
            + "{\"source\":\"ask\",\"label\":\"用户确认\",\"type\":\"userSay\",\"target\":\"transfer\"}]}";

    /** 流程定义缓存。 */
    private FlowDefinitionCache flowDefinitionCache;

    /** 流程执行引擎。 */
    private FlowExecutionEngine engine;

    /** 流程上下文管理器。 */
    private FlowContextManage flowContextManage;

    /** 节点实例记录服务。 */
    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    /** 节点日志服务。 */
    private FlowNodeInstanceLogService flowNodeInstanceLogService;

    /** 大模型服务。 */
    private LlmService llmService;

    /**
     * 初始化测试对象。
     */
    @Before
    public void setUp() {
        flowDefinitionCache = Mockito.mock(FlowDefinitionCache.class);
        flowContextManage = Mockito.mock(FlowContextManage.class);
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        flowNodeInstanceLogService = Mockito.mock(FlowNodeInstanceLogService.class);
        llmService = Mockito.mock(LlmService.class);
        engine = new FlowExecutionEngine();
    }

    /**
     * 验证无出边回复节点结束流程时保留最后一次回复内容。
     */
    @Test
    public void executeTestShouldKeepReplyTextWhenReplyNodeHasNoOutgoingEdges() {
        CompiledFlowDefinition definition = compile(FLOW_VERSION_ID, FLOW_JSON);
        when(flowDefinitionCache.loadByFlowVersionId(FLOW_CODE, FLOW_VERSION_ID)).thenReturn(definition);
        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), anyString(), any(CompiledNode.class)))
                .thenAnswer(invocation -> "NI-" + ((CompiledNode) invocation.getArgument(2)).getId());
        injectEngine(buildRegistry());

        FlowExecuteResult result = engine.executeTest(FlowTestCommand.builder()
                .flowCode(FLOW_CODE)
                .flowVersionId(FLOW_VERSION_ID)
                .tenantCode("T001")
                .sessionId("S001")
                .userInput("开始")
                .build());

        Assert.assertTrue(result.isFinished());
        Assert.assertFalse(result.isWaitingInput());
        Assert.assertEquals(FINAL_REPLY, result.getReplyText());
    }

    /**
     * 验证生产重入时通过 flowInstanceId 续执行，并继续按画布 userSay 边执行。
     */
    @Test
    public void executeProdShouldResumeByFlowInstanceIdAndFollowCanvasEdge() {
        CompiledFlowDefinition definition = compile(FLOW_VERSION_ID, RESUME_FLOW_JSON);
        when(flowDefinitionCache.loadByFlowCode(FLOW_CODE, "test-user-001")).thenReturn(definition);
        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), anyString(), any(CompiledNode.class)))
                .thenAnswer(invocation -> "NI-" + ((CompiledNode) invocation.getArgument(2)).getId());
        injectEngine(buildRegistry());

        final FlowExecutionContext[] savedContext = new FlowExecutionContext[1];
        Mockito.doAnswer(invocation -> {
            savedContext[0] = invocation.getArgument(0);
            return null;
        }).when(flowContextManage).createContext(any(FlowExecutionContext.class), any());
        Mockito.doAnswer(invocation -> {
            savedContext[0] = FlowExecutionContext.builder()
                    .definition(definition)
                    .instanceId(savedContext[0].getInstanceId())
                    .sessionId(savedContext[0].getSessionId())
                    .flowCode(savedContext[0].getFlowCode())
                    .flowName(savedContext[0].getFlowName())
                    .flowVersion(savedContext[0].getFlowVersion())
                    .uid(savedContext[0].getUid())
                    .instanceType(savedContext[0].getInstanceType())
                    .tenantCode(savedContext[0].getTenantCode())
                    .startTime(savedContext[0].getStartTime())
                    .userInput("确认")
                    .frameStack(savedContext[0].getFrameStack())
                    .build();
            savedContext[0].moveTo("ask", FlowNodeType.REPLY);
            savedContext[0].setCurrentNodeState(NodeExecutionState.builder()
                    .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                    .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                    .stayCount(0)
                    .build());
            return savedContext[0];
        }).when(flowContextManage).restoreContext(anyString(), any(CompiledFlowDefinition.class), any());
        when(llmService.classifyIntent(any())).thenReturn(
                cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse.builder()
                        .success(true)
                        .matchedTo("transfer")
                        .build());

        FlowExecuteResult firstResult = engine.executeProd(FlowExecuteCommand.builder()
                .flowCode(FLOW_CODE)
                .uid("test-user-001")
                .tenantCode("default")
                .sessionId("session-0011")
                .userInput("我要退订")
                .build());

        FlowExecuteResult secondResult = engine.executeProd(FlowExecuteCommand.builder()
                .flowCode(FLOW_CODE)
                .uid("test-user-001")
                .tenantCode("default")
                .flowInstanceId(firstResult.getInstanceId())
                .sessionId("session-0011")
                .userInput("确认")
                .build());

        Assert.assertTrue(firstResult.isWaitingInput());
        Assert.assertEquals(ASK_REPLY, firstResult.getReplyText());
        Assert.assertTrue(secondResult.isFinished());
        Assert.assertEquals(CONFIRMED_REPLY, secondResult.getReplyText());
    }

    /**
     * 验证续执行时会把上一轮对话历史传给分类意图的 LLM 请求。
     */
    @Test
    public void executeProdShouldSendPreviousConversationHistoryOnResume() {
        CompiledFlowDefinition definition = compile(FLOW_VERSION_ID, RESUME_FLOW_JSON);
        when(flowDefinitionCache.loadByFlowCode(FLOW_CODE, "test-user-001")).thenReturn(definition);
        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), anyString(), any(CompiledNode.class)))
                .thenAnswer(invocation -> "NI-" + ((CompiledNode) invocation.getArgument(2)).getId());
        injectEngine(buildRegistry());

        final FlowExecutionContext[] savedContext = new FlowExecutionContext[1];
        Mockito.doAnswer(invocation -> {
            savedContext[0] = invocation.getArgument(0);
            return null;
        }).when(flowContextManage).createContext(any(FlowExecutionContext.class), any());
        Mockito.doAnswer(invocation -> {
            FlowExecutionContext restoredContext = FlowExecutionContext.builder()
                    .definition(definition)
                    .instanceId(savedContext[0].getInstanceId())
                    .sessionId(savedContext[0].getSessionId())
                    .flowCode(savedContext[0].getFlowCode())
                    .flowName(savedContext[0].getFlowName())
                    .flowVersion(savedContext[0].getFlowVersion())
                    .uid(savedContext[0].getUid())
                    .instanceType(savedContext[0].getInstanceType())
                    .tenantCode(savedContext[0].getTenantCode())
                    .startTime(savedContext[0].getStartTime())
                    .userInput("确认")
                    .conversationHistory(buildRestoredHistory(savedContext[0]))
                    .frameStack(savedContext[0].getFrameStack())
                    .build();
            restoredContext.moveTo("ask", FlowNodeType.REPLY);
            restoredContext.setCurrentNodeState(NodeExecutionState.builder()
                    .nodeInstanceId("NI-ask")
                    .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                    .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                    .stayCount(0)
                    .build());
            return restoredContext;
        }).when(flowContextManage).restoreContext(anyString(), any(CompiledFlowDefinition.class), any());

        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);
        when(llmService.classifyIntent(any())).thenReturn(
                cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse.builder()
                        .success(true)
                        .matchedTo("transfer")
                        .build());

        FlowExecuteResult firstResult = engine.executeProd(FlowExecuteCommand.builder()
                .flowCode(FLOW_CODE)
                .uid("test-user-001")
                .tenantCode("default")
                .sessionId("session-0011")
                .userInput("我要退订")
                .build());

        FlowExecuteResult secondResult = engine.executeProd(FlowExecuteCommand.builder()
                .flowCode(FLOW_CODE)
                .uid("test-user-001")
                .tenantCode("default")
                .flowInstanceId(firstResult.getInstanceId())
                .sessionId("session-0011")
                .userInput("确认")
                .build());

        verify(llmService).classifyIntent(requestCaptor.capture());
        List<Map<String, String>> messages = requestCaptor.getValue().getMessages();

        assertNotNull(messages);
        assertFalse(messages.isEmpty());
        assertEquals("user", messages.get(0).get("role"));
        assertEquals("我要退订", messages.get(0).get("content"));
        assertEquals("assistant", messages.get(1).get("role"));
        assertEquals(ASK_REPLY, messages.get(1).get("content"));
        Assert.assertTrue(firstResult.isWaitingInput());
        Assert.assertTrue(secondResult.isFinished());
    }

    /**
     * 编译画布流程定义。
     *
     * @param flowVersionId 流程版本号
     * @param flowJson      流程 JSON
     * @return 编译后的流程定义
     */
    private CompiledFlowDefinition compile(Long flowVersionId, String flowJson) {
        CanvasFlowCompiler compiler = new CanvasFlowCompiler();
        ReflectionTestUtils.setField(compiler, "validator", new FlowCanvasJsonValidator());
        return compiler.compile(flowVersionId, JSON.parseObject(flowJson, CanvasFlowJson.class));
    }

    /**
     * 注入引擎依赖。
     *
     * @param registry 节点执行器注册表
     */
    private void injectEngine(FlowNodeExecutorRegistry registry) {
        ReflectionTestUtils.setField(engine, "flowDefinitionCache", flowDefinitionCache);
        ReflectionTestUtils.setField(engine, "executorRegistry", registry);
        ReflectionTestUtils.setField(engine, "flowContextManage", flowContextManage);
        ReflectionTestUtils.setField(engine, "edgeRouter", new EdgeRouter());
        ReflectionTestUtils.setField(engine, "flowNodeInstanceLogService", flowNodeInstanceLogService);
    }

    /**
     * 构建节点执行器注册表。
     *
     * @return 节点执行器注册表
     */
    private FlowNodeExecutorRegistry buildRegistry() {
        VariablePathResolver variablePathResolver = new VariablePathResolver();
        TemplateRenderer templateRenderer = new TemplateRenderer();
        ReflectionTestUtils.setField(templateRenderer, "variablePathResolver", variablePathResolver);

        ReplyNodeExecutor replyExecutor = injectLifecycle(new ReplyNodeExecutor());
        ReflectionTestUtils.setField(replyExecutor, "llmService", llmService);
        ReflectionTestUtils.setField(replyExecutor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(replyExecutor, "llmMessageBuilder", new LlmMessageBuilder());

        FlowNodeExecutorRegistry registry = new FlowNodeExecutorRegistry();
        ReflectionTestUtils.setField(registry, "executors", Arrays.<FlowNodeExecutor>asList(
                injectLifecycle(new StartNodeExecutor()),
                replyExecutor));
        registry.init();
        return registry;
    }

    /**
     * 注入节点生命周期记录服务。
     *
     * @param executor 节点执行器
     * @param <T>      节点执行器类型
     * @return 注入后的节点执行器
     */
    private <T extends AbstractFlowNodeExecutor> T injectLifecycle(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        return executor;
    }

    /**
     * 构造续执行恢复后的历史消息。
     *
     * @param savedContext 首轮等待输入时的上下文
     * @return 续执行可读取的历史消息
     */
    private ConversationHistory buildRestoredHistory(FlowExecutionContext savedContext) {
        ConversationHistory history = ConversationHistory.builder().build();
        history.addMessage(ConversationMessage.builder()
                .role(Constants.MESSAGE_SOURCE_USER)
                .content("我要退订")
                .build());
        if (savedContext != null && savedContext.getConversationHistory() != null
                && savedContext.getConversationHistory().getMessages() != null) {
            for (ConversationMessage message : savedContext.getConversationHistory().getMessages()) {
                history.addMessage(message);
            }
        }
        return history;
    }
}
