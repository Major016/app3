package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionApiLogBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.DecisionApiStatus;
import cn.caijiajia.collectioncore.domain.enums.aidecision.EventType;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ExecutionTimelineStatus;
import cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventDecisionRecord;
import cn.caijiajia.collectioncore.repository.aidecision.DecisionApiLogRepository;
import cn.caijiajia.collectioncore.repository.aidecision.EventDecisionRecordRepository;
import cn.caijiajia.collectioncore.util.PooledHttpClientUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.config.RequestConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 小脑决策服务
 * <p>
 * 对接小脑（Cerebellum）的两个决策接口，负责：
 * <ul>
 *   <li>定时触发：业务系统按大脑 action_schedule 或小脑上一次 next_action 注册的 Job 到期后调用</li>
 *   <li>事件触发：业务系统在事件（动作执行结果、还款、投诉等）发生后调用</li>
 * </ul>
 * 调用小脑 API 前先写入决策日志（status 为空），调用成功后更新响应信息。
 * 接口立即返回同步 ack（含 action_serial），实际决策结果通过 Kafka 异步投递。
 * </p>
 *
 * @author claude
 * @date 2026/05/11
 */
@Service
@Slf4j
public class CerebellumDecisionService {

    @Autowired
    private PooledHttpClientUtil pooledHttpClientUtil;

    @Autowired
    private DecisionApiLogRepository decisionApiLogRepository;

    @Autowired
    private EventDecisionRecordRepository eventDecisionRecordRepository;

    @Autowired
    private Configs configs;

    // ==================== 小脑 API 路径 ====================

    private static final String ON_TIMER_PATH = "/cerebellum/on_timer";
    private static final String ON_EVENT_PATH = "/cerebellum/on_event";

    // ==================== 小脑响应字段 ====================

    private static final String RESP_CODE = "resp_code";
    private static final String RESP_MSG = "resp_msg";
    private static final String CASE_ID = "case_id";
    private static final String UID = "uid";
    private static final String ACTION_SERIAL = "action_serial";

    // ==================== 定时触发 ====================

    /**
     * 定时触发小脑决策
     * <p>
     * 业务系统按大脑 action_schedule 或小脑上一次 next_action 注册的 Job 到期后调用。
     * context 和 today_events 由小脑自行从特征平台和记忆系统拉取，业务系统无需传入。
     * </p>
     *
     * @param caseId 案件号
     * @param uid    用户 ID
     * @return 小脑同步响应，包含 action_serial 用于关联后续 Kafka 异步结果；调用失败返回 null
     */
    public CerebellumAckResponse triggerOnTimer(String caseId, String uid) {
        if (StringUtils.isBlank(caseId)) {
            log.warn("triggerOnTimer: caseId 为空");
            return null;
        }

        // 组装请求体
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put(CASE_ID, caseId);
        requestBody.put(UID, uid);
        String requestJson = JSON.toJSONString(requestBody);

        // 调用小脑 API
        return doCall(caseId, uid, TriggerType.ON_TIMER.getCode(), null, requestJson, ON_TIMER_PATH);
    }

    // ==================== 事件触发 ====================

    /**
     * 事件触发小脑决策
     * <p>
     * 业务系统在事件发生后调用。接口幂等，相同 action_id 的 ACTION_RESULT 重复投递安全。
     * </p>
     *
     * @param caseId     案件号
     * @param uid        用户 ID
     * @param eventType  事件类型
     * @param actionId   动作 ID（ACTION_RESULT 时必填）
     * @param resultCode 执行结果码（可选）
     * @param detail     附加详情（可选）
     * @param occurredAt 事件发生时间，格式 yyyy-MM-dd HH:mm:ss
     * @return 小脑同步响应，包含 action_serial；调用失败返回 null
     */
    public CerebellumAckResponse triggerOnEvent(String caseId, String uid, EventType eventType,
                                                 String actionId, String resultCode,
                                                 Object detail, String occurredAt) {
        if (StringUtils.isBlank(caseId)) {
            log.warn("triggerOnEvent: caseId 为空");
            return null;
        }
        if (eventType == null) {
            log.warn("triggerOnEvent: eventType 为空, caseId={}", caseId);
            return null;
        }

        // 组装请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put(CASE_ID, caseId);
        requestBody.put(UID, uid);

        Map<String, Object> event = new HashMap<>();
        event.put("type", eventType.getCode());
        if (StringUtils.isNotBlank(actionId)) {
            event.put("action_id", actionId);
        }
        if (StringUtils.isNotBlank(resultCode)) {
            event.put("result_code", resultCode);
        }
        if (detail != null) {
            event.put("detail", detail);
        }
        event.put("occurred_at", occurredAt);

        requestBody.put("event", event);
        String requestJson = JSON.toJSONString(requestBody);

        String executionId = buildExecutionId();
        EventDecisionRecord record = buildEventDecisionRecord(executionId, caseId, uid, eventType, actionId, occurredAt);
        eventDecisionRecordRepository.insert(record);

        // 调用小脑 API
        return doOnEventCall(record, requestJson);
    }

    // ==================== 内部方法 ====================

    /**
     * 执行小脑 on_event API 调用，并更新 event_decision_record 状态。
     *
     * @param record      事件触发记录
     * @param requestJson 请求体 JSON
     * @return 小脑同步响应；调用失败返回 null
     */
    private CerebellumAckResponse doOnEventCall(EventDecisionRecord record, String requestJson) {
        String url = getCerebellumBaseUrl() + ON_EVENT_PATH;
        log.info("小脑 on_event 请求: url={}, executionId={}, caseId={}, uid={}, eventType={}",
                url, record.getExecutionId(), record.getCaseId(), record.getUid(), record.getEventType());

        DecisionApiLogBo logBo = new DecisionApiLogBo();
        logBo.setCaseId(record.getCaseId());
        logBo.setUid(record.getUid());
        logBo.setTriggerType(TriggerType.ON_EVENT.getCode());
        logBo.setEventType(record.getEventType());
        logBo.setRequestJson(requestJson);
        logBo.setStatus(DecisionApiStatus.INIT.getCode());
        logBo.setCreatedBy("SYSTEM");
        logBo.setUpdatedBy("SYSTEM");
        decisionApiLogRepository.insert(logBo);

        long startTime = System.currentTimeMillis();
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        JSONObject respJson = null;
        int respCode = 0;
        String respMsg = null;
        String actionSerial = null;
        boolean callSuccess = false;

        try {
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(5000)
                    .setSocketTimeout(30000)
                    .setConnectionRequestTimeout(3000)
                    .build();

            respJson = pooledHttpClientUtil.httpPost(url, requestJson, headers, JSONObject.class, requestConfig);
            long latencyMs = System.currentTimeMillis() - startTime;

            if (respJson != null) {
                respCode = respJson.getIntValue(RESP_CODE);
                respMsg = respJson.getString(RESP_MSG);
                actionSerial = respJson.getString(ACTION_SERIAL);
                callSuccess = (respCode == 200);
            }

            if (callSuccess) {
                decisionApiLogRepository.updateResponse(
                        logBo.getId(),
                        respJson.toJSONString(),
                        DecisionApiStatus.SUCCESS.getCode(),
                        (int) latencyMs,
                        actionSerial,
                        null
                );
                eventDecisionRecordRepository.pendingToQueued(record.getId(), actionSerial);
                log.info("小脑 on_event 调用成功: executionId={}, caseId={}, actionSerial={}, latencyMs={}ms",
                        record.getExecutionId(), record.getCaseId(), actionSerial, latencyMs);
            } else {
                String responseStr = respJson != null ? respJson.toJSONString() : "";
                decisionApiLogRepository.updateResponse(
                        logBo.getId(),
                        responseStr,
                        DecisionApiStatus.FAILED.getCode(),
                        (int) latencyMs,
                        actionSerial,
                        null
                );
                eventDecisionRecordRepository.updateToError(record.getId());
                log.error("小脑 on_event 响应异常: executionId={}, caseId={}, respCode={}, respMsg={}, latencyMs={}ms",
                        record.getExecutionId(), record.getCaseId(), respCode, respMsg, latencyMs);
            }

        } catch (IOException e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            decisionApiLogRepository.updateResponse(
                    logBo.getId(),
                    null,
                    DecisionApiStatus.FAILED.getCode(),
                    (int) latencyMs,
                    null,
                    null
            );
            eventDecisionRecordRepository.updateToError(record.getId());
            log.error("小脑 on_event 调用失败: executionId={}, caseId={}, url={}, latencyMs={}ms, error={}",
                    record.getExecutionId(), record.getCaseId(), url, latencyMs, e.getMessage(), e);
        }

        if (callSuccess) {
            CerebellumAckResponse ackResponse = new CerebellumAckResponse();
            ackResponse.setRespCode(respCode);
            ackResponse.setRespMsg(respMsg);
            ackResponse.setCaseId(record.getCaseId());
            ackResponse.setActionSerial(actionSerial);
            return ackResponse;
        }
        return null;
    }

    /**
     * 构建 on_event 触发记录。
     *
     * @param executionId 执行唯一标识
     * @param caseId     案件号
     * @param uid        用户 ID
     * @param eventType  事件类型
     * @param actionId   动作 ID
     * @param occurredAt 事件发生时间，格式 yyyy-MM-dd HH:mm:ss
     * @return EventDecisionRecord
     */
    private EventDecisionRecord buildEventDecisionRecord(String executionId, String caseId, String uid,
                                                         EventType eventType, String actionId, String occurredAt) {
        Date scheduleDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());

        return EventDecisionRecord.builder()
                .executionId(executionId)
                .caseId(caseId)
                .uid(uid)
                .scheduleDate(scheduleDate)
                .eventType(eventType.getCode())
                .actionId(actionId)
                .occurredAt(occurredAt)
                .status(ExecutionTimelineStatus.PENDING.getCode())
                .triggerType(TriggerType.ON_EVENT.getCode())
                .retryCount(0)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .build();
    }

    /**
     * 构建执行唯一标识。
     *
     * @return 执行唯一标识
     */
    private String buildExecutionId() {
        return UUID.randomUUID().toString().toLowerCase();
    }

    /**
     * 执行小脑 API 调用，并记录日志到 decision_api_log
     * <p>
     * 调用前先写入日志（status 为空），调用成功后更新响应信息。
     * </p>
     *
     * @param caseId      案件号
     * @param uid         用户 ID
     * @param triggerType 触发类型
     * @param eventType   事件类型（ON_EVENT 时有值）
     * @param requestJson 请求体 JSON
     * @param apiPath     API 路径
     * @return 小脑同步响应；调用失败返回 null
     */
    private CerebellumAckResponse doCall(String caseId, String uid, String triggerType, String eventType,
                                         String requestJson, String apiPath) {
        String url = getCerebellumBaseUrl() + apiPath;
        log.info("小脑决策请求: url={}, caseId={}, uid={}, triggerType={}, eventType={}", url, caseId, uid, triggerType, eventType);

        // 1. 调用前先写入日志（status=4 初始化，表示请求已发出但尚未收到响应）
        DecisionApiLogBo logBo = new DecisionApiLogBo();
        logBo.setCaseId(caseId);
        logBo.setUid(uid);
        logBo.setTriggerType(triggerType);
        logBo.setEventType(eventType);
        logBo.setRequestJson(requestJson);
        logBo.setStatus(DecisionApiStatus.INIT.getCode());
        logBo.setCreatedBy("SYSTEM");
        logBo.setUpdatedBy("SYSTEM");
        decisionApiLogRepository.insert(logBo);

        // 2. 调用小脑 API
        long startTime = System.currentTimeMillis();
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        JSONObject respJson = null;
        int respCode = 0;
        String respMsg = null;
        String actionSerial = null;
        boolean callSuccess = false;

        try {
            // 使用自定义超时：小脑 API 可能耗时较长，连接超时 5s，读取超时 30s
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(5000)
                    .setSocketTimeout(30000)
                    .setConnectionRequestTimeout(3000)
                    .build();

            respJson = pooledHttpClientUtil.httpPost(url, requestJson, headers, JSONObject.class, requestConfig);
            long latencyMs = System.currentTimeMillis() - startTime;

            if (respJson != null) {
                respCode = respJson.getIntValue(RESP_CODE);
                respMsg = respJson.getString(RESP_MSG);
                actionSerial = respJson.getString(ACTION_SERIAL);
                callSuccess = (respCode == 200);
            }

            // 3. 调用成功，更新日志
            if (callSuccess) {
                decisionApiLogRepository.updateResponse(
                        logBo.getId(),
                        respJson.toJSONString(),
                        DecisionApiStatus.SUCCESS.getCode(),
                        (int) latencyMs,
                        actionSerial,
                        null
                );
                log.info("小脑决策调用成功: caseId={}, triggerType={}, actionSerial={}, latencyMs={}ms",
                        caseId, triggerType, actionSerial, latencyMs);
            } else {
                // 响应非 200，调用失败
                String responseStr = respJson != null ? respJson.toJSONString() : "";
                decisionApiLogRepository.updateResponse(
                        logBo.getId(),
                        responseStr,
                        DecisionApiStatus.FAILED.getCode(),
                        (int) latencyMs,
                        actionSerial,
                        null
                );
                log.error("小脑决策响应异常: caseId={}, triggerType={}, respCode={}, respMsg={}, latencyMs={}ms",
                        caseId, triggerType, respCode, respMsg, latencyMs);
            }

        } catch (IOException e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            log.error("小脑决策调用失败: caseId={}, triggerType={}, url={}, latencyMs={}ms, error={}",
                    caseId, triggerType, url, latencyMs, e.getMessage(), e);
            // 调用异常，更新日志状态为失败
            decisionApiLogRepository.updateResponse(
                    logBo.getId(),
                    null,
                    DecisionApiStatus.FAILED.getCode(),
                    (int) latencyMs,
                    null,
                    null
            );
        }

        // 4. 返回同步响应
        if (callSuccess) {
            CerebellumAckResponse ackResponse = new CerebellumAckResponse();
            ackResponse.setRespCode(respCode);
            ackResponse.setRespMsg(respMsg);
            ackResponse.setCaseId(caseId);
            ackResponse.setActionSerial(actionSerial);
            return ackResponse;
        }
        return null;
    }

    /**
     * 获取小脑 API 的 Base URL
     * <p>
     * 从配置中心获取，配置 key 为 collectioncore_cerebellum_base_url，
     * 默认值 http://localhost:8000。
     * </p>
     *
     * @return 小脑 API 的 Base URL
     */
    private String getCerebellumBaseUrl() {
        String baseUrl = configs.getCerebellumBaseUrl();
        if (StringUtils.isBlank(baseUrl)) {
            baseUrl = "http://localhost:8000";
            log.warn("小脑 Base URL 未配置，使用默认值: {}", baseUrl);
        }
        // 去掉末尾的斜杠
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    // ==================== 同步响应 DTO ====================

    /**
     * 小脑同步响应（HTTP 200 立即返回的 ack）
     * <p>
     * 包含 action_serial，用于关联后续 Kafka 异步结果。
     * </p>
     */
    public static class CerebellumAckResponse {

        /**
         * 业务响应码，对应 HTTP 结果码
         */
        private Integer respCode;

        /**
         * 业务响应消息
         */
        private String respMsg;

        /**
         * 案件号
         */
        private String caseId;

        /**
         * 追踪序号，用于关联后续 Kafka 异步结果
         */
        private String actionSerial;

        public Integer getRespCode() {
            return respCode;
        }

        public void setRespCode(Integer respCode) {
            this.respCode = respCode;
        }

        public String getRespMsg() {
            return respMsg;
        }

        public void setRespMsg(String respMsg) {
            this.respMsg = respMsg;
        }

        public String getCaseId() {
            return caseId;
        }

        public void setCaseId(String caseId) {
            this.caseId = caseId;
        }

        public String getActionSerial() {
            return actionSerial;
        }

        public void setActionSerial(String actionSerial) {
            this.actionSerial = actionSerial;
        }

        @Override
        public String toString() {
            return JSON.toJSONString(this);
        }
    }
}
