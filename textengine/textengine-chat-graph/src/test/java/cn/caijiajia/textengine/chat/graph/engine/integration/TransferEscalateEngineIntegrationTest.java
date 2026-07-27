package cn.caijiajia.textengine.chat.graph.engine.integration;

import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.test.base.BaseIntegrationTest;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.reset;

/**
 * TransferToHuman 与 Escalate 节点从引擎入口发起的集成测试。
 *
 * @author AI
 * @since 2026-05-21
 */
public class TransferEscalateEngineIntegrationTest extends BaseIntegrationTest {

    /** 流程编码。 */
    private static final String FLOW_CODE = "itTransferEscalateFlow";

    /** 转人工版本 ID。 */
    private static final Long TRANSFER_VERSION_ID = 1501L;

    /** 转人工参数缺失版本 ID。 */
    private static final Long TRANSFER_MISSING_PARAM_VERSION_ID = 1502L;

    /** 升级版本 ID。 */
    private static final Long ESCALATE_VERSION_ID = 1503L;

    /** 空升级版本 ID。 */
    private static final Long EMPTY_ESCALATE_VERSION_ID = 1504L;

    /** 流程引擎。 */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /** 管理端查询服务。 */
    @MockBean
    private ChatGraphAdminQueryService chatGraphAdminQueryService;

    /**
     * 初始化 Mock。
     */
    @Before
    public void resetMocks() {
        reset(chatGraphAdminQueryService);
    }

    /**
     * 验证转人工模板渲染、结束原因和日志落库。
     */
    @Test
    public void executeTestShouldTransferToHumanWithRenderedReply() {
        mockFlow(TRANSFER_VERSION_ID, transferFlowJson(TRANSFER_VERSION_ID,
                "\"reason\":\"需要人工处理\",\"reply\":\"已为{{vendorParam.uid}}转人工\","
                        + "\"params\":[{\"name\":\"uid\",\"from\":\"vendorParam.uid\"}]"));

        FlowExecuteResult result = execute(TRANSFER_VERSION_ID);

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("已为U001转人工", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.ENDED.getCode(), instance.getInstanceStatus());
        assertEquals("需要人工处理", instance.getTransferReason());
        assertEquals(0, EngineIntegrationTestSupport.countFramesByStatus(
                jdbcTemplate, result.getInstanceId(), FrameStatus.ACTIVE.getCode()));
        assertEquals(0, EngineIntegrationTestSupport.countFlowMessages(jdbcTemplate, result.getInstanceId()));
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.TRANSFER_TO_HUMAN.getCode()));
        assertNodeStatus(result.getInstanceId(), "transferNode");
    }

    /**
     * 验证转人工参数路径不存在时不阻断流程。
     */
    @Test
    public void executeTestShouldTransferWhenParamPathMissing() {
        mockFlow(TRANSFER_MISSING_PARAM_VERSION_ID, transferFlowJson(TRANSFER_MISSING_PARAM_VERSION_ID,
                "\"reason\":\"参数缺失仍转人工\",\"reply\":\"转人工\","
                        + "\"params\":[{\"name\":\"missing\",\"from\":\"vendorParam.notExists.value\"}]"));

        FlowExecuteResult result = execute(TRANSFER_MISSING_PARAM_VERSION_ID);

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("转人工", result.getReplyText());
        assertEquals("参数缺失仍转人工",
                EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId()).getTransferReason());
    }

    /**
     * 验证升级模板渲染、目标流程和原因落库。
     */
    @Test
    public void executeTestShouldEscalateWithRenderedReply() {
        mockFlow(ESCALATE_VERSION_ID, escalateFlowJson(ESCALATE_VERSION_ID,
                "\"targetFlow\":\"targetFlowA\",\"reason\":\"升级到专属流程\","
                        + "\"reply\":\"已为{{vendorParam.uid}}升级\","
                        + "\"params\":[{\"name\":\"uid\",\"from\":\"vendorParam.uid\"}]"));

        FlowExecuteResult result = execute(ESCALATE_VERSION_ID);

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ESCALATE, result.getFinishReason());
        assertEquals("已为U001升级", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals("targetFlowA", instance.getEscalateTarget());
        assertEquals("升级到专属流程", instance.getEscalateReason());
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.ESCALATE.getCode()));
        assertNodeStatus(result.getInstanceId(), "escalateNode");
    }

    /**
     * 验证升级配置为空时空回复并以 ESCALATE 结束。
     */
    @Test
    public void executeTestShouldEscalateWithEmptyConfig() {
        mockFlow(EMPTY_ESCALATE_VERSION_ID, escalateFlowJson(EMPTY_ESCALATE_VERSION_ID, ""));

        FlowExecuteResult result = execute(EMPTY_ESCALATE_VERSION_ID);

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ESCALATE, result.getFinishReason());
        assertEquals("", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals("", instance.getEscalateTarget());
        assertEquals("", instance.getEscalateReason());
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
     * @return 执行结果
     */
    private FlowExecuteResult execute(Long versionId) {
        return flowExecutionEngine.executeTest(EngineIntegrationTestSupport.testCommand(
                FLOW_CODE, versionId, "开始", EngineIntegrationTestSupport.vendorParams()));
    }

    /**
     * 断言节点状态。
     *
     * @param flowInstanceId 流程实例 ID
     * @param nodeCode       节点编码
     */
    private void assertNodeStatus(String flowInstanceId, String nodeCode) {
        FlowNodeInstance node = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, flowInstanceId, nodeCode);
        assertEquals(FlowNodeStatus.COMPLETED.getCode(), node.getNodeStatus());
    }

    /**
     * 构建转人工流程。
     *
     * @param versionId 版本 ID
     * @param config    节点配置 JSON 片段
     * @return 流程 JSON
     */
    private String transferFlowJson(Long versionId, String config) {
        String nodes = "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"转人工\",\"id\":\"transferNode\",\"type\":\"transferToHuman\","
                + "\"config\":{" + config + "}}";
        String edges = "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"transferNode\"}";
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + versionId, "start", nodes, edges);
    }

    /**
     * 构建升级流程。
     *
     * @param versionId 版本 ID
     * @param config    节点配置 JSON 片段
     * @return 流程 JSON
     */
    private String escalateFlowJson(Long versionId, String config) {
        String nodes = "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"升级\",\"id\":\"escalateNode\",\"type\":\"escalate\","
                + "\"config\":{" + config + "}}";
        String edges = "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"escalateNode\"}";
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + versionId, "start", nodes, edges);
    }
}
