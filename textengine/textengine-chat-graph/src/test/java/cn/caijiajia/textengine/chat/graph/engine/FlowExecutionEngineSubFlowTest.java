package cn.caijiajia.textengine.chat.graph.engine;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.converter.FlowCanvasJsonValidator;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.CanvasFlowCompiler;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowContextManage;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowTestCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.FlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.FlowNodeExecutorRegistry;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.callapi.CallApiNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.fillslot.FillSlotNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.judgement.JudgementNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectHelper;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.returnnode.ReturnNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.start.StartNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.subflow.SubFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.transfer.TransferToHumanNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.router.EdgeRouter;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiServiceCache;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.log.service.FlowNodeInstanceLogService;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.EdgeJumpDetail;
import cn.caijiajia.textengine.common.log.detail.FlowLogDetail;
import cn.caijiajia.textengine.common.log.detail.LlmCallDetail;
import cn.caijiajia.textengine.common.log.detail.ServiceCallDetail;
import cn.caijiajia.textengine.common.log.detail.VarChangeDetail;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

/**
 * FlowExecutionEngine 子流程端到端测试。
 *
 * @author AI
 * @since 2026-05-15
 */
public class FlowExecutionEngineSubFlowTest {

    /** 主流程编码。 */
    private static final String MAIN_FLOW_CODE = "vasInvoice";

    /** 子流程编码。 */
    private static final String SUB_FLOW_CODE = "vasQueryOrder";

    /** 主流程版本号。 */
    private static final long MAIN_FLOW_VERSION_ID = 1L;

    /** 测试用户编号。 */
    private static final String UID = "U001";

    /** 主流程画布 JSON。 */
    private static final String MAIN_FLOW_JSON = "{\"startNodeId\":\"start\",\"schemaVersion\":\"1.0\","
            + "\"nodes\":[{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
            + "{\"name\":\"查询订单\",\"id\":\"queryOrderSub\",\"type\":\"subFlow\","
            + "\"config\":{\"subFlowCode\":\"vasQueryOrder\",\"inputsMapping\":[]}},"
            + "{\"name\":\"确认申请发票\",\"id\":\"confirmInvoice\",\"type\":\"reply\","
            + "\"config\":{\"type\":\"config\",\"reply\":\"您要申请的是{{slot.vasQueryOrder.selectedOrder.productDisplayName}}"
            + "（订单号{{slot.vasQueryOrder.selectedOrder.orderNo}}，金额{{slot.vasQueryOrder.selectedOrder.payAmountStr}}元）的发票，对吗？\"}},"
            + "{\"name\":\"感谢并结束\",\"id\":\"thanksEnd\",\"type\":\"reply\","
            + "\"config\":{\"type\":\"config\",\"reply\":\"感谢您对还呗的信赖！我们将继续努力，为您提供便捷、专业的金融服务！\"}},"
            + "{\"name\":\"转人工申请发票\",\"id\":\"transferToHuman\",\"type\":\"transferToHuman\","
            + "\"config\":{\"reason\":\"用户要求申请会员发票\",\"reply\":\"好的了解，帮您转接人工客服进一步处理。\","
            + "\"params\":[{\"name\":\"orderNo\",\"from\":\"slot.vasQueryOrder.selectedOrder.orderNo\"}]}}],"
            + "\"flowCode\":\"vasInvoice\",\"edges\":[{\"source\":\"start\",\"type\":\"direct\",\"target\":\"queryOrderSub\"},"
            + "{\"expression\":\"null\",\"source\":\"queryOrderSub\",\"label\":\"订单选定完成\",\"type\":\"condition\",\"target\":\"confirmInvoice\"},"
            + "{\"examples\":[],\"source\":\"confirmInvoice\",\"label\":\"用户确认申请发票\",\"type\":\"userSay\",\"target\":\"transferToHuman\"},"
            + "{\"examples\":[],\"source\":\"confirmInvoice\",\"label\":\"用户放弃\",\"type\":\"userSay\",\"target\":\"thanksEnd\"}]}";

    /** 子流程画布 JSON。 */
    private static final String SUB_FLOW_JSON = "{\"startNodeId\":\"sub-start\",\"schemaVersion\":\"1.0\","
            + "\"nodes\":[{\"name\":\"起始\",\"id\":\"sub-start\",\"type\":\"start\",\"config\":{\"inputs\":[]}},"
            + "{\"name\":\"用户是否登录\",\"id\":\"sub-check-login\",\"type\":\"judgement\",\"config\":{}},"
            + "{\"name\":\"提示用户去登录\",\"id\":\"sub-ask-login\",\"type\":\"reply\","
            + "\"config\":{\"maxStayCount\":3,\"type\":\"config\",\"reply\":\"您还没有登录哦，麻烦先登录一下还呗账户，我才能帮您查询\",\"prompt\":\"null\"}},"
            + "{\"name\":\"查询订单列表\",\"id\":\"sub-query-orders\",\"type\":\"callApi\","
            + "\"config\":{\"collectPrompt\":\"提取支付日期，转换为 yyyy-MM-dd 格式。\",\"service\":\"rVasOrderList\",\"maxStayCount\":3,\"alias\":\"null\","
            + "\"params\":[{\"name\":\"uid\",\"mode\":\"ref\",\"from\":\"vendorParam.uid\",\"value\":\"null\",\"defaultValue\":\"null\"},"
            + "{\"name\":\"payDate\",\"mode\":\"collect\",\"from\":\"null\",\"value\":\"null\",\"defaultValue\":\"null\"}],"
            + "\"exceptionHandling\":\"exitFlow\",\"exceptionReply\":\"麻烦到app查询\"}},"
            + "{\"name\":\"告知用户没有订单\",\"id\":\"sub-no-orders\",\"type\":\"reply\","
            + "\"config\":{\"maxStayCount\":3,\"type\":\"config\",\"reply\":\"暂时没有找到相关订单。请问您要重新查询吗？\",\"prompt\":\"null\"}},"
            + "{\"name\":\"结束本次查询\",\"id\":\"sub-no-orders-end\",\"type\":\"reply\","
            + "\"config\":{\"maxStayCount\":3,\"type\":\"config\",\"reply\":\"好的，后续您确认好支付日期后再来找我，我继续帮您查询。\",\"prompt\":\"null\"}},"
            + "{\"name\":\"确认唯一订单\",\"id\":\"sub-confirm-order-ask\",\"type\":\"reply\","
            + "\"config\":{\"maxStayCount\":3,\"type\":\"config\",\"reply\":\"为您查询到一笔订单：产品名称为{{seq.get(seq.get(svc.rVasOrderList.output, 0), 'productDisplayName')}}，支付金额为{{seq.get(seq.get(svc.rVasOrderList.output, 0), 'payAmountStr')}}元。请问这是您要找的订单吗？\\n\",\"prompt\":\"null\"}},"
            + "{\"name\":\"收集用户确认订单情况\",\"id\":\"sub-confirm-order\",\"type\":\"fillSlot\","
            + "\"config\":{\"collectPrompt\":\"订单数据来源{{svc.rVasOrderList.output}}。若用户确认，请将该订单完整写入 selectedOrder。\","
            + "\"slots\":[{\"name\":\"selectedOrder\",\"desc\":\"用户选定的订单对象\",\"type\":\"null\"}],\"maxStayCount\":3}},"
            + "{\"name\":\"展示多笔订单\",\"id\":\"sub-select-order-ask\",\"type\":\"reply\","
            + "\"config\":{\"maxStayCount\":3,\"type\":\"config\",\"reply\":\"为您查询到多笔订单：\\n1. {{seq.get(seq.get(svc.rVasOrderList.output, 0), 'productDisplayName')}}，支付金额{{seq.get(seq.get(svc.rVasOrderList.output, 0), 'payAmountStr')}}元\\n2. {{seq.get(seq.get(svc.rVasOrderList.output, 1), 'payAmountStr')}}元\\n请问您要找的是哪一笔？您也可以直接回复“都不是”。\\n\",\"prompt\":\"null\"}},"
            + "{\"name\":\"收集用户选择订单情况\",\"id\":\"sub-select-order\",\"type\":\"fillSlot\","
            + "\"config\":{\"collectPrompt\":\"订单数据来源{{svc.rVasOrderList.output}}。若用户明确选择，请将对应订单完整写入 selectedOrder。\\n\","
            + "\"slots\":[{\"name\":\"selectedOrder\",\"desc\":\"用户选定的订单对象\",\"type\":\"null\"}],\"maxStayCount\":2}},"
            + "{\"name\":\"订单选定完成\",\"id\":\"sub-done\",\"type\":\"return\","
            + "\"config\":{\"outputs\":[{\"name\":\"selectedOrder\",\"mode\":\"ref\",\"from\":\"slot.selectedOrder\",\"value\":\"null\"}]}}],"
            + "\"flowCode\":\"vasQueryOrder\",\"edges\":[{\"source\":\"sub-start\",\"label\":\"开始\",\"type\":\"direct\",\"target\":\"sub-check-login\"},"
            + "{\"expression\":\"vendorParam.isLoggedIn == 1\",\"isDefaultBranch\":\"false\",\"source\":\"sub-check-login\",\"label\":\"是\",\"type\":\"condition\",\"target\":\"sub-query-orders\"},"
            + "{\"expression\":\"null\",\"isDefaultBranch\":\"true\",\"source\":\"sub-check-login\",\"label\":\"否\",\"type\":\"condition\",\"target\":\"sub-ask-login\"},"
            + "{\"expression\":\"count(svc.rVasOrderList.output) == 0\",\"isDefaultBranch\":\"false\",\"source\":\"sub-query-orders\",\"label\":\"订单数量为0\",\"type\":\"condition\",\"target\":\"sub-no-orders\"},"
            + "{\"expression\":\"count(svc.rVasOrderList.output) == 1\",\"isDefaultBranch\":\"false\",\"source\":\"sub-query-orders\",\"label\":\"订单数量为1\",\"type\":\"condition\",\"target\":\"sub-confirm-order-ask\"},"
            + "{\"expression\":\"count(svc.rVasOrderList.output) >= 2\",\"isDefaultBranch\":\"false\",\"source\":\"sub-query-orders\",\"label\":\"订单数量>=2\",\"type\":\"condition\",\"target\":\"sub-select-order-ask\"},"
            + "{\"examples\":[\"是\",\"对\",\"重新查\",\"查其他日期\",\"我再确认一下日期\"],\"source\":\"sub-no-orders\",\"label\":\"用户要重新查单\",\"type\":\"userSay\",\"target\":\"sub-query-orders\"},"
            + "{\"examples\":[\"不是\",\"不用了\",\"算了\",\"先这样\"],\"source\":\"sub-no-orders\",\"label\":\"用户不再继续查询\",\"type\":\"userSay\",\"target\":\"sub-no-orders-end\"},"
            + "{\"examples\":[\"是\",\"对\",\"是这笔\",\"没错\",\"就是这个\"],\"source\":\"sub-confirm-order-ask\",\"label\":\"用户确认该订单\",\"type\":\"userSay\",\"target\":\"sub-confirm-order\"},"
            + "{\"examples\":[\"不是\",\"不对\",\"不是这笔\",\"不是这个订单\",\"查的不是这个\"],\"source\":\"sub-confirm-order-ask\",\"label\":\"用户否认该订单\",\"type\":\"userSay\",\"target\":\"sub-query-orders\"},"
            + "{\"expression\":\"null\",\"isDefaultBranch\":\"true\",\"source\":\"sub-confirm-order\",\"label\":\"信息收集完成\",\"type\":\"condition\",\"target\":\"sub-done\"},"
            + "{\"examples\":[\"第一笔\",\"第二笔\",\"年卡会员\",\"省钱卡\",\"220元那笔\"],\"source\":\"sub-select-order-ask\",\"label\":\"用户开始选择订单\",\"type\":\"userSay\",\"target\":\"sub-select-order\"},"
            + "{\"examples\":[\"都不是\",\"不是\",\"没有我要的\",\"这些都不对\",\"不是这几笔\"],\"source\":\"sub-select-order-ask\",\"label\":\"用户否认全部订单\",\"type\":\"userSay\",\"target\":\"sub-query-orders\"},"
            + "{\"expression\":\"null\",\"isDefaultBranch\":\"true\",\"source\":\"sub-select-order\",\"label\":\"信息收集完成\",\"type\":\"condition\",\"target\":\"sub-done\"}]}";

    /** 流程定义缓存。 */
    private FlowDefinitionCache flowDefinitionCache;

    /** 流程执行引擎。 */
    private FlowExecutionEngine engine;

    /** API 服务调用器。 */
    private ApiServiceCaller apiServiceCaller;

    /** LLM 服务。 */
    private LlmService llmService;

    /** 流程上下文管理器。 */
    private FlowContextManage flowContextManage;

    /** 节点实例记录服务。 */
    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    /** 节点日志服务。 */
    private FlowNodeInstanceLogService flowNodeInstanceLogService;

    /** 捕获到的日志事件。 */
    private List<FlowLogEvent> capturedLogs;

    /**
     * 初始化测试对象。
     */
    @Before
    public void setUp() {
        flowDefinitionCache = Mockito.mock(FlowDefinitionCache.class);
        apiServiceCaller = Mockito.mock(ApiServiceCaller.class);
        llmService = Mockito.mock(LlmService.class);
        flowContextManage = Mockito.mock(FlowContextManage.class);
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        flowNodeInstanceLogService = Mockito.mock(FlowNodeInstanceLogService.class);
        capturedLogs = new ArrayList<FlowLogEvent>();
        doAnswer(invocation -> {
            capturedLogs.add((FlowLogEvent) invocation.getArgument(0));
            return null;
        }).when(flowNodeInstanceLogService).submit(any(FlowLogEvent.class));
        doAnswer(invocation -> {
            capturedLogs.addAll((List<FlowLogEvent>) invocation.getArgument(0));
            return null;
        }).when(flowNodeInstanceLogService).submit(any(List.class));
        engine = new FlowExecutionEngine();
    }

    /**
     * 验证完整父子流程能从父流程进入子流程，子流程返回后继续执行父流程确认发票节点。
     */
    @Test
    public void executeTestShouldContinueParentFlowAfterSubFlowReturn() {
        CompiledFlowDefinition mainDefinition = compile(MAIN_FLOW_VERSION_ID, MAIN_FLOW_JSON);
        CompiledFlowDefinition subDefinition = compile(2L, SUB_FLOW_JSON);
        when(flowDefinitionCache.loadByFlowVersionId(MAIN_FLOW_CODE, MAIN_FLOW_VERSION_ID))
                .thenReturn(mainDefinition);
        when(flowDefinitionCache.loadByFlowCode(eq(SUB_FLOW_CODE), any())).thenReturn(subDefinition);
        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), anyString(), any(CompiledNode.class)))
                .thenAnswer(invocation -> "NI-" + ((CompiledNode) invocation.getArgument(2)).getId());
        when(apiServiceCaller.call(eq("rVasOrderList"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true).responseBody(Collections.singletonList(order())).build());
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(Collections.singletonMap("payDate", "2026-05-15")).build(),
                LlmResponse.builder().success(true).extracted(Collections.singletonMap("selectedOrder", order())).build());
        when(llmService.classifyIntent(any()))
                .thenReturn(LlmResponse.builder().success(true).matchedTo("sub-confirm-order").build());

        injectEngine(buildRegistry());

        FlowExecuteResult result = engine.executeTest(FlowTestCommand.builder()
                .flowCode(MAIN_FLOW_CODE)
                .flowVersionId(MAIN_FLOW_VERSION_ID)
                .tenantCode("T001")
                .sessionId("S001")
                .userInput("2026年5月15日支付的会员订单")
                .vendorParams(vendorParams())
                .build());

        Assert.assertFalse(result.isFinished());
        Assert.assertTrue(result.isWaitingInput());
        Assert.assertEquals("您要申请的是省钱卡（订单号ORDER001，金额220.00元）的发票，对吗？",
                result.getReplyText());
        assertSubFlowLogFields(capturedLogs);
    }

    /**
     * 验证完整父子流程能覆盖所有日志类型中的主链路类型，并最终按转人工结束。
     */
    @Test
    public void executeTestShouldRecordPrdLogFieldsUntilTransferToHuman() {
        CompiledFlowDefinition mainDefinition = compile(MAIN_FLOW_VERSION_ID, MAIN_FLOW_JSON);
        CompiledFlowDefinition subDefinition = compile(2L, SUB_FLOW_JSON);
        when(flowDefinitionCache.loadByFlowVersionId(MAIN_FLOW_CODE, MAIN_FLOW_VERSION_ID))
                .thenReturn(mainDefinition);
        when(flowDefinitionCache.loadByFlowCode(eq(SUB_FLOW_CODE), any())).thenReturn(subDefinition);
        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), anyString(), any(CompiledNode.class)))
                .thenAnswer(invocation -> "NI-" + ((CompiledNode) invocation.getArgument(2)).getId());
        when(apiServiceCaller.call(eq("rVasOrderList"), any(), any(), any(), any())).thenReturn(
                ApiCallResponse.builder().success(true).responseBody(Collections.singletonList(order())).build());
        when(llmService.extractParams(any())).thenReturn(
                LlmResponse.builder().success(true).extracted(Collections.singletonMap("payDate", "2026-05-15")).build(),
                LlmResponse.builder().success(true).extracted(Collections.singletonMap("selectedOrder", order())).build());
        when(llmService.classifyIntent(any()))
                .thenReturn(LlmResponse.builder().success(true).matchedTo("sub-confirm-order").build());

        injectEngine(buildRegistry(true));

        FlowExecuteResult result = engine.executeTest(FlowTestCommand.builder()
                .flowCode(MAIN_FLOW_CODE)
                .flowVersionId(MAIN_FLOW_VERSION_ID)
                .tenantCode("T001")
                .sessionId("S001")
                .userInput("2026年5月15日支付的会员订单")
                .vendorParams(vendorParams())
                .build());

        Assert.assertTrue(result.isFinished());
        Assert.assertFalse(result.isWaitingInput());
        Assert.assertEquals("好的了解，帮您转接人工客服进一步处理。", result.getReplyText());
        assertAllMainScenarioLogTypes(capturedLogs);
        assertSubFlowLogFields(capturedLogs);
        assertExternalCallFields(capturedLogs);
        assertTransferOrdering(capturedLogs);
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
        CompiledFlowDefinition definition = compiler.compile(flowVersionId, JSON.parseObject(flowJson, CanvasFlowJson.class));
        definition.setVersion(1);
        if (MAIN_FLOW_CODE.equals(definition.getFlowCode())) {
            definition.setFlowName("发票申请");
        } else if (SUB_FLOW_CODE.equals(definition.getFlowCode())) {
            definition.setFlowName("查询增值订单");
        }
        return definition;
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
     * 构建真实执行器注册表。
     *
     * @return 执行器注册表
     */
    private FlowNodeExecutorRegistry buildRegistry() {
        return buildRegistry(false);
    }

    /**
     * 构建真实执行器注册表。
     *
     * @param autoConfirmInvoice 是否自动确认主流程发票确认节点
     * @return 执行器注册表
     */
    private FlowNodeExecutorRegistry buildRegistry(boolean autoConfirmInvoice) {
        VariablePathResolver variablePathResolver = new VariablePathResolver();
        TemplateRenderer templateRenderer = new TemplateRenderer();
        ReflectionTestUtils.setField(templateRenderer, "variablePathResolver", variablePathResolver);

        ParamCollectHelper paramCollectHelper = new ParamCollectHelper();
        ReflectionTestUtils.setField(paramCollectHelper, "llmService", llmService);
        ReflectionTestUtils.setField(paramCollectHelper, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(paramCollectHelper, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(paramCollectHelper, "llmMessageBuilder", Mockito.mock(LlmMessageBuilder.class));

        CallApiNodeExecutor callApiExecutor = injectLifecycle(new CallApiNodeExecutor());
        ReflectionTestUtils.setField(callApiExecutor, "paramCollectHelper", paramCollectHelper);
        ReflectionTestUtils.setField(callApiExecutor, "apiServiceCaller", apiServiceCaller);
        ReflectionTestUtils.setField(callApiExecutor, "apiServiceCache", Mockito.mock(ApiServiceCache.class));
        ReflectionTestUtils.setField(callApiExecutor, "variablePathResolver", variablePathResolver);
        ReflectionTestUtils.setField(callApiExecutor, "templateRenderer", templateRenderer);

        FillSlotNodeExecutor fillSlotExecutor = injectLifecycle(new FillSlotNodeExecutor());
        ReflectionTestUtils.setField(fillSlotExecutor, "paramCollectHelper", paramCollectHelper);

        ReplyNodeExecutor replyExecutor = injectLifecycle(new AutoConfirmReplyNodeExecutor(autoConfirmInvoice));
        ReflectionTestUtils.setField(replyExecutor, "llmService", llmService);
        ReflectionTestUtils.setField(replyExecutor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(replyExecutor, "llmMessageBuilder", Mockito.mock(LlmMessageBuilder.class));

        SubFlowNodeExecutor subFlowExecutor = injectLifecycle(new SubFlowNodeExecutor());
        ReflectionTestUtils.setField(subFlowExecutor, "flowDefinitionCache", flowDefinitionCache);
        ReflectionTestUtils.setField(subFlowExecutor, "variablePathResolver", variablePathResolver);

        ReturnNodeExecutor returnExecutor = injectLifecycle(new ReturnNodeExecutor());
        ReflectionTestUtils.setField(returnExecutor, "variablePathResolver", variablePathResolver);

        TransferToHumanNodeExecutor transferExecutor = injectLifecycle(new TransferToHumanNodeExecutor());
        ReflectionTestUtils.setField(transferExecutor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(transferExecutor, "variablePathResolver", variablePathResolver);

        FlowNodeExecutorRegistry registry = new FlowNodeExecutorRegistry();
        ReflectionTestUtils.setField(registry, "executors", Arrays.<FlowNodeExecutor>asList(
                injectLifecycle(new StartNodeExecutor()),
                injectLifecycle(new JudgementNodeExecutor()),
                callApiExecutor,
                fillSlotExecutor,
                replyExecutor,
                subFlowExecutor,
                returnExecutor,
                transferExecutor));
        registry.init();
        return registry;
    }

    /**
     * 断言主场景覆盖的日志类型。
     *
     * @param logs 日志列表
     */
    private void assertAllMainScenarioLogTypes(List<FlowLogEvent> logs) {
        EnumSet<DebugLogType> types = EnumSet.noneOf(DebugLogType.class);
        for (FlowLogEvent log : logs) {
            types.add(log.getLogType());
            assertCommonFields(log);
        }
        Assert.assertTrue(types.contains(DebugLogType.VENDOR_PARAM));
        Assert.assertTrue(types.contains(DebugLogType.USER_INPUT));
        Assert.assertTrue(types.contains(DebugLogType.START_INPUT));
        Assert.assertTrue(types.contains(DebugLogType.VAR_CHANGE));
        Assert.assertTrue(types.contains(DebugLogType.EDGE_JUMP));
        Assert.assertTrue(types.contains(DebugLogType.SUB_FLOW_ENTER));
        Assert.assertTrue(types.contains(DebugLogType.CONDITION_EVAL));
        Assert.assertTrue(types.contains(DebugLogType.LLM_CALL));
        Assert.assertTrue(types.contains(DebugLogType.SERVICE_CALL));
        Assert.assertTrue(types.contains(DebugLogType.INTENT_MATCH));
        Assert.assertTrue(types.contains(DebugLogType.SUB_FLOW_RETURN));
        Assert.assertTrue(types.contains(DebugLogType.BOT_REPLY));
        Assert.assertTrue(types.contains(DebugLogType.TRANSFER_TO_HUMAN));
        Assert.assertTrue(types.contains(DebugLogType.SESSION_CLOSE));
    }

    /**
     * 断言日志公共字段。
     *
     * @param log 日志事件
     */
    private void assertCommonFields(FlowLogEvent log) {
        Assert.assertNotNull(log.getLogType());
        Assert.assertNotNull(log.getTitle());
        Assert.assertNotNull(log.getNodeCode());
        Assert.assertNotNull(log.getNodeName());
        Assert.assertNotNull(log.getNodeType());
        Assert.assertFalse(log.getNodeType().contains("callApi"));
        Assert.assertFalse(log.getNodeType().contains("subFlow"));
        Assert.assertNotNull(log.getFlowCode());
        Assert.assertNotNull("flowName is null for " + log.getLogType() + ":" + log.getNodeCode(), log.getFlowName());
        Assert.assertNotNull(log.getFlowVersion());
        Assert.assertNotNull(log.getRunMode());
        Assert.assertNotNull(log.getDurationMs());
        if (log.getLogDetail() != null) {
            FlowLogDetail detail = log.getLogDetail();
            Assert.assertNull(detail.getType());
        }
    }

    /**
     * 断言子流程内部日志归属子流程。
     *
     * @param logs 日志列表
     */
    private void assertSubFlowLogFields(List<FlowLogEvent> logs) {
        FlowLogEvent serviceLog = findFirst(logs, DebugLogType.SERVICE_CALL, "sub-query-orders");
        Assert.assertEquals(SUB_FLOW_CODE, serviceLog.getFlowCode());
        Assert.assertEquals("vasQueryOrder", serviceLog.getFlowCode());
        Assert.assertEquals("1", serviceLog.getFlowVersion());
        FlowLogEvent returnLog = findFirst(logs, DebugLogType.SUB_FLOW_RETURN, "sub-done");
        Assert.assertEquals(SUB_FLOW_CODE, returnLog.getFlowCode());
        FlowLogEvent mainEdge = findFirst(logs, DebugLogType.EDGE_JUMP, "queryOrderSub");
        Assert.assertEquals("订单选定完成 -> 确认申请发票", mainEdge.getTitle());
    }

    /**
     * 断言外部调用与变量变更字段。
     *
     * @param logs 日志列表
     */
    private void assertExternalCallFields(List<FlowLogEvent> logs) {
        FlowLogEvent llmLog = firstOf(logs, DebugLogType.LLM_CALL);
        Assert.assertEquals("成功", llmLog.getTitle());
        LlmCallDetail llmDetail = (LlmCallDetail) llmLog.getLogDetail();
        Assert.assertEquals(Integer.valueOf(1), llmDetail.getAttempt());
        Assert.assertEquals(Integer.valueOf(1), llmDetail.getMaxAttempts());

        FlowLogEvent serviceLog = firstOf(logs, DebugLogType.SERVICE_CALL);
        Assert.assertTrue(serviceLog.getTitle().startsWith("成功 · rVasOrderList"));
        Assert.assertTrue(serviceLog.getDurationMs() > 0);
        ServiceCallDetail serviceDetail = (ServiceCallDetail) serviceLog.getLogDetail();
        Assert.assertEquals(Integer.valueOf(1), serviceDetail.getAttempt());
        Assert.assertEquals(Integer.valueOf(1), serviceDetail.getMaxAttempts());

        FlowLogEvent inputVar = findVarChange(logs, "svc", "rVasOrderList.input");
        FlowLogEvent outputVar = findVarChange(logs, "svc", "rVasOrderList.output");
        Assert.assertEquals("svc.rVasOrderList.input", inputVar.getTitle());
        Assert.assertEquals("svc.rVasOrderList.output", outputVar.getTitle());

        FlowLogEvent directEdge = findFirst(logs, DebugLogType.EDGE_JUMP, "start");
        Assert.assertEquals("直连 -> 查询订单", directEdge.getTitle());
        EdgeJumpDetail detail = (EdgeJumpDetail) directEdge.getLogDetail();
        Assert.assertEquals("direct", detail.getEdgeType());

        FlowLogEvent intentLog = firstOf(logs, DebugLogType.INTENT_MATCH);
        Assert.assertTrue(intentLog.getTitle().contains("->"));
    }

    /**
     * 断言转人工事件顺序在机器人回复之后。
     *
     * @param logs 日志列表
     */
    private void assertTransferOrdering(List<FlowLogEvent> logs) {
        int botReplyIndex = lastIndexOf(logs, DebugLogType.BOT_REPLY);
        int transferIndex = lastIndexOf(logs, DebugLogType.TRANSFER_TO_HUMAN);
        int sessionCloseIndex = lastIndexOf(logs, DebugLogType.SESSION_CLOSE);
        Assert.assertTrue(botReplyIndex >= 0);
        Assert.assertTrue(transferIndex > botReplyIndex);
        Assert.assertTrue(sessionCloseIndex > transferIndex);
        Assert.assertEquals("用户要求申请会员发票", logs.get(transferIndex).getTitle());
        Assert.assertEquals("转人工", logs.get(sessionCloseIndex).getTitle());
    }

    /**
     * 查找首个指定类型日志。
     *
     * @param logs 日志列表
     * @param type 日志类型
     * @return 日志事件
     */
    private FlowLogEvent firstOf(List<FlowLogEvent> logs, DebugLogType type) {
        for (FlowLogEvent log : logs) {
            if (type.equals(log.getLogType())) {
                return log;
            }
        }
        Assert.fail("未找到日志类型: " + type);
        return null;
    }

    /**
     * 查找指定类型与节点的首个日志。
     *
     * @param logs 日志列表
     * @param type 日志类型
     * @param nodeCode 节点编码
     * @return 日志事件
     */
    private FlowLogEvent findFirst(List<FlowLogEvent> logs, DebugLogType type, String nodeCode) {
        for (FlowLogEvent log : logs) {
            if (type.equals(log.getLogType()) && nodeCode.equals(log.getNodeCode())) {
                return log;
            }
        }
        Assert.fail("未找到日志: " + type + ", nodeCode=" + nodeCode);
        return null;
    }

    /**
     * 查找变量变更日志。
     *
     * @param logs 日志列表
     * @param scopePath 作用域路径
     * @param varPath 变量路径
     * @return 变量变更日志
     */
    private FlowLogEvent findVarChange(List<FlowLogEvent> logs, String scopePath, String varPath) {
        for (FlowLogEvent log : logs) {
            if (!DebugLogType.VAR_CHANGE.equals(log.getLogType())) {
                continue;
            }
            VarChangeDetail detail = (VarChangeDetail) log.getLogDetail();
            if (scopePath.equals(detail.getScopePath()) && varPath.equals(detail.getVarPath())) {
                return log;
            }
        }
        Assert.fail("未找到变量变更日志: " + scopePath + "." + varPath);
        return null;
    }

    /**
     * 查找指定类型最后一次出现的位置。
     *
     * @param logs 日志列表
     * @param type 日志类型
     * @return 位置索引
     */
    private int lastIndexOf(List<FlowLogEvent> logs, DebugLogType type) {
        for (int index = logs.size() - 1; index >= 0; index--) {
            if (type.equals(logs.get(index).getLogType())) {
                return index;
            }
        }
        return -1;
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
     * 构造厂商参数。
     *
     * @return 厂商参数
     */
    private Map<String, Object> vendorParams() {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("uid", UID);
        params.put("isLoggedIn", 1);
        return params;
    }

    /**
     * 构造订单数据。
     *
     * @return 订单数据
     */
    private Map<String, Object> order() {
        Map<String, Object> order = new HashMap<String, Object>();
        order.put("productDisplayName", "省钱卡");
        order.put("orderNo", "ORDER001");
        order.put("payAmountStr", "220.00");
        return order;
    }

    /**
     * 测试专用回复节点执行器，自动确认子流程中的订单确认追问。
     *
     * @author AI
     * @since 2026-05-15
     */
    private static class AutoConfirmReplyNodeExecutor extends ReplyNodeExecutor {

        /** 子流程确认订单追问节点编号。 */
        private static final String SUB_CONFIRM_ORDER_ASK_NODE = "sub-confirm-order-ask";

        /** 子流程确认订单收集节点编号。 */
        private static final String SUB_CONFIRM_ORDER_NODE = "sub-confirm-order";

        /** 主流程发票确认节点编号。 */
        private static final String CONFIRM_INVOICE_NODE = "confirmInvoice";

        /** 转人工节点编号。 */
        private static final String TRANSFER_TO_HUMAN_NODE = "transferToHuman";

        /** 是否自动确认主流程发票确认。 */
        private final boolean autoConfirmInvoice;

        /**
         * 构造测试专用回复执行器。
         *
         * @param autoConfirmInvoice 是否自动确认主流程发票确认节点
         */
        private AutoConfirmReplyNodeExecutor(boolean autoConfirmInvoice) {
            this.autoConfirmInvoice = autoConfirmInvoice;
        }

        /**
         * 执行回复节点，子流程中间确认节点自动命中确认分支。
         *
         * @param context 执行上下文
         * @param node    编译后的节点
         * @return 节点执行结果
         */
        @Override
        protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
            if (autoConfirmInvoice && CONFIRM_INVOICE_NODE.equals(node.getId())) {
                NodeExecutionState state = NodeExecutionState.builder()
                        .nodeStatus(FlowNodeStatus.COMPLETED)
                        .edgeTakenTo(TRANSFER_TO_HUMAN_NODE)
                        .build();
                context.setCurrentNodeState(state);
                return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), renderInvoiceReply(context));
            }
            if (!SUB_CONFIRM_ORDER_ASK_NODE.equals(node.getId())) {
                return super.doExecute(context, node);
            }
            NodeExecutionState state = NodeExecutionState.builder()
                    .nodeStatus(FlowNodeStatus.COMPLETED)
                    .edgeTakenTo(SUB_CONFIRM_ORDER_NODE)
                    .build();
            context.setCurrentNodeState(state);
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        /**
         * 渲染主流程确认回复。
         *
         * @param context 执行上下文
         * @return 回复文案
         */
        private String renderInvoiceReply(FlowExecutionContext context) {
            Object value = context.getVariableContext().getSlotVariable("vasQueryOrder.selectedOrder");
            Map selectedOrder = value instanceof Map ? (Map) value : null;
            if (selectedOrder == null) {
                return "";
            }
            return "您要申请的是" + selectedOrder.get("productDisplayName")
                    + "（订单号" + selectedOrder.get("orderNo")
                    + "，金额" + selectedOrder.get("payAmountStr") + "元）的发票，对吗？";
        }
    }
}
