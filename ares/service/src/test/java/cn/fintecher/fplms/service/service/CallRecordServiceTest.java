package cn.fintecher.fplms.service.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.bo.CallRecordBo;
import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordOssUrlMsg;
import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordResultMsg;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.feign.WorkPhoneFeignClient;
import cn.fintecher.fplms.service.job.sendmessage.MoreInformation;
import cn.fintecher.fplms.service.job.sendmessage.PushQualityMsg;
import cn.fintecher.fplms.service.model.request.AddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.ModifyCallRecordRequest;
import cn.fintecher.fplms.service.model.request.WorkPhoneRequest;
import cn.fintecher.fplms.service.model.response.QICallRecordResponse;
import cn.fintecher.fplms.service.repository.*;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The type Call record service test.
 */
@RunWith(MockitoJUnitRunner.class)
public class CallRecordServiceTest {

    @Mock
    private PlcCallRecordReposittory mockPlcCallRecordReposittory;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private PlcCaseDaycallRepository mockPlcCaseDaycallRepository;
    @Mock
    private CaseFollowupRecordRepository mockCaseFollowupRecordRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private InfoconverterFeignClient mockInfoconverterFeignClient;
    @Mock
    private MobileAccountRepository mockMobileAccountRepository;
    @Mock
    private WorkPhoneFeignClient mockWorkPhoneFeignClient;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private PhoneCircuitService mockPhoneCircuitService;
    @Mock
    private ThreadPoolTaskExecutor mockThreadPoolTaskExecutor;
    @Mock
    private CallAssistService mockCallAssistService;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private PhoneEventService mockPhoneEventService;
    @Mock
    private Configs mockConfigs;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private CjjRabbitTemplate mockRabbitTemplate;
    @Mock
    private EventProducer mockEventProducer;
    @Mock
    private PlcUserAgentInfoRepository mockPlcUserAgentInfoRepository;

    @InjectMocks
    private CallRecordService callRecordServiceUnderTest;

    /**
     * Sets up.
     *
     * @throws Exception the exception
     */
    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(callRecordServiceUnderTest, "bucketName", "lattebank-yixun-record-sit");
    }

    /**
     * Test save call record.
     */
    @Test
    public void testSaveCallRecord() {
        // Setup
        final AddCallRecordRequest request = new AddCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("contName");
        request.setContPhone("contPhone");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("phone");
        request.setTelService("telService");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();
        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockInfoconverterFeignClient.getRealMobile("contPhone")).thenReturn("phone");

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(plcCaseDaycalls);

        // Run the test
        callRecordServiceUnderTest.saveCallRecord(request, userModel);

        // Verify the results
        mockPersonalContactRepository.updateLatelyContactTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm PlcCallRecordReposittory.save(...).
        final PlcCallRecord s = new PlcCallRecord();
        s.setCallId("callId");
        s.setCallUuid("externalCallId");
        s.setConnId("connId");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setSocialRelations("relationShip");
        s.setCallMode("0");
        s.setPhoneType("contactRelation");
        s.setAni("phone");
        s.setDnis("phone");
        s.setAgentId("agentId");
        s.setAgentExt("phone");
        s.setRingingResult("-1");
        s.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRingLength("ringDuration");
        s.setTalkLength("1");
        s.setRecordFileUrl("ossUrl");
        s.setCallType("callType");
        s.setDeptId(0L);
        s.setDeptName("deptName");
        s.setOperatorId(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setPhoneCircuitPrefix("phoneCircuitPrefix");
        s.setPhone("phone");
        s.setTelService("telService");
        mockPlcCallRecordReposittory.save(s);

        // Confirm PlcCaseDaycallRepository.save(...).
        final PlcCaseDaycall s1 = new PlcCaseDaycall();
        s1.setCaseNumber("caseNumber");
        s1.setPhone("phone");
        s1.setTodayDate("todayDate");
        s1.setTodayDial(0L);
        s1.setTodayAccepted(0L);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPlcCaseDaycallRepository.save(s1);

        // Confirm CaseFollowupRecordRepository.save(...).
        final CaseFollowupRecord s2 = new CaseFollowupRecord();
        s2.setCallId("callId");
        s2.setCaseNumber("caseNumber");
        s2.setRelationShip("relationShip");
        s2.setContName("contName");
        s2.setTargetPhone("phone");
        s2.setPhoneCode("KFZX");
        s2.setOperatorId(0L);
        s2.setOperatorRealName("system");
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setCallType(0);
        mockCaseFollowupRecordRepository.save(s2);
    }

    @Test
    public void testSaveCallRecordLostContactRepairFallbackUsesRequestInfo() {
        AddCallRecordRequest request = new AddCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setContId(-1L);
        request.setContName("失联联系人");
        request.setSocialRelation("朋友");
        request.setContPhone("13800138000");
        request.setDnis("8100-13800138000");
        request.setBizScenes(BizScenesEnum.SLFZ.name());
        request.setConnId("connId");
        request.setCallType("3");
        request.setTelService("hecc");

        UserModel userModel = new UserModel();
        userModel.setAgentId("agentId");
        userModel.setAgentExt("agentExt");
        userModel.setUserId(1L);
        userModel.setDeptId(2L);
        userModel.setDeptName("deptName");

        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);
        when(mockPersonalContactRepository.findById(-1L)).thenReturn(Optional.empty());
        when(mockPlcCaseDaycallRepository.findAll(any(BooleanBuilder.class))).thenReturn(Collections.emptyList());

        callRecordServiceUnderTest.saveCallRecord(request, userModel);

        ArgumentCaptor<PlcCallRecord> callRecordCaptor = ArgumentCaptor.forClass(PlcCallRecord.class);
        verify(mockPlcCallRecordReposittory).save(callRecordCaptor.capture());
        PlcCallRecord savedRecord = callRecordCaptor.getValue();
        assertEquals(Long.valueOf(-1L), savedRecord.getContId());
        assertEquals("失联联系人", savedRecord.getContName());
        assertEquals("朋友", savedRecord.getSocialRelations());
        assertEquals("失联辅助", savedRecord.getPhoneType());
        assertEquals("8100-13800138000", savedRecord.getDnis());
        assertEquals("8100-13800138000", savedRecord.getPhone());

        verify(mockPersonalContactRepository).findById(eq(-1L));
    }


    /**
     * Test save call record personal contact repository find by id returns absent.
     */
    @Test
    public void testSaveCallRecord_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final AddCallRecordRequest request = new AddCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("contName");
        request.setContPhone("contPhone");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("phone");
        request.setTelService("telService");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();
        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());
        when(mockInfoconverterFeignClient.getRealMobile("contPhone")).thenReturn("phone");

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(plcCaseDaycalls);

        // Run the test
        callRecordServiceUnderTest.saveCallRecord(request, userModel);

        // Verify the results
        // Confirm PlcCallRecordReposittory.save(...).
        final PlcCallRecord s = new PlcCallRecord();
        s.setCallId("callId");
        s.setCallUuid("externalCallId");
        s.setConnId("connId");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setSocialRelations("relationShip");
        s.setCallMode("0");
        s.setPhoneType("contactRelation");
        s.setAni("phone");
        s.setDnis("phone");
        s.setAgentId("agentId");
        s.setAgentExt("phone");
        s.setRingingResult("-1");
        s.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRingLength("ringDuration");
        s.setTalkLength("1");
        s.setRecordFileUrl("ossUrl");
        s.setCallType("callType");
        s.setDeptId(0L);
        s.setDeptName("deptName");
        s.setOperatorId(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setPhoneCircuitPrefix("phoneCircuitPrefix");
        s.setPhone("phone");
        s.setTelService("telService");
        mockPlcCallRecordReposittory.save(s);

        // Confirm PlcCaseDaycallRepository.save(...).
        final PlcCaseDaycall s1 = new PlcCaseDaycall();
        s1.setCaseNumber("caseNumber");
        s1.setPhone("phone");
        s1.setTodayDate("todayDate");
        s1.setTodayDial(0L);
        s1.setTodayAccepted(0L);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPlcCaseDaycallRepository.save(s1);

        // Confirm CaseFollowupRecordRepository.save(...).
        final CaseFollowupRecord s2 = new CaseFollowupRecord();
        s2.setCallId("callId");
        s2.setCaseNumber("caseNumber");
        s2.setRelationShip("relationShip");
        s2.setContName("contName");
        s2.setTargetPhone("phone");
        s2.setPhoneCode("KFZX");
        s2.setOperatorId(0L);
        s2.setOperatorRealName("system");
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setCallType(0);
        mockCaseFollowupRecordRepository.save(s2);
    }

    /**
     * Test save call record plc case daycall repository find all returns no items.
     */
    @Test
    public void testSaveCallRecord_PlcCaseDaycallRepositoryFindAllReturnsNoItems() {
        // Setup
        final AddCallRecordRequest request = new AddCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("contName");
        request.setContPhone("contPhone");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("phone");
        request.setTelService("telService");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();
        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockInfoconverterFeignClient.getRealMobile("contPhone")).thenReturn("phone");
        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        callRecordServiceUnderTest.saveCallRecord(request, userModel);

        // Verify the results
        mockPersonalContactRepository.updateLatelyContactTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Confirm PlcCallRecordReposittory.save(...).
        final PlcCallRecord s = new PlcCallRecord();
        s.setCallId("callId");
        s.setCallUuid("externalCallId");
        s.setConnId("connId");
        s.setCaseNumber("caseNumber");
        s.setContId(0L);
        s.setContName("contName");
        s.setSocialRelations("relationShip");
        s.setCallMode("0");
        s.setPhoneType("contactRelation");
        s.setAni("phone");
        s.setDnis("phone");
        s.setAgentId("agentId");
        s.setAgentExt("phone");
        s.setRingingResult("-1");
        s.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setRingLength("ringDuration");
        s.setTalkLength("1");
        s.setRecordFileUrl("ossUrl");
        s.setCallType("callType");
        s.setDeptId(0L);
        s.setDeptName("deptName");
        s.setOperatorId(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setPhoneCircuitPrefix("phoneCircuitPrefix");
        s.setPhone("phone");
        s.setTelService("telService");
        mockPlcCallRecordReposittory.save(s);

        // Confirm PlcCaseDaycallRepository.save(...).
        final PlcCaseDaycall s1 = new PlcCaseDaycall();
        s1.setCaseNumber("caseNumber");
        s1.setPhone("phone");
        s1.setTodayDate("todayDate");
        s1.setTodayDial(0L);
        s1.setTodayAccepted(0L);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPlcCaseDaycallRepository.save(s1);

        // Confirm CaseFollowupRecordRepository.save(...).
        final CaseFollowupRecord s2 = new CaseFollowupRecord();
        s2.setCallId("callId");
        s2.setCaseNumber("caseNumber");
        s2.setRelationShip("relationShip");
        s2.setContName("contName");
        s2.setTargetPhone("phone");
        s2.setPhoneCode("KFZX");
        s2.setOperatorId(0L);
        s2.setOperatorRealName("system");
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setCallType(0);
        mockCaseFollowupRecordRepository.save(s2);
    }

    /**
     * Test completion call record 2.
     */
    @Test
    public void testCompletionCallRecord2() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        // Configure PlcCallRecordReposittory.findByConnId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByConnId("connId")).thenReturn(plcCallRecord);

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord1 = new PlcCallRecord();
        plcCallRecord1.setCallId("callId");
        plcCallRecord1.setCallUuid("externalCallId");
        plcCallRecord1.setConnId("connId");
        plcCallRecord1.setCaseNumber("caseNumber");
        plcCallRecord1.setContId(0L);
        plcCallRecord1.setContName("contName");
        plcCallRecord1.setSocialRelations("relationShip");
        plcCallRecord1.setCallMode("0");
        plcCallRecord1.setPhoneType("contactRelation");
        plcCallRecord1.setAni("phone");
        plcCallRecord1.setDnis("phone");
        plcCallRecord1.setAgentId("agentId");
        plcCallRecord1.setAgentExt("phone");
        plcCallRecord1.setRingingResult("-1");
        plcCallRecord1.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setRingLength("ringDuration");
        plcCallRecord1.setTalkLength("1");
        plcCallRecord1.setRecordFileUrl("ossUrl");
        plcCallRecord1.setCallType("callType");
        plcCallRecord1.setDeptId(0L);
        plcCallRecord1.setDeptName("deptName");
        plcCallRecord1.setOperatorId(0L);
        plcCallRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord1.setPhone("phone");
        plcCallRecord1.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord1);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(plcCaseDaycalls);

        when(mockConfigs.getAresPhoneCode()).thenReturn(new HashMap<>());
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        callRecordServiceUnderTest.completionCallRecord2(request);


    }

    /**
     * Test completion call record 2 personal contact repository find by id returns absent.
     */
    @Test
    public void testCompletionCallRecord2_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        // Configure PlcCallRecordReposittory.findByConnId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByConnId("connId")).thenReturn(plcCallRecord);

        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());
        when(mockConfigs.getAresPhoneCode()).thenReturn(new HashMap<>());
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        callRecordServiceUnderTest.completionCallRecord2(request);

        // Verify the results
        mockCaseInfoRepository.updateFollowupInfo("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "phoneCode", "outBoundScenes");
        mockPersonalContactRepository.updatePhoneCode(0L, "phoneCode");

        // Confirm CaseFollowupRecordRepository.save(...).
        final CaseFollowupRecord s = new CaseFollowupRecord();
        s.setCallId("callId");
        s.setCaseNumber("caseNumber");
        s.setRelationShip("relationShip");
        s.setContName("contName");
        s.setTargetPhone("phone");
        s.setPhoneCode("KFZX");
        s.setOperatorId(0L);
        s.setOperatorRealName("system");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCallType(0);
        mockCaseFollowupRecordRepository.save(s);

        // Confirm PlcCallRecordReposittory.save(...).
        final PlcCallRecord s1 = new PlcCallRecord();
        s1.setCallId("callId");
        s1.setCallUuid("externalCallId");
        s1.setConnId("connId");
        s1.setCaseNumber("caseNumber");
        s1.setContId(0L);
        s1.setContName("contName");
        s1.setSocialRelations("relationShip");
        s1.setCallMode("0");
        s1.setPhoneType("contactRelation");
        s1.setAni("phone");
        s1.setDnis("phone");
        s1.setAgentId("agentId");
        s1.setAgentExt("phone");
        s1.setRingingResult("-1");
        s1.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setRingLength("ringDuration");
        s1.setTalkLength("1");
        s1.setRecordFileUrl("ossUrl");
        s1.setCallType("callType");
        s1.setDeptId(0L);
        s1.setDeptName("deptName");
        s1.setOperatorId(0L);
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setPhoneCircuitPrefix("phoneCircuitPrefix");
        s1.setPhone("phone");
        s1.setTelService("telService");
        mockPlcCallRecordReposittory.save(s1);
        mockThreadPoolTaskExecutor.execute(any(Runnable.class));
        mockPhoneCircuitService.count(CallRecordBo.builder().build());
    }

    /**
     * Test completion call record 2 plc case daycall repository find all returns no items.
     */
    @Test
    public void testCompletionCallRecord2_PlcCaseDaycallRepositoryFindAllReturnsNoItems() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        // Configure PlcCallRecordReposittory.findByConnId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByConnId("connId")).thenReturn(plcCallRecord);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
        when(mockConfigs.getAresPhoneCode()).thenReturn(new HashMap<>());
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        callRecordServiceUnderTest.completionCallRecord2(request);

        // Verify the results
        // Confirm PlcCaseDaycallRepository.save(...).
        final PlcCaseDaycall s = new PlcCaseDaycall();
        s.setCaseNumber("caseNumber");
        s.setPhone("phone");
        s.setTodayDate("todayDate");
        s.setTodayDial(0L);
        s.setTodayAccepted(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPlcCaseDaycallRepository.save(s);
        mockPersonalContactRepository.updateLatelyContactTimeAndAnswerTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPersonalContactRepository.updateLatelyContactTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockCaseInfoRepository.updateFollowupInfo("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "phoneCode", "outBoundScenes");
        mockPersonalContactRepository.updatePhoneCode(0L, "phoneCode");

        // Confirm CaseFollowupRecordRepository.save(...).
        final CaseFollowupRecord s1 = new CaseFollowupRecord();
        s1.setCallId("callId");
        s1.setCaseNumber("caseNumber");
        s1.setRelationShip("relationShip");
        s1.setContName("contName");
        s1.setTargetPhone("phone");
        s1.setPhoneCode("KFZX");
        s1.setOperatorId(0L);
        s1.setOperatorRealName("system");
        s1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s1.setCallType(0);
        mockCaseFollowupRecordRepository.save(s1);

        // Confirm PlcCallRecordReposittory.save(...).
        final PlcCallRecord s2 = new PlcCallRecord();
        s2.setCallId("callId");
        s2.setCallUuid("externalCallId");
        s2.setConnId("connId");
        s2.setCaseNumber("caseNumber");
        s2.setContId(0L);
        s2.setContName("contName");
        s2.setSocialRelations("relationShip");
        s2.setCallMode("0");
        s2.setPhoneType("contactRelation");
        s2.setAni("phone");
        s2.setDnis("phone");
        s2.setAgentId("agentId");
        s2.setAgentExt("phone");
        s2.setRingingResult("-1");
        s2.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setRingLength("ringDuration");
        s2.setTalkLength("1");
        s2.setRecordFileUrl("ossUrl");
        s2.setCallType("callType");
        s2.setDeptId(0L);
        s2.setDeptName("deptName");
        s2.setOperatorId(0L);
        s2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s2.setPhoneCircuitPrefix("phoneCircuitPrefix");
        s2.setPhone("phone");
        s2.setTelService("telService");
        mockPlcCallRecordReposittory.save(s2);
        mockThreadPoolTaskExecutor.execute(any(Runnable.class));
        mockPhoneCircuitService.count(CallRecordBo.builder().build());
    }

    /**
     * Test get plc call record.
     */
    @Test
    public void testGetPlcCallRecord() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        final PlcCallRecord expectedResult = new PlcCallRecord();
        expectedResult.setCallId("callId");
        expectedResult.setCallUuid("externalCallId");
        expectedResult.setConnId("connId");
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setContId(0L);
        expectedResult.setContName("contName");
        expectedResult.setSocialRelations("relationShip");
        expectedResult.setCallMode("0");
        expectedResult.setPhoneType("contactRelation");
        expectedResult.setAni("phone");
        expectedResult.setDnis("phone");
        expectedResult.setAgentId("agentId");
        expectedResult.setAgentExt("phone");
        expectedResult.setRingingResult("-1");
        expectedResult.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRingLength("ringDuration");
        expectedResult.setTalkLength("1");
        expectedResult.setRecordFileUrl("ossUrl");
        expectedResult.setCallType("callType");
        expectedResult.setDeptId(0L);
        expectedResult.setDeptName("deptName");
        expectedResult.setOperatorId(0L);
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setPhoneCircuitPrefix("phoneCircuitPrefix");
        expectedResult.setPhone("phone");
        expectedResult.setTelService("telService");

        // Configure PlcCallRecordReposittory.findByConnId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByConnId("connId")).thenReturn(plcCallRecord);

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord1 = new PlcCallRecord();
        plcCallRecord1.setCallId("callId");
        plcCallRecord1.setCallUuid("externalCallId");
        plcCallRecord1.setConnId("connId");
        plcCallRecord1.setCaseNumber("caseNumber");
        plcCallRecord1.setContId(0L);
        plcCallRecord1.setContName("contName");
        plcCallRecord1.setSocialRelations("relationShip");
        plcCallRecord1.setCallMode("0");
        plcCallRecord1.setPhoneType("contactRelation");
        plcCallRecord1.setAni("phone");
        plcCallRecord1.setDnis("phone");
        plcCallRecord1.setAgentId("agentId");
        plcCallRecord1.setAgentExt("phone");
        plcCallRecord1.setRingingResult("-1");
        plcCallRecord1.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setRingLength("ringDuration");
        plcCallRecord1.setTalkLength("1");
        plcCallRecord1.setRecordFileUrl("ossUrl");
        plcCallRecord1.setCallType("callType");
        plcCallRecord1.setDeptId(0L);
        plcCallRecord1.setDeptName("deptName");
        plcCallRecord1.setOperatorId(0L);
        plcCallRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord1.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord1.setPhone("phone");
        plcCallRecord1.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord1);

        // Run the test
        final PlcCallRecord result = callRecordServiceUnderTest.getPlcCallRecord(request);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    /**
     * Test build update call record.
     */
    @Test
    public void testBuildUpdateCallRecord() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        // Run the test
        callRecordServiceUnderTest.buildUpdateCallRecord(plcCallRecord, request);

        // Verify the results
    }

    /**
     * Test save case daycall and lately contact time 2.
     */
    @Test
    public void testSaveCaseDaycallAndLatelyContactTime2() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(plcCaseDaycalls);

        // Run the test
        callRecordServiceUnderTest.saveCaseDaycallAndLatelyContactTime2(request, 0L);

        // Verify the results
        // Confirm PlcCaseDaycallRepository.save(...).
        final PlcCaseDaycall s = new PlcCaseDaycall();
        s.setCaseNumber("caseNumber");
        s.setPhone("phone");
        s.setTodayDate("todayDate");
        s.setTodayDial(0L);
        s.setTodayAccepted(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPlcCaseDaycallRepository.save(s);
        mockPersonalContactRepository.updateLatelyContactTimeAndAnswerTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPersonalContactRepository.updateLatelyContactTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    /**
     * Test save case daycall and lately contact time 2 personal contact repository find by id returns absent.
     */
    @Test
    public void testSaveCaseDaycallAndLatelyContactTime2_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        callRecordServiceUnderTest.saveCaseDaycallAndLatelyContactTime2(request, 0L);

        // Verify the results
    }

    /**
     * Test save case daycall and lately contact time 2 plc case daycall repository find all returns no items.
     */
    @Test
    public void testSaveCaseDaycallAndLatelyContactTime2_PlcCaseDaycallRepositoryFindAllReturnsNoItems() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        callRecordServiceUnderTest.saveCaseDaycallAndLatelyContactTime2(request, 0L);

        // Verify the results
        // Confirm PlcCaseDaycallRepository.save(...).
        final PlcCaseDaycall s = new PlcCaseDaycall();
        s.setCaseNumber("caseNumber");
        s.setPhone("phone");
        s.setTodayDate("todayDate");
        s.setTodayDial(0L);
        s.setTodayAccepted(0L);
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPlcCaseDaycallRepository.save(s);
        mockPersonalContactRepository.updateLatelyContactTimeAndAnswerTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPersonalContactRepository.updateLatelyContactTime(0L,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    /**
     * Test save lately contact time and case info.
     */
    @Test
    public void testSaveLatelyContactTimeAndCaseInfo() {
        // Setup
        final PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId("callId");
        callRecord.setCallUuid("externalCallId");
        callRecord.setConnId("connId");
        callRecord.setCaseNumber("caseNumber");
        callRecord.setContId(0L);
        callRecord.setContName("contName");
        callRecord.setSocialRelations("relationShip");
        callRecord.setCallMode("0");
        callRecord.setPhoneType("contactRelation");
        callRecord.setAni("phone");
        callRecord.setDnis("phone");
        callRecord.setAgentId("agentId");
        callRecord.setAgentExt("phone");
        callRecord.setRingingResult("-1");
        callRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setRingLength("ringDuration");
        callRecord.setTalkLength("1");
        callRecord.setRecordFileUrl("ossUrl");
        callRecord.setCallType("callType");
        callRecord.setDeptId(0L);
        callRecord.setDeptName("deptName");
        callRecord.setOperatorId(0L);
        callRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callRecord.setPhone("phone");
        callRecord.setTelService("telService");

        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("phone");
        personalContact.setSocialRelation("relationShip");
        personalContact.setContactRelation("contactRelation");
        personalContact.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPhoneCode("phoneCode");
        personalContact.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        callRecordServiceUnderTest.saveLatelyContactTimeAndCaseInfo(false, false, callRecord, personalContact,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Verify the results
        // Confirm PersonalContactRepository.save(...).
        final PersonalContact s = new PersonalContact();
        s.setId(0L);
        s.setCaseNumber("caseNumber");
        s.setContName("contName");
        s.setContValue("phone");
        s.setSocialRelation("relationShip");
        s.setContactRelation("contactRelation");
        s.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setPhoneCode("phoneCode");
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        mockPersonalContactRepository.save(s);
        mockCaseInfoRepository.updateFollowupInfo("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "phoneCode", "outBoundScenes");
    }

    /**
     * Test save lately contact time and case info case info repository find by case number returns null.
     */
    @Test
    public void testSaveLatelyContactTimeAndCaseInfo_CaseInfoRepositoryFindByCaseNumberReturnsNull() {
        // Setup
        final PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId("callId");
        callRecord.setCallUuid("externalCallId");
        callRecord.setConnId("connId");
        callRecord.setCaseNumber("caseNumber");
        callRecord.setContId(0L);
        callRecord.setContName("contName");
        callRecord.setSocialRelations("relationShip");
        callRecord.setCallMode("0");
        callRecord.setPhoneType("contactRelation");
        callRecord.setAni("phone");
        callRecord.setDnis("phone");
        callRecord.setAgentId("agentId");
        callRecord.setAgentExt("phone");
        callRecord.setRingingResult("-1");
        callRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setRingLength("ringDuration");
        callRecord.setTalkLength("1");
        callRecord.setRecordFileUrl("ossUrl");
        callRecord.setCallType("callType");
        callRecord.setDeptId(0L);
        callRecord.setDeptName("deptName");
        callRecord.setOperatorId(0L);
        callRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        callRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callRecord.setPhone("phone");
        callRecord.setTelService("telService");

        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("phone");
        personalContact.setSocialRelation("relationShip");
        personalContact.setContactRelation("contactRelation");
        personalContact.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPhoneCode("phoneCode");
        personalContact.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        callRecordServiceUnderTest.saveLatelyContactTimeAndCaseInfo(false, false, callRecord, personalContact,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    /**
     * Test set phone code.
     */
    @Test
    public void testSetPhoneCode() {
        // Setup
        final ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setCallUUID("externalCallId");
        request.setConnId("connId");
        request.setCallType("callType");
        request.setAni("phone");
        request.setDnis("dnis");
        request.setCallResult("-1");
        request.setCallDialTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setRingDuration("ringDuration");
        request.setCallDuration("1");
        request.setContId(0L);

        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("phone");
        personalContact.setSocialRelation("relationShip");
        personalContact.setContactRelation("contactRelation");
        personalContact.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPhoneCode("phoneCode");
        personalContact.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setRelationShip("relationShip");
        caseFollowupRecord.setContName("contName");
        caseFollowupRecord.setTargetPhone("phone");
        caseFollowupRecord.setPhoneCode("KFZX");
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);

        when(mockConfigs.getAresPhoneCode()).thenReturn(new HashMap<>());

        // Run the test
        callRecordServiceUnderTest.setPhoneCode(request, personalContact, caseFollowupRecord);

        // Verify the results
    }

    /**
     * Test get phone code by call result.
     */
    @Test
    public void testGetPhoneCodeByCallResult() {
        // Setup
        when(mockConfigs.getAresPhoneCode()).thenReturn(new HashMap<>());

        // Run the test
        final String result = callRecordServiceUnderTest.getPhoneCodeByCallResult("callResult");

    }

    /**
     * Test call work phone.
     */
    @Test
    public void testCallWorkPhone() {
        // Setup
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setId(0L);
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");
        request.setCircuitType("circuitType");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();

        // Configure MobileAccountRepository.findOne(...).
        final MobileAccount mobileAccount1 = new MobileAccount();
        mobileAccount1.setId(0L);
        mobileAccount1.setStaffUserName("staffUserName");
        mobileAccount1.setMobileSupplier("mobileSupplier");
        mobileAccount1.setMobileAccount("mobileAccount");
        mobileAccount1.setDeviceId("deviceId");
        final Optional<MobileAccount> mobileAccount = Optional.of(mobileAccount1);
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(mobileAccount);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockSwitchConfigs.getWorkPhoneAssistSwitch()).thenReturn(0);

        // Configure CallAssistService.callOutFrequencyControl(...).
        final List<CallAssistBo> callAssistBos = Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build());
        when(mockCallAssistService.callOutFrequencyControl(Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build()), "telService")).thenReturn(callAssistBos);

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(plcCaseDaycalls);

        // Run the test
        final ResponseEntity result = callRecordServiceUnderTest.callWorkPhone(request, userModel);


    }

    /**
     * Test call work phone mobile account repository returns absent.
     */
    @Test(expected = CjjClientException.class)
    public void testCallWorkPhone_MobileAccountRepositoryReturnsAbsent() {
        // Setup
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setId(0L);
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");
        request.setCircuitType("circuitType");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        callRecordServiceUnderTest.callWorkPhone(request, userModel);
    }

    /**
     * Test call work phone personal contact repository returns absent.
     */
    @Test
    public void testCallWorkPhone_PersonalContactRepositoryReturnsAbsent() {
        // Setup
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setId(0L);
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");
        request.setCircuitType("circuitType");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();

        // Configure MobileAccountRepository.findOne(...).
        final MobileAccount mobileAccount1 = new MobileAccount();
        mobileAccount1.setId(0L);
        mobileAccount1.setStaffUserName("staffUserName");
        mobileAccount1.setMobileSupplier("mobileSupplier");
        mobileAccount1.setMobileAccount("mobileAccount");
        mobileAccount1.setDeviceId("deviceId");
        final Optional<MobileAccount> mobileAccount = Optional.of(mobileAccount1);
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(mobileAccount);

        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());
        when(mockSwitchConfigs.getWorkPhoneAssistSwitch()).thenReturn(0);

        // Configure CallAssistService.callOutFrequencyControl(...).
        final List<CallAssistBo> callAssistBos = Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build());
        when(mockCallAssistService.callOutFrequencyControl(Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build()), "telService")).thenReturn(callAssistBos);

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(plcCaseDaycalls);

        // Run the test
        final ResponseEntity result = callRecordServiceUnderTest.callWorkPhone(request, userModel);


    }

    /**
     * Test call work phone call assist service returns no items.
     */
    @Test
    public void testCallWorkPhone_CallAssistServiceReturnsNoItems() {
        // Setup
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setId(0L);
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");
        request.setCircuitType("circuitType");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();

        // Configure MobileAccountRepository.findOne(...).
        final MobileAccount mobileAccount1 = new MobileAccount();
        mobileAccount1.setId(0L);
        mobileAccount1.setStaffUserName("staffUserName");
        mobileAccount1.setMobileSupplier("mobileSupplier");
        mobileAccount1.setMobileAccount("mobileAccount");
        mobileAccount1.setDeviceId("deviceId");
        final Optional<MobileAccount> mobileAccount = Optional.of(mobileAccount1);
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(mobileAccount);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockSwitchConfigs.getWorkPhoneAssistSwitch()).thenReturn(0);
        when(mockCallAssistService.callOutFrequencyControl(Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build()), "telService")).thenReturn(Collections.emptyList());

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(plcCaseDaycalls);

        // Run the test
        final ResponseEntity result = callRecordServiceUnderTest.callWorkPhone(request, userModel);


    }

    @Test
    public void testCallWorkPhone_UsesCurrentDualSimSlot() {
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");

        final UserModel userModel = UserModel.builder().userName("operator").build();

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setDeviceId("deviceId");
        mobileAccount.setCurrentSimSlot(2);
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("13900139000");
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(mobileAccount));
        when(mockSwitchConfigs.getWorkPhoneAssistSwitch()).thenReturn(0);
        when(mockCaseInfoRepository.findUidByCaseNumber("caseNumber")).thenReturn("uid");

        callRecordServiceUnderTest.callWorkPhone(request, userModel);

        ArgumentCaptor<cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest> captor =
                ArgumentCaptor.forClass(cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest.class);
        Mockito.verify(mockWorkPhoneFeignClient, Mockito.times(1)).call(captor.capture());
        assertEquals(Integer.valueOf(2), captor.getValue().getSimSlot());
        assertEquals("deviceId", captor.getValue().getDeviceId());
    }

    @Test(expected = CjjClientException.class)
    public void testCallWorkPhone_CurrentDualSimPhoneBlank() {
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");

        final UserModel userModel = UserModel.builder().userName("operator").build();

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setDeviceId("deviceId");
        mobileAccount.setCurrentSimSlot(2);
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("");
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(mobileAccount));

        callRecordServiceUnderTest.callWorkPhone(request, userModel);
    }

    /**
     * Test call work phone plc case daycall repository find all returns no items.
     */
    @Test
    public void testCallWorkPhone_PlcCaseDaycallRepositoryFindAllReturnsNoItems() {
        // Setup
        final WorkPhoneRequest request = new WorkPhoneRequest();
        request.setId(0L);
        request.setCaseNumber("caseNumber");
        request.setContPhone("phone");
        request.setCircuitType("circuitType");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("phone")
                .build();

        // Configure MobileAccountRepository.findOne(...).
        final MobileAccount mobileAccount1 = new MobileAccount();
        mobileAccount1.setId(0L);
        mobileAccount1.setStaffUserName("staffUserName");
        mobileAccount1.setMobileSupplier("mobileSupplier");
        mobileAccount1.setMobileAccount("mobileAccount");
        mobileAccount1.setDeviceId("deviceId");
        final Optional<MobileAccount> mobileAccount = Optional.of(mobileAccount1);
        when(mockMobileAccountRepository.findOne(any(Predicate.class))).thenReturn(mobileAccount);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setContName("contName");
        personalContact1.setContValue("phone");
        personalContact1.setSocialRelation("relationShip");
        personalContact1.setContactRelation("contactRelation");
        personalContact1.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact1.setPhoneCode("phoneCode");
        personalContact1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockSwitchConfigs.getWorkPhoneAssistSwitch()).thenReturn(0);

        // Configure CallAssistService.callOutFrequencyControl(...).
        final List<CallAssistBo> callAssistBos = Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build());
        when(mockCallAssistService.callOutFrequencyControl(Arrays.asList(CallAssistBo.builder()
                .bizSerial("callId")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundScenes("outBoundScenes")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .contId(0L)
                .circuitType("circuitType")
                .build()), "telService")).thenReturn(callAssistBos);

        when(mockPlcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseEntity result = callRecordServiceUnderTest.callWorkPhone(request, userModel);


    }

    /**
     * Test completion work phone call record.
     */
    @Test
    public void testCompletionWorkPhoneCallRecord() {
        // Setup
        final WorkPhoneCallRecordResultMsg callRecordResultMsg = WorkPhoneCallRecordResultMsg.builder()
                .callId("callId")
                .externalCallId("externalCallId")
                .dnis("dnis")
                .ringingResult("ringingResult")
                .build();

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        // Configure PlcCaseDaycallRepository.findAll(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDate("todayDate");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        plcCaseDaycall.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseDaycall.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(plcCaseDaycalls);

        // Run the test
        callRecordServiceUnderTest.completionWorkPhoneCallRecord(callRecordResultMsg);


    }

    /**
     * Test completion work phone call record plc call record reposittory find by call id returns null.
     */
    @Test
    public void testCompletionWorkPhoneCallRecord_PlcCallRecordReposittoryFindByCallIdReturnsNull() {
        // Setup
        final WorkPhoneCallRecordResultMsg callRecordResultMsg = WorkPhoneCallRecordResultMsg.builder()
                .callId("callId")
                .externalCallId("externalCallId")
                .dnis("dnis")
                .ringingResult("ringingResult")
                .build();
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(null);

        // Run the test
        callRecordServiceUnderTest.completionWorkPhoneCallRecord(callRecordResultMsg);

    }

    /**
     * Test completion work phone call record plc case daycall repository find all returns no items.
     */
    @Test
    public void testCompletionWorkPhoneCallRecord_PlcCaseDaycallRepositoryFindAllReturnsNoItems() {
        // Setup
        final WorkPhoneCallRecordResultMsg callRecordResultMsg = WorkPhoneCallRecordResultMsg.builder()
                .callId("callId")
                .externalCallId("externalCallId")
                .dnis("dnis")
                .ringingResult("ringingResult")
                .build();

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        when(mockPlcCaseDaycallRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        callRecordServiceUnderTest.completionWorkPhoneCallRecord(callRecordResultMsg);

    }

    /**
     * Test query records url.
     */
    @Test
    public void testQueryRecordsUrl() {
        // Setup
        final JSONObject expectedResult = new JSONObject(0, false);

        // Configure PlcCallRecordReposittory.findByCallIdIn(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        final List<PlcCallRecord> plcCallRecords = Arrays.asList(plcCallRecord);
        when(mockPlcCallRecordReposittory.findByCallIdIn(Arrays.asList("value"))).thenReturn(plcCallRecords);

        // Run the test
        final JSONObject result = callRecordServiceUnderTest.queryRecordsUrl(Arrays.asList("value"));

    }

    /**
     * Test query records url plc call record reposittory returns no items.
     */
    @Test
    public void testQueryRecordsUrl_PlcCallRecordReposittoryReturnsNoItems() {
        // Setup
        final JSONObject expectedResult = new JSONObject(0, false);
        when(mockPlcCallRecordReposittory.findByCallIdIn(Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final JSONObject result = callRecordServiceUnderTest.queryRecordsUrl(Arrays.asList("value"));

    }

    /**
     * Test query call record for qi.
     */
    @Test
    public void testQueryCallRecordForQI() {
        // Setup
        final QICallRecordResponse expectedResult = new QICallRecordResponse();
        expectedResult.setId(0L);
        expectedResult.setUid("uid");
        expectedResult.setAgentNo("agentNo");
        expectedResult.setAgentName("staffRealName");
        expectedResult.setUserName("staffId");

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        when(mockPlcUserAgentInfoRepository.findQiInfoByCallId("callId",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(new HashMap<>());
        when(mockPlcCallRecordReposittory.findQiInfoByCallId("callId",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(new HashMap<>());

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setUserName("staffId");
        user1.setRealName("staffRealName");
        user1.setEmployeeNumber("agentNo");
        user1.setUserUid("userId");
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        final QICallRecordResponse result = callRecordServiceUnderTest.queryCallRecordForQI("callId");

    }

    /**
     * Test query call record for qi plc call record reposittory find by call id returns null.
     */
    @Test
    public void testQueryCallRecordForQI_PlcCallRecordReposittoryFindByCallIdReturnsNull() {
        // Setup
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(null);

        // Run the test
        final QICallRecordResponse result = callRecordServiceUnderTest.queryCallRecordForQI("callId");

    }

    /**
     * Test query call record for qi user repository returns absent.
     */
    @Test
    public void testQueryCallRecordForQI_UserRepositoryReturnsAbsent() {
        // Setup
        final QICallRecordResponse expectedResult = new QICallRecordResponse();
        expectedResult.setId(0L);
        expectedResult.setUid("uid");
        expectedResult.setAgentNo("agentNo");
        expectedResult.setAgentName("staffRealName");
        expectedResult.setUserName("staffId");

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        when(mockUserRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        final QICallRecordResponse result = callRecordServiceUnderTest.queryCallRecordForQI("callId");

    }

    /**
     * Test query call record for qi case info repository returns null.
     */
    @Test
    public void testQueryCallRecordForQI_CaseInfoRepositoryReturnsNull() {
        // Setup
        final QICallRecordResponse expectedResult = new QICallRecordResponse();
        expectedResult.setId(0L);
        expectedResult.setUid("uid");
        expectedResult.setAgentNo("agentNo");
        expectedResult.setAgentName("staffRealName");
        expectedResult.setUserName("staffId");

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        when(mockPlcUserAgentInfoRepository.findQiInfoByCallId("callId",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(new HashMap<>());
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        final QICallRecordResponse result = callRecordServiceUnderTest.queryCallRecordForQI("callId");

    }

    /**
     * Test query uid by phone.
     */
    @Test
    public void testQueryUidByPhone() {
        // Setup
        when(mockConfigs.getAresContactRelation()).thenReturn(Arrays.asList("value"));

        // Configure PersonalContactRepository.findByContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("phone");
        personalContact.setSocialRelation("relationShip");
        personalContact.setContactRelation("contactRelation");
        personalContact.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPhoneCode("phoneCode");
        personalContact.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByContValue("phone")).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRepository.findByCaseNumberIn(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setOverdueDays(0);
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo1);
        when(mockCaseInfoRepository.findByCaseNumberIn(Arrays.asList("value"))).thenReturn(caseInfos);

        when(mockConfigs.getCallRecordInterval()).thenReturn(0);

        // Configure PlcCallRecordReposittory.findByPhoneAndInterval(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByPhoneAndInterval("phone", 0)).thenReturn(plcCallRecord);

        // Run the test
        final String result = callRecordServiceUnderTest.queryUidByPhone("phone");

    }

    /**
     * Test query uid by phone configs get ares contact relation returns no items.
     */
    @Test
    public void testQueryUidByPhone_ConfigsGetAresContactRelationReturnsNoItems() {
        // Setup
        when(mockConfigs.getAresContactRelation()).thenReturn(Collections.emptyList());

        // Configure PersonalContactRepository.findByContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("phone");
        personalContact.setSocialRelation("relationShip");
        personalContact.setContactRelation("contactRelation");
        personalContact.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPhoneCode("phoneCode");
        personalContact.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByContValue("phone")).thenReturn(personalContacts);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRepository.findByCaseNumberIn(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setOverdueDays(0);
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo1);
        when(mockCaseInfoRepository.findByCaseNumberIn(Arrays.asList("value"))).thenReturn(caseInfos);

        when(mockConfigs.getCallRecordInterval()).thenReturn(0);

        // Configure PlcCallRecordReposittory.findByPhoneAndInterval(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByPhoneAndInterval("phone", 0)).thenReturn(plcCallRecord);

        // Run the test
        final String result = callRecordServiceUnderTest.queryUidByPhone("phone");

    }

    /**
     * Test query uid by phone personal contact repository returns no items.
     */
    @Test
    public void testQueryUidByPhone_PersonalContactRepositoryReturnsNoItems() {
        // Setup
        when(mockConfigs.getAresContactRelation()).thenReturn(Arrays.asList("value"));
        when(mockPersonalContactRepository.findByContValue("phone")).thenReturn(Collections.emptyList());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockConfigs.getCallRecordInterval()).thenReturn(0);

        // Configure PlcCallRecordReposittory.findByPhoneAndInterval(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByPhoneAndInterval("phone", 0)).thenReturn(plcCallRecord);

        // Run the test
        final String result = callRecordServiceUnderTest.queryUidByPhone("phone");

    }

    /**
     * Test query uid by phone case info repository find by case number returns null.
     */
    @Test
    public void testQueryUidByPhone_CaseInfoRepositoryFindByCaseNumberReturnsNull() {
        // Setup
        when(mockConfigs.getAresContactRelation()).thenReturn(Arrays.asList("value"));

        // Configure PersonalContactRepository.findByContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("contName");
        personalContact.setContValue("phone");
        personalContact.setSocialRelation("relationShip");
        personalContact.setContactRelation("contactRelation");
        personalContact.setLatelyContactTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPhoneCode("phoneCode");
        personalContact.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByContValue("phone")).thenReturn(personalContacts);

        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        final String result = callRecordServiceUnderTest.queryUidByPhone("phone");

    }

    /**
     * Test query uid by phone case info repository find by case number in returns no items.
     */
    @Test
    public void testQueryUidByPhone_CaseInfoRepositoryFindByCaseNumberInReturnsNoItems() {
        // Setup
        when(mockConfigs.getAresContactRelation()).thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRepository.findByCaseNumberIn(Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final String result = callRecordServiceUnderTest.queryUidByPhone("phone");

    }

    /**
     * Test query uid by phone plc call record reposittory returns null.
     */
    @Test
    public void testQueryUidByPhone_PlcCallRecordReposittoryReturnsNull() {
        // Setup
        when(mockConfigs.getAresContactRelation()).thenReturn(Arrays.asList("value"));
        when(mockPersonalContactRepository.findByContValue("phone")).thenReturn(Collections.emptyList());
        when(mockConfigs.getCallRecordInterval()).thenReturn(0);
        when(mockPlcCallRecordReposittory.findByPhoneAndInterval("phone", 0)).thenReturn(null);

        // Run the test
        final String result = callRecordServiceUnderTest.queryUidByPhone("phone");

    }

    /**
     * Test update call record oss url.
     */
    @Test
    public void testUpdateCallRecordOssUrl() {
        // Setup
        final WorkPhoneCallRecordOssUrlMsg workPhoneCallRecordOssUrlMsg = new WorkPhoneCallRecordOssUrlMsg();
        workPhoneCallRecordOssUrlMsg.setCallId("callId");
        workPhoneCallRecordOssUrlMsg.setOssUrl("ossUrl");
        workPhoneCallRecordOssUrlMsg.setSource("source");

        // Configure PlcCallRecordReposittory.findByCallUuid(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallUuid("callId")).thenReturn(plcCallRecord);

        // Run the test
        callRecordServiceUnderTest.updateCallRecordOssUrl(workPhoneCallRecordOssUrlMsg);


    }

    /**
     * Test update call record oss url plc call record reposittory find by call uuid returns null.
     */
    @Test
    public void testUpdateCallRecordOssUrl_PlcCallRecordReposittoryFindByCallUuidReturnsNull() {
        // Setup
        final WorkPhoneCallRecordOssUrlMsg workPhoneCallRecordOssUrlMsg = new WorkPhoneCallRecordOssUrlMsg();
        workPhoneCallRecordOssUrlMsg.setCallId("callId");
        workPhoneCallRecordOssUrlMsg.setOssUrl("ossUrl");
        workPhoneCallRecordOssUrlMsg.setSource("source");

        when(mockPlcCallRecordReposittory.findByCallUuid("callId")).thenReturn(null);

        // Run the test
        callRecordServiceUnderTest.updateCallRecordOssUrl(workPhoneCallRecordOssUrlMsg);

    }

    /**
     * Test query call record for qi by call.
     */
    @Test
    public void testQueryCallRecordForQIByCall() {
        // Setup
        final PushQualityMsg expectedResult = PushQualityMsg.builder()
                .callId("callId")
                .source("telService")
                .ossUrl("ossUrl")
                .moreInformation(MoreInformation.builder()
                        .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .talkLength("talkLength")
                        .uid("uid")
                        .staffId("staffId")
                        .talkLengthSecond("talkLengthSecond")
                        .userId("userId")
                        .staffRealName("staffRealName")
                        .staffType("staffType")
                        .beginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .ani("phone")
                        .dnis("phone")
                        .build())
                .bucketName("lattebank-yixun-record-sit")
                .jobType("jobType")
                .callType("callType")
                .tenant("tenant")
                .build();

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockUserRepository.findUserNameByAgent("agentId",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn("staffId");

        // Run the test
        final PushQualityMsg result = callRecordServiceUnderTest.queryCallRecordForQIByCall("callId");

    }

    /**
     * Test query call record for qi by call plc call record reposittory returns null.
     */
    @Test
    public void testQueryCallRecordForQIByCall_PlcCallRecordReposittoryReturnsNull() {
        // Setup
        final PushQualityMsg expectedResult = PushQualityMsg.builder()
                .callId("callId")
                .source("telService")
                .ossUrl("ossUrl")
                .moreInformation(MoreInformation.builder()
                        .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .talkLength("talkLength")
                        .uid("uid")
                        .staffId("staffId")
                        .talkLengthSecond("talkLengthSecond")
                        .userId("userId")
                        .staffRealName("staffRealName")
                        .staffType("staffType")
                        .beginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .ani("phone")
                        .dnis("phone")
                        .build())
                .bucketName("lattebank-yixun-record-sit")
                .jobType("jobType")
                .callType("callType")
                .tenant("tenant")
                .build();
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(null);

        // Run the test
        final PushQualityMsg result = callRecordServiceUnderTest.queryCallRecordForQIByCall("callId");

    }

    /**
     * Test query call record for qi by call case info repository returns null.
     */
    @Test
    public void testQueryCallRecordForQIByCall_CaseInfoRepositoryReturnsNull() {
        // Setup
        final PushQualityMsg expectedResult = PushQualityMsg.builder()
                .callId("callId")
                .source("telService")
                .ossUrl("ossUrl")
                .moreInformation(MoreInformation.builder()
                        .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .talkLength("talkLength")
                        .uid("uid")
                        .staffId("staffId")
                        .talkLengthSecond("talkLengthSecond")
                        .userId("userId")
                        .staffRealName("staffRealName")
                        .staffType("staffType")
                        .beginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .ani("phone")
                        .dnis("phone")
                        .build())
                .bucketName("lattebank-yixun-record-sit")
                .jobType("jobType")
                .callType("callType")
                .tenant("tenant")
                .build();

        // Configure PlcCallRecordReposittory.findByCallId(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");
        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(plcCallRecord);

        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);
        when(mockUserRepository.findUserNameByAgent("agentId",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn("staffId");

        // Run the test
        final PushQualityMsg result = callRecordServiceUnderTest.queryCallRecordForQIByCall("callId");

    }

    /**
     * Test send mq by record file url call back.
     */
    @Test
    public void testSendMqByRecordFileUrlCallBack() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setUserName("staffId");
        user1.setRealName("staffRealName");
        user1.setEmployeeNumber("agentNo");
        user1.setUserUid("userId");
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockConfigs.getRecordingFinishResultEventCode()).thenReturn("recordingFinishResultEventCode");
        when(mockSwitchConfigs.getAresRecordMessageDuyanSwitch()).thenReturn(0);
        when(mockConfigs.getDuyanBucketName()).thenReturn("lattebank-yixun-record-sit");

        // Run the test
        callRecordServiceUnderTest.sendMqByRecordFileUrlCallBack(plcCallRecord, "telService");


    }

    /**
     * Test send mq by record file url call back user repository returns absent.
     */
    @Test(expected = NoSuchElementException.class)
    public void testSendMqByRecordFileUrlCallBack_UserRepositoryReturnsAbsent() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        when(mockUserRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        callRecordServiceUnderTest.sendMqByRecordFileUrlCallBack(plcCallRecord, "telService");
    }


    /**
     * Test send quality.
     */
    @Test
    public void testSendQuality() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        final User user = new User();
        user.setId(0L);
        user.setUserName("staffId");
        user.setRealName("staffRealName");
        user.setEmployeeNumber("agentNo");
        user.setUserUid("userId");

        final CaseInfo byCaseNumber = new CaseInfo();
        byCaseNumber.setId(0L);
        byCaseNumber.setCaseNumber("caseNumber");
        byCaseNumber.setUid("uid");
        byCaseNumber.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        byCaseNumber.setOverdueDays(0);

        when(mockConfigs.getRecordingFinishResultEventCode()).thenReturn("recordingFinishResultEventCode");

        // Run the test
        callRecordServiceUnderTest.sendQuality(plcCallRecord, "telService", user, byCaseNumber);


    }

    /**
     * Test bulid push quality msg.
     */
    @Test
    public void testBulidPushQualityMsg() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        final PushQualityMsg expectedResult = PushQualityMsg.builder()
                .callId("callId")
                .source("telService")
                .ossUrl("ossUrl")
                .moreInformation(MoreInformation.builder()
                        .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .talkLength("talkLength")
                        .uid("uid")
                        .staffId("staffId")
                        .talkLengthSecond("talkLengthSecond")
                        .userId("userId")
                        .staffRealName("staffRealName")
                        .staffType("staffType")
                        .beginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .ani("phone")
                        .dnis("phone")
                        .build())
                .bucketName("lattebank-yixun-record-sit")
                .jobType("jobType")
                .callType("callType")
                .tenant("tenant")
                .build();

        // Run the test
        final PushQualityMsg result = callRecordServiceUnderTest.bulidPushQualityMsg(plcCallRecord);

    }

    /**
     * Test bulid more information.
     */
    @Test
    public void testBulidMoreInformation() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        final CaseInfo byCaseNumber = new CaseInfo();
        byCaseNumber.setId(0L);
        byCaseNumber.setCaseNumber("caseNumber");
        byCaseNumber.setUid("uid");
        byCaseNumber.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        byCaseNumber.setOverdueDays(0);

        final MoreInformation expectedResult = MoreInformation.builder()
                .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .talkLength("talkLength")
                .uid("uid")
                .staffId("staffId")
                .talkLengthSecond("talkLengthSecond")
                .userId("userId")
                .staffRealName("staffRealName")
                .staffType("staffType")
                .beginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .ani("phone")
                .dnis("phone")
                .build();

        // Run the test
        final MoreInformation result = callRecordServiceUnderTest.bulidMoreInformation(plcCallRecord, byCaseNumber);

    }

    /**
     * Test send call record.
     */
    @Test
    public void testSendCallRecord() {
        // Setup
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("callId");
        plcCallRecord.setCallUuid("externalCallId");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("contName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("contactRelation");
        plcCallRecord.setAni("phone");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("phone");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setRingLength("ringDuration");
        plcCallRecord.setTalkLength("1");
        plcCallRecord.setRecordFileUrl("ossUrl");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("telService");

        final User user = new User();
        user.setId(0L);
        user.setUserName("staffId");
        user.setRealName("staffRealName");
        user.setEmployeeNumber("agentNo");
        user.setUserUid("userId");

        final CaseInfo byCaseNumber = new CaseInfo();
        byCaseNumber.setId(0L);
        byCaseNumber.setCaseNumber("caseNumber");
        byCaseNumber.setUid("uid");
        byCaseNumber.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        byCaseNumber.setOverdueDays(0);

        when(mockConfigs.getDuyanBucketName()).thenReturn("lattebank-yixun-record-sit");

        // Run the test
        callRecordServiceUnderTest.sendCallRecord(plcCallRecord, "telService", user, byCaseNumber);


    }

    /**
     * 测试 buildCustomerPhone 方法
     * 验证联系人Id透传和手机号选择逻辑：
     * 1. contId 为 null 时，contactId 不设置，使用默认手机号
     * 2. contId 存在但联系人号码为空时，contactId 正确设置，使用默认手机号
     * 3. contId 存在且联系人号码有效时，contactId 正确设置，使用联系人号码
     */
    @Test
    public void testBuildCustomerPhone() {
        // 测试场景 1: contId 为 null，contactId 不被设置，使用 defaultPhone 作为手机号
        MoreInformation more1 = new MoreInformation();
        callRecordServiceUnderTest.buildCustomerPhone("defaultPhone", null, more1);
        // 验证：联系人Id 未设置（为 null）
        assertEquals(null, more1.getContactId());
        // 验证：手机号使用默认值
        assertEquals("defaultPhone", more1.getPhone());

        // 测试场景 2: contId 存在但联系人 contValue 为空，contactId 透传成功，手机号回退到默认值
        MoreInformation more2 = new MoreInformation();
        PersonalContact personalContactWithEmptyContValue = new PersonalContact();
        personalContactWithEmptyContValue.setId(1L);
        personalContactWithEmptyContValue.setContValue(null);
        // Mock: 根据联系人Id 1L 查询到联系人但号码为空
        when(mockPersonalContactRepository.findById(1L)).thenReturn(Optional.of(personalContactWithEmptyContValue));
        callRecordServiceUnderTest.buildCustomerPhone("defaultPhone", 1L, more2);
        // 验证：联系人Id 正确设置为 1L
        assertEquals(Long.valueOf(1L), more2.getContactId());
        // 验证：联系人号码为空，回退使用默认手机号
        assertEquals("defaultPhone", more2.getPhone());

        // 测试场景 3: contId 存在且联系人 contValue 不为空，使用联系人的实际号码
        MoreInformation more3 = new MoreInformation();
        PersonalContact personalContactWithValidContValue = new PersonalContact();
        personalContactWithValidContValue.setId(2L);
        personalContactWithValidContValue.setContValue("13800138000");
        // Mock: 根据联系人Id 2L 查询到有效联系人
        when(mockPersonalContactRepository.findById(2L)).thenReturn(Optional.of(personalContactWithValidContValue));
        callRecordServiceUnderTest.buildCustomerPhone("defaultPhone", 2L, more3);
        // 验证：联系人Id 正确设置为 2L
        assertEquals(Long.valueOf(2L), more3.getContactId());
        // 验证：手机号使用联系人的实际号码
        assertEquals("13800138000", more3.getPhone());
    }

    /**
     * Test queryCallRecordForQIByCall includes phoneType field in MQ message
     * Verifies that SLFZ (lost contact repair) calls include phoneType="失联辅助" in the quality inspection message
     */
    @Test
    public void testQueryCallRecordForQIByCall_IncludesPhoneTypeField() {
        // Setup - Create a PlcCallRecord with SLFZ phoneType
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("slfz-call-id");
        plcCallRecord.setCallUuid("slfz-external-call-id");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("CASE-SLFZ-001");
        plcCallRecord.setContId(123L);
        plcCallRecord.setContName("contactName");
        plcCallRecord.setSocialRelations("relationShip");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("失联辅助");  // SLFZ marker
        plcCallRecord.setAni("15912345678");
        plcCallRecord.setDnis("15987654321");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("agentExt");
        plcCallRecord.setRingingResult("-1");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setTalkLength("60");
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhone("15912345678");

        when(mockPlcCallRecordReposittory.findByCallId("slfz-call-id")).thenReturn(plcCallRecord);

        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("CASE-SLFZ-001");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);
        when(mockCaseInfoRepository.findByCaseNumber("CASE-SLFZ-001")).thenReturn(caseInfo);

        when(mockUserRepository.findUserNameByAgent("agentId",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn("staffId");

        // Run the test
        final PushQualityMsg result = callRecordServiceUnderTest.queryCallRecordForQIByCall("slfz-call-id");

        // Verify phoneType is included in the MQ message
        assertEquals("失联辅助", result.getMoreInformation().getPhoneType());
    }

    /**
     * Test bulidMoreInformation includes phoneType field
     * Verifies that the MoreInformation object (used in derived_push_recording_v1_event message) includes phoneType
     */
    @Test
    public void testBuildMoreInformation_IncludesPhoneTypeField() {
        // Setup - Create a PlcCallRecord with SLFZ phoneType
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("call-id");
        plcCallRecord.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setAnswerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setTalkLength("60");
        plcCallRecord.setPhone("15912345678");
        plcCallRecord.setContId(123L);
        plcCallRecord.setPhoneType("失联辅助");  // SLFZ marker
        plcCallRecord.setAgentId("agentId");

        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setOverdueDays(0);

        when(mockUserRepository.findUserNameByAgent("agentId",
                plcCallRecord.getCreatedAt())).thenReturn("staffId");

        // Run the test
        final MoreInformation result = callRecordServiceUnderTest.bulidMoreInformation(plcCallRecord, caseInfo);

        // Verify phoneType is set in MoreInformation for MQ message
        assertEquals("失联辅助", result.getPhoneType());
    }
}
