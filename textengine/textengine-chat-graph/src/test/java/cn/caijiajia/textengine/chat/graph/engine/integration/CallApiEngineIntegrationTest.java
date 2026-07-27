package cn.caijiajia.textengine.chat.graph.engine.integration;

import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiServiceCache;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.test.base.BaseIntegrationTest;
import cn.caijiajia.textengine.chat.graph.test.support.EngineIntegrationTestSupport;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * CallApi 节点从引擎入口发起的集成测试。
 *
 * @author AI
 * @since 2026-05-21
 */
public class CallApiEngineIntegrationTest extends BaseIntegrationTest {

    /** 流程编码。 */
    private static final String FLOW_CODE = "itCallApiFlow";

    /** 服务编码。 */
    private static final String SERVICE_CODE = "itWeatherService";

    /** 缺 service 版本。 */
    private static final Long MISSING_SERVICE_VERSION_ID = 1301L;

    /** 采集版本。 */
    private static final Long COLLECT_VERSION_ID = 1302L;

    /** 成功版本。 */
    private static final Long SUCCESS_VERSION_ID = 1303L;

    /** 失败退出版本。 */
    private static final Long EXIT_FLOW_VERSION_ID = 1304L;

    /** 失败转人工版本。 */
    private static final Long TRANSFER_VERSION_ID = 1305L;

    /** 重试版本。 */
    private static final Long RETRY_VERSION_ID = 1306L;

    /** 流程引擎。 */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /** API 服务配置缓存。 */
    @Autowired
    private ApiServiceCache apiServiceCache;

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
     * 初始化 Mock 与服务配置。
     */
    @Before
    public void resetMocks() {
        reset(chatGraphAdminQueryService, llmService, apiServiceCaller);
        insertApiService(SERVICE_CODE, 0);
    }

    /**
     * 验证配置缺失 service 时以 ERROR_EXIT_FLOW 结束。
     */
    @Test
    public void executeTestShouldExitFlowWhenServiceMissing() {
        mockFlow(MISSING_SERVICE_VERSION_ID, callApiFlowJson(MISSING_SERVICE_VERSION_ID, "", "", "exitFlow", false));

        FlowExecuteResult result = execute(MISSING_SERVICE_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
        assertEquals("", result.getReplyText());
        FlowNodeInstance node = assertNodeStatus(result.getInstanceId(), FlowNodeStatus.COMPLETED);
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, node.getReplyMode());
    }

    /**
     * 验证 collect 参数未齐时等待输入。
     */
    @Test
    public void executeTestShouldWaitWhenCollectParamMissing() {
        mockFlow(COLLECT_VERSION_ID, callApiFlowJson(COLLECT_VERSION_ID, SERVICE_CODE, collectParamJson(),
                "exitFlow", false));
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.emptyMap(), "请问城市是哪里？"));

        FlowExecuteResult result = execute(COLLECT_VERSION_ID, "查天气");

        assertFalse(result.isFinished());
        assertTrue(result.isWaitingInput());
        assertEquals("请问城市是哪里？", result.getReplyText());
        FlowInstance instance = EngineIntegrationTestSupport.selectInstance(jdbcTemplate, result.getInstanceId());
        assertEquals(FlowInstanceStatus.PAUSED.getCode(), instance.getInstanceStatus());
        NodeExecutionState state = readNodeState(result.getInstanceId());
        assertNotNull(state);
        assertEquals(FlowNodeStatus.WAITING_INPUT, state.getNodeStatus());
        assertEquals(Constants.LLM_REPLY_MODE_FOLLOW_UP, state.getReplyMode());
    }

    /**
     * 验证重入后补齐 collect 参数并调用 API。
     */
    @Test
    public void executeTestShouldResumeCollectAndCallApiWhenParamFilled() {
        mockFlow(COLLECT_VERSION_ID, callApiFlowJson(COLLECT_VERSION_ID, SERVICE_CODE, collectParamJson(),
                "exitFlow", true));
        when(llmService.extractParams(any(LlmRequest.class)))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.emptyMap(), "请问城市是哪里？"))
                .thenReturn(EngineIntegrationTestSupport.extracted(Collections.singletonMap("city", "上海"), null));
        when(apiServiceCaller.call(eq(SERVICE_CODE), anyMap(), nullable(String.class),
                nullable(String.class), nullable(String.class)))
                .thenReturn(EngineIntegrationTestSupport.apiSuccess(Collections.singletonMap("weather", "sunny")));

        FlowExecuteResult firstResult = execute(COLLECT_VERSION_ID, "查天气");
        FlowExecuteResult secondResult = flowExecutionEngine.executeTest(
                EngineIntegrationTestSupport.resumeTestCommand(FLOW_CODE, COLLECT_VERSION_ID,
                        firstResult.getInstanceId(), "上海", EngineIntegrationTestSupport.vendorParams()));

        assertTrue(secondResult.isFinished());
        assertEquals("sunny", secondResult.getReplyText());
        assertNull(readNodeState(firstResult.getInstanceId()));
        FlowNodeInstance node = assertNodeStatus(firstResult.getInstanceId(), FlowNodeStatus.COMPLETED);
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, node.getReplyMode());

        ArgumentCaptor<Map> captor = ArgumentCaptor.forClass(Map.class);
        verify(apiServiceCaller).call(eq(SERVICE_CODE), captor.capture(), nullable(String.class),
                nullable(String.class), nullable(String.class));
        assertEquals("上海", captor.getValue().get("city"));
    }

    /**
     * 验证 API 成功后写入 svc 并可被后续回复读取。
     */
    @Test
    public void executeTestShouldWriteSvcVariablesWhenApiSuccess() {
        mockFlow(SUCCESS_VERSION_ID, callApiFlowJson(SUCCESS_VERSION_ID, SERVICE_CODE, literalParamJson(),
                "exitFlow", true));
        when(apiServiceCaller.call(eq(SERVICE_CODE), anyMap(), nullable(String.class),
                nullable(String.class), nullable(String.class)))
                .thenReturn(EngineIntegrationTestSupport.apiSuccess(Collections.singletonMap("weather", "rainy")));

        FlowExecuteResult result = execute(SUCCESS_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals("rainy", result.getReplyText());
        FlowNodeInstance node = assertNodeStatus(result.getInstanceId(), FlowNodeStatus.COMPLETED);
        assertEquals(SERVICE_CODE, node.getNodeCode());
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, node.getReplyMode());
        assertEquals(1, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.SERVICE_CALL.getCode()));
    }

    /**
     * 验证 API 失败且策略 exitFlow 时返回异常话术并结束。
     */
    @Test
    public void executeTestShouldExitFlowWhenApiFailureAndStrategyExitFlow() {
        mockFlow(EXIT_FLOW_VERSION_ID, callApiFlowJson(EXIT_FLOW_VERSION_ID, SERVICE_CODE, literalParamJson(),
                "exitFlow", false));
        when(apiServiceCaller.call(eq(SERVICE_CODE), anyMap(), nullable(String.class),
                nullable(String.class), nullable(String.class)))
                .thenReturn(EngineIntegrationTestSupport.apiFailure("timeout"));

        FlowExecuteResult result = execute(EXIT_FLOW_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ERROR_EXIT_FLOW, result.getFinishReason());
        assertEquals("服务暂不可用", result.getReplyText());
        FlowNodeInstance node = assertNodeStatus(result.getInstanceId(), FlowNodeStatus.COMPLETED);
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, node.getReplyMode());
    }

    /**
     * 验证 API 失败且策略 transferToHuman 时以 ERROR_TRANSFER_TO_HUMAN 结束。
     */
    @Test
    public void executeTestShouldTransferToHumanWhenApiFailureAndStrategyTransfer() {
        mockFlow(TRANSFER_VERSION_ID, callApiFlowJson(TRANSFER_VERSION_ID, SERVICE_CODE, literalParamJson(),
                "transferToHuman", false));
        when(apiServiceCaller.call(eq(SERVICE_CODE), anyMap(), nullable(String.class),
                nullable(String.class), nullable(String.class)))
                .thenReturn(EngineIntegrationTestSupport.apiFailure("timeout"));

        FlowExecuteResult result = execute(TRANSFER_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
        assertEquals("服务暂不可用", result.getReplyText());
        FlowNodeInstance node = assertNodeStatus(result.getInstanceId(), FlowNodeStatus.COMPLETED);
        assertEquals(Constants.LLM_REPLY_MODE_FINAL, node.getReplyMode());
    }

    /**
     * 验证 retry：前一次失败后一次成功。
     */
    @Test
    public void executeTestShouldRetryAndSucceed() {
        insertApiService(SERVICE_CODE, 1);
        mockFlow(RETRY_VERSION_ID, callApiFlowJson(RETRY_VERSION_ID, SERVICE_CODE, literalParamJson(),
                "exitFlow", true));
        when(apiServiceCaller.call(eq(SERVICE_CODE), anyMap(), nullable(String.class),
                nullable(String.class), nullable(String.class)))
                .thenReturn(EngineIntegrationTestSupport.apiFailure("first"))
                .thenReturn(EngineIntegrationTestSupport.apiSuccess(Collections.singletonMap("weather", "cloudy")));

        FlowExecuteResult result = execute(RETRY_VERSION_ID, "开始");

        assertTrue(result.isFinished());
        assertEquals("cloudy", result.getReplyText());
        verify(apiServiceCaller, times(2))
                .call(eq(SERVICE_CODE), anyMap(), nullable(String.class),
                        nullable(String.class), nullable(String.class));
        assertEquals(2, EngineIntegrationTestSupport.countLogs(
                jdbcTemplate, result.getInstanceId(), DebugLogType.SERVICE_CALL.getCode()));
    }

    /**
     * 插入 API 服务配置。
     *
     * @param serviceCode 服务编码
     * @param retry       重试次数
     */
    private void insertApiService(String serviceCode, int retry) {
        jdbcTemplate.update("MERGE INTO api_service (tenant_code, service_code, service_name, method, url, "
                        + "timeout_ms, retry, created_by, updated_by, created_at, updated_at) "
                        + "KEY(service_code) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                EngineIntegrationTestSupport.TENANT_CODE, serviceCode, "天气服务", "POST",
                "http://localhost/weather", 3000, retry, "SYS", "SYS");
        apiServiceCache.invalidate(serviceCode);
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
     * 断言 API 节点状态。
     *
     * @param flowInstanceId 流程实例 ID
     * @param status         期望状态
     * @return 节点实例
     */
    private FlowNodeInstance assertNodeStatus(String flowInstanceId, FlowNodeStatus status) {
        FlowNodeInstance node = EngineIntegrationTestSupport.selectLastNodeInstance(
                jdbcTemplate, flowInstanceId, SERVICE_CODE);
        assertNotNull(node);
        assertEquals(status.getCode(), node.getNodeStatus());
        return node;
    }

    /**
     * 构建 collect 参数 JSON。
     *
     * @return 参数 JSON
     */
    private String collectParamJson() {
        return "\"params\":[{\"name\":\"city\",\"mode\":\"collect\",\"desc\":\"城市\",\"type\":\"string\"}],";
    }

    /**
     * 构建 literal 参数 JSON。
     *
     * @return 参数 JSON
     */
    private String literalParamJson() {
        return "\"params\":[{\"name\":\"city\",\"mode\":\"literal\",\"value\":\"北京\",\"type\":\"string\"}],";
    }

    /**
     * 构建 CallApi 流程。
     *
     * @param versionId         版本 ID
     * @param service           服务编码
     * @param paramsJson        参数 JSON 片段
     * @param exceptionHandling 异常策略
     * @param includeSuccess    是否包含成功回复节点
     * @return 流程 JSON
     */
    private String callApiFlowJson(Long versionId, String service, String paramsJson,
                                   String exceptionHandling, boolean includeSuccess) {
        String nodes = "{\"name\":\"起始\",\"id\":\"start\",\"type\":\"start\",\"config\":{}},"
                + "{\"name\":\"调用服务\",\"id\":\"" + SERVICE_CODE + "\",\"type\":\"callApi\","
                + "\"config\":{\"service\":\"" + service + "\","
                + paramsJson
                + "\"collectPrompt\":\"请收集城市\",\"maxStayCount\":2,"
                + "\"exceptionHandling\":\"" + exceptionHandling + "\","
                + "\"exceptionReply\":\"服务暂不可用\"}}";
        String edges = "{\"source\":\"start\",\"type\":\"direct\",\"target\":\"" + SERVICE_CODE + "\"}";
        if (includeSuccess) {
            nodes += ",{\"name\":\"成功回复\",\"id\":\"successReply\",\"type\":\"reply\","
                    + "\"config\":{\"type\":\"config\","
                    + "\"reply\":\"{{svc." + SERVICE_CODE + ".output.weather}}\"}}";
            edges += ",{\"source\":\"" + SERVICE_CODE + "\",\"type\":\"condition\","
                    + "\"target\":\"successReply\",\"expression\":\"null\"}";
        }
        return EngineIntegrationTestSupport.flowJson(FLOW_CODE + versionId, "start", nodes, edges);
    }
}
