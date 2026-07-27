package cn.caijiajia.textengine.chat.graph.engine;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowContextManage;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.chat.graph.log.service.FlowNodeInstanceLogService;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.BotReplyDetail;
import cn.caijiajia.textengine.common.log.detail.UserInputDetail;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 流程执行引擎日志上下文单元测试。
 *
 * @author AI
 * @since 2026-05-15
 */
public class FlowExecutionEngineLogContextTest {

    /**
     * 验证提交节点日志时补齐租户、流程实例与本次节点实例上下文。
     *
     * @throws Exception 反射调用私有方法失败时抛出
     */
    @Test
    public void submitExecutionLogsShouldFillRequiredLogContext() throws Exception {
        FlowNodeInstanceLogService logService = Mockito.mock(FlowNodeInstanceLogService.class);
        FlowExecutionEngine engine = new FlowExecutionEngine();
        ReflectionTestUtils.setField(engine, "flowNodeInstanceLogService", logService);
        ReflectionTestUtils.setField(engine, "flowContextManage", Mockito.mock(FlowContextManage.class));

        FlowLogEvent logEvent = FlowLogEvent.builder()
                .nodeInstanceId("OLD-NI")
                .seqNo(1)
                .logType(DebugLogType.LLM_CALL)
                .title("LLM")
                .durationMs(12)
                .build();
        NodeExecuteResult nodeResult = NodeExecuteResult.builder()
                .nodeId("reply")
                .nodeType(FlowNodeType.REPLY)
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .nodeInstanceId("NI-REPLY")
                .build();
        nodeResult.getExecutionLogs().add(logEvent);

        invokeSubmitExecutionLogs(engine, context(), nodeResult);

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logService).submit(captor.capture());
        FlowLogEvent capturedEvent = (FlowLogEvent) captor.getValue().get(0);
        Assert.assertEquals("T001", capturedEvent.getTenantCode());
        Assert.assertEquals("FI001", capturedEvent.getInstanceId());
        Assert.assertEquals("NI-REPLY", capturedEvent.getNodeInstanceId());
        Assert.assertEquals(Integer.valueOf(1), capturedEvent.getSeqNo());
    }

    /**
     * 验证日志序号按实例全局递增，覆盖节点内局部序号。
     *
     * @throws Exception 反射调用私有方法失败时抛出
     */
    @Test
    public void submitExecutionLogsShouldAssignGlobalSeqNo() throws Exception {
        FlowNodeInstanceLogService logService = Mockito.mock(FlowNodeInstanceLogService.class);
        FlowExecutionEngine engine = new FlowExecutionEngine();
        ReflectionTestUtils.setField(engine, "flowNodeInstanceLogService", logService);
        ReflectionTestUtils.setField(engine, "flowContextManage", Mockito.mock(FlowContextManage.class));

        FlowExecutionContext context = context();
        invokeSubmitExecutionLogs(engine, context, nodeResult("NI-001", 7));
        invokeSubmitExecutionLogs(engine, context, nodeResult("NI-002", 1));

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logService, Mockito.times(2)).submit(captor.capture());
        FlowLogEvent firstEvent = (FlowLogEvent) captor.getAllValues().get(0).get(0);
        FlowLogEvent secondEvent = (FlowLogEvent) captor.getAllValues().get(1).get(0);
        Assert.assertEquals(Integer.valueOf(1), firstEvent.getSeqNo());
        Assert.assertEquals(Integer.valueOf(2), secondEvent.getSeqNo());
        Assert.assertEquals(Integer.valueOf(2), context.getLogSeqNo());
    }

    /**
     * 验证恢复后的上下文继续从已有日志序号递增。
     *
     * @throws Exception 反射调用私有方法失败时抛出
     */
    @Test
    public void submitExecutionLogsShouldContinueFromContextSeqNo() throws Exception {
        FlowNodeInstanceLogService logService = Mockito.mock(FlowNodeInstanceLogService.class);
        FlowExecutionEngine engine = new FlowExecutionEngine();
        ReflectionTestUtils.setField(engine, "flowNodeInstanceLogService", logService);
        ReflectionTestUtils.setField(engine, "flowContextManage", Mockito.mock(FlowContextManage.class));

        invokeSubmitExecutionLogs(engine, context(8), nodeResult("NI-009", 1));

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logService).submit(captor.capture());
        FlowLogEvent capturedEvent = (FlowLogEvent) captor.getValue().get(0);
        Assert.assertEquals(Integer.valueOf(9), capturedEvent.getSeqNo());
    }

    /**
     * 验证用户输入日志携带真实输入文本。
     *
     * @throws Exception 反射调用私有方法失败时抛出
     */
    @Test
    public void buildUserInputLogShouldContainInputText() throws Exception {
        FlowExecutionEngine engine = new FlowExecutionEngine();

        FlowLogEvent event = invokeBuildSingleLog(engine, "buildUserInputLog", "我要退款");

        Assert.assertEquals("我要退款", event.getTitle());
        UserInputDetail detail = (UserInputDetail) event.getLogDetail();
        Assert.assertEquals("我要退款", detail.getUserInput());
    }

    /**
     * 验证机器人回复日志携带真实回复文本。
     *
     * @throws Exception 反射调用私有方法失败时抛出
     */
    @Test
    public void buildBotReplyLogShouldContainReplyText() throws Exception {
        FlowExecutionEngine engine = new FlowExecutionEngine();

        FlowLogEvent event = invokeBuildSingleLog(engine, "buildBotReplyLog", "请提供订单号");

        Assert.assertEquals("请提供订单号", event.getTitle());
        BotReplyDetail detail = (BotReplyDetail) event.getLogDetail();
        Assert.assertEquals("请提供订单号", detail.getBotReply());
    }

    /**
     * 反射调用日志提交方法。
     *
     * @param engine     流程执行引擎
     * @param context    流程执行上下文
     * @param nodeResult 节点执行结果
     * @throws NoSuchMethodException     方法不存在时抛出
     * @throws IllegalAccessException    方法不可访问时抛出
     * @throws InvocationTargetException 方法调用失败时抛出
     */
    private void invokeSubmitExecutionLogs(FlowExecutionEngine engine,
                                           FlowExecutionContext context,
                                           NodeExecuteResult nodeResult)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method method = FlowExecutionEngine.class.getDeclaredMethod(
                "submitExecutionLogs", FlowExecutionContext.class, NodeExecuteResult.class);
        method.setAccessible(true);
        method.invoke(engine, context, nodeResult);
    }

    /**
     * 反射构建单条文本日志。
     *
     * @param engine 流程执行引擎
     * @param methodName 方法名
     * @param text 文本内容
     * @return 日志事件
     * @throws NoSuchMethodException 方法不存在时抛出
     * @throws IllegalAccessException 方法不可访问时抛出
     * @throws InvocationTargetException 方法调用失败时抛出
     */
    private FlowLogEvent invokeBuildSingleLog(FlowExecutionEngine engine, String methodName, String text)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method method = FlowExecutionEngine.class.getDeclaredMethod(
                methodName, FlowExecutionContext.class, String.class);
        method.setAccessible(true);
        return (FlowLogEvent) method.invoke(engine, context(), text);
    }

    /**
     * 构建带一条执行日志的节点结果。
     *
     * @param nodeInstanceId 节点实例ID
     * @param seqNo 原始日志序号
     * @return 节点执行结果
     */
    private NodeExecuteResult nodeResult(String nodeInstanceId, int seqNo) {
        FlowLogEvent logEvent = FlowLogEvent.builder()
                .seqNo(seqNo)
                .logType(DebugLogType.LLM_CALL)
                .title("LLM")
                .durationMs(12)
                .build();
        NodeExecuteResult nodeResult = NodeExecuteResult.builder()
                .nodeId("reply")
                .nodeType(FlowNodeType.REPLY)
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .nodeInstanceId(nodeInstanceId)
                .build();
        nodeResult.getExecutionLogs().add(logEvent);
        return nodeResult;
    }

    /**
     * 构建流程执行上下文。
     *
     * @return 流程执行上下文
     */
    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001")
                .tenantCode("T001")
                .build();
    }

    /**
     * 构建带日志序号的流程执行上下文。
     *
     * @param logSeqNo 当前日志序号
     * @return 流程执行上下文
     */
    private FlowExecutionContext context(Integer logSeqNo) {
        return FlowExecutionContext.builder()
                .instanceId("FI001")
                .tenantCode("T001")
                .logSeqNo(logSeqNo)
                .build();
    }
}
