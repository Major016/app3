package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.bo.CaseStopMsg;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.AIStopCallRequest;
import cn.fintecher.fplms.common.model.request.CaseStopFeignRequest;
import cn.fintecher.fplms.common.model.request.CaseStopRemoveFeignRequest;
import cn.fintecher.fplms.common.model.response.CaseStopFeignResponse;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.bo.stop.StopCollectionBO;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.CaseStopRecordModel;
import cn.fintecher.fplms.service.model.request.CasePauseActiveRequest;
import cn.fintecher.fplms.service.model.request.PorecastNotifyRequest;
import cn.fintecher.fplms.service.model.request.StopCollectionFeignRequest;
import cn.fintecher.fplms.service.model.response.CaseStopInfoResponse;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.model.response.StopCollectionFeignResponse;
import cn.fintecher.fplms.service.producer.CaseStopProducer;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.HttpUtil;
import com.google.common.eventbus.AsyncEventBus;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({HttpUtil.class})
public class CaseStopServiceTest {

    @Mock
    private PersonalContactRepository personalContactRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private ManualDayJobRepository manualDayJobRepository;

    @Mock
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Mock
    private CaseInfoService caseInfoService;

    @Mock
    private CasePauseActiveService casePauseActiveService;

    @Mock
    private CaseTurnRecordService caseTurnRecordService;

    @Mock
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Mock
    private StopCollectionRepository stopCollectionRepository;

    @Mock
    private StopCollectionRecordRepository stopCollectionRecordRepository;

    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Mock
    private CollectionFeignClient collectionFeignClient;

    @Mock
    private CaseStopProducer caseStopProducer;

    @Mock
    private PlcCollectionLockRepository plcCollectionLockRepository;

    @Mock
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Mock
    private PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;

    @Mock
    private AsyncEventBus asyncEventBus;

    @InjectMocks
    private CaseStopService caseStopService;

    private UserModel userModel;
    private CaseInfo caseInfo;
    private PersonalContact personalContact;
    private Date testDate;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(HttpUtil.class);
        testDate = new Date();
        ReflectionTestUtils.setField(caseStopService, "caseStop", "http://test.com/caseStop");

        userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setUserName("testUser");
        userModel.setRealName("测试用户");
        userModel.setDeptId(100L);
        userModel.setDeptCode("TEST_DEPT");
        userModel.setDeptName("测试部门");

        caseInfo = new CaseInfo();
        caseInfo.setId(1L);
        caseInfo.setCaseNumber("CASE001");
        caseInfo.setUid("UID001");
        caseInfo.setCustomerName("张三");
        caseInfo.setRuleCode("RULE001");
        caseInfo.setStopCollectionStatus("NO");
        caseInfo.setRuleCategory(RuleCategory.TEL);

        personalContact = new PersonalContact();
        personalContact.setId(1L);
        personalContact.setCaseNumber("CASE001");
        personalContact.setContName("李四");
        personalContact.setContValue("13800138000");
        personalContact.setSocialRelation("本人");
        personalContact.setPausePhone(CommonFlag.NO);
        personalContact.setPauseSms(CommonFlag.NO);
    }

    // ==================== caseStop方法测试 ====================

    @Test
    public void testCaseStop_WithCaseNumber_Success() {
        List<String> caseNumbers = Arrays.asList("CASE001");
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(caseInfo));

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("success", true);
        responseMap.put("code", "200");
        responseMap.put("msg", "成功");
        String jsonResponse = "{\"success\":true,\"code\":\"200\",\"msg\":\"成功\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        Map<String, String> result = caseStopService.caseStop(caseNumbers, null, "STOP_BY_CUST");

        assertNotNull(result);
        assertEquals("200", result.get("result"));
        assertEquals("成功！", result.get("description"));
    }

    @Test
    public void testCaseStop_WithCaseNumber_Failure() {
        List<String> caseNumbers = Arrays.asList("CASE001");
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(caseInfo));

        String jsonResponse = "{\"success\":\"false\",\"code\":\"400\",\"msg\":\"停催失败\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        Map<String, String> result = caseStopService.caseStop(caseNumbers, null, "STOP_BY_CUST");

        assertNotNull(result);
        assertEquals("400", result.get("result"));
        assertEquals("停催失败", result.get("description"));
    }

    @Test
    public void testCaseStop_WithContId_Success() {
        List<Long> contIds = Arrays.asList(1L);
        when(personalContactRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(personalContact));
        when(caseInfoRepository.findByCaseNumber("CASE001")).thenReturn(caseInfo);

        String jsonResponse = "{\"success\":true,\"code\":\"200\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        Map<String, String> result = caseStopService.caseStop(null, contIds, "STOP_BY_PHONE");

        assertNotNull(result);
        assertEquals("200", result.get("result"));
    }

    @Test
    public void testCaseStop_EmptyResponse() {
        List<String> caseNumbers = Arrays.asList("CASE001");
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(caseInfo));

        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn("");

        Map<String, String> result = caseStopService.caseStop(caseNumbers, null, "STOP_BY_MANUAL");

        assertNotNull(result);
        assertEquals("203", result.get("result"));
        assertEquals("停催接口未响应！", result.get("description"));
    }

    @Test
    public void testCaseStop_ExceptionHandling() {
        List<String> caseNumbers = Arrays.asList("CASE001");
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(caseInfo));

        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn("invalid json");

        Map<String, String> result = caseStopService.caseStop(caseNumbers, null, "STOP_BY_MANUAL");

        assertNull(result);
    }

    @Test
    public void testCaseStop_BothNull() {
        Map<String, String> result = caseStopService.caseStop(null, null, "STOP_BY_MANUAL");

        assertNotNull(result);
        verify(caseInfoRepository, never()).findAll(any(Predicate.class));
    }

    // ==================== predictCallStop方法测试 ====================

    @Test
    public void testPredictCallStop_NullCaseInfo() {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(null);

        caseStopService.predictCallStop("CASE001", 1L, "CODE001");

        verify(collectionCoreFeignClient, never()).getStopType(anyString(), anyString());
    }

    @Test
    public void testPredictCallStop_NullStopType() {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);
        when(collectionCoreFeignClient.getStopType(anyString(), anyString())).thenReturn(null);

        caseStopService.predictCallStop("CASE001", 1L, "CODE001");

        verify(collectionCoreFeignClient).getStopType(anyString(), anyString());
    }

    @Test
    public void testPredictCallStop_BlankStopType() {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);
        when(collectionCoreFeignClient.getStopType(anyString(), anyString())).thenReturn("");

        caseStopService.predictCallStop("CASE001", 1L, "CODE001");

        verify(collectionCoreFeignClient).getStopType(anyString(), anyString());
    }

    @Test
    public void testPredictCallStop_StopPhone() {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);
        when(collectionCoreFeignClient.getStopType(anyString(), anyString())).thenReturn("STOP_PHONE");
        when(personalContactRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(personalContact));

        String jsonResponse = "{\"success\":true,\"code\":\"200\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        caseStopService.predictCallStop("CASE001", 1L, "CODE001");

        verify(collectionCoreFeignClient).getStopType(anyString(), anyString());
    }

    @Test
    public void testPredictCallStop_StopCustomer() {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);
        when(collectionCoreFeignClient.getStopType(anyString(), anyString())).thenReturn("STOP_CUSTOMER");
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(Arrays.asList(caseInfo));

        String jsonResponse = "{\"success\":true,\"code\":\"200\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        caseStopService.predictCallStop("CASE001", 1L, "CODE001");

        verify(collectionCoreFeignClient).getStopType(anyString(), anyString());
    }

    // ==================== extrapushList方法测试 ====================

    @Test
    public void testExtrapushList_NoHistory() {
        when(manualDayJobRepository.findAll(any(Predicate.class), any(Sort.class)))
                .thenReturn(Collections.emptyList());

        caseStopService.extrapushList(userModel);

        verify(collectionCoreFeignClient).runAgainPredictCallStrategy(any());
        verify(manualDayJobRepository).save(any(ManualDayJobLog.class));
    }

    @Test
    public void testExtrapushList_WithRunningHistory() {
        ManualDayJobLog historyLog = new ManualDayJobLog();
        historyLog.setId(1L);
        historyLog.setJobStatus(TaskStatus.RUNNING);
        historyLog.setJobLog("20240115002");
        historyLog.setCreatedAt(testDate);

        when(manualDayJobRepository.findAll(any(Predicate.class), any(Sort.class)))
                .thenReturn(Arrays.asList(historyLog));

        caseStopService.extrapushList(userModel);

        verify(manualDayJobRepository, times(2)).save(any(ManualDayJobLog.class));
        verify(collectionCoreFeignClient).runAgainPredictCallStrategy(any());
    }

    @Test
    public void testExtrapushList_WithSuccessHistory() {
        ManualDayJobLog historyLog = new ManualDayJobLog();
        historyLog.setId(1L);
        historyLog.setJobStatus(TaskStatus.SUCCESS);
        historyLog.setJobLog("20240115002");
        historyLog.setCreatedAt(testDate);

        when(manualDayJobRepository.findAll(any(Predicate.class), any(Sort.class)))
                .thenReturn(Arrays.asList(historyLog));

        caseStopService.extrapushList(userModel);

        verify(manualDayJobRepository, times(1)).save(any(ManualDayJobLog.class));
    }

    // ==================== extrapushNotify方法测试 ====================

    @Test
    public void testExtrapushNotify_Success() {
        PorecastNotifyRequest request = new PorecastNotifyRequest();
        request.setId("1");
        request.setStatus("true");
        request.setResult("成功");

        ManualDayJobLog log = new ManualDayJobLog();
        log.setId(1L);
        log.setJobStatus(TaskStatus.RUNNING);

        when(manualDayJobRepository.findById(anyLong())).thenReturn(Optional.of(log));

        Map<String, String> result = caseStopService.extrapushNotify(request);

        assertNotNull(result);
        assertEquals("200", result.get("result"));
        assertEquals("成功", result.get("description"));
        verify(manualDayJobRepository).save(any(ManualDayJobLog.class));
    }

    @Test
    public void testExtrapushNotify_Failure() {
        PorecastNotifyRequest request = new PorecastNotifyRequest();
        request.setId("1");
        request.setStatus("false");
        request.setResult("失败");

        ManualDayJobLog log = new ManualDayJobLog();
        log.setId(1L);
        log.setJobStatus(TaskStatus.RUNNING);

        when(manualDayJobRepository.findById(anyLong())).thenReturn(Optional.of(log));

        Map<String, String> result = caseStopService.extrapushNotify(request);

        assertNotNull(result);
        assertEquals("200", result.get("result"));
        verify(manualDayJobRepository).save(any(ManualDayJobLog.class));
    }

    @Test
    public void testExtrapushNotify_LogNotFound() {
        PorecastNotifyRequest request = new PorecastNotifyRequest();
        request.setId("999");
        request.setStatus("true");

        when(manualDayJobRepository.findById(anyLong())).thenReturn(Optional.empty());

        Map<String, String> result = caseStopService.extrapushNotify(request);

        assertNotNull(result);
        assertEquals("200", result.get("result"));
        verify(manualDayJobRepository, never()).save(any(ManualDayJobLog.class));
    }

    // ==================== queryStopCaseStatus方法测试 ====================

    @Test
    public void testQueryStopCaseStatus_CaseStop_Found() {
        Date stopDate = new Date();
        when(caseInfoRepository.findStopCaseByUid(anyString())).thenReturn(stopDate);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "CASE");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(Integer.valueOf(200), Integer.valueOf(result.getCode()));
        assertNotEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_CaseStop_NotFound() {
        when(caseInfoRepository.findStopCaseByUid(anyString())).thenReturn(null);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "CASE");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_PhoneStop_Found() {
        personalContact.setPausePhoneDueDate(testDate);
        when(personalContactRepository.findPhoneStopCaseByInfo(anyString(), anyString()))
                .thenReturn(personalContact);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "PHONE");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_PhoneStop_NotFound() {
        when(personalContactRepository.findPhoneStopCaseByInfo(anyString(), anyString()))
                .thenReturn(null);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "PHONE");

        assertNotNull(result);
        assertEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_PhoneStop_NoDueDate() {
        when(personalContactRepository.findPhoneStopCaseByInfo(anyString(), anyString()))
                .thenReturn(personalContact);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "PHONE");

        assertNotNull(result);
        assertEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_SmsStop_Found() {
        personalContact.setPauseSmsDueDate(testDate);
        when(personalContactRepository.findSMSStopCaseByInfo(anyString(), anyString()))
                .thenReturn(personalContact);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "SMS");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_SmsStop_NotFound() {
        when(personalContactRepository.findSMSStopCaseByInfo(anyString(), anyString()))
                .thenReturn(null);

        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "SMS");

        assertNotNull(result);
        assertEquals("空", result.getMessage());
    }

    @Test
    public void testQueryStopCaseStatus_UnknownType() {
        CommonResult result = caseStopService.queryStopCaseStatus("UID001", "13800138000", "UNKNOWN");

        assertNotNull(result);
        assertEquals("空", result.getMessage());
    }

    // ==================== caseStopForFeign方法测试 - 案件停催 ====================

    @Test
    public void testCaseStopForFeign_CaseNotExistsByCaseNumber() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("INVALID_CASE");
        request.setStopType(StopTypeEnum.CASE.getType());

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(null);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(204, response.getCode());
        assertEquals("案件号不存在", response.getMessage());
    }

    @Test
    public void testCaseStopForFeign_CaseNotExistsByUid() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setUid("INVALID_UID");
        request.setStopType(StopTypeEnum.CASE.getType());

        when(caseInfoService.findCaseInfoByUid(anyString())).thenReturn(null);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(204, response.getCode());
    }

    @Test
    public void testCaseStopForFeign_UnsupportedType() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType("INVALID_TYPE");

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(206, response.getCode());
        assertEquals("不支持的停催类型", response.getMessage());
    }

    @Test
    public void testCaseStopForFeign_AlreadyStopped() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        caseInfo.setStopCollectionStatus("YES");

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(208, response.getCode());
        assertEquals("客户已经停催", response.getMessage());
    }

    @Test
    public void testCaseStopForFeign_WithCollectionLockNotExpired() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        PlcCollectionLock lock = new PlcCollectionLock();
        lock.setExpireDate(new Date(System.currentTimeMillis() + 86400000));

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(lock);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(208, response.getCode());
        assertEquals("客户已经停催!", response.getMessage());
    }

    @Test
    public void testCaseStopForFeign_WithCollectionLockExpired() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");

        PlcCollectionLock lock = new PlcCollectionLock();
        lock.setExpireDate(new Date(System.currentTimeMillis() - 86400000));

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(lock);
        when(caseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);
        when(stopCollectionRepository.save(any(StopCollection.class))).thenReturn(stopCollection);
        when(collectionFeignClient.stopCallByCaseNumber(any())).thenReturn("success");

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
    }

    @Test(expected = CjjClientException.class)
    public void testCaseStopForFeign_HasPendingStopModifyApply() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(null);
        when(caseApplyRecordRepository.exists(any(Predicate.class)))
                .thenReturn(true).thenReturn(false).thenReturn(false);

        caseStopService.caseStopForFeign(request);
    }

    @Test(expected = CjjClientException.class)
    public void testCaseStopForFeign_HasPendingStopRemoveApply() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(null);
        when(caseApplyRecordRepository.exists(any(Predicate.class)))
                .thenReturn(false).thenReturn(true).thenReturn(false);

        caseStopService.caseStopForFeign(request);
    }

    @Test(expected = CjjClientException.class)
    public void testCaseStopForFeign_HasPendingStopApply() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(null);
        when(caseApplyRecordRepository.exists(any(Predicate.class)))
                .thenReturn(false).thenReturn(false).thenReturn(true);

        caseStopService.caseStopForFeign(request);
    }

    @Test
    public void testCaseStopForFeign_CaseStopSuccess() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");
        request.setFromSystem("TEST_SYSTEM");
        request.setApplyReason("测试原因");
        request.setBizNo("BIZ001");
        request.setApplyNo("APPLY001");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(null);
        when(caseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);
        when(stopCollectionRepository.save(any(StopCollection.class))).thenReturn(stopCollection);
        when(collectionFeignClient.stopCallByCaseNumber(any())).thenReturn("success");

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertEquals("成功", response.getMessage());
        assertNotNull(response.getData());
        assertFalse(response.getData().isEmpty());
        assertEquals("BIZ001", response.getData().get(0).getBizNo());
        verify(caseInfoRepository).save(any(CaseInfo.class));
        verify(stopCollectionRepository).save(any(StopCollection.class));
        verify(stopCollectionRecordRepository).save(any(StopCollectionRecord.class));
        verify(caseStopProducer).sendMsg(any(CaseStopMsg.class));
    }

    @Test
    public void testCaseStopForFeign_CaseStopSuccessWithAutoBizNo() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(plcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(
                anyString(), anyString())).thenReturn(null);
        when(caseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);
        when(stopCollectionRepository.save(any(StopCollection.class))).thenReturn(stopCollection);
        when(collectionFeignClient.stopCallByCaseNumber(any())).thenReturn("success");

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertNotNull(response.getData().get(0).getBizNo());
    }

    // ==================== caseStopForFeign方法测试 - 联系人停催 ====================

    @Test
    public void testCaseStopForFeign_ContactNotExistsByContId() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setContId(999L);
        request.setStopEndDate("2024-12-31");

        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.empty());

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(207, response.getCode());
        assertEquals("处于未停催状态案件或联系人不存在", response.getMessage());
    }

    @Test
    public void testCaseStopForFeign_ContactAlreadyStopped() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setContId(1L);
        request.setStopEndDate("2024-12-31");

        personalContact.setPausePhone(CommonFlag.YES);

        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));
        when(personalContactRepository.findByCaseNumber(anyString()))
                .thenReturn(Arrays.asList(personalContact));

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(207, response.getCode());
    }

    @Test
    public void testCaseStopForFeign_PhoneStopSuccess() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setContId(1L);
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");
        request.setFromSystem("TEST_SYSTEM");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));
        when(personalContactRepository.findByCaseNumber(anyString()))
                .thenReturn(Arrays.asList(personalContact));
        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(casePauseActiveService.checkPersonalNumberPauseActive(anyString(), anyList())).thenReturn(true);
        when(casePauseActiveService.saveStopCollectionForContactStop(any(), any()))
                .thenReturn(stopCollection);

        String jsonResponse = "{\"success\":true,\"code\":\"200\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertEquals("成功", response.getMessage());
        verify(personalContactRepository).save(any(PersonalContact.class));
    }

    @Test
    public void testCaseStopForFeign_PhoneStopCheckFailed() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setContId(1L);
        request.setStopEndDate("2024-12-31");

        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));
        when(personalContactRepository.findByCaseNumber(anyString()))
                .thenReturn(Arrays.asList(personalContact));
        when(casePauseActiveService.checkPersonalNumberPauseActive(anyString(), anyList())).thenReturn(false);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(10010003, response.getCode());
        assertEquals("当前停催号码包含了客户本人可催收的最后一个号码", response.getMessage());
    }

    @Test
    public void testCaseStopForFeign_PhoneStopByContValue() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setCaseNumber("CASE001");
        request.setContValue("13800138000");
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(personalContactRepository.findByCaseNumber(anyString()))
                .thenReturn(Arrays.asList(personalContact));
        when(casePauseActiveService.checkPersonalNumberPauseActive(anyString(), anyList())).thenReturn(true);
        when(casePauseActiveService.saveStopCollectionForContactStop(any(), any()))
                .thenReturn(stopCollection);

        String jsonResponse = "{\"success\":true,\"code\":\"200\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
    }

    @Test
    public void testCaseStopForFeign_PhoneStopByContValueOnly() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setContValue("13800138000");
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(personalContactRepository.findByContValue(anyString()))
                .thenReturn(Arrays.asList(personalContact));
        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(casePauseActiveService.checkPersonalNumberPauseActive(anyString(), anyList())).thenReturn(true);
        when(casePauseActiveService.saveStopCollectionForContactStop(any(), any()))
                .thenReturn(stopCollection);

        String jsonResponse = "{\"success\":true,\"code\":\"200\"}";
        PowerMockito.when(HttpUtil.doPostJson(anyString(), anyString())).thenReturn(jsonResponse);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
    }

    @Test
    public void testCaseStopForFeign_SmsStopSuccess() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.SMS.getType());
        request.setContId(1L);
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));
        when(personalContactRepository.findByCaseNumber(anyString()))
                .thenReturn(Arrays.asList(personalContact));
        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(casePauseActiveService.saveStopCollectionForContactStop(any(), any()))
                .thenReturn(stopCollection);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertEquals("成功", response.getMessage());
        verify(personalContactRepository).save(any(PersonalContact.class));
    }

    @Test
    public void testCaseStopForFeign_SmsStopByContValue() {
        CaseStopFeignRequest request = new CaseStopFeignRequest();
        request.setStopType(StopTypeEnum.SMS.getType());
        request.setCaseNumber("CASE001");
        request.setContValue("13800138000");
        request.setStopEndDate("2024-12-31");
        request.setApplyUserName("testUser");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);

        when(caseInfoService.findCaseInfo(anyString())).thenReturn(caseInfo);
        when(personalContactRepository.findByCaseNumber(anyString()))
                .thenReturn(Arrays.asList(personalContact));
        when(casePauseActiveService.saveStopCollectionForContactStop(any(), any()))
                .thenReturn(stopCollection);

        CaseStopFeignResponse response = caseStopService.caseStopForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
    }

    // ==================== caseStopRemoveForFeign方法测试 ====================

    @Test
    public void testCaseStopRemoveForFeign_CaseRemoveSuccess() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");
        request.setReason("测试原因");
        request.setBizNo("BIZ001");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setStopReason("原停催原因");

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(caseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        verify(caseInfoRepository).save(any(CaseInfo.class));
        verify(stopCollectionRepository).save(any(StopCollection.class));
        verify(stopCollectionRecordRepository).save(any(StopCollectionRecord.class));
    }

    @Test
    public void testCaseStopRemoveForFeign_CaseRemoveByUid() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setUid("UID001");
        request.setStopType(StopTypeEnum.CASE.getType());
        request.setApplyUserName("testUser");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setStopReason("原因");

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(caseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
    }

    @Test
    public void testCaseStopRemoveForFeign_CaseRemoveNoCaseNumberAndUid() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setStopType(StopTypeEnum.CASE.getType());

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(203, response.getCode());
        assertEquals("案件解除停催时必须传入caseNumber或uid", response.getMessage());
    }

    @Test
    public void testCaseStopRemoveForFeign_NotFound() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Collections.emptyList());

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(203, response.getCode());
        assertEquals("找不到停催中的记录", response.getMessage());
    }

    @Test
    public void testCaseStopRemoveForFeign_NotStoppingStatus() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        verify(caseInfoRepository, never()).save(any());
    }

    @Test(expected = CjjClientException.class)
    public void testCaseStopRemoveForFeign_HasPendingModifyApply() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setCaseInfo(caseInfo);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(caseApplyRecordRepository.exists(any(Predicate.class)))
                .thenReturn(true).thenReturn(false).thenReturn(false);

        caseStopService.caseStopRemoveForFeign(request);
    }

    @Test(expected = CjjClientException.class)
    public void testCaseStopRemoveForFeign_HasPendingRemoveApply() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setCaseInfo(caseInfo);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(caseApplyRecordRepository.exists(any(Predicate.class)))
                .thenReturn(false).thenReturn(true).thenReturn(false);

        caseStopService.caseStopRemoveForFeign(request);
    }

    @Test(expected = CjjClientException.class)
    public void testCaseStopRemoveForFeign_HasPendingStopApply() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType(StopTypeEnum.CASE.getType());

        StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setCaseInfo(caseInfo);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(caseApplyRecordRepository.exists(any(Predicate.class)))
                .thenReturn(false).thenReturn(false).thenReturn(true);

        caseStopService.caseStopRemoveForFeign(request);
    }

    @Test
    public void testCaseStopRemoveForFeign_PhoneRemoveSuccess() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setContId(1L);
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setApplyUserName("testUser");
        request.setApplyRealName("测试用户");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopType(StopTypeEnum.PHONE.getType());
        stopCollection.setContId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopEndDate(testDate);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        verify(personalContactRepository).save(any(PersonalContact.class));
    }

    @Test
    public void testCaseStopRemoveForFeign_PhoneRemoveByContValue() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setContValue("13800138000");
        request.setStopType(StopTypeEnum.PHONE.getType());
        request.setApplyUserName("testUser");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopType(StopTypeEnum.PHONE.getType());
        stopCollection.setContId(1L);
        stopCollection.setCaseInfo(caseInfo);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
    }

    @Test
    public void testCaseStopRemoveForFeign_PhoneRemoveNoContIdAndValue() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setStopType(StopTypeEnum.PHONE.getType());

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(203, response.getCode());
        assertEquals("电话或短信解除停催时必须传入手机号或联系人id", response.getMessage());
    }

    @Test
    public void testCaseStopRemoveForFeign_SmsRemoveSuccess() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setContId(1L);
        request.setStopType(StopTypeEnum.SMS.getType());
        request.setApplyUserName("testUser");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopType(StopTypeEnum.SMS.getType());
        stopCollection.setContId(1L);
        stopCollection.setCaseInfo(caseInfo);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        verify(personalContactRepository).save(any(PersonalContact.class));
    }

    @Test
    public void testCaseStopRemoveForFeign_ContactNotFound() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setContId(999L);
        request.setStopType(StopTypeEnum.PHONE.getType());

        StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setContId(999L);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.empty());

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        verify(personalContactRepository, never()).save(any());
    }

    @Test
    public void testCaseStopRemoveForFeign_UnsupportedType() {
        CaseStopRemoveFeignRequest request = new CaseStopRemoveFeignRequest();
        request.setCaseNumber("CASE001");
        request.setStopType("INVALID_TYPE");

        CaseStopFeignResponse response = caseStopService.caseStopRemoveForFeign(request);

        assertNotNull(response);
        assertEquals(203, response.getCode());
        assertEquals("不支持的停催类型", response.getMessage());
    }

    // ==================== queryStopInfoForFeign方法测试 ====================

    @Test
    public void testQueryStopInfoForFeign_Empty() {
        StopCollectionFeignRequest request = new StopCollectionFeignRequest();
        request.setUid("UID001");

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Collections.emptyList());

        List<StopCollectionFeignResponse> result = caseStopService.queryStopInfoForFeign(request);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testQueryStopInfoForFeign_WithData() {
        StopCollectionFeignRequest request = new StopCollectionFeignRequest();
        request.setUid("UID001");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopStartTime(testDate);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setStopReason("测试原因");
        stopCollection.setApplyRealName("测试用户");
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
        stopCollection.setCreatedAt(testDate);

        StopCollectionRecord record = new StopCollectionRecord();
        record.setId(1L);
        record.setStopCollectionId(1L);
        record.setStopAction(StopActionEnum.STOP.getAction());
        record.setStopBizDate(testDate);
        record.setStopEndDate(testDate);
        record.setApplyTime(testDate);
        record.setCreatedAt(testDate);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(stopCollectionRecordRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(record));

        List<StopCollectionFeignResponse> result = caseStopService.queryStopInfoForFeign(request);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        StopCollectionFeignResponse response = result.get(0);
        assertEquals("UID001", response.getUid());
        assertEquals("CASE001", response.getCaseNumber());
    }

    @Test
    public void testQueryStopInfoForFeign_WithContValue() {
        StopCollectionFeignRequest request = new StopCollectionFeignRequest();
        request.setContValue("13800138000");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(1L);
        stopCollection.setContValue("13800138000");
        stopCollection.setStopType(StopTypeEnum.PHONE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopStartTime(testDate);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setApplyRealName("测试用户");
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
        stopCollection.setCreatedAt(testDate);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(stopCollectionRecordRepository.findAll(any(Predicate.class)))
                .thenReturn(Collections.emptyList());
        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));

        List<StopCollectionFeignResponse> result = caseStopService.queryStopInfoForFeign(request);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("13800138000", result.get(0).getContValue());
    }

    @Test
    public void testQueryStopInfoForFeign_WithStopType() {
        StopCollectionFeignRequest request = new StopCollectionFeignRequest();
        request.setUid("UID001");
        request.setStopType(StopTypeEnum.CASE.getType());

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopStartTime(testDate);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setApplyRealName("测试用户");
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
        stopCollection.setCreatedAt(testDate);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(stopCollectionRecordRepository.findAll(any(Predicate.class)))
                .thenReturn(Collections.emptyList());

        List<StopCollectionFeignResponse> result = caseStopService.queryStopInfoForFeign(request);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    public void testQueryStopInfoForFeign_WithMultipleRecords() {
        StopCollectionFeignRequest request = new StopCollectionFeignRequest();
        request.setUid("UID001");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopStartTime(testDate);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setApplyRealName("测试用户");
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.NOT_APPLY.getStatus());
        stopCollection.setCreatedAt(testDate);
        stopCollection.setRemoveTime(testDate);
        stopCollection.setRemoveRealName("解除用户");

        StopCollectionRecord record1 = new StopCollectionRecord();
        record1.setId(1L);
        record1.setStopCollectionId(1L);
        record1.setStopAction(StopActionEnum.STOP.getAction());
        record1.setStopBizDate(testDate);
        record1.setStopEndDate(testDate);
        record1.setApplyTime(testDate);
        record1.setCreatedAt(testDate);

        StopCollectionRecord record2 = new StopCollectionRecord();
        record2.setId(2L);
        record2.setStopCollectionId(1L);
        record2.setStopAction(StopActionEnum.STOP_REMOVE.getAction());
        record2.setStopBizDate(testDate);
        record2.setStopEndDate(testDate);
        record2.setApplyTime(testDate);
        record2.setCreatedAt(testDate);

        when(stopCollectionRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(stopCollection));
        when(stopCollectionRecordRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(record1, record2));

        List<StopCollectionFeignResponse> result = caseStopService.queryStopInfoForFeign(request);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertNotNull(result.get(0).getStopRecordList());
        assertEquals(2, result.get(0).getStopRecordList().size());
    }

    @Test
    public void testQueryCaseStopInfoByCaseNumber_ReturnsCurrentCaseStopInfo() {
        caseInfo.setStopCollectionStatus("YES");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopReason("测试原因");
        stopCollection.setStopStartTime(testDate);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setUpdatedAt(testDate);

        when(caseInfoService.findCaseInfo("CASE001")).thenReturn(caseInfo);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(Arrays.asList(stopCollection));

        CaseStopInfoResponse result = caseStopService.queryCaseStopInfoByCaseNumber("CASE001");

        assertNotNull(result);
        assertEquals("UID001", result.getUid());
        assertEquals(StopTypeEnum.CASE.getType(), result.getStopType());
        assertEquals("测试原因", result.getStopReason());
        assertNotNull(result.getStopStart());
        assertNotNull(result.getStopEnd());
    }

    @Test
    public void testQueryCaseStopInfoByCaseNumber_ReturnsNullWhenCaseInfoNotStopping() {
        caseInfo.setStopCollectionStatus("NO");
        when(caseInfoService.findCaseInfo("CASE001")).thenReturn(caseInfo);

        CaseStopInfoResponse result = caseStopService.queryCaseStopInfoByCaseNumber("CASE001");

        assertNull(result);
        verify(stopCollectionRepository, never()).findAll(any(Predicate.class), any(Sort.class));
    }

    @Test
    public void testQueryCaseStopInfoByCaseNumber_ReturnsNullWhenLatestStatusInvalid() {
        caseInfo.setStopCollectionStatus("YES");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(1L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.CASE.getType());
        stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
        stopCollection.setUpdatedAt(testDate);

        when(caseInfoService.findCaseInfo("CASE001")).thenReturn(caseInfo);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(Arrays.asList(stopCollection));

        CaseStopInfoResponse result = caseStopService.queryCaseStopInfoByCaseNumber("CASE001");

        assertNull(result);
    }

    @Test
    public void testQueryCaseStopInfoByCaseNumber_ReturnsLatestStopTypeInsteadOfForcingCase() {
        caseInfo.setStopCollectionStatus("YES");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(2L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.PHONE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setStopReason("手机号停催");
        stopCollection.setStopStartTime(testDate);
        stopCollection.setStopEndDate(testDate);
        stopCollection.setUpdatedAt(testDate);

        when(caseInfoService.findCaseInfo("CASE001")).thenReturn(caseInfo);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(Arrays.asList(stopCollection));

        CaseStopInfoResponse result = caseStopService.queryCaseStopInfoByCaseNumber("CASE001");

        assertNotNull(result);
        assertEquals(StopTypeEnum.PHONE.getType(), result.getStopType());
        assertEquals("手机号停催", result.getStopReason());
    }

    @Test
    public void testQueryCaseStopInfoByCaseNumber_FiltersStoppingStatusInQuery() {
        caseInfo.setStopCollectionStatus("YES");

        StopCollection stopCollection = new StopCollection();
        stopCollection.setId(2L);
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setStopType(StopTypeEnum.PHONE.getType());
        stopCollection.setStopStatus(StopStatusEnum.STOPPING.getStatus());
        stopCollection.setUpdatedAt(testDate);

        ArgumentCaptor<Predicate> predicateCaptor = ArgumentCaptor.forClass(Predicate.class);
        when(caseInfoService.findCaseInfo("CASE001")).thenReturn(caseInfo);
        when(stopCollectionRepository.findAll(predicateCaptor.capture(), any(Sort.class))).thenReturn(Arrays.asList(stopCollection));

        CaseStopInfoResponse result = caseStopService.queryCaseStopInfoByCaseNumber("CASE001");

        assertNotNull(result);
        assertTrue(predicateCaptor.getValue().toString().contains("stopStatus = STOPPING"));
    }

    // ==================== aiStopCase方法测试 ====================

    @Test
    public void testAiStopCase() {
        when(collectionFeignClient.stopCallByCaseNumber(any(AIStopCallRequest.class)))
                .thenReturn("success");

        String result = caseStopService.aiStopCase("CASE001");

        assertNotNull(result);
        assertEquals("success", result);
        verify(collectionFeignClient).stopCallByCaseNumber(any(AIStopCallRequest.class));
    }

    @Test
    public void testAiStopCase_Failed() {
        when(collectionFeignClient.stopCallByCaseNumber(any(AIStopCallRequest.class)))
                .thenReturn("failed");

        String result = caseStopService.aiStopCase("CASE001");

        assertEquals("failed", result);
    }

    // ==================== getCaseStopRecordModel方法测试 ====================

    @Test
    public void testGetCaseStopRecordModel_Empty() {
        when(stopCollectionRecordRepository.findByApplyNo(anyString()))
                .thenReturn(Collections.emptyList());

        List<CaseStopRecordModel> result = caseStopService.getCaseStopRecordModel("APPLY001");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetCaseStopRecordModel_WithData() {
        StopCollectionRecord record = new StopCollectionRecord();
        record.setId(1L);
        record.setCaseNumber("CASE001");
        record.setContId(1L);
        record.setStopEndDate(testDate);
        record.setReason("测试原因");
        record.setRemark("测试备注");

        when(stopCollectionRecordRepository.findByApplyNo(anyString()))
                .thenReturn(Arrays.asList(record));
        when(caseInfoRepository.findCustomerNameByCaseNumber(anyString()))
                .thenReturn("张三");
        when(personalContactRepository.findById(anyLong()))
                .thenReturn(Optional.of(personalContact));

        List<CaseStopRecordModel> result = caseStopService.getCaseStopRecordModel("APPLY001");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        CaseStopRecordModel model = result.get(0);
        assertEquals("CASE001", model.getCaseNumber());
        assertEquals("张三", model.getCustomerName());
    }

    @Test
    public void testGetCaseStopRecordModel_WithoutContact() {
        StopCollectionRecord record = new StopCollectionRecord();
        record.setId(1L);
        record.setCaseNumber("CASE001");
        record.setStopEndDate(testDate);
        record.setReason("测试原因");

        when(stopCollectionRecordRepository.findByApplyNo(anyString()))
                .thenReturn(Arrays.asList(record));
        when(caseInfoRepository.findCustomerNameByCaseNumber(anyString()))
                .thenReturn("张三");
        when(personalContactRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        List<CaseStopRecordModel> result = caseStopService.getCaseStopRecordModel("APPLY001");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // ==================== getPersonalContacts方法测试 ====================

    @Test
    public void testGetPersonalContacts_Empty() {
        when(personalContactRepository.findAll(any(Predicate.class)))
                .thenReturn(Collections.emptyList());

        List<PersonalContact> result = caseStopService.getPersonalContacts(1L, "CASE001");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetPersonalContacts_WithData() {
        when(personalContactRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(personalContact))
                .thenReturn(Arrays.asList(personalContact));

        List<PersonalContact> result = caseStopService.getPersonalContacts(1L, "CASE001");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    public void testGetPersonalContacts_EmptyPhoneList() {
        PersonalContact contactWithoutPhone = new PersonalContact();
        contactWithoutPhone.setId(1L);
        contactWithoutPhone.setCaseNumber("CASE001");

        when(personalContactRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(contactWithoutPhone));

        List<PersonalContact> result = caseStopService.getPersonalContacts(1L, "CASE001");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetPersonalContacts_NoMatchingContacts() {
        when(personalContactRepository.findAll(any(Predicate.class)))
                .thenReturn(Arrays.asList(personalContact))
                .thenReturn(Collections.emptyList());

        List<PersonalContact> result = caseStopService.getPersonalContacts(1L, "CASE001");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== overdueCaseStopRecord方法测试 ====================

    @Test
    public void testOverdueCaseStopRecord() {
        StopCollectionRecord record = new StopCollectionRecord();
        record.setId(1L);
        record.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());

        when(stopCollectionRecordRepository.findByApplyNo(anyString()))
                .thenReturn(Arrays.asList(record));

        caseStopService.overdueCaseStopRecord("APPLY001");

        verify(stopCollectionRecordRepository).saveAll(anyList());
        assertEquals(StopApplyStatusEnum.OVERDUE.getStatus(), record.getApplyStatus());
    }

    @Test
    public void testOverdueCaseStopRecord_Empty() {
        when(stopCollectionRecordRepository.findByApplyNo(anyString()))
                .thenReturn(null);

        caseStopService.overdueCaseStopRecord("APPLY001");

        verify(stopCollectionRecordRepository, never()).saveAll(anyList());
    }

    @Test
    public void testOverdueCaseStopRecord_MultipleRecords() {
        StopCollectionRecord record1 = new StopCollectionRecord();
        record1.setId(1L);
        record1.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());

        StopCollectionRecord record2 = new StopCollectionRecord();
        record2.setId(2L);
        record2.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());

        when(stopCollectionRecordRepository.findByApplyNo(anyString()))
                .thenReturn(Arrays.asList(record1, record2));

        caseStopService.overdueCaseStopRecord("APPLY001");

        verify(stopCollectionRecordRepository).saveAll(anyList());
        assertEquals(StopApplyStatusEnum.OVERDUE.getStatus(), record1.getApplyStatus());
        assertEquals(StopApplyStatusEnum.OVERDUE.getStatus(), record2.getApplyStatus());
    }

    // ==================== rejectCaseStopRecord方法测试 ====================

    @Test
    public void testRejectCaseStopRecord() {
        StopCollectionRecord record = new StopCollectionRecord();
        record.setId(1L);
        record.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());

        caseStopService.rejectCaseStopRecord(record, userModel);

        verify(stopCollectionRecordRepository).save(any(StopCollectionRecord.class));
        assertEquals(StopApplyStatusEnum.REJECT.getStatus(), record.getApplyStatus());
        assertEquals(userModel.getUserId(), record.getApproveUserId());
        assertEquals(userModel.getUserName(), record.getApproveUserName());
        assertEquals(userModel.getRealName(), record.getApproveRealName());
    }

    // ==================== passCaseStopRecord方法测试 ====================

    @Test
    public void testPassCaseStopRecord() {
        StopCollectionRecord record = new StopCollectionRecord();
        record.setId(1L);
        record.setApplyStatus(StopApplyStatusEnum.APPLYING.getStatus());

        caseStopService.passCaseStopRecord(record, userModel);

        verify(stopCollectionRecordRepository).save(any(StopCollectionRecord.class));
        assertEquals(StopApplyStatusEnum.PASS.getStatus(), record.getApplyStatus());
        assertEquals(userModel.getUserId(), record.getApproveUserId());
        assertEquals(userModel.getUserName(), record.getApproveUserName());
        assertEquals(userModel.getRealName(), record.getApproveRealName());
    }
}
