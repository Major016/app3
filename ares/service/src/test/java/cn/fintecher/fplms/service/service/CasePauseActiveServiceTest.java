package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.CaseStopMsg;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.fintecher.fplms.service.bo.stop.StopCollectionBO;
import cn.fintecher.fplms.service.model.event.CaseStopPhoneEvent;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.CasePauseActiveResponse;
import cn.fintecher.fplms.service.model.response.PersonalContactStopCheckResp;
import cn.fintecher.fplms.service.model.response.StopUpdateResponse;
import cn.fintecher.fplms.service.producer.CaseStopProducer;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.RemoveApplyStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopActionEnum;
import cn.fintecher.fplms.service.service.enums.StopStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import com.google.common.eventbus.AsyncEventBus;
import com.querydsl.core.BooleanBuilder;
import org.springframework.context.ApplicationEventPublisher;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CasePauseActiveServiceTest {

    @Mock
    private CaseApplyRecordService mockCaseApplyRecordService;
    @Mock
    private CaseApplyRecordRepository mockCaseApplyRecordRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private CaseTurnRecordRepository mockCaseTurnRecordRepository;
    @Mock
    private MsgNoticeService mockMsgNoticeService;
    @Mock
    private CaseStopService mockCaseStopService;
    @Mock
    private MsgNoticeRepository mockMsgNoticeRepository;
    @Mock
    private CaseTurnRecordService mockCaseTurnRecordService;
    @Mock
    private StopCollectionRepository mockStopCollectionRepository;
    @Mock
    private StopCollectionRecordRepository mockStopCollectionRecordRepository;
    @Mock
    private CaseInfoService mockCaseInfoService;
    @Mock
    private CaseStopProducer mockCaseStopProducer;
    @Mock
    private PlcCollectionLockRepository mockPlcCollectionLockRepository;
    @Mock
    private AsyncEventBus mockAsyncEventBus;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private SystemBasisFeignClient mockSystemBasisFeignClient;
    @Mock
    private ConstantConfigService mockConstantConfigService;
    @Mock
    private ApplicationEventPublisher mockApplicationEventPublisher;

    @InjectMocks
    private CasePauseActiveService casePauseActiveServiceUnderTest;


    @Test
    public void testCaseStopOrRemove() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure PlcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc(...).
        final PlcCollectionLock plcCollectionLock = new PlcCollectionLock();
        plcCollectionLock.setId(0L);
        plcCollectionLock.setCaseNumber("caseNumber");
        plcCollectionLock.setExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionLock.setBusinessType("businessType");
        plcCollectionLock.setBusinessNo("businessNo");
        when(mockPlcCollectionLockRepository.findFirstByCaseNumberAndStatusOrderByExpireDateDesc("caseNumber",
                "code")).thenReturn(plcCollectionLock);

        when(mockCaseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(any(CaseApplyRecordCommonRequest.class), any(UserModel.class))).thenReturn(applyResponse);

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAll(any(Predicate.class))).thenReturn(stopCollections);

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo2);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo3);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection1);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.caseStopOrRemove(casePauseActiveRequest,
                userModel);


    }

    @Test
    public void testCaseStopOrRemove_CaseInfoRepositoryReturnsNull() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.caseStopOrRemove(casePauseActiveRequest,
                userModel);

        // Verify the results
    }

    @Test
    public void testCaseStopOrRemove_CaseApplyRecordRepositoryReturnsTrue() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockCaseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.caseStopOrRemove(casePauseActiveRequest,
                userModel);

        // Verify the results
    }

    @Test
    public void testCaseStopOrRemove_StopCollectionRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockCaseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo2);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.caseStopOrRemove(casePauseActiveRequest,
                userModel);

        // Verify the results
        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
        verify(mockCaseApplyRecordService).tryAutoApprove("applyNo", ApplyCategory.CASE_STOP, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build());
    }

    @Test
    public void testSmsStop() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setCaseNumber("caseNumber");
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setPauseSms(CommonFlag.YES);
        personalContact2.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact2.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact2.setPausePhone(CommonFlag.YES);
        personalContact2.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact2.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact1 = Optional.of(personalContact2);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact1);

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo2);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo3);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection1);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.smsStop(casePauseActiveRequest, userModel);

        // Verify the results
        verify(mockPersonalContactRepository).updateWhenPauseSms(0L, "name",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
    }

    @Test
    public void testSmsStop_PersonalContactRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.smsStop(casePauseActiveRequest, userModel);

        // Verify the results
        assertNull(result);
    }


    @Test
    public void testSmsRemove() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("1");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(any(Predicate.class))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(any(CaseApplyRecordCommonRequest.class), any(UserModel.class))).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.smsRemove(casePauseActiveRequest, userModel);

        // Verify the results
        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);
        verify(mockCaseApplyRecordService).tryAutoApprove("applyNo", ApplyCategory.CASE_STOP, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build());
    }

    @Test
    public void testSmsRemove_PersonalContactRepositoryReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.smsRemove(casePauseActiveRequest, userModel);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testSmsRemove_CaseApplyRecordServiceCreateApprovalReturnsNull() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(null);
        casePauseActiveServiceUnderTest.smsRemove(casePauseActiveRequest, userModel);
    }

    @Test
    public void testSmsRemove_StopCollectionRecordRepositoryExistsReturnsTrue() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(true);
        casePauseActiveServiceUnderTest.smsRemove(casePauseActiveRequest, userModel);
    }

    @Test
    public void testSmsRemove_StopCollectionRepositoryReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(false);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
        casePauseActiveServiceUnderTest.smsRemove(casePauseActiveRequest, userModel);
    }

    @Test
    public void testPhoneStop() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockDistributedLock.tryLock("s")).thenReturn(true);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure PersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setPauseSms(CommonFlag.YES);
        personalContact1.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhone(CommonFlag.YES);
        personalContact1.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts1 = Arrays.asList(personalContact1);
        when(mockPersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause("caseNumber",
                Arrays.asList("value"))).thenReturn(personalContacts1);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact3 = new PersonalContact();
        personalContact3.setId(0L);
        personalContact3.setCaseNumber("caseNumber");
        personalContact3.setContName("contName");
        personalContact3.setContValue("contValue");
        personalContact3.setPauseSms(CommonFlag.YES);
        personalContact3.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact3.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact3.setPausePhone(CommonFlag.YES);
        personalContact3.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact3.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact2 = Optional.of(personalContact3);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact2);

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo2);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo3);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection1);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneStop(casePauseActiveRequest, userModel);

        // Verify the results
        verify(mockPersonalContactRepository).updateWhenPausePhone(0L, "name",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
        verify(mockAsyncEventBus).post(CaseStopPhoneEvent.builder()
                .conId(0L)
                .caseNumber("caseNumber")
                .build());
        verify(mockCaseStopService).caseStop(Arrays.asList("value"), Arrays.asList(0L), "STOP_BY_PHONE");
        verify(mockDistributedLock).unlock("s");
    }

    @Test
    public void testPhoneStop_DistributedLockTryLockReturnsFalse() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockDistributedLock.tryLock("s")).thenReturn(false);
        casePauseActiveServiceUnderTest.phoneStop(casePauseActiveRequest, userModel);
    }

    @Test
    public void testPhoneStop_PersonalContactRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockDistributedLock.tryLock("s")).thenReturn(true);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneStop(casePauseActiveRequest, userModel);

        // Verify the results
        assertNull(result);
        verify(mockDistributedLock).unlock("s");
    }

    @Test
    public void testPhoneStop_PersonalContactRepositoryFindPersonalByCaseNumberAndContactRelationsAndNoPauseReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockDistributedLock.tryLock("s")).thenReturn(true);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        when(mockPersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause("caseNumber",
                Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneStop(casePauseActiveRequest, userModel);

        // Verify the results
        verify(mockDistributedLock).unlock("s");
    }

    @Test
    public void testPhoneStop_PersonalContactRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockDistributedLock.tryLock("s")).thenReturn(true);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure PersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setPauseSms(CommonFlag.YES);
        personalContact1.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhone(CommonFlag.YES);
        personalContact1.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts1 = Arrays.asList(personalContact1);
        when(mockPersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause("caseNumber",
                Arrays.asList("value"))).thenReturn(personalContacts1);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneStop(casePauseActiveRequest, userModel);

        // Verify the results
        verify(mockDistributedLock).unlock("s");
    }

    @Test
    public void testPhoneStop_StopCollectionRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockDistributedLock.tryLock("s")).thenReturn(true);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure PersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setPauseSms(CommonFlag.YES);
        personalContact1.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhone(CommonFlag.YES);
        personalContact1.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts1 = Arrays.asList(personalContact1);
        when(mockPersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause("caseNumber",
                Arrays.asList("value"))).thenReturn(personalContacts1);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact3 = new PersonalContact();
        personalContact3.setId(0L);
        personalContact3.setCaseNumber("caseNumber");
        personalContact3.setContName("contName");
        personalContact3.setContValue("contValue");
        personalContact3.setPauseSms(CommonFlag.YES);
        personalContact3.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact3.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact3.setPausePhone(CommonFlag.YES);
        personalContact3.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact3.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact2 = Optional.of(personalContact3);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact2);

        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo2);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneStop(casePauseActiveRequest, userModel);

        // Verify the results
        verify(mockPersonalContactRepository).updateWhenPausePhone(0L, "name",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
        verify(mockAsyncEventBus).post(CaseStopPhoneEvent.builder()
                .conId(0L)
                .caseNumber("caseNumber")
                .build());
        verify(mockCaseStopService).caseStop(Arrays.asList("value"), Arrays.asList(0L), "STOP_BY_PHONE");
        verify(mockDistributedLock).unlock("s");
    }

    @Test
    public void testPhoneRemove() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo1);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneRemove(casePauseActiveRequest,
                userModel);

        // Verify the results
        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);
        verify(mockCaseApplyRecordService).tryAutoApprove("applyNo", ApplyCategory.CASE_STOP, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build());
    }

    @Test
    public void testPhoneRemove_PersonalContactRepositoryReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, Object> result = casePauseActiveServiceUnderTest.phoneRemove(casePauseActiveRequest,
                userModel);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testPhoneRemove_CaseApplyRecordServiceCreateApprovalReturnsNull() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(null);
        casePauseActiveServiceUnderTest.phoneRemove(casePauseActiveRequest, userModel);
    }

    @Test
    public void testPhoneRemove_StopCollectionRecordRepositoryExistsReturnsTrue() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(true);
        casePauseActiveServiceUnderTest.phoneRemove(casePauseActiveRequest, userModel);
    }

    @Test
    public void testPhoneRemove_StopCollectionRepositoryReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
        request.setApplyCategory(ApplyCategory.CASE_STOP);
        request.setApplyDescription("applyDescription");
        request.setCaseNumber("caseNumber");
        request.setRemark("remark");
        request.setData("data");
        when(mockCaseApplyRecordService.createApproval(request, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(false);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
        casePauseActiveServiceUnderTest.phoneRemove(casePauseActiveRequest, userModel);
    }

    @Test
    public void testCaseStopComplete() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setCaseInfo(caseInfo2);
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        final Optional<CaseInfoRecord> caseInfoRecord1 = Optional.of(caseInfoRecord2);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord1);

        // Configure CaseTurnRecordRepository.findAll(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord);
        when(mockCaseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(caseTurnRecords);

        // Configure CaseInfoRecordRepository.saveAndFlush(...).
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setCaseInfo(caseInfo3);
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo4);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("assistCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("assistDeptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setHandworkCode("handworkCode");
        when(mockCaseInfoRecordRepository.saveAndFlush(s)).thenReturn(caseInfoRecord3);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo6 = new CaseInfo();
        caseInfo6.setId(0L);
        caseInfo6.setCaseNumber("caseNumber");
        caseInfo6.setUid("uid");
        caseInfo6.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo6.setCustomerName("customerName");
        caseInfo6.setCollectionStatus("collectionStatus");
        caseInfo6.setStopCollectionStatus("stopCollectionStatus");
        caseInfo6.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("assistDeptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCollectorId(0L);
        caseInfoRecord5.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setAssistDeptId(0L);
        caseInfoRecord5.setAssistDeptCode("assistDeptCode");
        caseInfoRecord5.setAssistDeptName("assistDeptName");
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setHandworkCode("handworkCode");
        caseInfo6.setCaseInfoRecords(Arrays.asList(caseInfoRecord5));
        caseInfo6.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo6.setRuleCategory(RuleCategory.SELF);
        caseInfo6.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo6);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        when(mockCaseStopService.caseStop(Arrays.asList("value"), Arrays.asList(0L), "STOP_BY_CUST"))
                .thenReturn(new HashMap<>());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setId(0L);
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("assistDeptName");
        caseTurnRecord1.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("realName");
        caseTurnRecord1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord1);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s1 = new CaseTurnRecord();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setTurnType(TurnType.MANUAL);
        s1.setRuleCode("ruleCode");
        s1.setTurnProperty(TurnProperty.ASSIST);
        s1.setDeptId(0L);
        s1.setDeptName("assistDeptName");
        s1.setCurrentCollectorName("assistCollectorRealName");
        s1.setCurrentCollectorId(0L);
        s1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorId(0L);
        s1.setOperatorRealName("realName");
        s1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s1);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
        verify(mockCaseInfoRepository).updateStopCaseById(0L, Constants.YES,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s4 = new StopCollectionRecord();
        s4.setBizNo("bizNo");
        s4.setCaseNumber("caseNumber");
        s4.setContId(0L);
        s4.setContName("contName");
        s4.setContValue("contValue");
        s4.setStopCollectionId(0L);
        s4.setStopType("type");
        s4.setStopAction("action");
        s4.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyNo("applyNo");
        s4.setApplyStatus("status");
        s4.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyUserId(0L);
        s4.setApplyUserName("userName");
        s4.setApplyRealName("realName");
        s4.setFromSystem("ares");
        s4.setReason("applyDescription");
        s4.setRemark("remark");
        s4.setApproveUserId(0L);
        s4.setApproveUserName("userName");
        s4.setApproveRealName("realName");
        s4.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s4);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s5 = new StopCollection();
        s5.setId(0L);
        final CaseInfo caseInfo7 = new CaseInfo();
        caseInfo7.setId(0L);
        caseInfo7.setCaseNumber("caseNumber");
        caseInfo7.setUid("uid");
        caseInfo7.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo7.setCustomerName("customerName");
        caseInfo7.setCollectionStatus("collectionStatus");
        caseInfo7.setStopCollectionStatus("stopCollectionStatus");
        caseInfo7.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord6 = new CaseInfoRecord();
        caseInfoRecord6.setCurrentCollectorId(0L);
        caseInfoRecord6.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord6.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord6.setDeptId(0L);
        caseInfoRecord6.setDeptCode("deptCode");
        caseInfoRecord6.setDeptName("assistDeptName");
        caseInfoRecord6.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord6.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord6.setAssistCollectorId(0L);
        caseInfoRecord6.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord6.setAssistDeptId(0L);
        caseInfoRecord6.setAssistDeptCode("assistDeptCode");
        caseInfoRecord6.setAssistDeptName("assistDeptName");
        caseInfoRecord6.setRuleCode("ruleCode");
        caseInfoRecord6.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord6.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord6.setHandworkCode("handworkCode");
        caseInfo7.setCaseInfoRecords(Arrays.asList(caseInfoRecord6));
        caseInfo7.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo7.setRuleCategory(RuleCategory.SELF);
        caseInfo7.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setCaseInfo(caseInfo7);
        s5.setContId(0L);
        s5.setContName("contName");
        s5.setContValue("contValue");
        s5.setStopType("type");
        s5.setStopStatus("status");
        s5.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setApplyUserName("userName");
        s5.setApplyRealName("realName");
        s5.setApplyFromSystem("ares");
        s5.setStopReason("applyDescription");
        s5.setStopRemark("remark");
        s5.setRemoveApplyStatus("status");
        s5.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setRemoveUserName("userName");
        s5.setRemoveRealName("realName");
        s5.setRemoveFromSystem("ares");
        s5.setRemoveReason("applyDescription");
        s5.setRemoveRemark("remark");
        s5.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s5);
        verify(mockCaseStopService).aiStopCase("caseNumber");
        verify(mockCaseStopProducer).sendMsg(CaseStopMsg.builder()
                .caseNumber("caseNumber")
                .build());
        verify(mockAsyncEventBus).post(CaseStopPhoneEvent.builder()
                .conId(0L)
                .caseNumber("caseNumber")
                .build());
        verify(mockMsgNoticeService).sendMessageToWeb(0L, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
    }

    @Test
    public void testCaseStopComplete_CaseInfoRepositoryFindOneReturnsAbsent() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setCaseInfo(caseInfo);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Configure CaseTurnRecordRepository.findAll(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord);
        when(mockCaseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(caseTurnRecords);

        // Configure CaseInfoRecordRepository.saveAndFlush(...).
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setCaseInfo(caseInfo1);
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo2);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("assistCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("assistDeptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setHandworkCode("handworkCode");
        when(mockCaseInfoRecordRepository.saveAndFlush(s)).thenReturn(caseInfoRecord2);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo4.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo4);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        when(mockCaseStopService.caseStop(Arrays.asList("value"), Arrays.asList(0L), "STOP_BY_CUST"))
                .thenReturn(new HashMap<>());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setId(0L);
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("assistDeptName");
        caseTurnRecord1.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("realName");
        caseTurnRecord1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord1);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s1 = new CaseTurnRecord();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setTurnType(TurnType.MANUAL);
        s1.setRuleCode("ruleCode");
        s1.setTurnProperty(TurnProperty.ASSIST);
        s1.setDeptId(0L);
        s1.setDeptName("assistDeptName");
        s1.setCurrentCollectorName("assistCollectorRealName");
        s1.setCurrentCollectorId(0L);
        s1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorId(0L);
        s1.setOperatorRealName("realName");
        s1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s1);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
        verify(mockCaseInfoRepository).updateStopCaseById(0L, Constants.YES,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s4 = new StopCollectionRecord();
        s4.setBizNo("bizNo");
        s4.setCaseNumber("caseNumber");
        s4.setContId(0L);
        s4.setContName("contName");
        s4.setContValue("contValue");
        s4.setStopCollectionId(0L);
        s4.setStopType("type");
        s4.setStopAction("action");
        s4.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyNo("applyNo");
        s4.setApplyStatus("status");
        s4.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyUserId(0L);
        s4.setApplyUserName("userName");
        s4.setApplyRealName("realName");
        s4.setFromSystem("ares");
        s4.setReason("applyDescription");
        s4.setRemark("remark");
        s4.setApproveUserId(0L);
        s4.setApproveUserName("userName");
        s4.setApproveRealName("realName");
        s4.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s4);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s5 = new StopCollection();
        s5.setId(0L);
        final CaseInfo caseInfo5 = new CaseInfo();
        caseInfo5.setId(0L);
        caseInfo5.setCaseNumber("caseNumber");
        caseInfo5.setUid("uid");
        caseInfo5.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo5.setCustomerName("customerName");
        caseInfo5.setCollectionStatus("collectionStatus");
        caseInfo5.setStopCollectionStatus("stopCollectionStatus");
        caseInfo5.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("assistDeptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCollectorId(0L);
        caseInfoRecord5.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setAssistDeptId(0L);
        caseInfoRecord5.setAssistDeptCode("assistDeptCode");
        caseInfoRecord5.setAssistDeptName("assistDeptName");
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setHandworkCode("handworkCode");
        caseInfo5.setCaseInfoRecords(Arrays.asList(caseInfoRecord5));
        caseInfo5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo5.setRuleCategory(RuleCategory.SELF);
        caseInfo5.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setCaseInfo(caseInfo5);
        s5.setContId(0L);
        s5.setContName("contName");
        s5.setContValue("contValue");
        s5.setStopType("type");
        s5.setStopStatus("status");
        s5.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setApplyUserName("userName");
        s5.setApplyRealName("realName");
        s5.setApplyFromSystem("ares");
        s5.setStopReason("applyDescription");
        s5.setStopRemark("remark");
        s5.setRemoveApplyStatus("status");
        s5.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setRemoveUserName("userName");
        s5.setRemoveRealName("realName");
        s5.setRemoveFromSystem("ares");
        s5.setRemoveReason("applyDescription");
        s5.setRemoveRemark("remark");
        s5.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s5);
        verify(mockCaseStopService).aiStopCase("caseNumber");
        verify(mockCaseStopProducer).sendMsg(CaseStopMsg.builder()
                .caseNumber("caseNumber")
                .build());
        verify(mockAsyncEventBus).post(CaseStopPhoneEvent.builder()
                .conId(0L)
                .caseNumber("caseNumber")
                .build());
        verify(mockMsgNoticeService).sendMessageToWeb(0L, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
    }

    @Test
    public void testCaseStopComplete_CaseInfoRecordRepositoryFindOneReturnsAbsent() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Configure CaseTurnRecordRepository.findAll(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord);
        when(mockCaseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(caseTurnRecords);

        // Configure CaseInfoRecordRepository.saveAndFlush(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setCaseInfo(caseInfo2);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo3);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("assistCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("assistDeptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setHandworkCode("handworkCode");
        when(mockCaseInfoRecordRepository.saveAndFlush(s)).thenReturn(caseInfoRecord1);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo5 = new CaseInfo();
        caseInfo5.setId(0L);
        caseInfo5.setCaseNumber("caseNumber");
        caseInfo5.setUid("uid");
        caseInfo5.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo5.setCustomerName("customerName");
        caseInfo5.setCollectionStatus("collectionStatus");
        caseInfo5.setStopCollectionStatus("stopCollectionStatus");
        caseInfo5.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo5.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo5.setRuleCategory(RuleCategory.SELF);
        caseInfo5.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo5);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        when(mockCaseStopService.caseStop(Arrays.asList("value"), Arrays.asList(0L), "STOP_BY_CUST"))
                .thenReturn(new HashMap<>());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setId(0L);
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("assistDeptName");
        caseTurnRecord1.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("realName");
        caseTurnRecord1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord1);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s1 = new CaseTurnRecord();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setTurnType(TurnType.MANUAL);
        s1.setRuleCode("ruleCode");
        s1.setTurnProperty(TurnProperty.ASSIST);
        s1.setDeptId(0L);
        s1.setDeptName("assistDeptName");
        s1.setCurrentCollectorName("assistCollectorRealName");
        s1.setCurrentCollectorId(0L);
        s1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorId(0L);
        s1.setOperatorRealName("realName");
        s1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s1);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
        verify(mockCaseInfoRepository).updateStopCaseById(0L, Constants.YES,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s4 = new StopCollectionRecord();
        s4.setBizNo("bizNo");
        s4.setCaseNumber("caseNumber");
        s4.setContId(0L);
        s4.setContName("contName");
        s4.setContValue("contValue");
        s4.setStopCollectionId(0L);
        s4.setStopType("type");
        s4.setStopAction("action");
        s4.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyNo("applyNo");
        s4.setApplyStatus("status");
        s4.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyUserId(0L);
        s4.setApplyUserName("userName");
        s4.setApplyRealName("realName");
        s4.setFromSystem("ares");
        s4.setReason("applyDescription");
        s4.setRemark("remark");
        s4.setApproveUserId(0L);
        s4.setApproveUserName("userName");
        s4.setApproveRealName("realName");
        s4.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s4);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s5 = new StopCollection();
        s5.setId(0L);
        final CaseInfo caseInfo6 = new CaseInfo();
        caseInfo6.setId(0L);
        caseInfo6.setCaseNumber("caseNumber");
        caseInfo6.setUid("uid");
        caseInfo6.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo6.setCustomerName("customerName");
        caseInfo6.setCollectionStatus("collectionStatus");
        caseInfo6.setStopCollectionStatus("stopCollectionStatus");
        caseInfo6.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo6.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo6.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo6.setRuleCategory(RuleCategory.SELF);
        caseInfo6.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setCaseInfo(caseInfo6);
        s5.setContId(0L);
        s5.setContName("contName");
        s5.setContValue("contValue");
        s5.setStopType("type");
        s5.setStopStatus("status");
        s5.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setApplyUserName("userName");
        s5.setApplyRealName("realName");
        s5.setApplyFromSystem("ares");
        s5.setStopReason("applyDescription");
        s5.setStopRemark("remark");
        s5.setRemoveApplyStatus("status");
        s5.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setRemoveUserName("userName");
        s5.setRemoveRealName("realName");
        s5.setRemoveFromSystem("ares");
        s5.setRemoveReason("applyDescription");
        s5.setRemoveRemark("remark");
        s5.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s5);
        verify(mockCaseStopService).aiStopCase("caseNumber");
        verify(mockCaseStopProducer).sendMsg(CaseStopMsg.builder()
                .caseNumber("caseNumber")
                .build());
        verify(mockAsyncEventBus).post(CaseStopPhoneEvent.builder()
                .conId(0L)
                .caseNumber("caseNumber")
                .build());
        verify(mockMsgNoticeService).sendMessageToWeb(0L, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
    }

    @Test
    public void testCaseStopComplete_CaseTurnRecordRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setCaseInfo(caseInfo2);
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        final Optional<CaseInfoRecord> caseInfoRecord1 = Optional.of(caseInfoRecord2);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord1);

        when(mockCaseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Configure CaseInfoRecordRepository.saveAndFlush(...).
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setCaseInfo(caseInfo3);
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo4);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("assistCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("assistDeptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setHandworkCode("handworkCode");
        when(mockCaseInfoRecordRepository.saveAndFlush(s)).thenReturn(caseInfoRecord3);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo6 = new CaseInfo();
        caseInfo6.setId(0L);
        caseInfo6.setCaseNumber("caseNumber");
        caseInfo6.setUid("uid");
        caseInfo6.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo6.setCustomerName("customerName");
        caseInfo6.setCollectionStatus("collectionStatus");
        caseInfo6.setStopCollectionStatus("stopCollectionStatus");
        caseInfo6.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("assistDeptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCollectorId(0L);
        caseInfoRecord5.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setAssistDeptId(0L);
        caseInfoRecord5.setAssistDeptCode("assistDeptCode");
        caseInfoRecord5.setAssistDeptName("assistDeptName");
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setHandworkCode("handworkCode");
        caseInfo6.setCaseInfoRecords(Arrays.asList(caseInfoRecord5));
        caseInfo6.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo6.setRuleCategory(RuleCategory.SELF);
        caseInfo6.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo6);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        when(mockCaseStopService.caseStop(Arrays.asList("value"), Arrays.asList(0L), "STOP_BY_CUST"))
                .thenReturn(new HashMap<>());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s1 = new CaseTurnRecord();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setTurnType(TurnType.MANUAL);
        s1.setRuleCode("ruleCode");
        s1.setTurnProperty(TurnProperty.ASSIST);
        s1.setDeptId(0L);
        s1.setDeptName("assistDeptName");
        s1.setCurrentCollectorName("assistCollectorRealName");
        s1.setCurrentCollectorId(0L);
        s1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorId(0L);
        s1.setOperatorRealName("realName");
        s1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s1);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
        verify(mockCaseInfoRepository).updateStopCaseById(0L, Constants.YES,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s4 = new StopCollectionRecord();
        s4.setBizNo("bizNo");
        s4.setCaseNumber("caseNumber");
        s4.setContId(0L);
        s4.setContName("contName");
        s4.setContValue("contValue");
        s4.setStopCollectionId(0L);
        s4.setStopType("type");
        s4.setStopAction("action");
        s4.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyNo("applyNo");
        s4.setApplyStatus("status");
        s4.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setApplyUserId(0L);
        s4.setApplyUserName("userName");
        s4.setApplyRealName("realName");
        s4.setFromSystem("ares");
        s4.setReason("applyDescription");
        s4.setRemark("remark");
        s4.setApproveUserId(0L);
        s4.setApproveUserName("userName");
        s4.setApproveRealName("realName");
        s4.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s4);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s5 = new StopCollection();
        s5.setId(0L);
        final CaseInfo caseInfo7 = new CaseInfo();
        caseInfo7.setId(0L);
        caseInfo7.setCaseNumber("caseNumber");
        caseInfo7.setUid("uid");
        caseInfo7.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo7.setCustomerName("customerName");
        caseInfo7.setCollectionStatus("collectionStatus");
        caseInfo7.setStopCollectionStatus("stopCollectionStatus");
        caseInfo7.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord6 = new CaseInfoRecord();
        caseInfoRecord6.setCurrentCollectorId(0L);
        caseInfoRecord6.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord6.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord6.setDeptId(0L);
        caseInfoRecord6.setDeptCode("deptCode");
        caseInfoRecord6.setDeptName("assistDeptName");
        caseInfoRecord6.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord6.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord6.setAssistCollectorId(0L);
        caseInfoRecord6.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord6.setAssistDeptId(0L);
        caseInfoRecord6.setAssistDeptCode("assistDeptCode");
        caseInfoRecord6.setAssistDeptName("assistDeptName");
        caseInfoRecord6.setRuleCode("ruleCode");
        caseInfoRecord6.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord6.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord6.setHandworkCode("handworkCode");
        caseInfo7.setCaseInfoRecords(Arrays.asList(caseInfoRecord6));
        caseInfo7.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo7.setRuleCategory(RuleCategory.SELF);
        caseInfo7.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setCaseInfo(caseInfo7);
        s5.setContId(0L);
        s5.setContName("contName");
        s5.setContValue("contValue");
        s5.setStopType("type");
        s5.setStopStatus("status");
        s5.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setApplyUserName("userName");
        s5.setApplyRealName("realName");
        s5.setApplyFromSystem("ares");
        s5.setStopReason("applyDescription");
        s5.setStopRemark("remark");
        s5.setRemoveApplyStatus("status");
        s5.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setRemoveUserName("userName");
        s5.setRemoveRealName("realName");
        s5.setRemoveFromSystem("ares");
        s5.setRemoveReason("applyDescription");
        s5.setRemoveRemark("remark");
        s5.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s5);
        verify(mockCaseStopService).aiStopCase("caseNumber");
        verify(mockCaseStopProducer).sendMsg(CaseStopMsg.builder()
                .caseNumber("caseNumber")
                .build());
        verify(mockAsyncEventBus).post(CaseStopPhoneEvent.builder()
                .conId(0L)
                .caseNumber("caseNumber")
                .build());
        verify(mockMsgNoticeService).sendMessageToWeb(0L, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
    }

    @Test
    public void testCaseStopComplete_PlcAiCaseTurnRecordServiceReturnsNull() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setCaseInfo(caseInfo2);
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        final Optional<CaseInfoRecord> caseInfoRecord1 = Optional.of(caseInfoRecord2);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord1);

        // Configure CaseTurnRecordRepository.findAll(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord);
        when(mockCaseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(caseTurnRecords);

        // Configure CaseInfoRecordRepository.saveAndFlush(...).
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setCaseInfo(caseInfo3);
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo4);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("assistCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("assistDeptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setHandworkCode("handworkCode");
        when(mockCaseInfoRecordRepository.saveAndFlush(s)).thenReturn(caseInfoRecord3);

        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopComplete("applyNo", userModel);

        // Verify the results
        assertFalse(result);

        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setId(0L);
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("assistDeptName");
        caseTurnRecord1.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("realName");
        caseTurnRecord1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord1);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s1 = new CaseTurnRecord();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setTurnType(TurnType.MANUAL);
        s1.setRuleCode("ruleCode");
        s1.setTurnProperty(TurnProperty.ASSIST);
        s1.setDeptId(0L);
        s1.setDeptName("assistDeptName");
        s1.setCurrentCollectorName("assistCollectorRealName");
        s1.setCurrentCollectorId(0L);
        s1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorId(0L);
        s1.setOperatorRealName("realName");
        s1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s1);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
    }

    @Test
    public void testCaseStopComplete_StopCollectionRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setCaseInfo(caseInfo2);
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        final Optional<CaseInfoRecord> caseInfoRecord1 = Optional.of(caseInfoRecord2);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord1);

        // Configure CaseTurnRecordRepository.findAll(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord);
        when(mockCaseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(caseTurnRecords);

        // Configure CaseInfoRecordRepository.saveAndFlush(...).
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setCaseInfo(caseInfo3);
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo4);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("assistCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("assistDeptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setHandworkCode("handworkCode");
        when(mockCaseInfoRecordRepository.saveAndFlush(s)).thenReturn(caseInfoRecord3);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        when(mockStopCollectionRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopComplete("applyNo", userModel);

        // Verify the results
        assertFalse(result);

        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setId(0L);
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("assistDeptName");
        caseTurnRecord1.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("realName");
        caseTurnRecord1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord1);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s1 = new CaseTurnRecord();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setTurnType(TurnType.MANUAL);
        s1.setRuleCode("ruleCode");
        s1.setTurnProperty(TurnProperty.ASSIST);
        s1.setDeptId(0L);
        s1.setDeptName("assistDeptName");
        s1.setCurrentCollectorName("assistCollectorRealName");
        s1.setCurrentCollectorId(0L);
        s1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorId(0L);
        s1.setOperatorRealName("realName");
        s1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s1);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
        verify(mockCaseInfoRepository).updateStopCaseById(0L, Constants.YES,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testHandRecovery() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setCaseInfo(caseInfo);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Run the test
        casePauseActiveServiceUnderTest.handRecovery("caseNumber", "type", userModel);

        // Verify the results
        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s = new CaseTurnRecord();
        s.setId(0L);
        s.setCaseNumber("caseNumber");
        s.setTurnType(TurnType.MANUAL);
        s.setRuleCode("ruleCode");
        s.setTurnProperty(TurnProperty.ASSIST);
        s.setDeptId(0L);
        s.setDeptName("assistDeptName");
        s.setCurrentCollectorName("assistCollectorRealName");
        s.setCurrentCollectorId(0L);
        s.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s);

        // Confirm MsgNoticeService.saveMsgNotice(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setMsgStatus(NoticeMsgStatus.READ);
        msgNotice.setUserId(0L);
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setIsDelete(0);
        verify(mockMsgNoticeService).saveMsgNotice(msgNotice);

        // Confirm CaseInfoRepository.save(...).
        final CaseInfo s1 = new CaseInfo();
        s1.setId(0L);
        s1.setCaseNumber("caseNumber");
        s1.setUid("uid");
        s1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        s1.setCustomerName("customerName");
        s1.setCollectionStatus("collectionStatus");
        s1.setStopCollectionStatus("stopCollectionStatus");
        s1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        s1.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRuleCategory(RuleCategory.SELF);
        s1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseInfoRepository).save(s1);

        // Confirm CaseInfoRecordRepository.delete(...).
        final CaseInfoRecord t = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        t.setCaseInfo(caseInfo1);
        t.setCurrentCollectorId(0L);
        t.setCurrentCollectorRealName("assistCollectorRealName");
        t.setCurrentCollectorCode("currentCollectorCode");
        t.setDeptId(0L);
        t.setDeptCode("deptCode");
        t.setDeptName("assistDeptName");
        t.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        t.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        t.setAssistCollectorId(0L);
        t.setAssistCollectorRealName("assistCollectorRealName");
        t.setAssistDeptId(0L);
        t.setAssistDeptCode("assistDeptCode");
        t.setAssistDeptName("assistDeptName");
        t.setRuleCode("ruleCode");
        t.setRuleCategory(RuleCategory.SELF);
        t.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        t.setHandworkCode("handworkCode");
        verify(mockCaseInfoRecordRepository).delete(t);

        // Confirm CaseInfoRecordRepository.save(...).
        final CaseInfoRecord s2 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setCaseInfo(caseInfo2);
        s2.setCurrentCollectorId(0L);
        s2.setCurrentCollectorRealName("assistCollectorRealName");
        s2.setCurrentCollectorCode("currentCollectorCode");
        s2.setDeptId(0L);
        s2.setDeptCode("deptCode");
        s2.setDeptName("assistDeptName");
        s2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setAssistCollectorId(0L);
        s2.setAssistCollectorRealName("assistCollectorRealName");
        s2.setAssistDeptId(0L);
        s2.setAssistDeptCode("assistDeptCode");
        s2.setAssistDeptName("assistDeptName");
        s2.setRuleCode("ruleCode");
        s2.setRuleCategory(RuleCategory.SELF);
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setHandworkCode("handworkCode");
        verify(mockCaseInfoRecordRepository).save(s2);
    }

    @Test
    public void testHandRecovery_CaseInfoRecordRepositoryFindOneReturnsAbsent() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        casePauseActiveServiceUnderTest.handRecovery("caseNumber", "type", userModel);

        // Verify the results
    }

    @Test
    public void testRecycleCurrent() throws Exception {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Run the test
        casePauseActiveServiceUnderTest.recycleCurrent(caseInfoRecord, userModel);

        // Verify the results
        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s = new CaseTurnRecord();
        s.setId(0L);
        s.setCaseNumber("caseNumber");
        s.setTurnType(TurnType.MANUAL);
        s.setRuleCode("ruleCode");
        s.setTurnProperty(TurnProperty.ASSIST);
        s.setDeptId(0L);
        s.setDeptName("assistDeptName");
        s.setCurrentCollectorName("assistCollectorRealName");
        s.setCurrentCollectorId(0L);
        s.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s);

        // Confirm MsgNoticeService.saveMsgNotice(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setMsgStatus(NoticeMsgStatus.READ);
        msgNotice.setUserId(0L);
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setIsDelete(0);
        verify(mockMsgNoticeService).saveMsgNotice(msgNotice);
    }

    @Test
    public void testRecycleAssistCase() throws Exception {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Run the test
        casePauseActiveServiceUnderTest.recycleAssistCase(caseInfoRecord, userModel);

        // Verify the results
        // Confirm CaseTurnRecordService.setCaseTurnInTime(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setId(0L);
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("assistDeptName");
        caseTurnRecord.setCurrentCollectorName("assistCollectorRealName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("realName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordService).setCaseTurnInTime(caseTurnRecord);

        // Confirm CaseTurnRecordRepository.save(...).
        final CaseTurnRecord s = new CaseTurnRecord();
        s.setId(0L);
        s.setCaseNumber("caseNumber");
        s.setTurnType(TurnType.MANUAL);
        s.setRuleCode("ruleCode");
        s.setTurnProperty(TurnProperty.ASSIST);
        s.setDeptId(0L);
        s.setDeptName("assistDeptName");
        s.setCurrentCollectorName("assistCollectorRealName");
        s.setCurrentCollectorId(0L);
        s.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setTurnGoal(TurnGoal.TEL_TO_TEL);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseTurnRecordRepository).save(s);

        // Confirm MsgNoticeService.saveMsgNotice(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setMsgStatus(NoticeMsgStatus.READ);
        msgNotice.setUserId(0L);
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setIsDelete(0);
        verify(mockMsgNoticeService).saveMsgNotice(msgNotice);
    }

    @Test
    public void testCaseStopRemoveComplete() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoService.findCaseInfo(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoService.findCaseInfo("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo1);
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo2);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopRemoveComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s1 = new StopCollection();
        s1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setCaseInfo(caseInfo3);
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopType("type");
        s1.setStopStatus("status");
        s1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setApplyFromSystem("ares");
        s1.setStopReason("applyDescription");
        s1.setStopRemark("remark");
        s1.setRemoveApplyStatus("status");
        s1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRemoveUserName("userName");
        s1.setRemoveRealName("realName");
        s1.setRemoveFromSystem("ares");
        s1.setRemoveReason("applyDescription");
        s1.setRemoveRemark("remark");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s1);
        verify(mockCaseInfoRepository).removeStopById(0L);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s2 = new MsgNotice();
        s2.setUid("uid");
        s2.setNoticeType(MsgNoticeType.TASK);
        s2.setCaseNumber("caseNumber");
        s2.setCustomerName("customerName");
        s2.setMsgType(NoticeMsgType.APPROVE);
        s2.setMsgName(NoticeMsgName.PAUSE_CASE);
        s2.setMsgContent("msgContent");
        s2.setMsgStatus(NoticeMsgStatus.READ);
        s2.setUserId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s2);
        verify(mockMsgNoticeService).sendMessageToWeb(0L, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
    }

    @Test
    public void testCaseStopRemoveComplete_CaseInfoRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoService.findCaseInfo(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoService.findCaseInfo("caseNumber")).thenReturn(caseInfo);

        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopRemoveComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm MsgNoticeRepository.save(...).
        final MsgNotice s = new MsgNotice();
        s.setUid("uid");
        s.setNoticeType(MsgNoticeType.TASK);
        s.setCaseNumber("caseNumber");
        s.setCustomerName("customerName");
        s.setMsgType(NoticeMsgType.APPROVE);
        s.setMsgName(NoticeMsgName.PAUSE_CASE);
        s.setMsgContent("msgContent");
        s.setMsgStatus(NoticeMsgStatus.READ);
        s.setUserId(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setIsDelete(0);
        verify(mockMsgNoticeRepository).save(s);
        verify(mockMsgNoticeService).sendMessageToWeb(0L, MessageType.TASK_NOTICE, MsgNoticeType.TASK);
    }

    @Test
    public void testCaseStopRemoveComplete_StopCollectionRecordRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoService.findCaseInfo(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoService.findCaseInfo("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo1);
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopRemoveComplete("applyNo", userModel);

        // Verify the results
        assertFalse(result);
    }

    @Test
    public void testCaseStopRemoveComplete_StopCollectionRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoService.findCaseInfo(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoService.findCaseInfo("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo1);
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        when(mockStopCollectionRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopRemoveComplete("applyNo", userModel);

        // Verify the results
        assertFalse(result);
    }

    @Test
    public void testCaseStopUpdateComplete() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure CaseInfoService.findCaseInfo(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoService.findCaseInfo("caseNumber")).thenReturn(caseInfo);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo1);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        // Run the test
        final boolean result = casePauseActiveServiceUnderTest.caseStopUpdateComplete("applyNo", userModel);

        // Verify the results
        assertTrue(result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s1 = new StopCollection();
        s1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setCaseInfo(caseInfo2);
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopType("type");
        s1.setStopStatus("status");
        s1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setApplyFromSystem("ares");
        s1.setStopReason("applyDescription");
        s1.setStopRemark("remark");
        s1.setRemoveApplyStatus("status");
        s1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRemoveUserName("userName");
        s1.setRemoveRealName("realName");
        s1.setRemoveFromSystem("ares");
        s1.setRemoveReason("applyDescription");
        s1.setRemoveRemark("remark");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s1);

        // Confirm CaseInfoRepository.save(...).
        final CaseInfo s2 = new CaseInfo();
        s2.setId(0L);
        s2.setCaseNumber("caseNumber");
        s2.setUid("uid");
        s2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        s2.setCustomerName("customerName");
        s2.setCollectionStatus("collectionStatus");
        s2.setStopCollectionStatus("stopCollectionStatus");
        s2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        s2.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setRuleCategory(RuleCategory.SELF);
        s2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockCaseInfoRepository).save(s2);
    }

    @Test
    public void testCaseStopUpdateComplete_StopCollectionRecordRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
casePauseActiveServiceUnderTest.caseStopUpdateComplete("applyNo", userModel);
    }

    @Test
    public void testCaseStopUpdateComplete_StopCollectionRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure CaseInfoService.findCaseInfo(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoService.findCaseInfo("caseNumber")).thenReturn(caseInfo);

        when(mockStopCollectionRepository.findById(0L)).thenReturn(Optional.empty());

        casePauseActiveServiceUnderTest.caseStopUpdateComplete("applyNo", userModel);
    }

    @Test
    public void testCheckCasePause() throws Exception {
        // Setup
        final CasePauseActiveCheckRequest casePauseActiveCheckRequest = new CasePauseActiveCheckRequest();
        casePauseActiveCheckRequest.setApplyId(0L);
        casePauseActiveCheckRequest.setCaseNumber("caseNumber");
        casePauseActiveCheckRequest.setIsPauseOrActive("isPauseOrActive");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        final CasePauseActiveResponse expectedResult = new CasePauseActiveResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setChannelType(ChannelType.ALL);
        expectedResult.setApplyCategory(ApplyCategory.CASE_STOP);
        expectedResult.setApplyDescription("applyDescription");
        expectedResult.setOperatorRealName("operatorRealName");
        expectedResult.setDepartmentName("applyUserDeptName");
        expectedResult.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setPauseOrActive(false);

        // Run the test
        final CasePauseActiveResponse result = casePauseActiveServiceUnderTest.checkCasePause(
                casePauseActiveCheckRequest, userModel);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetCasePauseInfo() throws Exception {
        // Setup
        final CasePauseActiveQueryInfoRequest casePauseActiveQueryInfoRequest = new CasePauseActiveQueryInfoRequest();
        casePauseActiveQueryInfoRequest.setApplyId(0L);
        casePauseActiveQueryInfoRequest.setCaseTaskId(0L);
        casePauseActiveQueryInfoRequest.setCaseNumber("caseNumber");
        casePauseActiveQueryInfoRequest.setApplyCategory(ApplyCategory.CASE_STOP);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        final CasePauseActiveResponse expectedResult = new CasePauseActiveResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setChannelType(ChannelType.ALL);
        expectedResult.setApplyCategory(ApplyCategory.CASE_STOP);
        expectedResult.setApplyDescription("applyDescription");
        expectedResult.setOperatorRealName("operatorRealName");
        expectedResult.setDepartmentName("applyUserDeptName");
        expectedResult.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setPauseOrActive(false);

        // Configure CaseApplyRecordRepository.findOne(...).
        final CaseApplyRecord caseApplyRecord1 = new CaseApplyRecord();
        caseApplyRecord1.setOperatorRealName("operatorRealName");
        caseApplyRecord1.setApplyNo("applyNo");
        caseApplyRecord1.setCaseNumber("caseNumber");
        caseApplyRecord1.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord1.setApplyUserId(0L);
        caseApplyRecord1.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord1.setApplyDescription("applyDescription");
        final Optional<CaseApplyRecord> caseApplyRecord = Optional.of(caseApplyRecord1);
        when(mockCaseApplyRecordRepository.findOne(any(Predicate.class))).thenReturn(caseApplyRecord);

        // Run the test
        final CasePauseActiveResponse result = casePauseActiveServiceUnderTest.getCasePauseInfo(
                casePauseActiveQueryInfoRequest, userModel);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetCasePauseInfo_CaseApplyRecordRepositoryReturnsAbsent() throws Exception {
        // Setup
        final CasePauseActiveQueryInfoRequest casePauseActiveQueryInfoRequest = new CasePauseActiveQueryInfoRequest();
        casePauseActiveQueryInfoRequest.setApplyId(0L);
        casePauseActiveQueryInfoRequest.setCaseTaskId(0L);
        casePauseActiveQueryInfoRequest.setCaseNumber("caseNumber");
        casePauseActiveQueryInfoRequest.setApplyCategory(ApplyCategory.CASE_STOP);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        final CasePauseActiveResponse expectedResult = new CasePauseActiveResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setChannelType(ChannelType.ALL);
        expectedResult.setApplyCategory(ApplyCategory.CASE_STOP);
        expectedResult.setApplyDescription("applyDescription");
        expectedResult.setOperatorRealName("operatorRealName");
        expectedResult.setDepartmentName("applyUserDeptName");
        expectedResult.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setPauseOrActive(false);

        when(mockCaseApplyRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        final CasePauseActiveResponse result = casePauseActiveServiceUnderTest.getCasePauseInfo(
                casePauseActiveQueryInfoRequest, userModel);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testSaveStopCollectionForContactStop() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        final StopCollection expectedResult = new StopCollection();
        expectedResult.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseInfo(caseInfo2);
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setContValue("contValue");
        expectedResult.setStopType("type");
        expectedResult.setStopStatus("status");
        expectedResult.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyUserName("userName");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyFromSystem("ares");
        expectedResult.setStopReason("applyDescription");
        expectedResult.setStopRemark("remark");
        expectedResult.setRemoveApplyStatus("status");
        expectedResult.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRemoveUserName("userName");
        expectedResult.setRemoveRealName("realName");
        expectedResult.setRemoveFromSystem("ares");
        expectedResult.setRemoveReason("applyDescription");
        expectedResult.setRemoveRemark("remark");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo3);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection1);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection2 = new StopCollection();
        stopCollection2.setId(0L);
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo4.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setCaseInfo(caseInfo4);
        stopCollection2.setContId(0L);
        stopCollection2.setContName("contName");
        stopCollection2.setContValue("contValue");
        stopCollection2.setStopType("type");
        stopCollection2.setStopStatus("status");
        stopCollection2.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setApplyUserName("userName");
        stopCollection2.setApplyRealName("realName");
        stopCollection2.setApplyFromSystem("ares");
        stopCollection2.setStopReason("applyDescription");
        stopCollection2.setStopRemark("remark");
        stopCollection2.setRemoveApplyStatus("status");
        stopCollection2.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setRemoveUserName("userName");
        stopCollection2.setRemoveRealName("realName");
        stopCollection2.setRemoveFromSystem("ares");
        stopCollection2.setRemoveReason("applyDescription");
        stopCollection2.setRemoveRemark("remark");
        stopCollection2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo5 = new CaseInfo();
        caseInfo5.setId(0L);
        caseInfo5.setCaseNumber("caseNumber");
        caseInfo5.setUid("uid");
        caseInfo5.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo5.setCustomerName("customerName");
        caseInfo5.setCollectionStatus("collectionStatus");
        caseInfo5.setStopCollectionStatus("stopCollectionStatus");
        caseInfo5.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("assistDeptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCollectorId(0L);
        caseInfoRecord5.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setAssistDeptId(0L);
        caseInfoRecord5.setAssistDeptCode("assistDeptCode");
        caseInfoRecord5.setAssistDeptName("assistDeptName");
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setHandworkCode("handworkCode");
        caseInfo5.setCaseInfoRecords(Arrays.asList(caseInfoRecord5));
        caseInfo5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo5.setRuleCategory(RuleCategory.SELF);
        caseInfo5.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo5);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection2);

        // Run the test
        final StopCollection result = casePauseActiveServiceUnderTest.saveStopCollectionForContactStop(
                casePauseActiveRequest, stopCollectionBO);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
    }

    @Test
    public void testSaveStopCollectionForContactStop_StopCollectionRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        final StopCollection expectedResult = new StopCollection();
        expectedResult.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseInfo(caseInfo2);
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setContValue("contValue");
        expectedResult.setStopType("type");
        expectedResult.setStopStatus("status");
        expectedResult.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyUserName("userName");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyFromSystem("ares");
        expectedResult.setStopReason("applyDescription");
        expectedResult.setStopRemark("remark");
        expectedResult.setRemoveApplyStatus("status");
        expectedResult.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRemoveUserName("userName");
        expectedResult.setRemoveRealName("realName");
        expectedResult.setRemoveFromSystem("ares");
        expectedResult.setRemoveReason("applyDescription");
        expectedResult.setRemoveRemark("remark");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo3);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo4.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo4);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection1);

        // Run the test
        final StopCollection result = casePauseActiveServiceUnderTest.saveStopCollectionForContactStop(
                casePauseActiveRequest, stopCollectionBO);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
    }

    @Test
    public void testSaveStopCollectionForContactRemove() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        final StopCollection expectedResult = new StopCollection();
        expectedResult.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseInfo(caseInfo2);
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setContValue("contValue");
        expectedResult.setStopType("type");
        expectedResult.setStopStatus("status");
        expectedResult.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyUserName("userName");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyFromSystem("ares");
        expectedResult.setStopReason("applyDescription");
        expectedResult.setStopRemark("remark");
        expectedResult.setRemoveApplyStatus("status");
        expectedResult.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRemoveUserName("userName");
        expectedResult.setRemoveRealName("realName");
        expectedResult.setRemoveFromSystem("ares");
        expectedResult.setRemoveReason("applyDescription");
        expectedResult.setRemoveRemark("remark");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo3);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection1);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Run the test
        final StopCollection result = casePauseActiveServiceUnderTest.saveStopCollectionForContactRemove(
                casePauseActiveRequest, stopCollectionBO);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo4.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo4);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
    }

    @Test
    public void testSaveStopCollectionForContactRemove_StopCollectionRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
 casePauseActiveServiceUnderTest.saveStopCollectionForContactRemove(casePauseActiveRequest,
                        stopCollectionBO);
    }

    @Test
    public void testSaveStopCollectionForCase() throws Exception {
        // Setup
        final CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        casePauseActiveRequest.setApplyCategory("applyCategory");
        casePauseActiveRequest.setCaseNumber("caseNumber");
        casePauseActiveRequest.setContactId("contactId");
        casePauseActiveRequest.setPhone("contValue");
        casePauseActiveRequest.setStopCollectionDays(0);
        casePauseActiveRequest.setApplyReason("applyDescription");
        casePauseActiveRequest.setRemark("remark");
        casePauseActiveRequest.setActionType(ActionType.CASE_STOP);
        casePauseActiveRequest.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        casePauseActiveRequest.setForever(false);

        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        final StopCollection expectedResult = new StopCollection();
        expectedResult.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseInfo(caseInfo2);
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setContValue("contValue");
        expectedResult.setStopType("type");
        expectedResult.setStopStatus("status");
        expectedResult.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyUserName("userName");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyFromSystem("ares");
        expectedResult.setStopReason("applyDescription");
        expectedResult.setStopRemark("remark");
        expectedResult.setRemoveApplyStatus("status");
        expectedResult.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRemoveUserName("userName");
        expectedResult.setRemoveRealName("realName");
        expectedResult.setRemoveFromSystem("ares");
        expectedResult.setRemoveReason("applyDescription");
        expectedResult.setRemoveRemark("remark");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo3);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection1);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection2 = new StopCollection();
        stopCollection2.setId(0L);
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo4.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setCaseInfo(caseInfo4);
        stopCollection2.setContId(0L);
        stopCollection2.setContName("contName");
        stopCollection2.setContValue("contValue");
        stopCollection2.setStopType("type");
        stopCollection2.setStopStatus("status");
        stopCollection2.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setApplyUserName("userName");
        stopCollection2.setApplyRealName("realName");
        stopCollection2.setApplyFromSystem("ares");
        stopCollection2.setStopReason("applyDescription");
        stopCollection2.setStopRemark("remark");
        stopCollection2.setRemoveApplyStatus("status");
        stopCollection2.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setRemoveUserName("userName");
        stopCollection2.setRemoveRealName("realName");
        stopCollection2.setRemoveFromSystem("ares");
        stopCollection2.setRemoveReason("applyDescription");
        stopCollection2.setRemoveRemark("remark");
        stopCollection2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo5 = new CaseInfo();
        caseInfo5.setId(0L);
        caseInfo5.setCaseNumber("caseNumber");
        caseInfo5.setUid("uid");
        caseInfo5.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo5.setCustomerName("customerName");
        caseInfo5.setCollectionStatus("collectionStatus");
        caseInfo5.setStopCollectionStatus("stopCollectionStatus");
        caseInfo5.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("assistDeptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCollectorId(0L);
        caseInfoRecord5.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setAssistDeptId(0L);
        caseInfoRecord5.setAssistDeptCode("assistDeptCode");
        caseInfoRecord5.setAssistDeptName("assistDeptName");
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setHandworkCode("handworkCode");
        caseInfo5.setCaseInfoRecords(Arrays.asList(caseInfoRecord5));
        caseInfo5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo5.setRuleCategory(RuleCategory.SELF);
        caseInfo5.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo5);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection2);

        // Run the test
        final StopCollection result = casePauseActiveServiceUnderTest.saveStopCollectionForCase(casePauseActiveRequest,
                stopCollectionBO);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
    }


    @Test
    public void testSaveStopCollectionForCaseRemove() throws Exception {
        // Setup
        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        final StopCollection expectedResult = new StopCollection();
        expectedResult.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseInfo(caseInfo2);
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setContValue("contValue");
        expectedResult.setStopType("type");
        expectedResult.setStopStatus("status");
        expectedResult.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyUserName("userName");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyFromSystem("ares");
        expectedResult.setStopReason("applyDescription");
        expectedResult.setStopRemark("remark");
        expectedResult.setRemoveApplyStatus("status");
        expectedResult.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRemoveUserName("userName");
        expectedResult.setRemoveRealName("realName");
        expectedResult.setRemoveFromSystem("ares");
        expectedResult.setRemoveReason("applyDescription");
        expectedResult.setRemoveRemark("remark");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure StopCollectionRepository.findAll(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("assistDeptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setAssistCollectorId(0L);
        caseInfoRecord3.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord3.setAssistDeptId(0L);
        caseInfoRecord3.setAssistDeptCode("assistDeptCode");
        caseInfoRecord3.setAssistDeptName("assistDeptName");
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord3));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo3);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollection> stopCollections = Arrays.asList(stopCollection1);
        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollections);

        // Configure StopCollectionRepository.save(...).
        final StopCollection stopCollection2 = new StopCollection();
        stopCollection2.setId(0L);
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setId(0L);
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setUid("uid");
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setCustomerName("customerName");
        caseInfo4.setCollectionStatus("collectionStatus");
        caseInfo4.setStopCollectionStatus("stopCollectionStatus");
        caseInfo4.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("assistDeptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setAssistCollectorId(0L);
        caseInfoRecord4.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord4.setAssistDeptId(0L);
        caseInfoRecord4.setAssistDeptCode("assistDeptCode");
        caseInfoRecord4.setAssistDeptName("assistDeptName");
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setHandworkCode("handworkCode");
        caseInfo4.setCaseInfoRecords(Arrays.asList(caseInfoRecord4));
        caseInfo4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setCaseInfo(caseInfo4);
        stopCollection2.setContId(0L);
        stopCollection2.setContName("contName");
        stopCollection2.setContValue("contValue");
        stopCollection2.setStopType("type");
        stopCollection2.setStopStatus("status");
        stopCollection2.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setApplyUserName("userName");
        stopCollection2.setApplyRealName("realName");
        stopCollection2.setApplyFromSystem("ares");
        stopCollection2.setStopReason("applyDescription");
        stopCollection2.setStopRemark("remark");
        stopCollection2.setRemoveApplyStatus("status");
        stopCollection2.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setRemoveUserName("userName");
        stopCollection2.setRemoveRealName("realName");
        stopCollection2.setRemoveFromSystem("ares");
        stopCollection2.setRemoveReason("applyDescription");
        stopCollection2.setRemoveRemark("remark");
        stopCollection2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final StopCollection s = new StopCollection();
        s.setId(0L);
        final CaseInfo caseInfo5 = new CaseInfo();
        caseInfo5.setId(0L);
        caseInfo5.setCaseNumber("caseNumber");
        caseInfo5.setUid("uid");
        caseInfo5.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo5.setCustomerName("customerName");
        caseInfo5.setCollectionStatus("collectionStatus");
        caseInfo5.setStopCollectionStatus("stopCollectionStatus");
        caseInfo5.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("assistDeptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setAssistCollectorId(0L);
        caseInfoRecord5.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord5.setAssistDeptId(0L);
        caseInfoRecord5.setAssistDeptCode("assistDeptCode");
        caseInfoRecord5.setAssistDeptName("assistDeptName");
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setHandworkCode("handworkCode");
        caseInfo5.setCaseInfoRecords(Arrays.asList(caseInfoRecord5));
        caseInfo5.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo5.setRuleCategory(RuleCategory.SELF);
        caseInfo5.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCaseInfo(caseInfo5);
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopType("type");
        s.setStopStatus("status");
        s.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setApplyFromSystem("ares");
        s.setStopReason("applyDescription");
        s.setStopRemark("remark");
        s.setRemoveApplyStatus("status");
        s.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRemoveUserName("userName");
        s.setRemoveRealName("realName");
        s.setRemoveFromSystem("ares");
        s.setRemoveReason("applyDescription");
        s.setRemoveRemark("remark");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockStopCollectionRepository.save(s)).thenReturn(stopCollection2);

        // Run the test
        final StopCollection result = casePauseActiveServiceUnderTest.saveStopCollectionForCaseRemove(stopCollectionBO);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s1 = new StopCollectionRecord();
        s1.setBizNo("bizNo");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopCollectionId(0L);
        s1.setStopType("type");
        s1.setStopAction("action");
        s1.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyNo("applyNo");
        s1.setApplyStatus("status");
        s1.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserId(0L);
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setFromSystem("ares");
        s1.setReason("applyDescription");
        s1.setRemark("remark");
        s1.setApproveUserId(0L);
        s1.setApproveUserName("userName");
        s1.setApproveRealName("realName");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s1);
    }

    @Test
    public void testSaveStopCollectionForCaseRemove_StopCollectionRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final StopCollectionBO stopCollectionBO = new StopCollectionBO();
        stopCollectionBO.setStopTypeEnum(StopTypeEnum.CASE);
        stopCollectionBO.setStopActionEnum(StopActionEnum.STOP);
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setPersonalContact(personalContact);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionBO.setCaseInfo(caseInfo);
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        stopCollection.setCaseInfo(caseInfo1);
        stopCollectionBO.setStopCollection(stopCollection);

        when(mockStopCollectionRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        casePauseActiveServiceUnderTest.saveStopCollectionForCaseRemove(stopCollectionBO);
    }

    @Test
    public void testDealCaseStopForApproved() throws Exception {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        final StopCollection expectedResult = new StopCollection();
        expectedResult.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseInfo(caseInfo);
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setContValue("contValue");
        expectedResult.setStopType("type");
        expectedResult.setStopStatus("status");
        expectedResult.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setApplyUserName("userName");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyFromSystem("ares");
        expectedResult.setStopReason("applyDescription");
        expectedResult.setStopRemark("remark");
        expectedResult.setRemoveApplyStatus("status");
        expectedResult.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRemoveUserName("userName");
        expectedResult.setRemoveRealName("realName");
        expectedResult.setRemoveFromSystem("ares");
        expectedResult.setRemoveReason("applyDescription");
        expectedResult.setRemoveRemark("remark");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo1);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        // Run the test
        final StopCollection result = casePauseActiveServiceUnderTest.dealCaseStopForApproved(caseApplyRecord,
                userModel, StopStatusEnum.STOP_APPROVING, RemoveApplyStatusEnum.NOT_APPLY);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s1 = new StopCollection();
        s1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setCaseInfo(caseInfo2);
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopType("type");
        s1.setStopStatus("status");
        s1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setApplyFromSystem("ares");
        s1.setStopReason("applyDescription");
        s1.setStopRemark("remark");
        s1.setRemoveApplyStatus("status");
        s1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRemoveUserName("userName");
        s1.setRemoveRealName("realName");
        s1.setRemoveFromSystem("ares");
        s1.setRemoveReason("applyDescription");
        s1.setRemoveRemark("remark");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s1);
    }

    @Test
    public void testDealCaseStopForApproved_StopCollectionRecordRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

       casePauseActiveServiceUnderTest.dealCaseStopForApproved(caseApplyRecord, userModel,
                        StopStatusEnum.STOP_APPROVING, RemoveApplyStatusEnum.NOT_APPLY);
    }

    @Test
    public void testDealCaseStopForApproved_StopCollectionRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        when(mockStopCollectionRepository.findById(0L)).thenReturn(Optional.empty());

         casePauseActiveServiceUnderTest.dealCaseStopForApproved(caseApplyRecord, userModel,
                        StopStatusEnum.STOP_APPROVING, RemoveApplyStatusEnum.NOT_APPLY);
    }

    @Test
    public void testUpdateStopDays() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure StopCollectionRepository.findAllById(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(stopCollections);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyDescription("applyDescription");
        request1.setCaseNumber("caseNumber");
        request1.setRemark("remark");
        request1.setData("data");
        when(mockCaseApplyRecordService.createApproval(request1, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setCaseNumber("caseNumber");
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setPauseSms(CommonFlag.YES);
        personalContact2.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact2.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact2.setPausePhone(CommonFlag.YES);
        personalContact2.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact2.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact1 = Optional.of(personalContact2);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact1);

        when(mockCaseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        final StopUpdateResponse result = casePauseActiveServiceUnderTest.updateStopDays(request, userModel);

        // Verify the results
        assertNull(result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);
        verify(mockCaseApplyRecordService).tryAutoApprove("applyNo", ApplyCategory.CASE_STOP, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build());
    }

    @Test
    public void testUpdateStopDays_StopCollectionRepositoryReturnsNoItems() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(Collections.emptyList());

       casePauseActiveServiceUnderTest.updateStopDays(request, userModel);
    }

    @Test
    public void testUpdateStopDays_PersonalContactRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        final StopUpdateResponse expectedResult = new StopUpdateResponse();
        expectedResult.setResult(0);
        expectedResult.setDescription("description");

        // Configure StopCollectionRepository.findAllById(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(stopCollections);

        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final StopUpdateResponse result = casePauseActiveServiceUnderTest.updateStopDays(request, userModel);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testUpdateStopDays_CaseApplyRecordServiceCreateApprovalReturnsNull() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure StopCollectionRepository.findAllById(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(stopCollections);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseApplyRecordService.createApproval(...).
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyDescription("applyDescription");
        request1.setCaseNumber("caseNumber");
        request1.setRemark("remark");
        request1.setData("data");
        when(mockCaseApplyRecordService.createApproval(request1, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(null);

         casePauseActiveServiceUnderTest.updateStopDays(request, userModel);
    }

    @Test
    public void testUpdateStopDays_StopCollectionRecordRepositoryExistsReturnsTrue() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure StopCollectionRepository.findAllById(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(stopCollections);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyDescription("applyDescription");
        request1.setCaseNumber("caseNumber");
        request1.setRemark("remark");
        request1.setData("data");
        when(mockCaseApplyRecordService.createApproval(request1, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(true);

        casePauseActiveServiceUnderTest.updateStopDays(request, userModel);
    }

    @Test
    public void testUpdateStopDays_PersonalContactRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();
        final StopUpdateResponse expectedResult = new StopUpdateResponse();
        expectedResult.setResult(0);
        expectedResult.setDescription("description");

        // Configure StopCollectionRepository.findAllById(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(stopCollections);

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(new BooleanBuilder(null))).thenReturn(personalContacts);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyDescription("applyDescription");
        request1.setCaseNumber("caseNumber");
        request1.setRemark("remark");
        request1.setData("data");
        when(mockCaseApplyRecordService.createApproval(request1, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build())).thenReturn(applyResponse);

        when(mockStopCollectionRecordRepository.exists(any(Predicate.class))).thenReturn(false);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final StopUpdateResponse result = casePauseActiveServiceUnderTest.updateStopDays(request, userModel);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);
        verify(mockCaseApplyRecordService).tryAutoApprove("applyNo", ApplyCategory.CASE_STOP, UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build());
    }

    @Test
    public void testUpdateStopDays_CaseApplyRecordRepositoryReturnsTrue() throws Exception {
        // Setup
        final UpdateStopDaysRequest request = new UpdateStopDaysRequest();
        request.setIdList(Arrays.asList(0L));
        request.setApplyCategory("applyCategory");
        request.setApplyReason("applyDescription");
        request.setStopCollectionDays(0);
        request.setForever(false);
        request.setRemark("remark");
        request.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure StopCollectionRepository.findAllById(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setCaseInfo(caseInfo);
        stopCollection.setContId(0L);
        stopCollection.setContName("contName");
        stopCollection.setContValue("contValue");
        stopCollection.setStopType("type");
        stopCollection.setStopStatus("status");
        stopCollection.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setApplyUserName("userName");
        stopCollection.setApplyRealName("realName");
        stopCollection.setApplyFromSystem("ares");
        stopCollection.setStopReason("applyDescription");
        stopCollection.setStopRemark("remark");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("userName");
        stopCollection.setRemoveRealName("realName");
        stopCollection.setRemoveFromSystem("ares");
        stopCollection.setRemoveReason("applyDescription");
        stopCollection.setRemoveRemark("remark");
        stopCollection.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
        when(mockStopCollectionRepository.findAllById(Arrays.asList(0L))).thenReturn(stopCollections);

        when(mockCaseApplyRecordRepository.exists(any(Predicate.class))).thenReturn(true);

        casePauseActiveServiceUnderTest.updateStopDays(request, userModel);
    }

    @Test
    public void testOverdueCaseStop() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setCollectionStatus("collectionStatus");
        caseInfo2.setStopCollectionStatus("stopCollectionStatus");
        caseInfo2.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo2.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo2);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        // Run the test
        casePauseActiveServiceUnderTest.overdueStopCollection("applyNo");

        // Verify the results
        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s1 = new StopCollection();
        s1.setId(0L);
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(0L);
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setUid("uid");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setCustomerName("customerName");
        caseInfo3.setCollectionStatus("collectionStatus");
        caseInfo3.setStopCollectionStatus("stopCollectionStatus");
        caseInfo3.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("assistDeptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setAssistCollectorId(0L);
        caseInfoRecord2.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord2.setAssistDeptId(0L);
        caseInfoRecord2.setAssistDeptCode("assistDeptCode");
        caseInfoRecord2.setAssistDeptName("assistDeptName");
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setHandworkCode("handworkCode");
        caseInfo3.setCaseInfoRecords(Arrays.asList(caseInfoRecord2));
        caseInfo3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setCaseInfo(caseInfo3);
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopType("type");
        s1.setStopStatus("status");
        s1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setApplyFromSystem("ares");
        s1.setStopReason("applyDescription");
        s1.setStopRemark("remark");
        s1.setRemoveApplyStatus("status");
        s1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRemoveUserName("userName");
        s1.setRemoveRealName("realName");
        s1.setRemoveFromSystem("ares");
        s1.setRemoveReason("applyDescription");
        s1.setRemoveRemark("remark");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s1);
    }

    @Test
    public void testOverdueCaseStop_CaseInfoRepositoryReturnsAbsent() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        casePauseActiveServiceUnderTest.overdueStopCollection("applyNo");

        // Verify the results
    }

    @Test
    public void testOverdueCaseStop_StopCollectionRecordRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
 casePauseActiveServiceUnderTest.overdueStopCollection("applyNo");
    }

    @Test
    public void testOverdueCaseStop_StopCollectionRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        when(mockStopCollectionRepository.findById(0L)).thenReturn(Optional.empty());

        casePauseActiveServiceUnderTest.overdueStopCollection("applyNo");
    }

    @Test
    public void testOverdueCaseStopRemove() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        // Configure StopCollectionRepository.findById(...).
        final StopCollection stopCollection1 = new StopCollection();
        stopCollection1.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setCustomerName("customerName");
        caseInfo.setCollectionStatus("collectionStatus");
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("assistDeptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setHandworkCode("handworkCode");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setCaseInfo(caseInfo);
        stopCollection1.setContId(0L);
        stopCollection1.setContName("contName");
        stopCollection1.setContValue("contValue");
        stopCollection1.setStopType("type");
        stopCollection1.setStopStatus("status");
        stopCollection1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setApplyUserName("userName");
        stopCollection1.setApplyRealName("realName");
        stopCollection1.setApplyFromSystem("ares");
        stopCollection1.setStopReason("applyDescription");
        stopCollection1.setStopRemark("remark");
        stopCollection1.setRemoveApplyStatus("status");
        stopCollection1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setRemoveUserName("userName");
        stopCollection1.setRemoveRealName("realName");
        stopCollection1.setRemoveFromSystem("ares");
        stopCollection1.setRemoveReason("applyDescription");
        stopCollection1.setRemoveRemark("remark");
        stopCollection1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<StopCollection> stopCollection = Optional.of(stopCollection1);
        when(mockStopCollectionRepository.findById(0L)).thenReturn(stopCollection);

        // Run the test
        casePauseActiveServiceUnderTest.overdueCaseStopRemove("applyNo");

        // Verify the results
        // Confirm StopCollectionRecordRepository.save(...).
        final StopCollectionRecord s = new StopCollectionRecord();
        s.setBizNo("bizNo");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setContValue("contValue");
        s.setStopCollectionId(0L);
        s.setStopType("type");
        s.setStopAction("action");
        s.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyNo("applyNo");
        s.setApplyStatus("status");
        s.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setApplyUserId(0L);
        s.setApplyUserName("userName");
        s.setApplyRealName("realName");
        s.setFromSystem("ares");
        s.setReason("applyDescription");
        s.setRemark("remark");
        s.setApproveUserId(0L);
        s.setApproveUserName("userName");
        s.setApproveRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRecordRepository).save(s);

        // Confirm StopCollectionRepository.save(...).
        final StopCollection s1 = new StopCollection();
        s1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setCollectionStatus("collectionStatus");
        caseInfo1.setStopCollectionStatus("stopCollectionStatus");
        caseInfo1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("assistDeptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setHandworkCode("handworkCode");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setCaseInfo(caseInfo1);
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setContValue("contValue");
        s1.setStopType("type");
        s1.setStopStatus("status");
        s1.setStopStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setApplyUserName("userName");
        s1.setApplyRealName("realName");
        s1.setApplyFromSystem("ares");
        s1.setStopReason("applyDescription");
        s1.setStopRemark("remark");
        s1.setRemoveApplyStatus("status");
        s1.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRemoveUserName("userName");
        s1.setRemoveRealName("realName");
        s1.setRemoveFromSystem("ares");
        s1.setRemoveReason("applyDescription");
        s1.setRemoveRemark("remark");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        verify(mockStopCollectionRepository).save(s1);
    }

    @Test
    public void testOverdueCaseStopRemove_StopCollectionRecordRepositoryFindAllReturnsNoItems() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
         casePauseActiveServiceUnderTest.overdueCaseStopRemove("applyNo");
    }

    @Test
    public void testOverdueCaseStopRemove_StopCollectionRepositoryFindByIdReturnsAbsent() throws Exception {
        // Setup
        // Configure CaseApplyRecordRepository.queryByApplyNo(...).
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorRealName("operatorRealName");
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyUserDeptName("applyUserDeptName");
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setApplyDescription("applyDescription");
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        // Configure StopCollectionRecordRepository.findAll(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setBizNo("bizNo");
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setContName("contName");
        stopCollectionRecord.setContValue("contValue");
        stopCollectionRecord.setStopCollectionId(0L);
        stopCollectionRecord.setStopType("type");
        stopCollectionRecord.setStopAction("action");
        stopCollectionRecord.setStopBizDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setStopEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyNo("applyNo");
        stopCollectionRecord.setApplyStatus("status");
        stopCollectionRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setApplyUserId(0L);
        stopCollectionRecord.setApplyUserName("userName");
        stopCollectionRecord.setApplyRealName("realName");
        stopCollectionRecord.setFromSystem("ares");
        stopCollectionRecord.setReason("applyDescription");
        stopCollectionRecord.setRemark("remark");
        stopCollectionRecord.setApproveUserId(0L);
        stopCollectionRecord.setApproveUserName("userName");
        stopCollectionRecord.setApproveRealName("realName");
        stopCollectionRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollectionRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(stopCollectionRecords);

        when(mockStopCollectionRepository.findById(0L)).thenReturn(Optional.empty());
        casePauseActiveServiceUnderTest.overdueCaseStopRemove("applyNo");
    }

    @Test
    public void testCheckPersonalNumberPauseActive1() throws Exception {
        // Setup
        final PersonalContactStopCheckReq req = new PersonalContactStopCheckReq();
        req.setStopContIds(Arrays.asList(0L));
        req.setAllContIds(Arrays.asList(0L));
        req.setStopType("stopType");

        final PersonalContactStopCheckResp expectedResult = new PersonalContactStopCheckResp();
        expectedResult.setCanStopPersonalContact(0);

        // Configure PersonalContactRepository.findPersonalByIds(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findPersonalByIds(Arrays.asList(0L))).thenReturn(personalContacts);

        when(mockPersonalContactRepository.findContactRelationsByPhoneAndCaseNumber(Arrays.asList("value"),
                "caseNumber")).thenReturn(Arrays.asList("value"));

        // Configure PersonalContactRepository.findPersonalByIdsAndContactRelationsAndNoPause(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setPauseSms(CommonFlag.YES);
        personalContact1.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhone(CommonFlag.YES);
        personalContact1.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts1 = Arrays.asList(personalContact1);
        when(mockPersonalContactRepository.findPersonalByIdsAndContactRelationsAndNoPause(Arrays.asList(0L),
                Arrays.asList("value"))).thenReturn(personalContacts1);

        // Run the test
        final PersonalContactStopCheckResp result = casePauseActiveServiceUnderTest.checkPersonalNumberPauseActive(req);

    }

    @Test
    public void testCheckPersonalNumberPauseActive1_PersonalContactRepositoryFindPersonalByIdsReturnsNoItems() throws Exception {
        // Setup
        final PersonalContactStopCheckReq req = new PersonalContactStopCheckReq();
        req.setStopContIds(Arrays.asList(0L));
        req.setAllContIds(Arrays.asList(0L));
        req.setStopType("stopType");

        final PersonalContactStopCheckResp expectedResult = new PersonalContactStopCheckResp();
        expectedResult.setCanStopPersonalContact(0);

        when(mockPersonalContactRepository.findPersonalByIds(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        final PersonalContactStopCheckResp result = casePauseActiveServiceUnderTest.checkPersonalNumberPauseActive(req);

    }

    @Test
    public void testCheckPersonalNumberPauseActive1_PersonalContactRepositoryFindContactRelationsByPhoneAndCaseNumberReturnsNoItems() throws Exception {
        // Setup
        final PersonalContactStopCheckReq req = new PersonalContactStopCheckReq();
        req.setStopContIds(Arrays.asList(0L));
        req.setAllContIds(Arrays.asList(0L));
        req.setStopType("stopType");

        final PersonalContactStopCheckResp expectedResult = new PersonalContactStopCheckResp();
        expectedResult.setCanStopPersonalContact(0);

        // Configure PersonalContactRepository.findPersonalByIds(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findPersonalByIds(Arrays.asList(0L))).thenReturn(personalContacts);

        when(mockPersonalContactRepository.findContactRelationsByPhoneAndCaseNumber(Arrays.asList("value"),
                "caseNumber")).thenReturn(Collections.emptyList());

        // Run the test
        final PersonalContactStopCheckResp result = casePauseActiveServiceUnderTest.checkPersonalNumberPauseActive(req);

    }

    @Test
    public void testCheckPersonalNumberPauseActive1_PersonalContactRepositoryFindPersonalByIdsAndContactRelationsAndNoPauseReturnsNoItems() throws Exception {
        // Setup
        final PersonalContactStopCheckReq req = new PersonalContactStopCheckReq();
        req.setStopContIds(Arrays.asList(0L));
        req.setAllContIds(Arrays.asList(0L));
        req.setStopType("stopType");

        final PersonalContactStopCheckResp expectedResult = new PersonalContactStopCheckResp();
        expectedResult.setCanStopPersonalContact(0);

        // Configure PersonalContactRepository.findPersonalByIds(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findPersonalByIds(Arrays.asList(0L))).thenReturn(personalContacts);

        when(mockPersonalContactRepository.findContactRelationsByPhoneAndCaseNumber(Arrays.asList("value"),
                "caseNumber")).thenReturn(Arrays.asList("value"));
        when(mockPersonalContactRepository.findPersonalByIdsAndContactRelationsAndNoPause(Arrays.asList(0L),
                Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final PersonalContactStopCheckResp result = casePauseActiveServiceUnderTest.checkPersonalNumberPauseActive(req);

    }

    @Test
    public void testCheckPersonalNumberPauseActive2() throws Exception {
        // Setup
        // Configure PersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPauseSmsDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPauseSmsDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause("caseNumber",
                Arrays.asList("value"))).thenReturn(personalContacts);

        // Run the test
        final Boolean result = casePauseActiveServiceUnderTest.checkPersonalNumberPauseActive("caseNumber",
                Arrays.asList("value"));

    }

    @Test
    public void testCheckPersonalNumberPauseActive2_PersonalContactRepositoryReturnsNoItems() throws Exception {
        // Setup
        when(mockPersonalContactRepository.findPersonalByCaseNumberAndContactRelationsAndNoPause("caseNumber",
                Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final Boolean result = casePauseActiveServiceUnderTest.checkPersonalNumberPauseActive("caseNumber",
                Arrays.asList("value"));

    }
}
