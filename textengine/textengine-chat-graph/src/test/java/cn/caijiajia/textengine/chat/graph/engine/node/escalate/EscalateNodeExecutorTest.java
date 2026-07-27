package cn.caijiajia.textengine.chat.graph.engine.node.escalate;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.escalate.EscalateNodeConfig;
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
 * EscalateNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class EscalateNodeExecutorTest {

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
     * 验证升级节点渲染回复并以 ESCALATE 原因结束。
     */
    @Test
    public void escalateShouldFinishWithEscalateReason() {
        EscalateNodeExecutor executor = inject(new EscalateNodeExecutor());
        EscalateNodeConfig config = new EscalateNodeConfig();
        config.setReply("您的问题已升级处理");
        config.setTargetFlow("flow_vip");
        config.setReason("高风险用户");
        CompiledNode node = CompiledNode.builder()
                .id("escalate1").type(FlowNodeType.ESCALATE).name("升级")
                .config(config).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ESCALATE, result.getFinishReason());
        assertEquals("您的问题已升级处理", result.getReplyText());
    }

    /**
     * 验证升级节点配置为空时仍可结束流程。
     */
    @Test
    public void escalateWithNullConfigShouldFinish() {
        EscalateNodeExecutor executor = inject(new EscalateNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("escalate2").type(FlowNodeType.ESCALATE).name("升级")
                .config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ESCALATE, result.getFinishReason());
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
