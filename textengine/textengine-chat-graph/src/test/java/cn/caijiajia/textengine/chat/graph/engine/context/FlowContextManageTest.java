package cn.caijiajia.textengine.chat.graph.engine.context;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.InstanceType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowExecutionFrameMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowInstanceMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceLogMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowExecutionFrame;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyType;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * 流程上下文管理器测试。
 *
 * @author AI
 * @since 2026-05-17
 */
public class FlowContextManageTest {

    /** 流程编码。 */
    private static final String FLOW_CODE = "vasInvoice";

    /** 当前节点编码。 */
    private static final String NODE_CODE = "confirmInvoice";

    /** 固定回复内容。 */
    private static final String REPLY_TEXT = "请确认是否申请发票";

    /** 下一个节点编码。 */
    private static final String NEXT_NODE_CODE = "transferToHuman";

    /**
     * 验证恢复缓存帧时会用当前编译定义覆盖缓存中的不完整定义。
     */
    @Test
    public void fillFrameDefinitionsShouldReplaceCachedRootDefinition() {
        FlowContextManage contextManage = new FlowContextManage();
        ReflectionTestUtils.setField(contextManage, "flowDefinitionCache", Mockito.mock(FlowDefinitionCache.class));

        Deque<ExecutionFrame> frameStack = new ArrayDeque<ExecutionFrame>();
        frameStack.addLast(ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath(FLOW_CODE)
                .flowCode(FLOW_CODE)
                .nodeCode(NODE_CODE)
                .definition(incompleteDefinition())
                .build());

        CompiledFlowDefinition compiledDefinition = completeDefinition();
        ReflectionTestUtils.invokeMethod(contextManage, "fillFrameDefinitions", frameStack, compiledDefinition);

        ExecutionFrame restoredFrame = frameStack.peekLast();
        Assert.assertNotNull(restoredFrame);
        Assert.assertSame(compiledDefinition, restoredFrame.getDefinition());
        Assert.assertTrue(restoredFrame.getDefinition().getNode(NODE_CODE).getConfig() instanceof ReplyNodeConfig);
        Assert.assertFalse(restoredFrame.getDefinition().getOutgoingEdges(NODE_CODE).isEmpty());
    }

    /**
     * 验证恢复上下文时从节点实例日志加载历史消息。
     */
    @Test
    public void rebuildContextShouldLoadConversationHistory() {
        FlowContextManage contextManage = new FlowContextManage();
        ReflectionTestUtils.setField(contextManage, "flowDefinitionCache", Mockito.mock(FlowDefinitionCache.class));
        FlowNodeInstanceLogMapper logMapper = Mockito.mock(FlowNodeInstanceLogMapper.class);
        Mockito.when(logMapper.selectRecentConversationLogs(Mockito.eq("FI001"), Mockito.anyInt()))
                .thenReturn(Collections.singletonList(FlowNodeInstanceLog.builder()
                        .instanceId("FI001")
                        .nodeInstanceId("NI001")
                        .logType(DebugLogType.USER_INPUT.getCode())
                        .title("我要退订")
                        .build()));
        ReflectionTestUtils.setField(contextManage, "flowNodeInstanceLogMapper", logMapper);

        Deque<ExecutionFrame> frameStack = new ArrayDeque<ExecutionFrame>();
        frameStack.addLast(ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath(FLOW_CODE)
                .flowCode(FLOW_CODE)
                .nodeCode(NODE_CODE)
                .build());

        FlowExecutionContext context = ReflectionTestUtils.invokeMethod(contextManage, "rebuildContext",
                buildFlowInstance(), frameStack, completeDefinition(), buildCommand());

        Assert.assertNotNull(context);
        Assert.assertEquals(1, context.getConversationHistory().getMessages().size());
        Assert.assertEquals("我要退订", context.getConversationHistory().getMessages().get(0).getContent());
    }

    /**
     * 验证保存执行进度时一次性更新实例状态、当前节点实例与日志序号。
     */
    @Test
    public void saveExecutionProgressShouldUpdateInstanceProgressOnce() {
        FlowContextManage contextManage = new FlowContextManage();
        FlowInstanceMapper flowInstanceMapper = Mockito.mock(FlowInstanceMapper.class);
        ReflectionTestUtils.setField(contextManage, "flowInstanceMapper", flowInstanceMapper);

        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001")
                .currentNodeInstanceId("NI001")
                .logSeqNo(12)
                .build();

        contextManage.saveExecutionProgress(context, FlowInstanceStatus.PAUSED);

        Mockito.verify(flowInstanceMapper).updateExecutionProgress(
                "FI001", FlowInstanceStatus.PAUSED.getCode(), "NI001", 12);
    }

    /**
     * 验证保存帧栈时使用批量 upsert，并将不在当前栈中的活跃帧标记完成。
     */
    @Test
    public void saveFrameStackShouldBatchUpsertAndMarkInactiveFrames() {
        FlowContextManage contextManage = new FlowContextManage();
        FlowExecutionFrameMapper frameMapper = Mockito.mock(FlowExecutionFrameMapper.class);
        ReflectionTestUtils.setField(contextManage, "flowExecutionFrameMapper", frameMapper);

        Deque<ExecutionFrame> frameStack = new ArrayDeque<ExecutionFrame>();
        frameStack.addLast(ExecutionFrame.builder()
                .instanceId("FI001")
                .scopePath("root")
                .flowCode(FLOW_CODE)
                .nodeCode(NODE_CODE)
                .build());

        contextManage.saveFrameStack("FI001", frameStack, "default");

        Mockito.verify(frameMapper).batchUpsert(Mockito.<List<FlowExecutionFrame>>any());
        Mockito.verify(frameMapper).markInactiveFramesCompleted(
                Mockito.eq("FI001"), Mockito.eq(Collections.singletonList("root")));
    }

    /**
     * 验证结束实例时将所有活跃帧标记完成。
     */
    @Test
    public void markAllFramesCompletedShouldUpdateActiveFrames() {
        FlowContextManage contextManage = new FlowContextManage();
        FlowExecutionFrameMapper frameMapper = Mockito.mock(FlowExecutionFrameMapper.class);
        ReflectionTestUtils.setField(contextManage, "flowExecutionFrameMapper", frameMapper);

        contextManage.markAllFramesCompleted("FI001");

        Mockito.verify(frameMapper).markAllActiveFramesCompleted("FI001");
    }

    /**
     * 构造缓存中反序列化得到的不完整流程定义。
     *
     * @return 不完整流程定义
     */
    private CompiledFlowDefinition incompleteDefinition() {
        Map<String, CompiledNode> nodes = new HashMap<String, CompiledNode>();
        nodes.put(NODE_CODE, CompiledNode.builder()
                .id(NODE_CODE)
                .type(FlowNodeType.REPLY)
                .name("确认申请发票")
                .build());
        return CompiledFlowDefinition.builder()
                .flowCode(FLOW_CODE)
                .startNodeId(NODE_CODE)
                .nodeIndex(nodes)
                .outgoingEdgeIndex(Collections.<String, java.util.List<CompiledEdge>>emptyMap())
                .build();
    }

    /**
     * 构造当前画布编译后的完整流程定义。
     *
     * @return 完整流程定义
     */
    private CompiledFlowDefinition completeDefinition() {
        ReplyNodeConfig config = new ReplyNodeConfig();
        config.setType(ReplyType.CONFIG);
        config.setReply(REPLY_TEXT);

        Map<String, CompiledNode> nodes = new HashMap<String, CompiledNode>();
        nodes.put(NODE_CODE, CompiledNode.builder()
                .id(NODE_CODE)
                .type(FlowNodeType.REPLY)
                .name("确认申请发票")
                .config(config)
                .build());
        nodes.put(NEXT_NODE_CODE, CompiledNode.builder()
                .id(NEXT_NODE_CODE)
                .type(FlowNodeType.TRANSFER_TO_HUMAN)
                .name("转人工")
                .build());

        CompiledEdge edge = CompiledEdge.builder()
                .source(NODE_CODE)
                .target(NEXT_NODE_CODE)
                .type(FlowEdgeType.USER_SAY)
                .label("用户确认申请发票")
                .build();
        return CompiledFlowDefinition.builder()
                .flowCode(FLOW_CODE)
                .startNodeId(NODE_CODE)
                .nodeIndex(nodes)
                .outgoingEdgeIndex(Collections.singletonMap(NODE_CODE, Collections.singletonList(edge)))
                .build();
    }

    /**
     * 构造流程实例持久化对象。
     *
     * @return 流程实例持久化对象
     */
    private FlowInstance buildFlowInstance() {
        return FlowInstance.builder()
                .instanceId("FI001")
                .sessionId("S001")
                .flowCode(FLOW_CODE)
                .flowName("增值服务发票")
                .flowVersion(1)
                .uid("test-user-001")
                .tenantCode("default")
                .instanceType(InstanceType.PROD.getCode())
                .build();
    }

    /**
     * 构造内部执行命令。
     *
     * @return 内部执行命令
     */
    private InternalExecuteCommand buildCommand() {
        return InternalExecuteCommand.builder()
                .flowCode(FLOW_CODE)
                .flowInstanceId("FI001")
                .sessionId("S001")
                .uid("test-user-001")
                .tenantCode("default")
                .userInput("确认")
                .instanceType(InstanceType.PROD)
                .build();
    }
}
