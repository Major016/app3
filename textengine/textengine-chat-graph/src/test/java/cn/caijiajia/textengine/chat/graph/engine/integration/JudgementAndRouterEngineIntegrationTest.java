package cn.caijiajia.textengine.chat.graph.engine.integration;

import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.test.base.BaseIntegrationTest;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.reset;

/**
 * 判断节点与路由器从引擎入口发起的集成测试。
 *
 * @author AI
 * @since 2026-05-21
 */
public class JudgementAndRouterEngineIntegrationTest extends BaseIntegrationTest {

    /** 判断流程编码。 */
    private static final String FLOW_CODE = "itJudgementFlow";

    /** 条件命中流程版本 ID。 */
    private static final Long HIT_VERSION_ID = 1101L;

    /** 默认分支流程版本 ID。 */
    private static final Long DEFAULT_VERSION_ID = 1102L;

    /** 无出边流程版本 ID。 */
    private static final Long NO_EDGE_VERSION_ID = 1103L;

    /** 非法表达式流程版本 ID。 */
    private static final Long BAD_TARGET_VERSION_ID = 1104L;

    /** 流程引擎。 */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /** 管理端查询服务。 */
    @MockBean
    private ChatGraphAdminQueryService chatGraphAdminQueryService;

    /** 外部 API 调用器。 */
    @MockBean
    private ApiServiceCaller apiServiceCaller;

    /**
     * 初始化 Mock。
     */
    @Before
    public void resetMocks() {
        reset(chatGraphAdminQueryService, apiServiceCaller);
    }

    /**
     * 验证 JUDGEMENT 条件命中分支后继续执行目标回复节点。
     */
    @Test
    public void executeTestShouldRouteToMatchedConditionBranch() {
        mockFlow(HIT_VERSION_ID, conditionFlowJson(HIT_VERSION_ID, "vendorParam.vip == 1"));

        FlowExecuteResult result = execute(HIT_VERSION_ID, EngineIntegrationTestSupport.vendorParams("vip", 1));

        assertTrue(result.isFinished());
        assertEquals("VIP命中", result.getReplyText());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        assertNode("vipReply", result.getInstanceId(), FlowNodeStatus.COMPLETED);
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.CONDITION_EVAL.getCode()));
    }

    /**
     * 验证条件不命中时走 default 分支。
     */
    @Test
    public void executeTestShouldRouteToDefaultConditionBranch() {
        mockFlow(DEFAULT_VERSION_ID, conditionFlowJson(DEFAULT_VERSION_ID, "vendorParam.vip == 1"));

        FlowExecuteResult result = execute(DEFAULT_VERSION_ID, EngineIntegrationTestSupport.vendorParams("vip", 0));

        assertTrue(result.isFinished());
        assertEquals("默认分支", result.getReplyText());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        assertNode("defaultReply", result.getInstanceId(), FlowNodeStatus.COMPLETED);
    }

    /**
     * 验证无可路由边时拓扑自然结束。
     */
    @Test
    public void executeTestShouldFinishWhenJudgementHasNoOutgoingEdges() {
        mockFlow(NO_EDGE_VERSION_ID, noEdgeFlowJson());

        FlowExecuteResult result = execute(NO_EDGE_VERSION_ID, EngineIntegrationTestSupport.vendorParams());

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.COMPLETED, result.getFinishReason());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.ENDED.getCode(), instance.getInstanceStatus());
        assertEquals("judge", instance.getCurrentNodeInstanceId() == null ? null
                : EngineIntegrationTestSupport.selectLastNodeInstance(jdbcTemplate, result.getInstanceId(), "judge").getNodeCode());
    }

    /**
     * 验证条件表达式返回非 boolean 时按 engine error 结束。
     */
    @Test
    public void executeTestShouldEndWithEngineErrorWhenConditionExpressionReturnsIllegalType() {
        mockFlow(BAD_TARGET_VERSION_ID, badTargetFlowJson());

        FlowExecuteResult result = execute(BAD_TARGET_VERSION_ID, EngineIntegrationTestSupport.vendorParams("vip", 1));

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ERROR, result.getFinishReason());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowEndReason.ERROR.getCode(), instance.getEndReason());
        assertTrue(EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.ERROR.getCode()) > 0);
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
     * @param versionId    流程版本 ID
     * @param vendorParams 随路参数
     * @return 执行结果
     */
    private FlowExecuteResult execute(Long versionId, java.util.Map<String, Object> vendorParams) {
        return flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                FLOW_CODE, versionId, "开始", vendorParams));
    }

    /**
     * 断言节点状态。
     *
     * @param nodeCode       节点编码
     * @param flowInstanceId 流程实例 ID
     * @param status         期望状态
     */
    private void assertNode(String nodeCode, String flowInstanceId, FlowNodeStatus status) {
        FlowNodeInstance node = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, flowInstanceId, nodeCode);
        assertNotNull(node);
        assertEquals(status.getCode(), node.getNodeStatus());
    }

    /**
     * 构建条件分支流程。
     *
     * @param versionId  版本 ID
     * @param expression 条件表达式
     * @return 流程 JSON
     */
    private String conditionFlowJson(Long versionId, String expression) {
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + versionId, "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"判断\",\"id\":\"judge\",\"type\":\"judgement\",\"config\":{}},"
                        + "{\"name\":\"VIP\",\"id\":\"vipReply\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"VIP命中\"}},"
                        + "{\"name\":\"默认\",\"id\":\"defaultReply\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"默认分支\"}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"judge\"},"
                        + "{\"source\":\"judge\",\"type\":\"condition\",\"target\":\"vipReply\","
                        + "\"expression\":\"" + expression + "\"},"
                        + "{\"source\":\"judge\",\"type\":\"condition\",\"target\":\"defaultReply\","
                        + "\"expression\":\"null\"}");
    }

    /**
     * 构建无出边流程。
     *
     * @return 流程 JSON
     */
    private String noEdgeFlowJson() {
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + "NoEdge", "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"判断\",\"id\":\"judge\",\"type\":\"judgement\",\"config\":{}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"judge\"}");
    }

    /**
     * 构建非法条件表达式结果流程。
     *
     * @return 流程 JSON
     */
    private String badTargetFlowJson() {
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + "BadTarget", "start",
                "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                        + "{\"name\":\"判断\",\"id\":\"judge\",\"type\":\"judgement\",\"config\":{}},"
                        + "{\"name\":\"回复\",\"id\":\"reply\",\"type\":\"reply\","
                        + "\"config\":{\"type\":\"config\",\"reply\":\"不会到达\"}}",
                "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"judge\"},"
                        + "{\"source\":\"judge\",\"type\":\"condition\",\"target\":\"reply\","
                        + "\"expression\":\"1\"}");
    }
}
