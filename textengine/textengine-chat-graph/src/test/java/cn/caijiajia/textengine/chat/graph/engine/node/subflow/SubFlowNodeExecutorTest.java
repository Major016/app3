package cn.caijiajia.textengine.chat.graph.engine.node.subflow;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.config.BaseNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.node.start.StartNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.subflow.SubFlowNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * SubFlowNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class SubFlowNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private FlowDefinitionCache flowDefinitionCache;
    private VariablePathResolver variablePathResolver;

    @Before
    public void setUp() {
        nodeInstanceRecordService = Mockito.mock(FlowNodeInstanceRecordService.class);
        flowDefinitionCache = Mockito.mock(FlowDefinitionCache.class);
        variablePathResolver = new VariablePathResolver();

        when(nodeInstanceRecordService.enterNode(any(FlowExecutionContext.class), eq("FI001"), any(CompiledNode.class)))
                .thenReturn("NI001");
    }

    /**
     * 验证子流程节点压入新帧并 moveTo 子流程 START 节点。
     */
    @Test
    public void subFlowShouldPushFrameAndMoveToStart() {
        CompiledFlowDefinition subDef = buildSubDefinition("sub_flow_1", "sub_start");
        when(flowDefinitionCache.loadByFlowCode(eq("sub_flow_1"), eq("U001")))
                .thenReturn(subDef);

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("sub_flow_1");
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        NodeExecuteResult result = executor.execute(ctx, node);

        assertFalse(result.getFinished());
        assertEquals(2, ctx.getFrameStack().size());
        assertEquals("sub_start", ctx.getCurrentNodeCode());
        assertEquals(FlowNodeType.START, ctx.getCurrentNodeType());
    }

    /**
     * 验证子流程帧继承父流程 vendorParam。
     */
    @Test
    public void subFlowShouldCopyParentVendorParams() {
        CompiledFlowDefinition subDef = buildSubDefinition("sub_flow_1", "sub_start");
        when(flowDefinitionCache.loadByFlowCode(eq("sub_flow_1"), eq("U001")))
                .thenReturn(subDef);

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("sub_flow_1");
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        ctx.getCurrentFrame().getVendorParams().put("uid", "U001");
        ctx.getCurrentFrame().getVendorParams().put("isLoggedIn", "1");

        executor.execute(ctx, node);

        ExecutionFrame subFrame = ctx.getFrameStack().peekLast();
        assertNotNull(subFrame);
        assertEquals("U001", subFrame.getVendorParams().get("uid"));
        assertEquals("1", subFrame.getVendorParams().get("isLoggedIn"));
    }

    /**
     * 验证 inputsMapping REF 模式从父帧变量读取并写入子流程 slot。
     */
    @Test
    public void subFlowShouldResolveRefInputsMappingToSlot() {
        CompiledFlowDefinition subDef = buildSubDefinition("sub_flow_1", "sub_start");
        when(flowDefinitionCache.loadByFlowCode(eq("sub_flow_1"), eq("U001")))
                .thenReturn(subDef);

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());

        ParamBinding binding = new ParamBinding();
        binding.setName("orderId");
        binding.setMode(ParamBindingMode.REF);
        binding.setFrom("slot.orderId");

        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("sub_flow_1");
        List<ParamBinding> mappings = new ArrayList<>();
        mappings.add(binding);
        config.setInputsMapping(mappings);

        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();
        ctx.getVariableContext().setSlotVariable("orderId", "ORD001");

        executor.execute(ctx, node);

        ExecutionFrame subFrame = ctx.getFrameStack().peekLast();
        assertNotNull(subFrame);
        assertEquals("ORD001", subFrame.getSlotVariables().get("orderId"));
    }

    /**
     * 验证 inputsMapping LITERAL 模式直接写入子流程 slot。
     */
    @Test
    public void subFlowShouldResolveLiteralInputsMappingToSlot() {
        CompiledFlowDefinition subDef = buildSubDefinition("sub_flow_1", "sub_start");
        when(flowDefinitionCache.loadByFlowCode(eq("sub_flow_1"), eq("U001")))
                .thenReturn(subDef);

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());

        ParamBinding binding = new ParamBinding();
        binding.setName("channel");
        binding.setMode(ParamBindingMode.LITERAL);
        binding.setValue("ONLINE");

        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("sub_flow_1");
        List<ParamBinding> mappings = new ArrayList<>();
        mappings.add(binding);
        config.setInputsMapping(mappings);

        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(config).build();

        FlowExecutionContext ctx = contextWithFrame();

        executor.execute(ctx, node);

        ExecutionFrame subFrame = ctx.getFrameStack().peekLast();
        assertNotNull(subFrame);
        assertEquals("ONLINE", subFrame.getSlotVariables().get("channel"));
    }

    /**
     * 验证子流程编码缺失时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void subFlowWithMissingCodeShouldFinishWithError() {
        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode(null);
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(config).build();

        NodeExecuteResult result = executor.execute(contextWithFrame(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    /**
     * 验证子流程定义未找到时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void subFlowWithNotFoundDefinitionShouldFinishWithError() {
        when(flowDefinitionCache.loadByFlowCode(eq("missing_flow"), eq("U001")))
                .thenReturn(null);

        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        SubFlowNodeConfig config = new SubFlowNodeConfig();
        config.setSubFlowCode("missing_flow");
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(config).build();

        NodeExecuteResult result = executor.execute(contextWithFrame(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    /**
     * 验证配置为空时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void subFlowWithNullConfigShouldFinishWithError() {
        SubFlowNodeExecutor executor = inject(new SubFlowNodeExecutor());
        CompiledNode node = CompiledNode.builder()
                .id("sub1").type(FlowNodeType.SUB_FLOW).name("调用子流程").config(null).build();

        NodeExecuteResult result = executor.execute(contextWithFrame(), node);

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
    }

    private <T> T inject(T executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "flowDefinitionCache", flowDefinitionCache);
        ReflectionTestUtils.setField(executor, "variablePathResolver", variablePathResolver);
        return executor;
    }

    private FlowExecutionContext contextWithFrame() {
        ExecutionFrame parentFrame = ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath("flow_demo")
                .stackOrder(0)
                .flowCode("flow_demo")
                .nodeCode("sub1")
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
        ctx.pushFrame(parentFrame);
        return ctx;
    }

    private CompiledFlowDefinition buildSubDefinition(String flowCode, String startNodeId) {
        CompiledNode startNode = CompiledNode.builder()
                .id(startNodeId).type(FlowNodeType.START).name("开始")
                .config(new StartNodeConfig()).build();
        Map<String, CompiledNode> nodeIndex = new HashMap<>();
        nodeIndex.put(startNodeId, startNode);
        return CompiledFlowDefinition.builder()
                .flowVersionId(2L)
                .flowCode(flowCode)
                .startNodeId(startNodeId)
                .nodeIndex(nodeIndex)
                .outgoingEdgeIndex(new HashMap<>())
                .build();
    }
}
