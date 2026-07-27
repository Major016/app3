package cn.caijiajia.textengine.chat.graph.engine.node.record;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

/**
 * 节点实例记录服务单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
public class FlowNodeInstanceRecordServiceTest {

    /** 流程节点实例 Mapper Mock */
    private FlowNodeInstanceMapper flowNodeInstanceMapper;

    /** 被测流程节点实例记录服务 */
    private FlowNodeInstanceRecordService service;

    /**
     * 初始化节点实例 Mapper Mock。
     */
    @Before
    public void setUp() {
        flowNodeInstanceMapper = Mockito.mock(FlowNodeInstanceMapper.class);
        service = new FlowNodeInstanceRecordService();
        ReflectionTestUtils.setField(service, "flowNodeInstanceMapper", flowNodeInstanceMapper);
    }

    /**
     * 验证进入节点时创建节点实例记录。
     */
    @Test
    public void enterNodeShouldInsertNodeInstanceAndReturnId() {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001")
                .build();

        String nodeInstanceId = service.enterNode(context, "FI001", node());

        FlowNodeInstance instance = captureInsertedNodeInstance();
        assertEquals(nodeInstanceId, instance.getNodeInstanceId());
        assertEquals("FI001", instance.getInstanceId());
        assertEquals("reply", instance.getNodeCode());
        assertEquals("回复", instance.getNodeName());
        assertEquals(FlowNodeType.REPLY.getCode(), instance.getNodeType());
        assertEquals(FlowNodeStatus.RENDERING_REPLY.getCode(), instance.getNodeStatus());
        assertNotNull(instance.getEnterTime());
        assertNotNull(instance.getCreatedAt());
        assertNotNull(instance.getUpdatedAt());
    }

    /**
     * 验证进入节点时从上下文填充租户、流程编码和递增序号。
     */
    @Test
    public void enterNodeShouldFillContextFieldsAndIncrementSeqNo() {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001")
                .tenantCode("T001")
                .flowCode("mainFlow")
                .build();
        context.pushFrame(ExecutionFrame.builder().flowCode("subFlow").build());

        service.enterNode(context, "FI001", node());
        service.enterNode(context, "FI001", node());

        ArgumentCaptor<FlowNodeInstance> captor = ArgumentCaptor.forClass(FlowNodeInstance.class);
        verify(flowNodeInstanceMapper, Mockito.times(2)).save(captor.capture());
        assertEquals("T001", captor.getAllValues().get(0).getTenantCode());
        assertEquals("subFlow", captor.getAllValues().get(0).getFlowCode());
        assertEquals(Integer.valueOf(1), captor.getAllValues().get(0).getSeqNo());
        assertEquals(Integer.valueOf(2), captor.getAllValues().get(1).getSeqNo());
    }

    /**
     * 验证重入等待节点时，进入节点生命周期不会覆盖缓存中的等待状态。
     */
    @Test
    public void enterNodeShouldKeepWaitingStatusForResumedState() {
        FlowExecutionContext context = FlowExecutionContext.builder()
                .instanceId("FI001")
                .currentNodeInstanceId("NI_OLD")
                .build();
        context.setCurrentNodeState(NodeExecutionState.builder()
                .flowInstanceId("FI001")
                .nodeInstanceId("NI_OLD")
                .nodeStatus(FlowNodeStatus.WAITING_INPUT)
                .replyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP)
                .stayCount(0)
                .build());

        String newNodeInstanceId = service.enterNode(context, "FI001", node());

        assertEquals(FlowNodeStatus.WAITING_INPUT, context.getCurrentNodeState().getNodeStatus());
        assertEquals("NI_OLD", context.getCurrentNodeState().getNodeInstanceId());

        context.bindCurrentNodeInstance(newNodeInstanceId);

        assertEquals(FlowNodeStatus.WAITING_INPUT, context.getCurrentNodeState().getNodeStatus());
        assertEquals(newNodeInstanceId, context.getCurrentNodeState().getNodeInstanceId());
        assertEquals(FlowNodeStatus.RENDERING_REPLY.getCode(), captureInsertedNodeInstance().getNodeStatus());
    }

    /**
     * 验证退出节点时更新完成状态和耗时。
     */
    @Test
    public void exitNodeShouldUpdateStatusByNodeInstanceId() {
        FlowExecutionContext context = FlowExecutionContext.builder().instanceId("FI001").build();

        service.exitNode(context, "NI001", FlowNodeStatus.COMPLETED.getCode(), 12);

        verify(flowNodeInstanceMapper).updateStatusByNodeInstanceId(
                eq("NI001"), eq(FlowNodeStatus.COMPLETED.getCode()), any(Date.class), eq(12),
                any(NodeExecutionState.class));
    }

    /**
     * 验证失败节点时落库失败状态和错误详情。
     */
    @Test
    public void failNodeShouldUpdateFailedStatusByNodeInstanceId() {
        FlowExecutionContext context = FlowExecutionContext.builder().instanceId("FI001").build();

        service.failNode(context, "NI001", "FAILED", "执行失败", 0);

        verify(flowNodeInstanceMapper).updateFailureByNodeInstanceId(
                eq("NI001"), eq(FlowNodeStatus.FAILED.getCode()), any(Date.class),
                eq("FAILED"), eq("执行失败"), eq(0), any(NodeExecutionState.class));
    }

    private FlowNodeInstance captureInsertedNodeInstance() {
        ArgumentCaptor<FlowNodeInstance> captor = ArgumentCaptor.forClass(FlowNodeInstance.class);
        verify(flowNodeInstanceMapper).save(captor.capture());
        return captor.getValue();
    }

    private CompiledNode node() {
        return CompiledNode.builder()
                .id("reply")
                .type(FlowNodeType.REPLY)
                .name("回复")
                .build();
    }
}
