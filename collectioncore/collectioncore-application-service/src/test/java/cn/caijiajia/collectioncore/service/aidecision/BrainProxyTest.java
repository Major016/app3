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
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.client.config.RequestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Semaphore;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * BrainProxy 单元测试
 *
 * @author claude
 * @date 2026/05/19
 */
@ExtendWith(MockitoExtension.class)
class BrainProxyTest {

    @InjectMocks
    private BrainProxy brainProxy;

    @Mock
    private PooledHttpClientUtil pooledHttpClientUtil;

    @Mock
    private Configs configs;

    @Mock
    private ScheduleApiLogRepository scheduleApiLogRepository;

    @Mock
    private CaseScheduleRepository caseScheduleRepository;

    @Mock
    private BizCaseRepository bizCaseRepository;

    @Mock
    private BrainDecisionService brainDecisionService;

    @Mock
    private CollectionengineFeignClient collectionengineFeignClient;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(brainProxy, "configs", configs);
        when(configs.getBrainBaseUrl()).thenReturn("http://brain-test:8000");
    }

    // ==================== checkReady ====================

    @Test
    void checkReady_shouldReturnReady_whenApiReturns200() throws IOException {
        JSONObject respJson = new JSONObject();
        respJson.put("resp_code", 200);
        respJson.put("resp_msg", "success");
        respJson.put("ready", true);
        respJson.put("timestamp", "2026-05-19T03:45:00");

        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        BrainProxy.BrainReadyResponse response = brainProxy.checkReady();

        assertNotNull(response);
        assertTrue(response.getReady());
        assertEquals(200, (int) response.getRespCode());
        verify(scheduleApiLogRepository).insert(any(ScheduleApiLogBo.class));
    }

    @Test
    void checkReady_shouldReturnReady_whenNotReady() throws IOException {
        JSONObject respJson = new JSONObject();
        respJson.put("resp_code", 200);
        respJson.put("resp_msg", "success");
        respJson.put("ready", false);
        respJson.put("timestamp", "2026-05-19T03:45:00");

        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        BrainProxy.BrainReadyResponse response = brainProxy.checkReady();

        assertNotNull(response);
        assertFalse(response.getReady());
    }

    @Test
    void checkReady_shouldReturnNull_whenApiError() throws IOException {
        JSONObject respJson = new JSONObject();
        respJson.put("resp_code", 500);
        respJson.put("resp_msg", "internal error");

        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        BrainProxy.BrainReadyResponse response = brainProxy.checkReady();

        assertNull(response);
    }

    @Test
    void checkReady_shouldReturnNull_whenNullResponse() throws IOException {
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class)))
                .thenReturn(null);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        BrainProxy.BrainReadyResponse response = brainProxy.checkReady();

        assertNull(response);
    }

    @Test
    void checkReady_shouldReturnNull_whenException() throws IOException {
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class)))
                .thenThrow(new RuntimeException("connection refused"));
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        BrainProxy.BrainReadyResponse response = brainProxy.checkReady();

        assertNull(response);
        verify(scheduleApiLogRepository).insert(any(ScheduleApiLogBo.class));
    }

    @Test
    void checkReady_shouldWriteAuditLogWithReadyType() throws IOException {
        JSONObject respJson = new JSONObject();
        respJson.put("resp_code", 200);
        respJson.put("resp_msg", "success");
        respJson.put("ready", true);
        respJson.put("timestamp", "2026-05-19T03:45:00");

        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        brainProxy.checkReady();

        ArgumentCaptor<ScheduleApiLogBo> captor = ArgumentCaptor.forClass(ScheduleApiLogBo.class);
        verify(scheduleApiLogRepository).insert(captor.capture());
        ScheduleApiLogBo logBo = captor.getValue();
        assertEquals(ScheduleApiType.READY.getCode(), logBo.getApiType());
        assertNull(logBo.getCaseId());
        assertEquals(0, (int) logBo.getIsFallback());
    }

    // ==================== isBatchJobDone ====================

    @Test
    void isBatchJobDone_shouldReturnTrue_whenDone() {
        BatchJobStatusResp resp = BatchJobStatusResp.builder().status("DONE").build();
        when(collectionengineFeignClient.getBatchJobStatus(anyString(), eq("CASE_DECISION_JOB")))
                .thenReturn(resp);

        assertTrue(brainProxy.isBatchJobDone());
    }

    @Test
    void isBatchJobDone_shouldReturnFalse_whenRunning() {
        BatchJobStatusResp resp = BatchJobStatusResp.builder().status("RUNNING").build();
        when(collectionengineFeignClient.getBatchJobStatus(anyString(), eq("CASE_DECISION_JOB")))
                .thenReturn(resp);

        assertFalse(brainProxy.isBatchJobDone());
    }

    @Test
    void isBatchJobDone_shouldReturnFalse_whenNullResp() {
        when(collectionengineFeignClient.getBatchJobStatus(anyString(), eq("CASE_DECISION_JOB")))
                .thenReturn(null);

        assertFalse(brainProxy.isBatchJobDone());
    }

    @Test
    void isBatchJobDone_shouldReturnFalse_whenException() {
        when(collectionengineFeignClient.getBatchJobStatus(anyString(), eq("CASE_DECISION_JOB")))
                .thenThrow(new RuntimeException("feign error"));

        assertFalse(brainProxy.isBatchJobDone());
    }

    // ==================== fetchSchedule ====================

    @Test
    void fetchSchedule_shouldReturnSchedule_whenApiReturns200() throws IOException {
        JSONObject respJson = buildScheduleResponseJson();
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        BrainProxy.BrainScheduleResponse response = brainProxy.fetchSchedule("P20251228001382", "uid123");

        assertNotNull(response);
        assertEquals("P20251228001382", response.getCaseId());
        assertEquals("uid123", response.getUid());
        assertEquals("2026-05-19", response.getScheduleDate());
        assertNotNull(response.getActionSchedule());
        assertEquals(1, response.getActionSchedule().size());
        assertEquals("CALL_SELF", response.getActionSchedule().get(0).getActionType());
    }

    @Test
    void fetchSchedule_shouldReturnNull_whenBlankCaseId() {
        assertNull(brainProxy.fetchSchedule("", "uid123"));
        assertNull(brainProxy.fetchSchedule(null, "uid123"));
    }

    @Test
    void fetchSchedule_shouldReturnNull_whenBlankUid() {
        assertNull(brainProxy.fetchSchedule("P20251228001382", ""));
        assertNull(brainProxy.fetchSchedule("P20251228001382", null));
    }

    @Test
    void fetchSchedule_shouldReturnNull_whenApiError() throws IOException {
        JSONObject respJson = new JSONObject();
        respJson.put("resp_code", 500);
        respJson.put("resp_msg", "error");

        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        assertNull(brainProxy.fetchSchedule("P20251228001382", "uid123"));
    }

    @Test
    void fetchSchedule_shouldReturnNull_whenNullResponse() throws IOException {
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenReturn(null);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        assertNull(brainProxy.fetchSchedule("P20251228001382", "uid123"));
    }

    @Test
    void fetchSchedule_shouldReturnNull_whenIOException() throws IOException {
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenThrow(new IOException("timeout"));
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        assertNull(brainProxy.fetchSchedule("P20251228001382", "uid123"));
    }

    @Test
    void fetchSchedule_shouldReleaseSemaphore_onSuccess() throws IOException {
        JSONObject respJson = buildScheduleResponseJson();
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        Semaphore semaphore = (Semaphore) ReflectionTestUtils.getField(brainProxy, "scheduleSemaphore");
        int permitsBefore = semaphore.availablePermits();

        brainProxy.fetchSchedule("P20251228001382", "uid123");

        assertEquals(permitsBefore, semaphore.availablePermits());
    }

    @Test
    void fetchSchedule_shouldReleaseSemaphore_onException() throws IOException {
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenThrow(new IOException("timeout"));
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        Semaphore semaphore = (Semaphore) ReflectionTestUtils.getField(brainProxy, "scheduleSemaphore");
        int permitsBefore = semaphore.availablePermits();

        brainProxy.fetchSchedule("P20251228001382", "uid123");

        assertEquals(permitsBefore, semaphore.availablePermits());
    }

    @Test
    void fetchSchedule_shouldWriteAuditLogWithScheduleType() throws IOException {
        JSONObject respJson = buildScheduleResponseJson();
        when(pooledHttpClientUtil.httpGet(anyString(), anyMap(), eq(JSONObject.class), any(RequestConfig.class)))
                .thenReturn(respJson);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        brainProxy.fetchSchedule("P20251228001382", "uid123");

        ArgumentCaptor<ScheduleApiLogBo> captor = ArgumentCaptor.forClass(ScheduleApiLogBo.class);
        verify(scheduleApiLogRepository).insert(captor.capture());
        ScheduleApiLogBo logBo = captor.getValue();
        assertEquals(ScheduleApiType.SCHEDULE.getCode(), logBo.getApiType());
        assertEquals("P20251228001382", logBo.getCaseId());
        assertEquals(0, (int) logBo.getIsFallback());
    }

    // ==================== fallbackToLastSchedule ====================

    @Test
    void fallback_shouldSucceed_whenHasPrevDay() {
        String caseId = "P20251228001382";
        Date scheduleDate = new Date();
        CaseScheduleBo prevSchedule = new CaseScheduleBo();
        prevSchedule.setCaseId(caseId);
        prevSchedule.setScheduleDate(new Date(System.currentTimeMillis() - 86400000L));
        prevSchedule.setScheduleJson(buildScheduleJsonString(caseId, "uid123"));

        when(caseScheduleRepository.findPrevDayByCaseId(eq(caseId), any(Date.class)))
                .thenReturn(prevSchedule);
        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenAnswer(invocation -> {
                    CaseScheduleBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });
        when(brainDecisionService.initDailyTimeline(any(DailyTimelineInitReq.class)))
                .thenReturn(true);
        when(bizCaseRepository.updateInitStatus(eq(caseId), eq(InitStatus.INITIALIZED.getCode())))
                .thenReturn(1);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        boolean result = brainProxy.fallbackToLastSchedule(caseId, "uid123", scheduleDate);

        assertTrue(result);
        ArgumentCaptor<CaseScheduleBo> scheduleCaptor = ArgumentCaptor.forClass(CaseScheduleBo.class);
        verify(caseScheduleRepository).insert(scheduleCaptor.capture());
        assertEquals(1, (int) scheduleCaptor.getValue().getIsFallback());
        assertEquals(ScheduleSource.FALLBACK_PREV_DAY.getCode(), scheduleCaptor.getValue().getSource());
        verify(bizCaseRepository).updateInitStatus(eq(caseId), eq(InitStatus.INITIALIZED.getCode()));
    }

    @Test
    void fallback_shouldUseDefaultConservative_whenNoPrevDay() {
        String caseId = "P20251228001382";
        Date scheduleDate = new Date();

        when(caseScheduleRepository.findPrevDayByCaseId(eq(caseId), any(Date.class)))
                .thenReturn(null);
        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenAnswer(invocation -> {
                    CaseScheduleBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });
        when(brainDecisionService.initDailyTimeline(any(DailyTimelineInitReq.class)))
                .thenReturn(true);
        when(bizCaseRepository.updateInitStatus(eq(caseId), eq(InitStatus.INITIALIZED.getCode())))
                .thenReturn(1);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        boolean result = brainProxy.fallbackToLastSchedule(caseId, "uid123", scheduleDate);

        assertTrue(result);
        ArgumentCaptor<CaseScheduleBo> scheduleCaptor = ArgumentCaptor.forClass(CaseScheduleBo.class);
        verify(caseScheduleRepository).insert(scheduleCaptor.capture());
        assertEquals(ScheduleSource.DEFAULT_CONSERVATIVE.getCode(), scheduleCaptor.getValue().getSource());
    }

    @Test
    void fallback_shouldReturnFalse_whenBlankCaseId() {
        assertFalse(brainProxy.fallbackToLastSchedule("", "uid123", new Date()));
        assertFalse(brainProxy.fallbackToLastSchedule(null, "uid123", new Date()));
    }

    @Test
    void fallback_shouldReturnFalse_whenNullScheduleDate() {
        assertFalse(brainProxy.fallbackToLastSchedule("P20251228001382", "uid123", null));
    }

    @Test
    void fallback_shouldReturnFalse_whenInsertFails() {
        String caseId = "P20251228001382";
        Date scheduleDate = new Date();
        CaseScheduleBo prevSchedule = new CaseScheduleBo();
        prevSchedule.setCaseId(caseId);
        prevSchedule.setScheduleDate(new Date());
        prevSchedule.setScheduleJson(buildScheduleJsonString(caseId, "uid123"));

        when(caseScheduleRepository.findPrevDayByCaseId(eq(caseId), any(Date.class)))
                .thenReturn(prevSchedule);
        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenReturn(null);

        boolean result = brainProxy.fallbackToLastSchedule(caseId, "uid123", scheduleDate);

        assertFalse(result);
        verify(bizCaseRepository, never()).updateInitStatus(anyString(), anyString());
    }

    @Test
    void fallback_shouldWriteAuditLogWithFallback() {
        String caseId = "P20251228001382";
        Date scheduleDate = new Date();

        when(caseScheduleRepository.findPrevDayByCaseId(eq(caseId), any(Date.class)))
                .thenReturn(null);
        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenAnswer(invocation -> {
                    CaseScheduleBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });
        when(brainDecisionService.initDailyTimeline(any(DailyTimelineInitReq.class)))
                .thenReturn(true);
        when(bizCaseRepository.updateInitStatus(anyString(), anyString()))
                .thenReturn(1);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        brainProxy.fallbackToLastSchedule(caseId, "uid123", scheduleDate);

        ArgumentCaptor<ScheduleApiLogBo> captor = ArgumentCaptor.forClass(ScheduleApiLogBo.class);
        verify(scheduleApiLogRepository).insert(captor.capture());
        ScheduleApiLogBo logBo = captor.getValue();
        assertEquals(ScheduleApiType.SCHEDULE.getCode(), logBo.getApiType());
        assertEquals(1, (int) logBo.getIsFallback());
    }

    // ==================== persistSchedule ====================

    @Test
    void persistSchedule_shouldSucceed_whenValidResponse() {
        BrainProxy.BrainScheduleResponse response = new BrainProxy.BrainScheduleResponse();
        response.setRespCode(200);
        response.setRespMsg("success");
        response.setCaseId("P20251228001382");
        response.setUid("uid123");
        response.setScheduleDate("2026-05-19");
        response.setStrategy("测试策略");

        List<BrainProxy.ScheduledActionDto> actions = new ArrayList<>();
        BrainProxy.ScheduledActionDto action = new BrainProxy.ScheduledActionDto();
        action.setPlannedTime("2026-05-19T09:00:00");
        action.setActionType("CALL_SELF");
        action.setReasoning("上午外呼");
        actions.add(action);
        response.setActionSchedule(actions);

        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenAnswer(invocation -> {
                    CaseScheduleBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });
        when(brainDecisionService.initDailyTimeline(any(DailyTimelineInitReq.class)))
                .thenReturn(true);
        when(bizCaseRepository.updateInitStatus(eq("P20251228001382"), eq(InitStatus.INITIALIZED.getCode())))
                .thenReturn(1);

        boolean result = brainProxy.persistSchedule(response);

        assertTrue(result);

        // 验证 case_schedule 写入
        ArgumentCaptor<CaseScheduleBo> scheduleCaptor = ArgumentCaptor.forClass(CaseScheduleBo.class);
        verify(caseScheduleRepository).insert(scheduleCaptor.capture());
        CaseScheduleBo scheduleBo = scheduleCaptor.getValue();
        assertEquals("P20251228001382", scheduleBo.getCaseId());
        assertEquals(0, (int) scheduleBo.getIsFallback());
        assertEquals(ScheduleSource.SCHEDULE_API.getCode(), scheduleBo.getSource());

        // 验证 initDailyTimeline 调用
        ArgumentCaptor<DailyTimelineInitReq> reqCaptor = ArgumentCaptor.forClass(DailyTimelineInitReq.class);
        verify(brainDecisionService).initDailyTimeline(reqCaptor.capture());
        DailyTimelineInitReq req = reqCaptor.getValue();
        assertEquals("P20251228001382", req.getCaseId());
        assertEquals("uid123", req.getUid());
        assertEquals("2026-05-19", req.getScheduleDate());
        assertEquals(1, req.getTimelineList().size());

        // 验证 init_status 更新
        verify(bizCaseRepository).updateInitStatus("P20251228001382", InitStatus.INITIALIZED.getCode());
    }

    @Test
    void persistSchedule_shouldReturnFalse_whenNullResponse() {
        assertFalse(brainProxy.persistSchedule(null));
    }

    @Test
    void persistSchedule_shouldReturnFalse_whenBlankCaseId() {
        BrainProxy.BrainScheduleResponse response = new BrainProxy.BrainScheduleResponse();
        response.setCaseId("");
        response.setScheduleDate("2026-05-19");

        assertFalse(brainProxy.persistSchedule(response));
    }

    @Test
    void persistSchedule_shouldReturnFalse_whenInsertFails() {
        BrainProxy.BrainScheduleResponse response = new BrainProxy.BrainScheduleResponse();
        response.setRespCode(200);
        response.setCaseId("P20251228001382");
        response.setUid("uid123");
        response.setScheduleDate("2026-05-19");
        response.setActionSchedule(new ArrayList<>());

        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenReturn(null);

        assertFalse(brainProxy.persistSchedule(response));
        verify(brainDecisionService, never()).initDailyTimeline(any());
        verify(bizCaseRepository, never()).updateInitStatus(anyString(), anyString());
    }

    @Test
    void persistSchedule_shouldContinue_whenInitTimelineFails() {
        BrainProxy.BrainScheduleResponse response = new BrainProxy.BrainScheduleResponse();
        response.setRespCode(200);
        response.setCaseId("P20251228001382");
        response.setUid("uid123");
        response.setScheduleDate("2026-05-19");
        response.setActionSchedule(new ArrayList<>());

        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenAnswer(invocation -> {
                    CaseScheduleBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });
        when(brainDecisionService.initDailyTimeline(any(DailyTimelineInitReq.class)))
                .thenReturn(false);
        when(bizCaseRepository.updateInitStatus(anyString(), anyString()))
                .thenReturn(1);

        boolean result = brainProxy.persistSchedule(response);

        assertTrue(result);
        verify(bizCaseRepository).updateInitStatus("P20251228001382", InitStatus.INITIALIZED.getCode());
    }

    @Test
    void persistSchedule_shouldReturnFalse_whenInvalidScheduleDate() {
        BrainProxy.BrainScheduleResponse response = new BrainProxy.BrainScheduleResponse();
        response.setRespCode(200);
        response.setCaseId("P20251228001382");
        response.setUid("uid123");
        response.setScheduleDate("invalid-date");
        response.setActionSchedule(new ArrayList<>());

        assertFalse(brainProxy.persistSchedule(response));
    }

    @Test
    void persistSchedule_shouldHandleEmptyActionSchedule() {
        BrainProxy.BrainScheduleResponse response = new BrainProxy.BrainScheduleResponse();
        response.setRespCode(200);
        response.setCaseId("P20251228001382");
        response.setUid("uid123");
        response.setScheduleDate("2026-05-19");
        response.setActionSchedule(null);

        when(caseScheduleRepository.insert(any(CaseScheduleBo.class)))
                .thenAnswer(invocation -> {
                    CaseScheduleBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        boolean result = brainProxy.persistSchedule(response);

        assertTrue(result);
        ArgumentCaptor<DailyTimelineInitReq> reqCaptor = ArgumentCaptor.forClass(DailyTimelineInitReq.class);
        verify(brainDecisionService).initDailyTimeline(reqCaptor.capture());
        assertTrue(reqCaptor.getValue().getTimelineList().isEmpty());
    }

    // ==================== getBrainBaseUrl ====================

    @Test
    void getBrainBaseUrl_shouldUseDefault_whenNotConfigured() {
        when(configs.getBrainBaseUrl()).thenReturn(null);
        // 重新反射设置 configs
        ReflectionTestUtils.setField(brainProxy, "configs", configs);

        // 通过 checkReady 间接验证
        when(pooledHttpClientUtil.httpGet(startsWith("http://localhost:8000"), anyMap(), eq(JSONObject.class)))
                .thenReturn(null);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        brainProxy.checkReady();

        verify(pooledHttpClientUtil).httpGet(startsWith("http://localhost:8000"), anyMap(), eq(JSONObject.class));
    }

    @Test
    void getBrainBaseUrl_shouldStripTrailingSlash() {
        when(configs.getBrainBaseUrl()).thenReturn("http://brain-test:8000/");
        ReflectionTestUtils.setField(brainProxy, "configs", configs);

        when(pooledHttpClientUtil.httpGet(eq("http://brain-test:8000/brain/ready"), anyMap(), eq(JSONObject.class)))
                .thenReturn(null);
        when(scheduleApiLogRepository.insert(any(ScheduleApiLogBo.class)))
                .thenAnswer(invocation -> {
                    ScheduleApiLogBo bo = invocation.getArgument(0);
                    bo.setId(1L);
                    return bo;
                });

        brainProxy.checkReady();

        verify(pooledHttpClientUtil).httpGet(eq("http://brain-test:8000/brain/ready"), anyMap(), eq(JSONObject.class));
    }

    // ==================== 辅助方法 ====================

    private JSONObject buildScheduleResponseJson() {
        JSONObject respJson = new JSONObject();
        respJson.put("resp_code", 200);
        respJson.put("resp_msg", "success");
        respJson.put("case_id", "P20251228001382");
        respJson.put("uid", "uid123");
        respJson.put("schedule_date", "2026-05-19");
        respJson.put("strategy", "测试策略");

        JSONArray actionArray = new JSONArray();
        JSONObject action = new JSONObject();
        action.put("planned_time", "2026-05-19T09:00:00");
        action.put("action_type", "CALL_SELF");
        action.put("reasoning", "上午外呼");
        actionArray.add(action);
        respJson.put("action_schedule", actionArray);

        return respJson;
    }

    private String buildScheduleJsonString(String caseId, String uid) {
        JSONObject json = new JSONObject();
        json.put("resp_code", 200);
        json.put("resp_msg", "success");
        json.put("case_id", caseId);
        json.put("uid", uid);
        json.put("schedule_date", "2026-05-18");
        json.put("strategy", "上日策略");

        JSONArray actionArray = new JSONArray();
        JSONObject action = new JSONObject();
        action.put("planned_time", "2026-05-18T09:00:00");
        action.put("action_type", "SEND_SMS");
        action.put("reasoning", "上日短信");
        actionArray.add(action);
        json.put("action_schedule", actionArray);

        return json.toJSONString();
    }
}
