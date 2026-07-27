package cn.caijiajia.textengine.chat.graph.engine.node.executor;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 节点执行器抽象基类单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class AbstractFlowNodeExecutorTest {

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
     * 验证子类执行异常时记录失败节点并继续抛出异常。
     */
    @Test(expected = IllegalStateException.class)
    public void executeShouldRecordFailedNodeWhenDoExecuteThrowsException() {
        FailingExecutor executor = new FailingExecutor();
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);

        try {
            executor.execute(context(), node());
        } finally {
            verify(nodeInstanceRecordService).failNode(Mockito.any(FlowExecutionContext.class), eq("NI001"),
                    eq(FlowNodeStatus.FAILED.getCode()), eq("执行失败"), Mockito.anyInt());
        }
    }

    /**
     * 验证成功执行结果会携带节点实例 ID。
     */
    @Test
    public void executeShouldAttachNodeInstanceIdWhenDoExecuteSucceeds() {
        SuccessfulExecutor executor = new SuccessfulExecutor();
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);

        FlowExecutionContext context = context();
        NodeExecuteResult result = executor.execute(context, node());

        assertEquals("NI001", result.getNodeInstanceId());
        assertEquals("NI001", context.getCurrentNodeInstanceId());
        assertNotNull(context.getCurrentFrame());
        assertEquals("NI001", context.getCurrentFrame().getNodeInstanceId());
    }

    private FlowExecutionContext context() {
        java.util.Deque<ExecutionFrame> frames = new java.util.ArrayDeque<>();
        frames.addLast(ExecutionFrame.builder().instanceId("FI001").scopePath("root").build());
        return FlowExecutionContext.builder().instanceId("FI001").frameStack(frames).build();
    }

    private CompiledNode node() {
        return CompiledNode.builder().id("start").type(FlowNodeType.START).name("开始").build();
    }

    private static class SuccessfulExecutor extends AbstractFlowNodeExecutor {

        @Override
        public FlowNodeType nodeType() {
            return FlowNodeType.START;
        }

        @Override
        protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }
    }

    private static class FailingExecutor extends AbstractFlowNodeExecutor {

        @Override
        public FlowNodeType nodeType() {
            return FlowNodeType.START;
        }

        @Override
        protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
            throw new IllegalStateException("执行失败");
        }
    }
}
