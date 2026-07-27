package cn.caijiajia.textengine.chat.graph.engine.context;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 流程执行上下文单元测试。
 *
 * @author AI
 * @since 2026-05-20
 */
public class FlowExecutionContextTest {

    /**
     * 验证绑定当前节点实例时会同步上下文、节点状态和当前栈帧。
     */
    @Test
    public void bindCurrentNodeInstanceShouldUpdateContextStateAndFrame() {
        Deque<ExecutionFrame> frames = new ArrayDeque<ExecutionFrame>();
        frames.addLast(ExecutionFrame.builder().instanceId("FI001").scopePath("root").build());
        NodeExecutionState state = NodeExecutionState.builder().flowInstanceId("FI001").build();
        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001")
                .frameStack(frames)
                .build();
        context.setCurrentNodeState(state);

        context.bindCurrentNodeInstance("NI001");

        Assert.assertEquals("NI001", context.getCurrentNodeInstanceId());
        Assert.assertEquals("NI001", context.getCurrentNodeState().getNodeInstanceId());
        Assert.assertEquals("NI001", context.getCurrentFrame().getNodeInstanceId());
    }

    /**
     * 验证当前节点状态或当前栈帧为空时绑定节点实例不抛出异常。
     */
    @Test
    public void bindCurrentNodeInstanceShouldIgnoreMissingStateAndFrame() {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001")
                .build();

        context.bindCurrentNodeInstance("NI001");

        Assert.assertEquals("NI001", context.getCurrentNodeInstanceId());
    }
}
