package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.fintecher.fplms.common.bo.PredictCallPushCaseResultMsg;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.model.request.CaseAndContactInfoResp;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.InnerssoUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.response.PredictCallBlackListResultResp;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PredictCallCommonInfoServiceTest {

    @Mock
    private CaseFollowupRecordRepository mockCaseFollowupRecordRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private PlcRedAlertRepository mockPlcRedAlertRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private ManualDayJobRepository mockManualDayJobRepository;
    @Mock
    private PlcRedAlertService mockPlcRedAlertService;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private CallAssistService mockCallAssistService;
    @Mock
    private InnerssoUserRepository mockInnerssoUserRepository;

    @InjectMocks
    private PredictCallCommonInfoService predictCallCommonInfoServiceUnderTest;

    @Test
    public void testGetLatestPhoneCode() {
        // Setup
        // Configure CaseFollowupRecordRepository.findFirstByCaseNumberAndTargetPhoneAndCreatedAtGreaterThanEqualOrderByUpdatedAtDesc(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(0L);
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setRelationShip("relationShip");
        caseFollowupRecord.setPhoneCode("phoneCode");
//        when(mockCaseFollowupRecordRepository.findFirstByCaseNumberAndTargetPhoneAndCreatedAtGreaterThanEqualOrderByUpdatedAtDesc(
//                "caseNumber", "phone", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()))
//                .thenReturn(caseFollowupRecord);

        // Run the test
        final String result = predictCallCommonInfoServiceUnderTest.getLatestPhoneCode("caseNumber", "phone");

    }

    @Test
    public void testGetLatestPhoneCode_CaseFollowupRecordRepositoryReturnsNull() {
        // Setup
//        when(mockCaseFollowupRecordRepository.findFirstByCaseNumberAndTargetPhoneAndCreatedAtGreaterThanEqualOrderByUpdatedAtDesc(
//                "caseNumber", "phone", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(null);

        // Run the test
        final String result = predictCallCommonInfoServiceUnderTest.getLatestPhoneCode("caseNumber", "phone");

    }

    @Test
    public void testGetBlackListResult() {
        // Setup
        final PredictCallBlackListResultResp expectedResult = PredictCallBlackListResultResp.builder()
                .stopPhone(false)
                .stopCase(false)
                .redPhone(false)
                .build();

        // Configure PersonalContactRepository.findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContName("contName");
        personalContact.setPausePhone(CommonFlag.YES);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(
                "caseNumber", "phone", "contactType")).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setStrategyCode("caseStrategyCode");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresPredictCallSwitch()).thenReturn(0);
        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CallAssistService.callAssistControl(...).
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResultVo.setRefuseMsg("refuseMsg");
//        when(mockCallAssistService.callAssistControl("uid", "phone", "system", "predict_call",
//                new HashMap<>())).thenReturn(callAssistResultVo);

        // Run the test
        final PredictCallBlackListResultResp result = predictCallCommonInfoServiceUnderTest.getBlackListResult(
                "caseNumber", "phone", "contactType");

    }

    @Test
    public void testGetBlackListResult_PersonalContactRepositoryReturnsNoItems() {
        // Setup
        final PredictCallBlackListResultResp expectedResult = PredictCallBlackListResultResp.builder()
                .stopPhone(false)
                .stopCase(false)
                .redPhone(false)
                .build();
        when(mockPersonalContactRepository.findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(
                "caseNumber", "phone", "contactType")).thenReturn(Collections.emptyList());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setStrategyCode("caseStrategyCode");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresPredictCallSwitch()).thenReturn(0);
        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CallAssistService.callAssistControl(...).
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResultVo.setRefuseMsg("refuseMsg");
//        when(mockCallAssistService.callAssistControl("uid", "phone", "system", "predict_call",
//                new HashMap<>())).thenReturn(callAssistResultVo);

        // Run the test
        final PredictCallBlackListResultResp result = predictCallCommonInfoServiceUnderTest.getBlackListResult(
                "caseNumber", "phone", "contactType");

    }

    @Test
    public void testGetBlackListResult_CaseInfoRepositoryReturnsNull() {
        // Setup
        final PredictCallBlackListResultResp expectedResult = PredictCallBlackListResultResp.builder()
                .stopPhone(false)
                .stopCase(false)
                .redPhone(false)
                .build();

        // Configure PersonalContactRepository.findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContName("contName");
        personalContact.setPausePhone(CommonFlag.YES);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumberAndContValueAndContactRelationOrderByCreatedAtDesc(
                "caseNumber", "phone", "contactType")).thenReturn(personalContacts);

        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);
        when(mockSwitchConfigs.getAresPredictCallSwitch()).thenReturn(0);
        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CallAssistService.callAssistControl(...).
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResultVo.setRefuseMsg("refuseMsg");
//        when(mockCallAssistService.callAssistControl("uid", "phone", "system", "predict_call",
//                new HashMap<>())).thenReturn(callAssistResultVo);

        // Run the test
        final PredictCallBlackListResultResp result = predictCallCommonInfoServiceUnderTest.getBlackListResult(
                "caseNumber", "phone", "contactType");

    }

    @Test
    public void testCheckRedAlert() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setStrategyCode("caseStrategyCode");

        when(mockSwitchConfigs.getAresPredictCallSwitch()).thenReturn(0);
        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CallAssistService.callAssistControl(...).
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResultVo.setRefuseMsg("refuseMsg");
//        when(mockCallAssistService.callAssistControl("uid", "phone", "system", "predict_call",
//                new HashMap<>())).thenReturn(callAssistResultVo);

        // Run the test
        final boolean result = predictCallCommonInfoServiceUnderTest.checkRedAlert("caseNumber", "phone", caseInfo);

    }

    @Test
    public void testCheckRedAlert_PlcRedAlertServiceReturnsTrue() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setStrategyCode("caseStrategyCode");

        when(mockSwitchConfigs.getAresPredictCallSwitch()).thenReturn(0);
        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(true);

        // Run the test
        final boolean result = predictCallCommonInfoServiceUnderTest.checkRedAlert("caseNumber", "phone", caseInfo);

    }

    @Test
    public void testGetZhuCuiCity() {
        // Setup
        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber(anyString())).thenReturn(caseInfoRecord);

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setOperatorRealName("operatorRealName");
        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUserUid("userUid");
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

        // Configure InnerssoUserRepository.findByUserUidAndIsDeletedAndActive(...).
        final List<InnerssoUser> innerssoUsers = Arrays.asList(InnerssoUser.builder()
                .city("city")
                .build());
        when(mockInnerssoUserRepository.findByUserUidAndIsDeletedAndActive(anyString(), anyByte(),anyByte()))
                .thenReturn(innerssoUsers);

        // Run the test
        final String result = predictCallCommonInfoServiceUnderTest.getZhuCuiCity("caseNumber");

    }


    @Test
    public void testGetCaseAndContactInfo() {
        // Setup
        final CaseAndContactInfoResp expectedResult = CaseAndContactInfoResp.builder()
                .totalOverdueAmount(new BigDecimal("0.00"))
                .totalUnpaidAmount(new BigDecimal("0.00"))
                .totalUnpaidPrincipal(new BigDecimal("0.00"))
                .overdueDays(0)
                .caseStrategyCode("caseStrategyCode")
                .contactInfoVos(Arrays.asList(CaseAndContactInfoResp.ContactInfoVo.builder()
                        .contId(0L)
                        .phone("phone")
                        .contactType("contactType")
                        .build()))
                .build();

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setStrategyCode("caseStrategyCode");
        when(mockCaseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);

        Map<String,Object> map = new HashMap<>();
        map.put("id",1);
        when(mockPersonalContactRepository.listContactInfo(anyString())).thenReturn(Arrays.asList(map));

        // Run the test
        final CaseAndContactInfoResp result = predictCallCommonInfoServiceUnderTest.getCaseAndContactInfo("caseNumber");

    }

    @Test
    public void testGetCaseAndContactInfo_PersonalContactRepositoryReturnsNoItems() {
        // Setup
        final CaseAndContactInfoResp expectedResult = CaseAndContactInfoResp.builder()
                .totalOverdueAmount(new BigDecimal("0.00"))
                .totalUnpaidAmount(new BigDecimal("0.00"))
                .totalUnpaidPrincipal(new BigDecimal("0.00"))
                .overdueDays(0)
                .caseStrategyCode("caseStrategyCode")
                .contactInfoVos(Arrays.asList(CaseAndContactInfoResp.ContactInfoVo.builder()
                        .contId(0L)
                        .phone("phone")
                        .contactType("contactType")
                        .build()))
                .build();

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setStopCollectionStatus("stopCollectionStatus");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setStrategyCode("caseStrategyCode");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockPersonalContactRepository.listContactInfo("caseNumber")).thenReturn(Collections.emptyList());

        // Run the test
        final CaseAndContactInfoResp result = predictCallCommonInfoServiceUnderTest.getCaseAndContactInfo("caseNumber");

    }

    @Test
    public void testReceivePredictCallResultMsg() {
        // Setup
        final PredictCallPushCaseResultMsg predictCallPushCaseResultMsg = PredictCallPushCaseResultMsg.builder()
                .batchNo("batchNo")
                .totalCase(0L)
                .totalPushSuccess(0L)
                .totalPushFail(0L)
                .status("status")
                .build();

        // Configure ManualDayJobRepository.findOne(...).
        final ManualDayJobLog manualDayJobLog1 = new ManualDayJobLog();
        manualDayJobLog1.setId(0L);
        manualDayJobLog1.setOperatorRealName("operatorRealName");
        manualDayJobLog1.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        manualDayJobLog1.setJobStatus(TaskStatus.RUNNING);
        manualDayJobLog1.setJobLog("jobLog");
        final Optional<ManualDayJobLog> manualDayJobLog = Optional.of(manualDayJobLog1);
        when(mockManualDayJobRepository.findOne(any(Predicate.class))).thenReturn(manualDayJobLog);

        // Run the test
        predictCallCommonInfoServiceUnderTest.receivePredictCallResultMsg(predictCallPushCaseResultMsg);


    }

    @Test
    public void testReceivePredictCallResultMsg_ManualDayJobRepositoryFindOneReturnsAbsent() {
        // Setup
        final PredictCallPushCaseResultMsg predictCallPushCaseResultMsg = PredictCallPushCaseResultMsg.builder()
                .batchNo("batchNo")
                .totalCase(0L)
                .totalPushSuccess(0L)
                .totalPushFail(0L)
                .status("status")
                .build();
        when(mockManualDayJobRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        predictCallCommonInfoServiceUnderTest.receivePredictCallResultMsg(predictCallPushCaseResultMsg);


    }
}
