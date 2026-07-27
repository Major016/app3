package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.common.req.aidecision.DailyTimelineInitReq;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.CaseScheduleBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ScheduleApiLogBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ScheduleApiType;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ScheduleSource;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import cn.caijiajia.collectioncore.repository.aidecision.CaseScheduleRepository;
import cn.caijiajia.collectioncore.repository.aidecision.ScheduleApiLogRepository;
import cn.caijiajia.collectioncore.util.PooledHttpClientUtil;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.resp.BatchJobStatusResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.client.config.RequestConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;

/**
 * 大脑代理服务
 * <p>
 * 封装与大脑（Brain）算法 API 的所有交互逻辑，负责：
 * <ul>
 *   <li>就绪检查：GET /brain/ready</li>
 *   <li>分案完成检查：通过 CollectionengineFeignClient 查询</li>
 *   <li>Schedule 拉取：GET /brain/schedule/{case_id}/{uid}，Semaphore 限流（并发 20）</li>
 *   <li>IO 审计：每次 API 调用写入 schedule_api_log</li>
 *   <li>降级回退：超时/失败时读上日 case_schedule</li>
 *   <li>Schedule 持久化：写入 case_schedule + 调用 initDailyTimeline + 更新 init_status</li>
 * </ul>
 * </p>
 *
 * @author claude
 * @date 2026/05/19
 */
@Service
@Slf4j
public class BrainProxy {

    @Autowired
    private PooledHttpClientUtil pooledHttpClientUtil;

    @Autowired
    private Configs configs;

    @Autowired
    private ScheduleApiLogRepository scheduleApiLogRepository;

    @Autowired
    private CaseScheduleRepository caseScheduleRepository;

    @Autowired
    private BizCaseRepository bizCaseRepository;

    @Autowired
    private BrainDecisionService brainDecisionService;

    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    // ==================== 限流 ====================

    /**
     * Schedule 拉取信号量，控制并发上限为 20
     */
    private final Semaphore scheduleSemaphore = new Semaphore(20);

    // ==================== API 路径 ====================

    private static final String READY_PATH = "/brain/ready";
    private static final String SCHEDULE_PATH = "/brain/schedule";

    // ==================== 响应字段 ====================

    private static final String RESP_CODE = "resp_code";
    private static final String RESP_MSG = "resp_msg";
    private static final String READY = "ready";
    private static final String TIMESTAMP = "timestamp";
    private static final String CASE_ID = "case_id";
    private static final String UID = "uid";
    private static final String SCHEDULE_DATE = "schedule_date";
    private static final String STRATEGY = "strategy";
    private static final String ACTION_SCHEDULE = "action_schedule";
    private static final String PLANNED_TIME = "planned_time";
    private static final String ACTION_TYPE = "action_type";
    private static final String REASONING = "reasoning";

    // ==================== 超时配置 ====================

    private static final int DEFAULT_SCHEDULE_CONNECT_TIMEOUT_MS = 5000;
    private static final int DEFAULT_SCHEDULE_SOCKET_TIMEOUT_MS = 60000;
    private static final int DEFAULT_SCHEDULE_CONN_REQ_TIMEOUT_MS = 5000;

    // ==================== 就绪检查 ====================

    /**
     * 检查大脑是否就绪
     * <p>
     * 调用 GET /brain/ready 检查大脑数据是否全量就绪。
     * 就绪后可开始批量拉取 Schedule。
     * </p>
     *
     * @return 大脑就绪响应；调用失败返回 null
     */
    public BrainReadyResponse checkReady() {
        String url = getBrainBaseUrl() + READY_PATH;
        log.info("大脑就绪检查: url={}", url);

        long startTime = System.currentTimeMillis();
        JSONObject respJson = null;
        Integer httpStatus = null;
        boolean callSuccess = false;

        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            respJson = pooledHttpClientUtil.httpGet(url, headers, JSONObject.class);

            if (respJson != null) {
                int respCode = respJson.getIntValue(RESP_CODE);
                callSuccess = (respCode == 200);
                httpStatus = respCode;
            }
        } catch (Exception e) {
            log.error("大脑就绪检查异常: url={}, error={}", url, e.getMessage(), e);
        } finally {
            int latencyMs = (int) (System.currentTimeMillis() - startTime);
            writeAuditLog(null, ScheduleApiType.READY.getCode(), url, null,
                    respJson != null ? respJson.toJSONString() : null,
                    httpStatus, latencyMs, 0);
        }

        if (callSuccess && respJson != null) {
            BrainReadyResponse response = new BrainReadyResponse();
            response.setRespCode(respJson.getIntValue(RESP_CODE));
            response.setRespMsg(respJson.getString(RESP_MSG));
            response.setReady(respJson.getBooleanValue(READY));
            response.setTimestamp(respJson.getString(TIMESTAMP));
            log.info("大脑就绪检查完成: ready={}, latencyMs={}ms",
                    response.getReady(), System.currentTimeMillis() - startTime);
            return response;
        }

        log.warn("大脑就绪检查失败: url={}", url);
        return null;
    }

    // ==================== 分案完成检查 ====================

    /**
     * 检查分案 Job 是否完成
     * <p>
     * 通过 CollectionengineFeignClient 查询 CASE_DECISION_JOB 的状态。
     * 只有 status=DONE 时返回 true。
     * </p>
     *
     * @return true=分案完成，false=未完成或查询异常
     */
    public boolean isBatchJobDone() {
        return isBatchJobDone(new Date());
    }

    public boolean isBatchJobDone(Date day) {
        String dayStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(day == null ? new Date() : day);
        try {
            BatchJobStatusResp resp = collectionengineFeignClient.getBatchJobStatus(dayStr, "CASE_DECISION_JOB");
            if (resp != null && "DONE".equals(resp.getStatus())) {
                log.info("分案 Job 已完成: date={}", dayStr);
                return true;
            }
            log.info("分案 Job 未完成: date={}, status={}", dayStr, resp != null ? resp.getStatus() : "null");
            return false;
        } catch (Exception e) {
            log.error("分案 Job 状态查询异常: date={}, error={}", dayStr, e.getMessage(), e);
            return false;
        }
    }

    // ==================== Schedule 拉取 ====================

    /**
     * 拉取案件 Schedule
     * <p>
     * 调用 GET /brain/schedule/{case_id}/{uid}，Semaphore 限流（并发 20），
     * 自定义超时（connect=3s, socket=3s, connectionRequest=2s）。
     * </p>
     *
     * @param caseId 案件号
     * @param uid    用户 ID
     * @return 大脑 Schedule 响应；调用失败或参数不合法返回 null
     */
    public BrainScheduleResponse fetchSchedule(String caseId, String uid) {
        if (StringUtils.isBlank(caseId)) {
            log.warn("fetchSchedule: caseId 为空");
            return null;
        }
        if (StringUtils.isBlank(uid)) {
            log.warn("fetchSchedule: uid 为空, caseId={}", caseId);
            return null;
        }

        String url = getBrainBaseUrl() + SCHEDULE_PATH + "/" + caseId + "/" + uid;
        log.info("大脑 Schedule 拉取: url={}, caseId={}, uid={}", url, caseId, uid);

        // Semaphore 限流
        try {
            scheduleSemaphore.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("fetchSchedule: 获取信号量被中断, caseId={}", caseId);
            return null;
        }

        long startTime = System.currentTimeMillis();
        JSONObject respJson = null;
        Integer httpStatus = null;
        boolean callSuccess = false;

        try {
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(positiveOrDefault(configs.getBrainScheduleInitJobScheduleConnectTimeoutMs(),
                            DEFAULT_SCHEDULE_CONNECT_TIMEOUT_MS))
                    .setSocketTimeout(positiveOrDefault(configs.getBrainScheduleInitJobScheduleSocketTimeoutMs(),
                            DEFAULT_SCHEDULE_SOCKET_TIMEOUT_MS))
                    .setConnectionRequestTimeout(positiveOrDefault(
                            configs.getBrainScheduleInitJobScheduleConnectionRequestTimeoutMs(),
                            DEFAULT_SCHEDULE_CONN_REQ_TIMEOUT_MS))
                    .build();

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            respJson = pooledHttpClientUtil.httpGet(url, headers, JSONObject.class, requestConfig);

            if (respJson != null) {
                int respCode = respJson.getIntValue(RESP_CODE);
                callSuccess = (respCode == 200);
                httpStatus = respCode;
            }
        } catch (IOException e) {
            log.error("大脑 Schedule 拉取失败: caseId={}, url={}, error={}", caseId, url, e.getMessage(), e);
        } finally {
            scheduleSemaphore.release();
            int latencyMs = (int) (System.currentTimeMillis() - startTime);
            writeAuditLog(caseId, ScheduleApiType.SCHEDULE.getCode(), url, null,
                    respJson != null ? respJson.toJSONString() : null,
                    httpStatus, latencyMs, 0);
        }

        if (callSuccess && respJson != null) {
            BrainScheduleResponse response = parseScheduleResponse(respJson);
            log.info("大脑 Schedule 拉取成功: caseId={}, scheduleDate={}, actionCount={}, latencyMs={}ms",
                    caseId, response.getScheduleDate(),
                    response.getActionSchedule() != null ? response.getActionSchedule().size() : 0,
                    System.currentTimeMillis() - startTime);
            return response;
        }

        log.warn("大脑 Schedule 拉取失败: caseId={}, url={}", caseId, url);
        return null;
    }

    // ==================== 降级 ====================

    /**
     * 降级使用上日 Schedule
     * <p>
     * 大脑 API 超时/失败时，读取上日 case_schedule 作为降级兜底。
     * 若无上日数据（首次入催），构造默认保守 Schedule（仅一次 SEND_SMS）。
     * </p>
     *
     * @param caseId       案件号
     * @param uid          用户 ID
     * @param scheduleDate 当日日期
     * @return true=降级成功，false=失败
     */
    public boolean fallbackToLastSchedule(String caseId, String uid, Date scheduleDate) {
        if (StringUtils.isBlank(caseId)) {
            log.warn("fallbackToLastSchedule: caseId 为空");
            return false;
        }
        if (scheduleDate == null) {
            log.warn("fallbackToLastSchedule: scheduleDate 为空, caseId={}", caseId);
            return false;
        }

        log.info("降级回退开始: caseId={}, uid={}, scheduleDate={}", caseId, uid, scheduleDate);

        // 1. 查询上日 case_schedule
        CaseScheduleBo prevSchedule = caseScheduleRepository.findPrevDayByCaseId(caseId, scheduleDate);

        CaseScheduleBo newScheduleBo;
        List<DailyTimelineInitReq.TimelineNode> timelineNodes;

        if (prevSchedule != null && StringUtils.isNotBlank(prevSchedule.getScheduleJson())) {
            // 有上日数据，复用上日 Schedule
            log.info("降级使用上日 Schedule: caseId={}, prevScheduleDate={}", caseId, prevSchedule.getScheduleDate());
            String fallbackJson = rebuildScheduleDate(prevSchedule.getScheduleJson(), scheduleDate);
            newScheduleBo = buildFallbackScheduleBo(caseId, scheduleDate,
                    fallbackJson, ScheduleSource.FALLBACK_PREV_DAY.getCode());
            timelineNodes = parseTimelineNodesFromJson(fallbackJson);
        } else {
            // 无上日数据，构造默认保守 Schedule
            log.info("降级使用默认保守 Schedule: caseId={}", caseId);
            String defaultJson = buildDefaultConservativeScheduleJson(caseId, uid, scheduleDate);
            newScheduleBo = buildFallbackScheduleBo(caseId, scheduleDate,
                    defaultJson, ScheduleSource.DEFAULT_CONSERVATIVE.getCode());
            timelineNodes = parseTimelineNodesFromJson(defaultJson);
        }

        // 2. 写入 case_schedule
        CaseScheduleBo inserted = caseScheduleRepository.insert(newScheduleBo);
        if (inserted == null) {
            log.error("降级写入 case_schedule 失败: caseId={}", caseId);
            return false;
        }

        // 3. 调用 initDailyTimeline
        String scheduleDateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(scheduleDate);
        boolean initResult = initTimelineFromNodes(caseId, uid, scheduleDateStr, timelineNodes);
        if (!initResult) {
            log.warn("降级 initDailyTimeline 失败: caseId={}", caseId);
        }

        // 4. 更新 biz_case.init_status
        bizCaseRepository.updateInitStatus(caseId, InitStatus.INITIALIZED.getCode());

        // 5. 写审计日志
        writeAuditLog(caseId, ScheduleApiType.SCHEDULE.getCode(),
                "fallback:" + caseId, null, newScheduleBo.getScheduleJson(),
                200, 0, 1);

        log.info("降级回退完成: caseId={}, source={}", caseId, newScheduleBo.getSource());
        return true;
    }

    // ==================== Schedule 持久化 ====================

    /**
     * 持久化大脑 Schedule 响应
     * <p>
     * 完整流程：
     * <ol>
     *   <li>写入 case_schedule（schedule_json 含完整策略）</li>
     *   <li>调用 BrainDecisionService.initDailyTimeline 初始化执行时间线</li>
     *   <li>更新 biz_case.init_status = INITIALIZED</li>
     * </ol>
     * </p>
     *
     * @param scheduleResponse 大脑 Schedule 响应
     * @return true=持久化成功，false=失败
     */
    public boolean persistSchedule(BrainScheduleResponse scheduleResponse) {
        if (scheduleResponse == null) {
            log.warn("persistSchedule: scheduleResponse 为空");
            return false;
        }
        if (StringUtils.isBlank(scheduleResponse.getCaseId())) {
            log.warn("persistSchedule: caseId 为空");
            return false;
        }

        String caseId = scheduleResponse.getCaseId();
        String uid = scheduleResponse.getUid();
        String scheduleDateStr = scheduleResponse.getScheduleDate();
        log.info("持久化 Schedule 开始: caseId={}, uid={}, scheduleDate={}", caseId, uid, scheduleDateStr);

        // 1. 解析 scheduleDate
        Date scheduleDate;
        try {
            scheduleDate = DateUtils.parseDate(scheduleDateStr, "yyyy-MM-dd");
        } catch (ParseException e) {
            log.error("persistSchedule: scheduleDate 格式解析失败: caseId={}, scheduleDate={}", caseId, scheduleDateStr, e);
            return false;
        }

        // 2. 写入 case_schedule
        CaseScheduleBo scheduleBo = new CaseScheduleBo();
        scheduleBo.setCaseId(caseId);
        scheduleBo.setScheduleDate(scheduleDate);
        scheduleBo.setScheduleJson(scheduleResponse.getRawResponseJson());
        scheduleBo.setIsFallback(0);
        scheduleBo.setSource(ScheduleSource.SCHEDULE_API.getCode());
        scheduleBo.setCreatedBy("SYSTEM");
        scheduleBo.setUpdatedBy("SYSTEM");

        CaseScheduleBo inserted = caseScheduleRepository.insert(scheduleBo);
        if (inserted == null) {
            log.error("写入 case_schedule 失败: caseId={}", caseId);
            return false;
        }

        // 3. 调用 initDailyTimeline
        List<DailyTimelineInitReq.TimelineNode> timelineNodes = new ArrayList<>();
        if (scheduleResponse.getActionSchedule() != null) {
            for (ScheduledActionDto action : scheduleResponse.getActionSchedule()) {
                if (action == null) {
                    continue;
                }
                timelineNodes.add(DailyTimelineInitReq.TimelineNode.builder()
                        .actionType(action.getActionType())
                        .plannedTime(action.getPlannedTime())
                        .triggerType(null)
                        .reasoning(action.getReasoning())
                        .build());
            }
        }

        boolean initResult = initTimelineFromNodes(caseId, uid, scheduleDateStr, timelineNodes);
        if (!initResult) {
            log.warn("initDailyTimeline 失败: caseId={}, 但继续更新 init_status", caseId);
        }

        // 4. 更新 biz_case.init_status
        bizCaseRepository.updateInitStatus(caseId, InitStatus.INITIALIZED.getCode());

        log.info("持久化 Schedule 完成: caseId={}, actionCount={}", caseId, timelineNodes.size());
        return true;
    }

    // ==================== 内部方法 ====================

    /**
     * 获取大脑 API 的 Base URL
     */
    private String getBrainBaseUrl() {
        String baseUrl = configs.getBrainBaseUrl();
        if (StringUtils.isBlank(baseUrl)) {
            baseUrl = "http://localhost:8000";
            log.warn("大脑 Base URL 未配置，使用默认值: {}", baseUrl);
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    /**
     * 写入审计日志
     */
    private void writeAuditLog(String caseId, String apiType, String requestUrl,
                               String requestBody, String responseBody,
                               Integer httpStatus, int latencyMs, int isFallback) {
        try {
            ScheduleApiLogBo logBo = new ScheduleApiLogBo();
            logBo.setCaseId(caseId);
            logBo.setApiType(apiType);
            logBo.setRequestUrl(requestUrl);
            logBo.setRequestBody(requestBody);
            logBo.setResponseBody(responseBody);
            logBo.setHttpStatus(httpStatus);
            logBo.setLatencyMs(latencyMs);
            logBo.setIsFallback(isFallback);
            logBo.setCreatedBy("SYSTEM");
            logBo.setUpdatedBy("SYSTEM");
            scheduleApiLogRepository.insert(logBo);
        } catch (Exception e) {
            log.error("写入审计日志异常: caseId={}, apiType={}, error={}", caseId, apiType, e.getMessage(), e);
        }
    }

    /**
     * 解析大脑 Schedule 响应 JSON
     */
    private BrainScheduleResponse parseScheduleResponse(JSONObject respJson) {
        BrainScheduleResponse response = new BrainScheduleResponse();
        response.setRawResponseJson(respJson.toJSONString());
        response.setRespCode(respJson.getIntValue(RESP_CODE));
        response.setRespMsg(respJson.getString(RESP_MSG));
        response.setCaseId(respJson.getString(CASE_ID));
        response.setUid(respJson.getString(UID));
        response.setScheduleDate(respJson.getString(SCHEDULE_DATE));
        response.setStrategy(respJson.getString(STRATEGY));

        JSONArray actionArray = respJson.getJSONArray(ACTION_SCHEDULE);
        if (actionArray != null && !actionArray.isEmpty()) {
            List<ScheduledActionDto> actions = new ArrayList<>(actionArray.size());
            for (int i = 0; i < actionArray.size(); i++) {
                JSONObject actionObj = actionArray.getJSONObject(i);
                if (actionObj == null) {
                    continue;
                }
                ScheduledActionDto action = new ScheduledActionDto();
                action.setPlannedTime(actionObj.getString(PLANNED_TIME));
                action.setActionType(actionObj.getString(ACTION_TYPE));
                action.setReasoning(actionObj.getString(REASONING));
                actions.add(action);
            }
            response.setActionSchedule(actions);
        } else {
            response.setActionSchedule(new ArrayList<>());
        }

        return response;
    }

    /**
     * 构造降级 CaseScheduleBo
     */
    private CaseScheduleBo buildFallbackScheduleBo(String caseId, Date scheduleDate,
                                                    String scheduleJson, String source) {
        CaseScheduleBo bo = new CaseScheduleBo();
        bo.setCaseId(caseId);
        bo.setScheduleDate(scheduleDate);
        bo.setScheduleJson(scheduleJson);
        bo.setIsFallback(1);
        bo.setSource(source);
        bo.setCreatedBy("SYSTEM");
        bo.setUpdatedBy("SYSTEM");
        return bo;
    }

    private String rebuildScheduleDate(String scheduleJson, Date scheduleDate) {
        String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(scheduleDate);
        JSONObject json = JSON.parseObject(scheduleJson);
        json.put(SCHEDULE_DATE, dateStr);
        JSONArray actionArray = json.getJSONArray(ACTION_SCHEDULE);
        if (actionArray != null) {
            for (int i = 0; i < actionArray.size(); i++) {
                JSONObject action = actionArray.getJSONObject(i);
                if (action == null) {
                    continue;
                }
                String plannedTime = action.getString(PLANNED_TIME);
                if (StringUtils.isBlank(plannedTime)) {
                    continue;
                }
                int timeIndex = plannedTime.indexOf('T');
                if (timeIndex >= 0 && timeIndex + 1 < plannedTime.length()) {
                    action.put(PLANNED_TIME, dateStr + plannedTime.substring(timeIndex));
                } else if (plannedTime.length() == 8) {
                    action.put(PLANNED_TIME, dateStr + "T" + plannedTime);
                }
            }
        }
        return json.toJSONString();
    }

    /**
     * 构造默认保守 Schedule JSON（首次入催无历史数据时使用）
     */
    private String buildDefaultConservativeScheduleJson(String caseId, String uid, Date scheduleDate) {
        String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(scheduleDate);
        JSONObject json = new JSONObject();
        json.put(RESP_CODE, 200);
        json.put(RESP_MSG, "fallback_default_conservative");
        json.put(CASE_ID, caseId);
        json.put(UID, uid);
        json.put(SCHEDULE_DATE, dateStr);
        json.put(STRATEGY, "降级默认保守策略");
        json.put(ACTION_SCHEDULE, buildDefaultConservativeActionSchedule(dateStr));
        return json.toJSONString();
    }

    private JSONArray buildDefaultConservativeActionSchedule(String dateStr) {
        String actionScheduleJson = configs.getBrainScheduleInitJobDefaultConservativeActionScheduleJson();
        if (StringUtils.isBlank(actionScheduleJson)) {
            log.warn("默认保守策略 action_schedule 配置为空");
            return new JSONArray();
        }
        JSONArray actionArray = JSON.parseArray(actionScheduleJson);
        for (int i = 0; i < actionArray.size(); i++) {
            JSONObject action = actionArray.getJSONObject(i);
            if (action == null) {
                continue;
            }
            String plannedTime = action.getString(PLANNED_TIME);
            if (StringUtils.isNotBlank(plannedTime) && plannedTime.length() == 8) {
                action.put(PLANNED_TIME, dateStr + "T" + plannedTime);
            }
        }
        return actionArray;
    }

    /**
     * 从 scheduleJson 中解析 action_schedule 为 TimelineNode 列表
     */
    private List<DailyTimelineInitReq.TimelineNode> parseTimelineNodesFromJson(String scheduleJson) {
        List<DailyTimelineInitReq.TimelineNode> nodes = new ArrayList<>();
        if (StringUtils.isBlank(scheduleJson)) {
            return nodes;
        }
        try {
            JSONObject json = JSON.parseObject(scheduleJson);
            JSONArray actionArray = json.getJSONArray(ACTION_SCHEDULE);
            if (actionArray != null) {
                for (int i = 0; i < actionArray.size(); i++) {
                    JSONObject actionObj = actionArray.getJSONObject(i);
                    if (actionObj == null) {
                        continue;
                    }
                    nodes.add(DailyTimelineInitReq.TimelineNode.builder()
                            .actionType(actionObj.getString(ACTION_TYPE))
                            .plannedTime(actionObj.getString(PLANNED_TIME))
                            .triggerType(null)
                            .reasoning(actionObj.getString(REASONING))
                            .build());
                }
            }
        } catch (Exception e) {
            log.error("解析 scheduleJson 中的 action_schedule 失败: error={}", e.getMessage(), e);
        }
        return nodes;
    }

    /**
     * 从 TimelineNode 列表初始化执行时间线
     */
    private boolean initTimelineFromNodes(String caseId, String uid, String scheduleDateStr,
                                          List<DailyTimelineInitReq.TimelineNode> timelineNodes) {
        if (timelineNodes == null || timelineNodes.isEmpty()) {
            log.warn("initTimelineFromNodes: timelineNodes 为空, caseId={}", caseId);
            return false;
        }
        DailyTimelineInitReq req = DailyTimelineInitReq.builder()
                .caseId(caseId)
                .uid(uid)
                .scheduleDate(scheduleDateStr)
                .timelineList(timelineNodes)
                .build();
        return brainDecisionService.initDailyTimeline(req);
    }

    private int positiveOrDefault(Integer value, int defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    // ==================== 内部 DTO ====================

    /**
     * 大脑就绪响应
     */
    public static class BrainReadyResponse {

        private Integer respCode;
        private String respMsg;
        private Boolean ready;
        private String timestamp;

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

        public Boolean getReady() {
            return ready;
        }

        public void setReady(Boolean ready) {
            this.ready = ready;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        @Override
        public String toString() {
            return JSON.toJSONString(this);
        }
    }

    /**
     * 大脑 Schedule 响应
     */
    public static class BrainScheduleResponse {

        private Integer respCode;
        private String respMsg;
        private String caseId;
        private String uid;
        private String scheduleDate;
        private String strategy;
        private List<ScheduledActionDto> actionSchedule;
        private String rawResponseJson;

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

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public String getScheduleDate() {
            return scheduleDate;
        }

        public void setScheduleDate(String scheduleDate) {
            this.scheduleDate = scheduleDate;
        }

        public String getStrategy() {
            return strategy;
        }

        public void setStrategy(String strategy) {
            this.strategy = strategy;
        }

        public List<ScheduledActionDto> getActionSchedule() {
            return actionSchedule;
        }

        public void setActionSchedule(List<ScheduledActionDto> actionSchedule) {
            this.actionSchedule = actionSchedule;
        }

        public String getRawResponseJson() {
            return rawResponseJson;
        }

        public void setRawResponseJson(String rawResponseJson) {
            this.rawResponseJson = rawResponseJson;
        }

        @Override
        public String toString() {
            return JSON.toJSONString(this);
        }
    }

    /**
     * 计划执行动作 DTO
     */
    public static class ScheduledActionDto {

        private String plannedTime;
        private String actionType;
        private String reasoning;

        public String getPlannedTime() {
            return plannedTime;
        }

        public void setPlannedTime(String plannedTime) {
            this.plannedTime = plannedTime;
        }

        public String getActionType() {
            return actionType;
        }

        public void setActionType(String actionType) {
            this.actionType = actionType;
        }

        public String getReasoning() {
            return reasoning;
        }

        public void setReasoning(String reasoning) {
            this.reasoning = reasoning;
        }

        @Override
        public String toString() {
            return JSON.toJSONString(this);
        }
    }
}
