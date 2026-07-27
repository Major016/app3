package cn.caijiajia.textengine.chat.graph.engine.node.transfer;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.transfer.TransferToHumanNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * TransferToHumanNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class TransferToHumanNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private TemplateRenderer templateRenderer;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        templateRenderer = Mockito.mock(TemplateRenderer.class);
        variablePathResolver = Mockito.mock(VariablePathResolver.class);
        Mockito.when(nodeInstanceRecordService.enterNode(Mockito.any(FlowExecutionContext.class), Mockito.eq("FI001"), Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
        Mockito.when(templateRenderer.render(Mockito.anyString(), Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * 验证转人工节点渲染回复并结束流程。
     */
    @Test
    public void transferToHumanShouldFinishWithReason() {
        TransferToHumanNodeExecutor executor = inject(new TransferToHumanNodeExecutor());
        TransferToHumanNodeConfig config = new TransferToHumanNodeConfig();
        config.setReply("正在为您转接人工客服");
        config.setReason("用户请求");
        CompiledNode node = CompiledNode.builder()
                .id("transfer1").type(FlowNodeType.TRANSFER_TO_HUMAN).name("转人工")
                .config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("正在为您转接人工客服", result.getReplyText());
    }

    /**
     * 验证转人工节点配置为空时仍可结束流程。
     */
    @Test
    public void transferToHumanWithNullConfigShouldFinish() {
        TransferToHumanNodeExecutor executor = inject(new TransferToHumanNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("transfer2").type(FlowNodeType.TRANSFER_TO_HUMAN).name("转人工")
                .config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.TRANSFER_TO_HUMAN, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }
}
