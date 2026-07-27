package cn.caijiajia.textengine.chat.graph.engine.integration;

import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.test.base.BaseIntegrationTest;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * FillSlot 节点从引擎入口发起的集成测试。
 *
 * @author AI
 * @since 2026-05-21
 */
public class FillSlotEngineIntegrationTest extends BaseIntegrationTest {

    /** 流程编码。 */
    private static final String FLOW_CODE = "itFillSlotFlow";

    /** 无 slots 版本。 */
    private static final Long NO_SLOTS_VERSION_ID = 1201L;

    /** 一次收齐版本。 */
    private static final Long ALL_FILLED_VERSION_ID = 1202L;

    /** 等待重入版本。 */
    private static final Long RESUME_VERSION_ID = 1203L;

    /** 超限版本。 */
    private static final Long EXCEEDED_VERSION_ID = 1204L;

    /** 流程引擎。 */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /** 管理端查询服务。 */
    @MockBean
    private ChatGraphAdminQueryService chatGraphAdminQueryService;

    /** LLM 服务。 */
    @MockBean
    private LlmService llmService;

    /** 外部 API 调用器。 */
    @MockBean
    private ApiServiceCaller apiServiceCaller;

    /**
     * 初始化 Mock。
     */
    @Before
    public void resetMocks() {
        reset(chatGraphAdminQueryService, llmService, apiServiceCaller);
    }

    /**
     * 验证无 slots 配置时直接完成并继续路由。
     */
    @Test
    public void executeTestShouldCompleteWhenSlotsEmpty() {
        mockFlow(NO_SLOTS_VERSION_ID, fillSlotFlowJson(NO_SLOTS_VERSION_ID, "", 2));

        FlowExecuteResult result = execute(NO_SLOTS_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals("完成", result.getReplyText());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        assertNodeStatus(result.getInstanceId(), FlowNodeStatus.COMPLETED);
    }

    /**
     * 验证 LLM 一次提取齐全后写入 slot 并继续路由。
     */
    @Test
    public void executeTestShouldContinueWhenLlmExtractsAllSlots() {
        mockFlow(ALL_FILLED_VERSION_ID, fillSlotFlowJson(ALL_FILLED_VERSION_ID, slotJson(), 2));
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.singletonMap("city", "上海"), null));

        FlowExecuteResult result = execute(ALL_FILLED_VERSION_ID, "上海");

        assertTrue(result.isFinished());
        assertEquals("完成", result.getReplyText());
        assertNodeStatus(result.getInstanceId(), FlowNodeStatus.COMPLETED);
        FlowNodeInstance node = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, result.getInstanceId(), "fill");
        assertTrue(node.getCollectedParams().contains("上海"));
        verify(llmService).extractParams(any(LlmRequest.class));
    }

    /**
     * 验证首轮未收齐时等待输入并持久化参数快照。
     */
    @Test
    public void executeTestShouldWaitWhenSlotMissing() {
        mockFlow(RESUME_VERSION_ID, fillSlotFlowJson(RESUME_VERSION_ID, slotJson(), 2));
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.emptyMap(), "请问城市是哪里？"));

        FlowExecuteResult result = execute(RESUME_VERSION_ID, "我要查天气");

        assertFalse(result.isFinished());
        assertTrue(result.isWaitingInput());
        assertEquals("请问城市是哪里？", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.PAUSED.getCode(), instance.getInstanceStatus());
        FlowNodeInstance node = assertNodeStatus(result.getInstanceId(), FlowNodeStatus.WAITING_INPUT);
        assertEquals(Integer.valueOf(1), node.getStayCount());
        NodeExecutionState cachedState = readNodeState(result.getInstanceId());
        assertNotNull(cachedState);
        assertEquals(FlowNodeStatus.WAITING_INPUT, cachedState.getNodeStatus());
        assertTrue(cachedState.getCollectedParams().contains("city"));
    }

    /**
     * 验证重入后从 Redis/H2 恢复参数快照并补齐。
     */
    @Test
    public void executeTestShouldResumeAndCompleteWhenMissingSlotFilled() {
        mockFlow(RESUME_VERSION_ID, fillSlotFlowJson(RESUME_VERSION_ID, slotJson(), 2));
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.emptyMap(), "请问城市是哪里？"))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.singletonMap("city", "北京"), null));

        FlowExecuteResult firstResult = execute(RESUME_VERSION_ID, "我要查天气");
        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(FLOW_CODE, RESUME_VERSION_ID,
                        firstResult.getInstanceId(), "北京", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(secondResult.isFinished());
        assertEquals("完成", secondResult.getReplyText());
        assertNull(readNodeState(firstResult.getInstanceId()));
        FlowNodeInstance node = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, firstResult.getInstanceId(), "fill");
        assertEquals(FlowNodeStatus.COMPLETED.getCode(), node.getNodeStatus());
        assertTrue(node.getCollectedParams().contains("北京"));
    }

    /**
     * 验证超过 maxStayCount 后以 STAY_COUNT_EXCEEDED 结束。
     */
    @Test
    public void executeTestShouldFinishWhenStayCountExceeded() {
        mockFlow(EXCEEDED_VERSION_ID, fillSlotFlowJson(EXCEEDED_VERSION_ID, slotJson(), 1));
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.emptyMap(), "最后一次追问"))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.emptyMap(), "已结束"));

        FlowExecuteResult result = execute(EXCEEDED_VERSION_ID, "不知道");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        assertEquals("已结束", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED.getCode(), instance.getEndReason());
        assertNull(readNodeState(result.getInstanceId()));
    }

    /**
     * 配置流程查询 Mock。
     *
     * @param versionId 流程版本 ID
     * @param flowJson  流程 JSON
     */
    private void mockFlow(Long versionId, String flowJson) {
        mockEffectiveFlow(chatGraphAdminQueryService, FLOW_CODE, versionId, flowJson);
    }

    /**
     * 执行测试流程。
     *
     * @param versionId 流程版本 ID
     * @param userInput 用户输入
     * @return 执行结果
     */
    private FlowExecuteResult execute(Long versionId, String userInput) {
        return flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                FLOW_CODE, versionId, userInput, EngineIntegrationTestSupport.vendorParams()));
    }

    /**
     * 断言 FillSlot 节点状态。
     *
     * @param flowInstanceId 流程实例 ID
     * @param status         期望状态
     * @return 节点实例
     */
    private FlowNodeInstance assertNodeStatus(String flowInstanceId, FlowNodeStatus status) {
        FlowNodeInstance node = EngineIntegrationTestSupport.selectLastNodeInstance(jdbcTemplate, flowInstanceId, "fill");
        assertNotNull(node);
        assertEquals(status.getCode(), node.getNodeStatus());
        return node;
    }

    /**
     * 构建槽位声明 JSON。
     *
     * @return slots JSON
     */
    private String slotJson() {
        return "\"slots\":[{\"name\":\"city\",\"desc\":\"城市\",\"type\":\"string\"}],";
    }

    /**
     * 构建 FillSlot 流程。
     *
     * @param versionId    版本 ID
     * @param slotsJson    slots JSON 片段
     * @param maxStayCount 最大停留次数
     * @return 流程 JSON
     */
    private String fillSlotFlowJson(Long versionId, String slotsJson, int maxStayCount) {
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + versionId, "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"收集城市\",\"id\":\"fill\",\"type\":\"fillSlot\","
                        + "\"config\":{" + slotsJson + "\"collectPrompt\":\"请收集城市\","
                        + "\"maxStayCount\":" + maxStayCount + "}},"
                        + "{\"name\":\"完成\",\"id\":\"done\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"完成\"}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"fill\"},"
                        + "{\"source\":\"fill\",\"type\":\"condition\",\"target\":\"done\","
                        + "\"expression\":\"null\"}");
    }
}
