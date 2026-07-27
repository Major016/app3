package cn.caijiajia.textengine.chat.graph.test.support;

import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryResp;
import cn.caijiajia.textengine.chat.graph.admin.model.FlowVersionWithSamplingModel;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowTestCommand;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import com.alibaba.fastjson.JSON;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 引擎集成测试辅助方法。
 *
 * @author AI
 * @since 2026-05-21
 */
public final class EngineIntegrationTestSupport {

    /** 默认租户。 */
    public static final String TENANT_CODE = "T001";

    /** 默认会话。 */
    public static final String SESSION_ID = "S001";

    /** 默认用户。 */
    public static final String UID = "U001";

    /**
     * 流程版本配置。
     *
     * @author AI
     * @since 2026-05-21
     */
    public static class FlowConfig {

        /** 流程版本 ID。 */
        private final Long flowVersionId;

        /** 流程 JSON。 */
        private final String flowJson;

        /**
         * 构造流程版本配置。
         *
         * @param flowVersionId 流程版本 ID
         * @param flowJson      流程 JSON
         */
        public FlowConfig(Long flowVersionId, String flowJson) {
            this.flowVersionId = flowVersionId;
            this.flowJson = flowJson;
        }

        /**
         * 获取流程版本 ID。
         *
         * @return 流程版本 ID
         */
        public Long getFlowVersionId() {
            return flowVersionId;
        }

        /**
         * 获取流程 JSON。
         *
         * @return 流程 JSON
         */
        public String getFlowJson() {
            return flowJson;
        }
    }

    /**
     * 构建流程版本配置。
     *
     * @param flowVersionId 流程版本 ID
     * @param flowJson      流程 JSON
     * @return 流程版本配置
     */
    public static FlowConfig flowConfig(Long flowVersionId, String flowJson) {
        return new FlowConfig(flowVersionId, flowJson);
    }

    /**
     * 禁止实例化。
     */
    private EngineIntegrationTestSupport() {
    }

    /**
     * 构建测试执行命令。
     *
     * @param flowCode      流程编码
     * @param flowVersionId 流程版本 ID
     * @param userInput     用户输入
     * @param vendorParams  随路参数
     * @return 测试执行命令
     */
    public static FlowTestCommand testCommand(String flowCode, Long flowVersionId,
                                              String userInput, Map<String, Object> vendorParams) {
        return FlowTestCommand.builder()
                .flowCode(flowCode)
                .flowVersionId(flowVersionId)
                .testScenario("integration")
                .tenantCode(TENANT_CODE)
                .sessionId(SESSION_ID)
                .userInput(userInput)
                .vendorParams(vendorParams)
                .build();
    }

    /**
     * 构建测试执行命令。
     *
     * @param flowCode      流程编码
     * @param flowVersionId 流程版本 ID
     * @param sessionId     会话 ID
     * @param userInput     用户输入
     * @param vendorParams  随路参数
     * @return 测试执行命令
     */
    public static FlowTestCommand testCommand(String flowCode, Long flowVersionId, String sessionId,
                                              String userInput, Map<String, Object> vendorParams) {
        FlowTestCommand command = testCommand(flowCode, flowVersionId, userInput, vendorParams);
        command.setSessionId(sessionId);
        return command;
    }

    /**
     * 构建测试续执行命令。
     *
     * @param flowCode       流程编码
     * @param flowVersionId  流程版本 ID
     * @param flowInstanceId 流程实例 ID
     * @param userInput      用户输入
     * @param vendorParams   随路参数
     * @return 测试执行命令
     */
    public static FlowTestCommand resumeTestCommand(String flowCode, Long flowVersionId,
                                                    String flowInstanceId, String userInput,
                                                    Map<String, Object> vendorParams) {
        FlowTestCommand command = testCommand(flowCode, flowVersionId, userInput, vendorParams);
        command.setFlowInstanceId(flowInstanceId);
        return command;
    }

    /**
     * 构建生产执行命令。
     *
     * @param flowCode     流程编码
     * @param userInput    用户输入
     * @param vendorParams 随路参数
     * @return 生产执行命令
     */
    public static FlowExecuteCommand prodCommand(String flowCode, String userInput,
                                                 Map<String, Object> vendorParams) {
        return FlowExecuteCommand.builder()
                .flowCode(flowCode)
                .uid(UID)
                .tenantCode(TENANT_CODE)
                .sessionId(SESSION_ID)
                .userInput(userInput)
                .vendorParams(vendorParams)
                .build();
    }

    /**
     * 构建有效流程响应。
     *
     * @param flowCode      流程编码
     * @param flowVersionId 流程版本 ID
     * @param flowJson      流程 JSON
     * @return 有效流程响应
     */
    public static EffectiveFlowQueryResp effectiveFlow(String flowCode, Long flowVersionId, String flowJson) {
        FlowVersionWithSamplingModel version = FlowVersionWithSamplingModel.builder()
                .flowVersionId(flowVersionId)
                .version(flowVersionId.intValue())
                .flowName("测试流程")
                .flowLevel("INTELLIGENT")
                .status(FlowVersionStatus.PUBLISHED)
                .configContent(flowJson)
                .samplingConfigs(Collections.emptyList())
                .build();
        return EffectiveFlowQueryResp.builder()
                .flowCode(flowCode)
                .versions(Collections.singletonList(version))
                .build();
    }

    /**
     * 构建成功的意图分类响应。
     *
     * @param matchedTo 命中的目标节点
     * @return LLM 响应
     */
    public static LlmResponse intentHit(String matchedTo) {
        return LlmResponse.builder().success(true).matchedTo(matchedTo).build();
    }

    /**
     * 构建未命中的意图分类响应。
     *
     * @param reply 追问回复
     * @return LLM 响应
     */
    public static LlmResponse intentMiss(String reply) {
        return LlmResponse.builder().success(true).reply(reply).build();
    }

    /**
     * 构建参数提取响应。
     *
     * @param extracted 提取结果
     * @param reply     回复文本
     * @return LLM 响应
     */
    public static LlmResponse extracted(Map<String, Object> extracted, String reply) {
        return LlmResponse.builder().success(true).extracted(extracted).reply(reply).build();
    }

    /**
     * 构建 API 成功响应。
     *
     * @param body 响应体
     * @return API 响应
     */
    public static ApiCallResponse apiSuccess(Object body) {
        return ApiCallResponse.builder().success(true).responseBody(body).httpStatus(200).durationMs(1L).build();
    }

    /**
     * 构建 API 失败响应。
     *
     * @param message 错误消息
     * @return API 响应
     */
    public static ApiCallResponse apiFailure(String message) {
        return ApiCallResponse.builder().success(false).errorMessage(message).httpStatus(500).durationMs(1L).build();
    }

    /**
     * 查询流程实例。
     *
     * @param jdbcTemplate  JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @return 流程实例
     */
    public static FlowInstance selectInstance(JdbcTemplate jdbcTemplate, String flowInstanceId) {
        return jdbcTemplate.queryForObject("SELECT * FROM flow_instance WHERE instance_id = ?",
                BeanPropertyRowMapper.newInstance(FlowInstance.class), flowInstanceId);
    }

    /**
     * 查询节点实例列表。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @return 节点实例列表
     */
    public static List<FlowNodeInstance> selectNodeInstances(JdbcTemplate jdbcTemplate, String flowInstanceId) {
        return jdbcTemplate.query("SELECT * FROM flow_node_instance WHERE instance_id = ? ORDER BY seq_no, id",
                BeanPropertyRowMapper.newInstance(FlowNodeInstance.class), flowInstanceId);
    }

    /**
     * 查询指定节点实例。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @param nodeCode       节点编码
     * @return 节点实例
     */
    public static FlowNodeInstance selectLastNodeInstance(JdbcTemplate jdbcTemplate,
                                                           String flowInstanceId,
                                                           String nodeCode) {
        List<FlowNodeInstance> instances = jdbcTemplate.query(
                "SELECT * FROM flow_node_instance WHERE instance_id = ? AND node_code = ? ORDER BY id DESC",
                BeanPropertyRowMapper.newInstance(FlowNodeInstance.class), flowInstanceId, nodeCode);
        return instances.isEmpty() ? null : instances.get(0);
    }

    /**
     * 查询节点日志。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @return 节点日志列表
     */
    public static List<FlowNodeInstanceLog> selectLogs(JdbcTemplate jdbcTemplate, String flowInstanceId) {
        return jdbcTemplate.query("SELECT * FROM flow_node_instance_log WHERE instance_id = ? ORDER BY id",
                BeanPropertyRowMapper.newInstance(FlowNodeInstanceLog.class), flowInstanceId);
    }

    /**
     * 查询指定类型日志数量。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @param logType        日志类型
     * @return 日志数量
     */
    public static int countLogs(JdbcTemplate jdbcTemplate, String flowInstanceId, String logType) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_node_instance_log WHERE instance_id = ? AND log_type = ?",
                Integer.class, flowInstanceId, logType);
        return count == null ? 0 : count;
    }

    /**
     * 查询流程帧数量。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @return 帧数量
     */
    public static int countFrames(JdbcTemplate jdbcTemplate, String flowInstanceId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_execution_frame WHERE instance_id = ?",
                Integer.class, flowInstanceId);
        return count == null ? 0 : count;
    }

    /**
     * 查询指定状态的流程帧数量。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @param frameStatus    帧状态
     * @return 帧数量
     */
    public static int countFramesByStatus(JdbcTemplate jdbcTemplate, String flowInstanceId, String frameStatus) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_execution_frame WHERE instance_id = ? AND frame_status = ?",
                Integer.class, flowInstanceId, frameStatus);
        return count == null ? 0 : count;
    }

    /**
     * 查询流程消息表记录数。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @return 消息数量
     */
    public static int countFlowMessages(JdbcTemplate jdbcTemplate, String flowInstanceId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_message WHERE flow_serial = ?",
                Integer.class, flowInstanceId);
        return count == null ? 0 : count;
    }

    /**
     * 查询指定节点的快照数量。
     *
     * @param jdbcTemplate   JDBC 模板
     * @param flowInstanceId 流程实例 ID
     * @param nodeCode       节点编码
     * @return 节点快照数量
     */
    public static int countNodeInstances(JdbcTemplate jdbcTemplate, String flowInstanceId, String nodeCode) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flow_node_instance WHERE instance_id = ? AND node_code = ?",
                Integer.class, flowInstanceId, nodeCode);
        return count == null ? 0 : count;
    }

    /**
     * 断言流程已结束并返回实例。
     *
     * @param jdbcTemplate JDBC 模板
     * @param result       执行结果
     * @param reasonCode   结束原因编码
     * @return 流程实例
     */
    public static FlowInstance assertEnded(JdbcTemplate jdbcTemplate, FlowExecuteResult result, String reasonCode) {
        FlowInstance instance = selectInstance(jdbcTemplate, result.getInstanceId());
        org.junit.Assert.assertTrue(result.isFinished());
        org.junit.Assert.assertEquals(reasonCode, instance.getEndReason());
        return instance;
    }

    /**
     * 构建画布 JSON。
     *
     * @param flowCode    流程编码
     * @param startNodeId 开始节点 ID
     * @param nodesJson   节点 JSON
     * @param edgesJson   边 JSON
     * @return 画布 JSON 字符串
     */
    public static String flowJson(String flowCode, String startNodeId, String nodesJson, String edgesJson) {
        return "{\"startNodeId\":\"" + startNodeId + "\",\"schemaVersion\":\"1.0\","
                + "\"flowCode\":\"" + flowCode + "\",\"nodes\":[" + nodesJson + "],"
                + "\"edges\":[" + edgesJson + "]}";
    }

    /**
     * 将对象序列化为 JSON。
     *
     * @param value 对象
     * @return JSON 字符串
     */
    public static String json(Object value) {
        return JSON.toJSONString(value);
    }

    /**
     * 清理引擎持久化表。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public static void cleanEngineTables(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute("DELETE FROM flow_node_instance_log");
        jdbcTemplate.execute("DELETE FROM flow_node_instance");
        jdbcTemplate.execute("DELETE FROM flow_execution_frame");
        jdbcTemplate.execute("DELETE FROM flow_message");
        jdbcTemplate.execute("DELETE FROM flow_instance");
        jdbcTemplate.execute("DELETE FROM api_service");
    }

    /**
     * 默认 vendor 参数。
     *
     * @return vendor 参数
     */
    public static Map<String, Object> vendorParams() {
        return Collections.singletonMap("uid", UID);
    }

    /**
     * 构建可变 vendor 参数。
     *
     * @param pairs 键值对，偶数下标为 key，奇数下标为 value
     * @return vendor 参数
     */
    public static Map<String, Object> vendorParams(Object... pairs) {
        Map<String, Object> params = new HashMap<>();
        params.put("uid", UID);
        if (pairs == null) {
            return params;
        }
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            params.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return params;
    }
}
