package cn.caijiajia.textengine.chat.graph.engine.integration;

import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.test.base.BaseIntegrationTest;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

/**
 * SubFlow 与 Return 节点从引擎入口发起的集成测试。
 *
 * @author AI
 * @since 2026-05-21
 */
public class SubFlowReturnEngineIntegrationTest extends BaseIntegrationTest {

    /** 主流程编码。 */
    private static final String MAIN_FLOW_CODE = "itSubMainFlow";

    /** 子流程编码。 */
    private static final String SUB_FLOW_CODE = "itSubChildFlow";

    /** 主流程版本 ID。 */
    private static final Long MAIN_VERSION_ID = 1401L;

    /** 子流程版本 ID。 */
    private static final Long SUB_VERSION_ID = 1402L;

    /** 缺配置版本 ID。 */
    private static final Long MISSING_SUB_FLOW_VERSION_ID = 1403L;

    /** 主流程 Return 版本 ID。 */
    private static final Long MAIN_RETURN_VERSION_ID = 1404L;

    /** 子流程等待恢复版本 ID。 */
    private static final Long WAITING_SUB_FLOW_VERSION_ID = 1405L;

    /** 流程引擎。 */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /** 管理端查询服务。 */
    @MockBean
    private ChatGraphAdminQueryService chatGraphAdminQueryService;

    /** LLM 服务。 */
    @MockBean
    private LlmService llmService;

    /**
     * 初始化 Mock。
     */
    @Before
    public void resetMocks() {
        reset(chatGraphAdminQueryService, llmService);
    }

    /**
     * 验证子流程正常返回后父流程继续执行。
     */
    @Test
    public void executeTestShouldContinueParentAfterSubFlowReturn() {
        mockMainAndSub(MAIN_VERSION_ID, mainFlowJson(MAIN_VERSION_ID, SUB_FLOW_CODE), subReturnFlowJson());
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(slotOrder("已选订单"), null));

        FlowExecuteResult result = execute(MAIN_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        assertEquals("子流程返回: 已选订单", result.getReplyText());
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.SUB_FLOW_ENTER.getCode()));
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.SUB_FLOW_RETURN.getCode()));
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.ENDED.getCode(), instance.getInstanceStatus());
        assertNull(readNodeState(result.getInstanceId()));
    }

    /**
     * 验证子流程配置缺失时按 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void executeTestShouldExitFlowWhenSubFlowCodeMissing() {
        mockEffectiveFlow(chatGraphAdminQueryService, MAIN_FLOW_CODE, MISSING_SUB_FLOW_VERSION_ID,
                mainFlowJson(MISSING_SUB_FLOW_VERSION_ID, ""));

        FlowExecuteResult result = execute(MISSING_SUB_FLOW_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
        assertEquals("", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW.getCode(), instance.getEndReason());
    }

    /**
     * 验证 Return 位于主流程时直接正常结束。
     */
    @Test
    public void executeTestShouldFinishWhenReturnInMainFlow() {
        mockEffectiveFlow(chatGraphAdminQueryService, MAIN_FLOW_CODE, MAIN_RETURN_VERSION_ID, mainReturnFlowJson());

        FlowExecuteResult result = execute(MAIN_RETURN_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        assertNull(result.getReplyText());
        assertEquals(FlowEndReason.COMPLETED.getCode(),
                EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId()).getEndReason());
    }

    /**
     * 验证子流程等待输入后可从 Redis/H2 恢复 frame stack 并继续父流程。
     */
    @Test
    public void executeTestShouldResumeInsideSubFlowAndContinueParent() {
        mockMainAndSub(WAITING_SUB_FLOW_VERSION_ID,
                mainFlowJson(WAITING_SUB_FLOW_VERSION_ID, SUB_FLOW_CODE), subWaitingReturnFlowJson());
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(new LinkedHashMap<String, Object>(), "请选择订单"))
                .thenReturn(EngineIntegrationTestSupport.extracted(slotOrder("恢复订单"), null));

        FlowExecuteResult firstResult = execute(WAITING_SUB_FLOW_VERSION_ID, "开始");

        assertFalse(firstResult.isFinished());
        assertTrue(firstResult.isWaitingInput());
        assertEquals("请选择订单", firstResult.getReplyText());
        assertEquals(2, EngineIntegrationTestSupport.countFrames(jdbcTemplate, firstResult.getInstanceId()));
        NodeExecutionState state = readNodeState(firstResult.getInstanceId());
        assertNotNull(state);
        assertEquals(FlowNodeStatus.WAITING_INPUT, state.getNodeStatus());

        redisClient.getRedisOps().delete("te:flow:inst:" + firstResult.getInstanceId());
        redisClient.getRedisOps().delete("te:flow:frame:" + firstResult.getInstanceId());

        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(MAIN_FLOW_CODE, WAITING_SUB_FLOW_VERSION_ID,
                        firstResult.getInstanceId(), "恢复订单", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(secondResult.isFinished());
        assertEquals("子流程返回: 恢复订单", secondResult.getReplyText());
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_execution_frame WHERE instance_id = ? AND frame_status = 'ACTIVE'",
                Integer.class, firstResult.getInstanceId()).intValue());
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_execution_frame WHERE instance_id = ? AND frame_status = 'COMPLETED'",
                Integer.class, firstResult.getInstanceId()).intValue());
        assertNull(readNodeState(firstResult.getInstanceId()));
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
                MAIN_FLOW_CODE, versionId, userInput, EngineIntegrationTestSupport.vendorParams()));
    }

    /**
     * 配置主流程和子流程 Mock。
     *
     * @param mainVersionId 主流程版本 ID
     * @param mainFlowJson  主流程 JSON
     * @param subFlowJson   子流程 JSON
     */
    private void mockMainAndSub(Long mainVersionId, String mainFlowJson, String subFlowJson) {
        Map<String, EngineIntegrationTestSupport.FlowConfig> configs = new LinkedHashMap<>();
        configs.put(MAIN_FLOW_CODE, EngineIntegrationTestSupport.flowConfig(mainVersionId, mainFlowJson));
        configs.put(SUB_FLOW_CODE, EngineIntegrationTestSupport.flowConfig(SUB_VERSION_ID, subFlowJson));
        mockEffectiveFlows(chatGraphAdminQueryService, configs);
    }

    /**
     * 构建主流程。
     *
     * @param versionId   流程版本 ID
     * @param subFlowCode 子流程编码
     * @return 流程 JSON
     */
    private String mainFlowJson(Long versionId, String subFlowCode) {
        String nodes = "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"子流程\",\"id\":\"subNode\",\"type\":\"subFlow\","
                + "\"config\":{\"subFlowCode\":\"" + subFlowCode + "\",\"inputsMapping\":[]}},"
                + "{\"name\":\"父流程回复\",\"id\":\"afterSub\",\"type\":\"reply\","
                + "\"config\":{\"type\":\"config\",\"reply\":\"子流程返回: {{slot." + SUB_FLOW_CODE
                + ".selectedOrder.name}}\"}}";
        String edges = "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"subNode\"},"
                + "{\"source\":\"subNode\",\"type\":\"condition\",\"target\":\"afterSub\","
                + "\"expression\":\"null\",\"isDefaultBranch\":\"true\"}";
        return EngineIntegrationTestSupport.flowJson(MAIN_FLOW_CODE + versionId, "start", nodes, edges);
    }

    /**
     * 构建主流程 Return 流程。
     *
     * @return 流程 JSON
     */
    private String mainReturnFlowJson() {
        String nodes = "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"主流程返回\",\"id\":\"returnMain\",\"type\":\"return\",\"config\":{}}";
        String edges = "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"returnMain\"}";
        return EngineIntegrationTestSupport.flowJson(MAIN_FLOW_CODE + MAIN_RETURN_VERSION_ID, "start", nodes, edges);
    }

    /**
     * 构建直接返回的子流程。
     *
     * @return 流程 JSON
     */
    private String subReturnFlowJson() {
        String nodes = "{\"name\":\"起始\",\"id\":\"subStart\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"采集订单\",\"id\":\"fillOrder\",\"type\":\"fillSlot\","
                + "\"config\":{\"collectPrompt\":\"提取订单\",\"maxStayCount\":2,"
                + "\"slots\":[{\"name\":\"selectedOrder\",\"desc\":\"订单\",\"type\":\"object\"}]}},"
                + "{\"name\":\"返回\",\"id\":\"returnSub\",\"type\":\"return\","
                + "\"config\":{\"outputs\":[{\"name\":\"selectedOrder\",\"from\":\"slot.selectedOrder\"}]}}";
        String edges = "{\"source\":\"subStart\",\"type\":\"direct\",\"target\":\"fillOrder\"},"
                + "{\"source\":\"fillOrder\",\"type\":\"condition\",\"target\":\"returnSub\","
                + "\"expression\":\"null\",\"isDefaultBranch\":\"true\"}";
        return EngineIntegrationTestSupport.flowJson(SUB_FLOW_CODE, "subStart", nodes, edges);
    }

    /**
     * 构建等待后返回的子流程。
     *
     * @return 流程 JSON
     */
    private String subWaitingReturnFlowJson() {
        String nodes = "{\"name\":\"起始\",\"id\":\"subStart\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"采集订单\",\"id\":\"fillOrder\",\"type\":\"fillSlot\","
                + "\"config\":{\"collectPrompt\":\"提取订单\",\"maxStayCount\":2,"
                + "\"slots\":[{\"name\":\"selectedOrder\",\"desc\":\"订单\",\"type\":\"object\"}]}},"
                + "{\"name\":\"返回\",\"id\":\"returnSub\",\"type\":\"return\","
                + "\"config\":{\"outputs\":[{\"name\":\"selectedOrder\",\"from\":\"slot.selectedOrder\"}]}}";
        String edges = "{\"source\":\"subStart\",\"type\":\"direct\",\"target\":\"fillOrder\"},"
                + "{\"source\":\"fillOrder\",\"type\":\"condition\",\"target\":\"returnSub\","
                + "\"expression\":\"null\",\"isDefaultBranch\":\"true\"}";
        return EngineIntegrationTestSupport.flowJson(SUB_FLOW_CODE, "subStart", nodes, edges);
    }

    /**
     * 构建订单对象。
     *
     * @param name 订单名称
     * @return 订单对象
     */
    private Map<String, Object> order(String name) {
        Map<String, Object> order = new LinkedHashMap<>();
        order.put("name", name);
        return order;
    }

    /**
     * 构建槽位提取结果。
     *
     * @param name 订单名称
     * @return 槽位提取结果
     */
    private Map<String, Object> slotOrder(String name) {
        Map<String, Object> extracted = new LinkedHashMap<>();
        extracted.put("selectedOrder", order(name));
        return extracted;
    }
}
