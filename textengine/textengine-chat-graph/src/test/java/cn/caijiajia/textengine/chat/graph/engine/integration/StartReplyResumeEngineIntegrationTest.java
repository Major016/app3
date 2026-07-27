package cn.caijiajia.textengine.chat.graph.engine.integration;

import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.test.base.BaseIntegrationTest;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * START 与 REPLY 节点从引擎入口发起的集成测试。
 * <p>
 * 该测试真实经过 Spring 容器、MyBatis、H2 表、Redis 上下文缓存与
 * {@link cn.caijiajia.textengine.chat.graph.engine.context.FlowContextManage} 恢复链路，
 * 覆盖单元测试未触达的节点生命周期与重入状态持久化。
 *
 * @author AI
 * @since 2026-05-21
 */
public class StartReplyResumeEngineIntegrationTest extends BaseIntegrationTest {

    /** 叶子回复流程编码。 */
    private static final String REPLY_END_FLOW_CODE = "itReplyEndFlow";

    /** USER_SAY 重入流程编码。 */
    private static final String REPLY_RESUME_FLOW_CODE = "itReplyResumeFlow";

    /** LLM 回复失败流程编码。 */
    private static final String REPLY_LLM_FAILURE_FLOW_CODE = "itReplyLlmFailureFlow";

    /** 叶子回复流程版本 ID。 */
    private static final Long REPLY_END_FLOW_VERSION_ID = 1001L;

    /** USER_SAY 重入流程版本 ID。 */
    private static final Long REPLY_RESUME_FLOW_VERSION_ID = 1002L;

    /** LLM 回复失败流程版本 ID。 */
    private static final Long REPLY_LLM_FAILURE_FLOW_VERSION_ID = 1003L;

    /** 叶子回复内容。 */
    private static final String FINAL_REPLY = "流程已经结束";

    /** 首轮等待用户输入的话术。 */
    private static final String ASK_REPLY = "您确认要办理吗？";

    /** 意图命中后的回复内容。 */
    private static final String CONFIRMED_REPLY = "已为您办理";

    /** 被测流程引擎。 */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /** 管理端流程查询服务。 */
    @MockBean
    private ChatGraphAdminQueryService chatGraphAdminQueryService;

    /** LLM 服务。 */
    @MockBean
    private LlmService llmService;

    /**
     * 清理测试数据与 Mock。
     */
    @Before
    public void setUp() {
        reset(chatGraphAdminQueryService, llmService);
    }

    /**
     * 验证 START 到无出边 REPLY 的自然结束链路。
     */
    @Test
    public void executeTestShouldFinishAndPersistReplyWhenReplyNodeHasNoOutgoingEdges() {
        when(chatGraphAdminQueryService.queryEffectiveFlow(any(EffectiveFlowQueryReq.class)))
                .thenReturn(EngineIntegrationTestSupport.effectiveFlow(
                        REPLY_END_FLOW_CODE, REPLY_END_FLOW_VERSION_ID, replyEndFlowJson()));

        FlowExecuteResult result = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_END_FLOW_CODE, REPLY_END_FLOW_VERSION_ID, "开始", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(result.isFinished());
        assertFalse(result.isWaitingInput());
        assertEquals(FINAL_REPLY, result.getReplyText());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());

        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.ENDED.getCode(), instance.getInstanceStatus());
        assertEquals(FlowEndReason.COMPLETED.getCode(), instance.getEndReason());
        assertEquals(REPLY_END_FLOW_CODE, instance.getFlowCode());
        assertEquals("测试流程", instance.getFlowName());
        assertEquals(REPLY_END_FLOW_VERSION_ID.intValue(), instance.getFlowVersion().intValue());
        assertEquals("INTELLIGENT", instance.getFlowLevel());

        FlowNodeInstance replyNode = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, result.getInstanceId(), "replyEnd");
        assertNotNull(replyNode);
        assertEquals(FlowNodeStatus.COMPLETED.getCode(), replyNode.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, replyNode.getReplyMode());

        assertEquals(0, EngineIntegrationTestSupport.countFlowMessages(jdbcTemplate, result.getInstanceId()));
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.USER_INPUT.getCode()));
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.BOT_REPLY.getCode()));
        assertEquals(0, EngineIntegrationTestSupport.countFramesByStatus(
                jdbcTemplate, result.getInstanceId(), FrameStatus.ACTIVE.getCode()));

        assertNull(readNodeState(result.getInstanceId()));
        verify(llmService, never()).classifyIntent(any(LlmRequest.class));
    }

    /**
     * 验证 REPLY 首轮等待输入时，H2 与 Redis 中的 NodeExecutionState 均为 WAITING_INPUT。
     */
    @Test
    public void executeTestShouldPersistWaitingInputStateWhenReplyHasUserSayEdge() {
        when(chatGraphAdminQueryService.queryEffectiveFlow(any(EffectiveFlowQueryReq.class)))
                .thenReturn(EngineIntegrationTestSupport.effectiveFlow(
                        REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, replyResumeFlowJson()));

        FlowExecuteResult result = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, "我要办理",
                EngineIntegrationTestSupport.vendorParams()));

        assertFalse(result.isFinished());
        assertTrue(result.isWaitingInput());
        assertTrue(result.isWaitingForIntent());
        assertEquals(ASK_REPLY, result.getReplyText());

        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.PAUSED.getCode(), instance.getInstanceStatus());

        FlowNodeInstance askNode = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, result.getInstanceId(), "ask");
        assertNotNull(askNode);
        assertEquals(FlowNodeStatus.WAITING_INPUT.getCode(), askNode.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, askNode.getReplyMode());
        assertEquals(Integer.valueOf(1), askNode.getStayCount());

        NodeExecutionState cachedState = readNodeState(result.getInstanceId());
        assertNotNull(cachedState);
        assertEquals(FlowNodeStatus.WAITING_INPUT, cachedState.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, cachedState.getReplyMode());
        assertEquals(askNode.getNodeInstanceId(), cachedState.getNodeInstanceId());
    }

    /**
     * 验证从引擎入口重入同一个 REPLY 节点时会进入 classifyIntent 并命中 USER_SAY 边。
     */
    @Test
    public void executeTestShouldResumeReplyAndRouteByUserSayEdge() {
        when(chatGraphAdminQueryService.queryEffectiveFlow(any(EffectiveFlowQueryReq.class)))
                .thenReturn(EngineIntegrationTestSupport.effectiveFlow(
                        REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, replyResumeFlowJson()));

        FlowExecuteResult firstResult = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, "我要办理",
                EngineIntegrationTestSupport.vendorParams()));
        NodeExecutionState waitingState = readNodeState(firstResult.getInstanceId());
        assertNotNull(waitingState);
        assertEquals(FlowNodeStatus.WAITING_INPUT, waitingState.getNodeStatus());

        when(llmService.classifyIntent(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.intentHit("confirm"));

        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID,
                        firstResult.getInstanceId(), "确认", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(secondResult.isFinished());
        assertFalse(secondResult.isWaitingInput());
        assertEquals(CONFIRMED_REPLY, secondResult.getReplyText());
        assertEquals(FlowEndReason.COMPLETED, secondResult.getFinishReason());

        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, firstResult.getInstanceId());
        assertEquals(FlowInstanceStatus.ENDED.getCode(), instance.getInstanceStatus());

        FlowNodeInstance resumedAskNode = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, firstResult.getInstanceId(), "ask");
        assertNotNull(resumedAskNode);
        assertEquals(FlowNodeStatus.COMPLETED.getCode(), resumedAskNode.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, resumedAskNode.getReplyMode());
        assertEquals(Integer.valueOf(2), resumedAskNode.getStayCount());
        assertEquals("confirm", resumedAskNode.getEdgeTakenTo());

        FlowNodeInstance confirmNode = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, firstResult.getInstanceId(), "confirm");
        assertNotNull(confirmNode);
        assertEquals(FlowNodeStatus.COMPLETED.getCode(), confirmNode.getNodeStatus());

        assertEquals(0, EngineIntegrationTestSupport.countFlowMessages(jdbcTemplate, firstResult.getInstanceId()));
        assertEquals(1, EngineIntegrationTestSupport.countNodeInstances(
                jdbcTemplate, firstResult.getInstanceId(), "ask"));
        assertEquals(0, EngineIntegrationTestSupport.countFramesByStatus(
                jdbcTemplate, firstResult.getInstanceId(), FrameStatus.ACTIVE.getCode()));

        FlowExecuteResult thirdResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID,
                        firstResult.getInstanceId(), "再次确认", EngineIntegrationTestSupport.vendorParams()));
        assertTrue(thirdResult.isFinished());
        assertEquals(FlowEndReason.COMPLETED, thirdResult.getFinishReason());
        assertNull(thirdResult.getReplyText());
        assertEquals(1, EngineIntegrationTestSupport.countNodeInstances(
                jdbcTemplate, firstResult.getInstanceId(), "confirm"));

        ArgumentCaptor<LlmRequest> requestCaptor = ArgumentCaptor.forClass(LlmRequest.class);
        verify(llmService).classifyIntent(requestCaptor.capture());
        assertEquals("确认", requestCaptor.getValue().getTemplateVariables().get("userInput"));
    }

    /**
     * 验证 classify 未命中时追问并继续保持 WAITING_INPUT。
     */
    @Test
    public void executeTestShouldAskFollowUpWhenClassifyMissed() {
        mockEffectiveFlow(chatGraphAdminQueryService,
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, replyResumeFlowJson());

        FlowExecuteResult firstResult = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, "我要办理",
                EngineIntegrationTestSupport.vendorParams()));
        when(llmService.classifyIntent(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.intentMiss("您可以回复确认办理"));

        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID,
                        firstResult.getInstanceId(), "不知道", EngineIntegrationTestSupport.vendorParams()));

        assertFalse(secondResult.isFinished());
        assertTrue(secondResult.isWaitingInput());
        assertEquals("您可以回复确认办理", secondResult.getReplyText());
        NodeExecutionState cachedState = readNodeState(firstResult.getInstanceId());
        assertNotNull(cachedState);
        assertEquals(FlowNodeStatus.WAITING_INPUT, cachedState.getNodeStatus());
        assertEquals(Integer.valueOf(2), cachedState.getStayCount());
        FlowNodeInstance askNode = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, firstResult.getInstanceId(), "ask");
        assertEquals(FlowNodeStatus.WAITING_INPUT.getCode(), askNode.getNodeStatus());
        assertEquals(Integer.valueOf(2), askNode.getStayCount());
        assertEquals(1, EngineIntegrationTestSupport.countNodeInstances(
                jdbcTemplate, firstResult.getInstanceId(), "ask"));
    }

    /**
     * 验证 classify 连续未命中超过 maxStayCount 后结束。
     */
    @Test
    public void executeTestShouldFinishWhenClassifyMissExceededMaxStayCount() {
        mockEffectiveFlow(chatGraphAdminQueryService,
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, replyResumeFlowJson());

        FlowExecuteResult firstResult = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, "我要办理",
                EngineIntegrationTestSupport.vendorParams()));
        when(llmService.classifyIntent(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.intentMiss("您可以回复确认办理"))
                .thenReturn(EngineIntegrationTestSupport.intentMiss("本次先为您结束"));

        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID,
                        firstResult.getInstanceId(), "不知道", EngineIntegrationTestSupport.vendorParams()));
        FlowExecuteResult thirdResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID,
                        secondResult.getInstanceId(), "还是不知道", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(thirdResult.isFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, thirdResult.getFinishReason());
        assertEquals("本次先为您结束", thirdResult.getReplyText());
        assertNull(readNodeState(firstResult.getInstanceId()));
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, firstResult.getInstanceId());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED.getCode(), instance.getEndReason());
    }

    /**
     * 验证 classify 异常时按转人工异常结束。
     */
    @Test
    public void executeTestShouldTransferToHumanWhenClassifyThrowsException() {
        mockEffectiveFlow(chatGraphAdminQueryService,
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, replyResumeFlowJson());

        FlowExecuteResult firstResult = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID, "我要办理",
                EngineIntegrationTestSupport.vendorParams()));
        when(llmService.classifyIntent(any(LlmRequest.class)))
                .thenThrow(new IllegalStateException("classify failed"));

        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(REPLY_RESUME_FLOW_CODE, REPLY_RESUME_FLOW_VERSION_ID,
                        firstResult.getInstanceId(), "确认", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(secondResult.isFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, secondResult.getFinishReason());
        assertEquals(Constants.DEFAULT_LLM_INTENT_FAILURE_FALLBACK_REPLY, secondResult.getReplyText());
        assertNull(readNodeState(firstResult.getInstanceId()));
    }

    /**
     * 验证 LLM 回复生成失败时按兜底话术转人工。
     */
    @Test
    public void executeTestShouldTransferToHumanWhenLlmReplyGenerationFailed() {
        mockEffectiveFlow(chatGraphAdminQueryService,
                REPLY_LLM_FAILURE_FLOW_CODE, REPLY_LLM_FAILURE_FLOW_VERSION_ID, replyLlmFailureFlowJson());
        when(llmService.generateReply(any(LlmRequest.class)))
                .thenReturn(LlmResponse.builder().success(false).build());

        FlowExecuteResult result = flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                REPLY_LLM_FAILURE_FLOW_CODE, REPLY_LLM_FAILURE_FLOW_VERSION_ID, "开始",
                EngineIntegrationTestSupport.vendorParams()));

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals(Constants.DEFAULT_LLM_REPLY_FAILURE_FALLBACK_REPLY, result.getReplyText());
        assertNull(readNodeState(result.getInstanceId()));
        verify(llmService).generateReply(any(LlmRequest.class));
    }

    /**
     * 构建 START 到叶子 REPLY 流程。
     *
     * @return 流程 JSON
     */
    private String replyEndFlowJson() {
        return EngineIntegrationTestSupport.flowJson(REPLY_END_FLOW_CODE, "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"结束回复\",\"id\":\"replyEnd\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"" + FINAL_REPLY + "\"}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"replyEnd\"}");
    }

    /**
     * 构建含 USER_SAY 边的 REPLY 重入流程。
     *
     * @return 流程 JSON
     */
    private String replyResumeFlowJson() {
        return EngineIntegrationTestSupport.flowJson(REPLY_RESUME_FLOW_CODE, "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"确认\",\"id\":\"ask\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"" + ASK_REPLY + "\",\"maxStayCount\":3}},"
                        + "{\"name\":\"确认完成\",\"id\":\"confirm\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"" + CONFIRMED_REPLY + "\"}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"ask\"},"
                        + "{\"source\":\"ask\",\"type\":\"userSay\",\"target\":\"confirm\","
                        + "\"label\":\"确认\",\"examples\":[\"确认\"]}");
    }

    /**
     * 构建 LLM 回复失败流程。
     *
     * @return 流程 JSON
     */
    private String replyLlmFailureFlowJson() {
        return EngineIntegrationTestSupport.flowJson(REPLY_LLM_FAILURE_FLOW_CODE, "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"LLM回复\",\"id\":\"llmReply\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"llm\",\"prompt\":\"生成回复\"}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"llmReply\"}");
    }
}
