package cn.caijiajia.textengine.chat.graph.engine.node.returnnode;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.returnnode.ReturnNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * ReturnNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class ReturnNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        variablePathResolver = new VariablePathResolver();
        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), eq("FI001"), any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证主流程 RETURN 标记流程正常结束。
     */
    @Test
    public void returnInMainFlowShouldFinishWithCompleted() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("return1").type(FlowNodeType.RETURN).name("返回").build();

        FlowExecutionContext ctx = contextWithSingleFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
    }

    /**
     * 验证子流程 RETURN 弹出子帧并恢复父帧位置。
     */
    @Test
    public void returnInSubFlowShouldPopFrameAndRestoreParent() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("return1").type(FlowNodeType.RETURN).name("返回").build();

        FlowExecutionContext ctx = contextWithSubFlowFrame();
        assertEquals(2, ctx.getFrameStack().size());

        NodeExecuteResult result = executor.execute(ctx, node);

        assertFalse(result.getFinished());
        assertEquals(1, ctx.getFrameStack().size());
        assertEquals("sub_call_node", ctx.getCurrentNodeCode());
        assertEquals(FlowNodeType.SUB_FLOW, ctx.getCurrentNodeType());
    }

    /**
     * 验证子流程 RETURN 后子帧状态变为 COMPLETED。
     */
    @Test
    public void returnInSubFlowShouldMarkSubFrameCompleted() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("return1").type(FlowNodeType.RETURN).name("返回").build();

        FlowExecutionContext ctx = contextWithSubFlowFrame();
        ExecutionFrame subFrameBeforePop = ctx.getCurrentFrame();

        executor.execute(ctx, node);

        assertEquals(FrameStatus.COMPLETED, subFrameBeforePop.getFrameStatus());
    }

    /**
     * 验证子流程 RETURN 按 outputs 写回父流程 slot，路径为 slot.subFlowCode.outputName。
     */
    @Test
    public void returnInSubFlowShouldWriteOutputsToParentSlot() {
        ReturnNodeExecutor executor = inject(new ReturnNodeExecutor());

        ReturnNodeConfig.OutputMapping output = new ReturnNodeConfig.OutputMapping();
        output.setName("selectedOrder");
        output.setFrom("slot.selectedOrder");
        ReturnNodeConfig config = new ReturnNodeConfig();
        config.setOutputs(Collections.singletonList(output));

        CompiledNode node = CompiledNode.builder()
                .id("return1").type(FlowNodeType.RETURN).name("返回").config(config).build();

        FlowExecutionContext ctx = contextWithSubFlowFrame();
        Map<String, Object> selectedOrder = new HashMap<>();
        selectedOrder.put("orderNo", "ORDER001");
        ctx.getVariableContext().setSlotVariable("selectedOrder", selectedOrder);

        executor.execute(ctx, node);

        Object returnedValue = variablePathResolver.resolve(
                "slot.sub_flow_1.selectedOrder.orderNo", ctx.getVariableContext());
        assertEquals("ORDER001", returnedValue);
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext contextWithSingleFrame() {
        ExecutionFrame mainFrame = ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath("flow_demo")
                .stackOrder(0)
                .flowCode("flow_demo")
                .nodeCode("return1")
                .parentNodeInstanceId(null)
                .vendorParams(new HashMap<>())
                .slotVariables(new HashMap<>())
                .svcVariables(new HashMap<>())
                .frameStatus(FrameStatus.ACTIVE)
                .build();

        FlowExecutionContext ctx = FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
        ctx.pushFrame(mainFrame);
        return ctx;
    }

    private FlowExecutionContext contextWithSubFlowFrame() {
        ExecutionFrame parentFrame = ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath("flow_demo")
                .stackOrder(0)
                .flowCode("flow_demo")
                .nodeCode("sub_call_node")
                .parentNodeInstanceId(null)
                .vendorParams(new HashMap<>())
                .slotVariables(new HashMap<>())
                .svcVariables(new HashMap<>())
                .frameStatus(FrameStatus.ACTIVE)
                .build();

        ExecutionFrame subFrame = ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath("flow_demo.sub_flow_1")
                .stackOrder(1)
                .flowCode("sub_flow_1")
                .nodeCode("return1")
                .parentNodeInstanceId("NI_SUB")
                .vendorParams(new HashMap<>())
                .slotVariables(new HashMap<>())
                .svcVariables(new HashMap<>())
                .frameStatus(FrameStatus.ACTIVE)
                .build();

        FlowExecutionContext ctx = FlowExecutionContext.builder()
                .instanceId("FI001").sessionId("S001")
                .flowCode("flow_demo").flowName("演示流程").uid("U001")
                .build();
        ctx.pushFrame(parentFrame);
        ctx.pushFrame(subFrame);
        return ctx;
    }
}
