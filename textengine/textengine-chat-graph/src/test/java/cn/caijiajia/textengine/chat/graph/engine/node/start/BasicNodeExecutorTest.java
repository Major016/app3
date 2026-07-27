package cn.caijiajia.textengine.chat.graph.engine.node.start;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyType;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.returnnode.ReturnNodeExecutor;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 基础节点执行器单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class BasicNodeExecutorTest {

    /** 节点实例记录服务 Mock */
    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    /**
     * 初始化节点实例记录服务 Mock。
     */
    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        when(nodeInstanceRecordService.enterNode(Mockito.any(FlowExecutionContext.class), eq("FI001"),
                Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证开始节点执行后完成并记录生命周期。
     */
    @Test
    public void startNodeShouldCompleteAndRecordLifecycle() {
        StartNodeExecutor executor = inject(new StartNodeExecutor());
        CompiledNode node = node("start", FlowNodeType.START, null);

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals("start", result.getNodeId());
        assertEquals(FlowNodeType.START, result.getNodeType());
        assertEquals("NI001", result.getNodeInstanceId());
        assertFalse(result.getFinished());
        verify(nodeInstanceRecordService).exitNode(Mockito.any(FlowExecutionContext.class),
                eq("NI001"), eq(FlowNodeStatus.COMPLETED.getCode()), anyInt());
    }

    /**
     * 验证开始节点只记录起始入参，不重复记录会话级随路参数。
     */
    @Test
    public void startNodeShouldNotRecordVendorParamAgain() {
        StartNodeExecutor executor = inject(new StartNodeExecutor());
        CompiledNode node = node("start", FlowNodeType.START, null);
        FlowExecutionContext context = context();
        context.setUserInput("用户入口输入");

        NodeExecuteResult result = executor.execute(context, node);

        assertEquals(2, result.getExecutionLogs().size());
        assertEquals(DebugLogType.START_INPUT, result.getExecutionLogs().get(0).getLogType());
        assertEquals(DebugLogType.VAR_CHANGE, result.getExecutionLogs().get(1).getLogType());
        assertTrue(result.getExecutionLogs().stream()
                .noneMatch(log -> DebugLogType.VENDOR_PARAM.equals(log.getLogType())));
    }

    /**
     * 验证回复节点从强类型配置中提取回复文本。
     */
    @Test
    public void replyNodeShouldReturnReplyTextFromTypedConfig() {
        ReplyNodeExecutor executor = new ReplyNodeExecutor();
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        // mock了但是CONFIG路径不使用LLM，所以可以为任意mock
        TemplateRenderer mockTemplateRenderer = Mockito.mock(TemplateRenderer.class);
        Mockito.when(mockTemplateRenderer.render(Mockito.anyString(), Mockito.any()))
                .thenReturn("您好，请问有什么可以帮您？");
        ReflectionTestUtils.setField(executor, "templateRenderer", mockTemplateRenderer);
        ReflectionTestUtils.setField(executor, "llmMessageBuilder", Mockito.mock(LlmMessageBuilder.class));

        ReplyNodeConfig config = new ReplyNodeConfig();
        config.setType(ReplyType.CONFIG);
        config.setReply("您好，请问有什么可以帮您？");

        NodeExecuteResult result = executor.execute(context(), node("reply", FlowNodeType.REPLY, config));

        assertEquals("您好，请问有什么可以帮您？", result.getReplyText());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertEquals("NI001", result.getNodeInstanceId());
    }

    /**
     * 验证返回节点标记流程正常完成。
     */
    @Test
    public void returnNodeShouldFinishWithCompletedReason() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());

        NodeExecuteResult result = executor.execute(context(), node("return", FlowNodeType.RETURN, null));

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        assertEquals("NI001", result.getNodeInstanceId());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001")
                .sessionId("S001")
                .flowCode("flow_demo")
                .flowName("演示流程")
                .uid("U001")
                .build();
    }

    private CompiledNode node(String id, FlowNodeType type, BaseNodeConfig config) {
        return CompiledNode.builder().id(id).type(type).name(id).config(config).build();
    }
}
