package cn.caijiajia.textengine.chat.graph.engine.variable;

import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * 变量路径解析器测试。
 *
 * @author AI
 * @since 2026-05-15
 */
public class VariablePathResolverTest {

    /**
     * 验证 slot 写入支持嵌套路径，供子流程返回变量写回父流程使用。
     */
    @Test
    public void setShouldWriteNestedSlotPath() {
        VariablePathResolver resolver = new VariablePathResolver();
        FlowExecutionContext context = contextWithFrame();

        resolver.set("slot.vasQueryOrder.selectedOrder.orderNo", "ORDER001", context.getVariableContext());

        Object orderNo = resolver.resolve("slot.vasQueryOrder.selectedOrder.orderNo", context.getVariableContext());
        assertEquals("ORDER001", orderNo);
    }

    /**
     * 构造包含根帧的流程上下文。
     *
     * @return 流程执行上下文
     */
    private FlowExecutionContext contextWithFrame() {
        ExecutionFrame frame = ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath("flow_demo")
                .stackOrder(0)
                .flowCode("flow_demo")
                .nodeCode("start")
                .parentNodeInstanceId(null)
                .vendorParams(new HashMap<>())
                .slotVariables(new HashMap<>())
                .svcVariables(new HashMap<>())
                .frameStatus(FrameStatus.ACTIVE)
                .build();

        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
        context.pushFrame(frame);
        return context;
    }
}
