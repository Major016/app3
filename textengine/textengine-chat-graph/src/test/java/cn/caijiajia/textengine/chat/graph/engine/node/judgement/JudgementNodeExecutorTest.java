package cn.caijiajia.textengine.chat.graph.engine.node.judgement;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.judgement.JudgementNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * JudgementNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class JudgementNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        Mockito.when(nodeInstanceRecordService.enterNode(Mockito.any(FlowExecutionContext.class), Mockito.eq("FI001"), Mockito.any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证 JUDGEMENT 节点直接返回 completed，路由由 EdgeRouter 处理。
     */
    @Test
    public void judgementShouldReturnCompleted() {
        JudgementNodeExecutor executor = inject(new JudgementNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("judge1").type(FlowNodeType.JUDGEMENT).name("判断节点")
                .config(new JudgementNodeConfig()).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals("judge1", result.getNodeId());
        assertEquals(FlowNodeType.JUDGEMENT, result.getNodeType());
        assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
        assertFalse(result.getFinished());
        assertFalse(result.getWaitingInput());
    }

    /**
     * 验证 JUDGEMENT 节点配置为空时仍返回 completed。
     */
    @Test
    public void judgementWithNullConfigShouldReturnCompleted() {
        JudgementNodeExecutor executor = inject(new JudgementNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("judge2").type(FlowNodeType.JUDGEMENT).name("判断节点")
                .config(null).build();

        NodeExecuteResult result = executor.execute(context(), node);

        assertEquals("judge2", result.getNodeId());
        assertFalse(result.getFinished());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        return executor;
    }

    private FlowExecutionContext context() {
        return FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
    }
}
