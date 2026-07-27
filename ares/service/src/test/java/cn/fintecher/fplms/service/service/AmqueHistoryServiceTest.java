package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.common.req.CallAssistReq;
import cn.caijiajia.callassist.common.resp.CallAssistResp;
import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.caijiajia.callassist.common.vo.CallAssistVo;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.collectionbase.algorithm.model.AllocatedThreadContext;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.QueryPhoneNumberResp;
import cn.fintecher.fplms.common.model.response.QuerySocialRelationResp;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcCaseDaycall;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CallRecordResponse;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcCaseDaycallRepository;
import cn.fintecher.fplms.service.repository.PlcRedAlertRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AmqueHistoryServiceTest {

    @Mock
    private PlcRedAlertRepository mockPlcRedAlertRepository;
    @Mock
    private PlcCallRecordServer mockPlcCallRecordServer;
    @Mock
    private CallAssistService mockCallAssistService;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private CallAssistFeignClient mockCallAssistFeignClient;
    @Mock
    private CollectionFeignClient mockCollectionFeignClient;
    @Mock
    private PlcCallRecordReposittory mockPlcCallRecordReposittory;
    @Mock
    private CaseFollowupRecordRepository mockCaseFollowupRecordRepository;
    @Mock
    private PlcCaseDaycallRepository mockPlcCaseDaycallRepository;
    @Mock
    private ThreadPoolTaskExecutor mockThreadPoolTaskExecutor;
    @Mock
    private PhoneCircuitService mockPhoneCircuitService;
    @Mock
    private CaseFollowupRecordService mockCaseFollowupRecordService;
    @Mock
    private PlcRedAlertService mockPlcRedAlertService;
    @Mock
    private AllocatedThreadContext allocatedThreadContext;
    @Mock
    private Configs configs;
    @Mock
    private RedisService redisService;
    @Mock
    private ConstantConfigRepository constantConfigRepository;

    @InjectMocks
    private AmqueHistoryService amqueHistoryServiceUnderTest;

    @Test(expected = CjjClientException.class)
    public void testSaveCallRecordNumber() {
        // Setup
        final AddAmqCallRecordRequest addCallRecordReq = new AddAmqCallRecordRequest();
        addCallRecordReq.setCallId("bizSerial");
        addCallRecordReq.setCaseNumber("caseNumber");
        addCallRecordReq.setContId(0L);
        addCallRecordReq.setContName("name");
        addCallRecordReq.setContPhone("phone");
        addCallRecordReq.setSocialRelation("relationship");
        addCallRecordReq.setPhoneType("phoneType");
        addCallRecordReq.setCircuit(0);
        addCallRecordReq.setConnId("connId");
        addCallRecordReq.setCallType("callType");
        addCallRecordReq.setDnis("dnis");
        addCallRecordReq.setTelService("code");
        addCallRecordReq.setUid("uid");
        addCallRecordReq.setIsSelf("isSelf");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("agentExt")
                .build();
        final CallRecordResponse expectedResult = new CallRecordResponse();
        expectedResult.setCallId("callId");
        expectedResult.setContId(0L);
        expectedResult.setVirtualCode("virtualCode");
        expectedResult.setCallingNumber("callingNumber");

        // Configure CollectionFeignClient.queryPhoneNumber(...).
        final QueryPhoneNumberResp queryPhoneNumberResp = QueryPhoneNumberResp.builder()
                .phoneNumber("phone")
                .name("name")
                .relationship("relationship")
                .phoneType("phoneType")
                .build();
//        when(mockCollectionFeignClient.queryPhoneNumber(0L, "isSelf")).thenReturn(queryPhoneNumberResp);

        when(mockCallAssistService.graySwitch("operator")).thenReturn(false);
//        when(mockSwitchConfigs.getCaseAssistSwitch()).thenReturn(0);
//        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CollectionFeignClient.querySocialRelation(...).
        final QuerySocialRelationResp querySocialRelationResp = QuerySocialRelationResp.builder()
                .id(0L)
                .isSelf(false)
                .relationship("relationship")
                .name("name")
                .phoneType("phoneType")
                .build();
//        when(mockCollectionFeignClient.querySocialRelation("caseNumber", "phone")).thenReturn(querySocialRelationResp);

        // Configure CallAssistFeignClient.outBoundAssist(...).
        final CallAssistResp callAssistResp = new CallAssistResp();
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResp.setData(Arrays.asList(callAssistResultVo));
        final CallAssistReq callAssistReq = new CallAssistReq();
        final CallAssistVo callAssistVo = new CallAssistVo();
        callAssistVo.setBizSerial("bizSerial");
        callAssistVo.setUid("uid");
        callAssistVo.setPhone("phone");
        callAssistVo.setOperator("operator");
        callAssistReq.setData(Arrays.asList(callAssistVo));
//        when(mockCallAssistFeignClient.outBoundAssist(callAssistReq)).thenReturn(callAssistResp);

//        when(mockPlcCallRecordServer.numberVirtualCode("phone")).thenReturn("virtualCode");
//        when(mockSwitchConfigs.getCircuitSwitch()).thenReturn(0);

        // Configure PlcCallRecordServer.seeone(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("paramValue");
        final AddCallRecordRequest request = new AddCallRecordRequest();
        request.setCallId("bizSerial");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("name");
        request.setContPhone("phone");
        request.setSocialRelation("relationship");
        request.setPhoneType("phoneType");
        request.setCircuit(0);
        request.setConnId("connId");
        request.setCallType("callType");
        request.setDnis("dnis");
        request.setTelService("code");
//        when(mockPlcCallRecordServer.seeone(request)).thenReturn(constantConfig);

        // Configure PlcCallRecordServer.seetwo(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamStatus(0);
        constantConfig1.setParamValue("paramValue");
        final AddCallRecordRequest request1 = new AddCallRecordRequest();
        request1.setCallId("bizSerial");
        request1.setCaseNumber("caseNumber");
        request1.setContId(0L);
        request1.setContName("name");
        request1.setContPhone("phone");
        request1.setSocialRelation("relationship");
        request1.setPhoneType("phoneType");
        request1.setCircuit(0);
        request1.setConnId("connId");
        request1.setCallType("callType");
        request1.setDnis("dnis");
        request1.setTelService("code");
//        when(mockPlcCallRecordServer.seetwo(request1)).thenReturn(constantConfig1);

        // Run the test
        final CallRecordResponse result = amqueHistoryServiceUnderTest.saveCallRecordNumber(addCallRecordReq,
                userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testSaveCallRecordNumber_CallAssistServiceReturnsTrue() {
        // Setup
        final AddAmqCallRecordRequest addCallRecordReq = new AddAmqCallRecordRequest();
        addCallRecordReq.setCallId("bizSerial");
        addCallRecordReq.setCaseNumber("caseNumber");
        addCallRecordReq.setContId(0L);
        addCallRecordReq.setContName("name");
        addCallRecordReq.setContPhone("phone");
        addCallRecordReq.setSocialRelation("relationship");
        addCallRecordReq.setPhoneType("phoneType");
        addCallRecordReq.setCircuit(0);
        addCallRecordReq.setConnId("connId");
        addCallRecordReq.setCallType("callType");
        addCallRecordReq.setDnis("dnis");
        addCallRecordReq.setTelService("code");
        addCallRecordReq.setUid("uid");
        addCallRecordReq.setIsSelf("isSelf");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("agentExt")
                .build();
        final CallRecordResponse expectedResult = new CallRecordResponse();
        expectedResult.setCallId("callId");
        expectedResult.setContId(0L);
        expectedResult.setVirtualCode("virtualCode");
        expectedResult.setCallingNumber("callingNumber");

        // Configure CollectionFeignClient.queryPhoneNumber(...).
        final QueryPhoneNumberResp queryPhoneNumberResp = QueryPhoneNumberResp.builder()
                .phoneNumber("phone")
                .name("name")
                .relationship("relationship")
                .phoneType("phoneType")
                .build();
//        when(mockCollectionFeignClient.queryPhoneNumber(0L, "isSelf")).thenReturn(queryPhoneNumberResp);

        when(mockCallAssistService.graySwitch("operator")).thenReturn(true);
//        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CollectionFeignClient.querySocialRelation(...).
        final QuerySocialRelationResp querySocialRelationResp = QuerySocialRelationResp.builder()
                .id(0L)
                .isSelf(false)
                .relationship("relationship")
                .name("name")
                .phoneType("phoneType")
                .build();
//        when(mockCollectionFeignClient.querySocialRelation("caseNumber", "phone")).thenReturn(querySocialRelationResp);

        // Configure CallAssistFeignClient.outBoundAssist(...).
        final CallAssistResp callAssistResp = new CallAssistResp();
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResp.setData(Arrays.asList(callAssistResultVo));
        final CallAssistReq callAssistReq = new CallAssistReq();
        final CallAssistVo callAssistVo = new CallAssistVo();
        callAssistVo.setBizSerial("bizSerial");
        callAssistVo.setUid("uid");
        callAssistVo.setPhone("phone");
        callAssistVo.setOperator("operator");
        callAssistReq.setData(Arrays.asList(callAssistVo));
//        when(mockCallAssistFeignClient.outBoundAssist(callAssistReq)).thenReturn(callAssistResp);

//        when(mockPlcCallRecordServer.numberVirtualCode("phone")).thenReturn("virtualCode");
//        when(mockSwitchConfigs.getCircuitSwitch()).thenReturn(0);

        // Configure PlcCallRecordServer.seeone(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("paramValue");
        final AddCallRecordRequest request = new AddCallRecordRequest();
        request.setCallId("bizSerial");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("name");
        request.setContPhone("phone");
        request.setSocialRelation("relationship");
        request.setPhoneType("phoneType");
        request.setCircuit(0);
        request.setConnId("connId");
        request.setCallType("callType");
        request.setDnis("dnis");
        request.setTelService("code");
//        when(mockPlcCallRecordServer.seeone(request)).thenReturn(constantConfig);

        // Configure PlcCallRecordServer.seetwo(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamStatus(0);
        constantConfig1.setParamValue("paramValue");
        final AddCallRecordRequest request1 = new AddCallRecordRequest();
        request1.setCallId("bizSerial");
        request1.setCaseNumber("caseNumber");
        request1.setContId(0L);
        request1.setContName("name");
        request1.setContPhone("phone");
        request1.setSocialRelation("relationship");
        request1.setPhoneType("phoneType");
        request1.setCircuit(0);
        request1.setConnId("connId");
        request1.setCallType("callType");
        request1.setDnis("dnis");
        request1.setTelService("code");
//        when(mockPlcCallRecordServer.seetwo(request1)).thenReturn(constantConfig1);

        // Run the test
        final CallRecordResponse result = amqueHistoryServiceUnderTest.saveCallRecordNumber(addCallRecordReq,
                userModel);

    }

    @Test
    public void testCallOutFrequencyControl2() {
        // Setup
        final List<CallAssistBo> callAssistBos = Arrays.asList(CallAssistBo.builder()
                .bizSerial("bizSerial")
                .uid("uid")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundTime("outBoundTime")
                .outBoundScenes("outBoundScenes")
                .extendInfo(new HashMap<>())
                .phoneCircuitPrefix("phoneCircuitPrefix")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .bizScenes("bizScenes")
                .callingNumber("callingNumber")
                .build());
        final List<CallAssistBo> expectedResult = Arrays.asList(CallAssistBo.builder()
                .bizSerial("bizSerial")
                .uid("uid")
                .caseNumber("caseNumber")
                .phone("phone")
                .operator("operator")
                .outBoundTime("outBoundTime")
                .outBoundScenes("outBoundScenes")
                .extendInfo(new HashMap<>())
                .phoneCircuitPrefix("phoneCircuitPrefix")
                .isAllowCall(false)
                .refuseMsg("refuseMsg")
                .bizScenes("bizScenes")
                .callingNumber("callingNumber")
                .build());
        when(mockPlcRedAlertService.redAlertExists("phone")).thenReturn(false);

        // Configure CollectionFeignClient.querySocialRelation(...).
        final QuerySocialRelationResp querySocialRelationResp = QuerySocialRelationResp.builder()
                .id(0L)
                .isSelf(false)
                .relationship("relationship")
                .name("name")
                .phoneType("phoneType")
                .build();
        when(mockCollectionFeignClient.querySocialRelation("caseNumber", "phone")).thenReturn(querySocialRelationResp);

        // Configure CallAssistFeignClient.outBoundAssist(...).
        final CallAssistResp callAssistResp = new CallAssistResp();
        final CallAssistResultVo callAssistResultVo = new CallAssistResultVo();
        callAssistResultVo.setBizSerial("bizSerial");
        callAssistResultVo.setPhoneCircuitPrefix("phoneCircuitPrefix");
        callAssistResultVo.setIsAllowCall(false);
        callAssistResultVo.setRefuseCode("refuseCode");
        callAssistResp.setData(Arrays.asList(callAssistResultVo));
        final CallAssistReq callAssistReq = new CallAssistReq();
        final CallAssistVo callAssistVo = new CallAssistVo();
        callAssistVo.setBizSerial("bizSerial");
        callAssistVo.setUid("uid");
        callAssistVo.setPhone("phone");
        callAssistVo.setOperator("operator");
        callAssistReq.setData(Arrays.asList(callAssistVo));
        when(mockCallAssistFeignClient.outBoundAssist(any(CallAssistReq.class))).thenReturn(callAssistResp);

        // Run the test
        final List<CallAssistBo> result = amqueHistoryServiceUnderTest.callOutFrequencyControl(callAssistBos,
                "telService");

    }

    @Test
    public void testAddfollowup() {
        // Setup
        final AmqueHistoryAddfollowuprecord request = new AmqueHistoryAddfollowuprecord();
        request.setCallId("callId");
        request.setCaseNumber("caseNumber");
        request.setSocialRelation("relationship");
        request.setContName("name");
        request.setContPhone("phone");
        request.setPhoneCode("phoneCode");
        request.setFollowAmount(0.0);
        request.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setFollowContent("followContent");
        request.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setContId(0L);
        request.setCallType(0);
        request.setReminderContent("reminderContent");
        request.setInboundReasonId("inboundReasonId");
        request.setInboundReason("inboundReason");
        final FollowupAttributeDTO followupAttributeDTO = new FollowupAttributeDTO();
        request.setAttributeList(Arrays.asList(followupAttributeDTO));
        request.setIsSelf("isSelf");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("agentExt")
                .build();

        // Configure CollectionFeignClient.querySocialRelation(...).
        final QuerySocialRelationResp querySocialRelationResp = QuerySocialRelationResp.builder()
                .id(0L)
                .isSelf(false)
                .relationship("relationship")
                .name("name")
                .phoneType("phoneType")
                .build();
        when(mockCollectionFeignClient.querySocialRelation("caseNumber", "phone")).thenReturn(querySocialRelationResp);

        // Configure CollectionFeignClient.queryPhoneNumber(...).
        final QueryPhoneNumberResp queryPhoneNumberResp = QueryPhoneNumberResp.builder()
                .phoneNumber("phone")
                .name("name")
                .relationship("relationship")
                .phoneType("phoneType")
                .build();
//        when(mockCollectionFeignClient.queryPhoneNumber(0L, "isSelf")).thenReturn(queryPhoneNumberResp);

        // Configure PlcCallRecordReposittory.findFirstByDnisAndCaseNumberOrderByCreatedAtDesc(...).
        final PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("bizSerial");
        plcCallRecord.setConnId("connId");
        plcCallRecord.setCaseNumber("caseNumber");
        plcCallRecord.setContId(0L);
        plcCallRecord.setContName("name");
        plcCallRecord.setSocialRelations("relationship");
        plcCallRecord.setCallMode("0");
        plcCallRecord.setPhoneType("phoneType");
        plcCallRecord.setDnis("phone");
        plcCallRecord.setAgentId("agentId");
        plcCallRecord.setAgentExt("agentExt");
        plcCallRecord.setCallType("callType");
        plcCallRecord.setDeptId(0L);
        plcCallRecord.setDeptName("deptName");
        plcCallRecord.setOperatorId(0L);
        plcCallRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallRecord.setPhoneCircuitPrefix("phoneCircuitPrefix");
        plcCallRecord.setPhone("phone");
        plcCallRecord.setTelService("code");
//        when(mockPlcCallRecordReposittory.findFirstByDnisAndCaseNumberOrderByCreatedAtDesc("phone",
//                "caseNumber")).thenReturn(plcCallRecord);

        when(mockCaseFollowupRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure CaseFollowupRecordRepository.save(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(0L);
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setRelationShip("relationship");
        caseFollowupRecord.setContName("name");
        caseFollowupRecord.setTargetPhone("phone");
        caseFollowupRecord.setPhoneCode("phoneCode");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("followContent");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("realName");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        caseFollowupRecord.setReminderContent("reminderContent");
        caseFollowupRecord.setInboundReasonId("inboundReasonId");
        caseFollowupRecord.setInboundReason("inboundReason");
        final CaseFollowupRecord s = new CaseFollowupRecord();
        s.setId(0L);
        s.setCallId("callId");
        s.setCaseNumber("caseNumber");
        s.setRelationShip("relationship");
        s.setContName("name");
        s.setTargetPhone("phone");
        s.setPhoneCode("phoneCode");
        s.setFollowAmount(0.0);
        s.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setFollowContent("followContent");
        s.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCallType(0);
        s.setReminderContent("reminderContent");
        s.setInboundReasonId("inboundReasonId");
        s.setInboundReason("inboundReason");
        when(mockCaseFollowupRecordRepository.save(any(CaseFollowupRecord.class))).thenReturn(caseFollowupRecord);

        // Run the test
        amqueHistoryServiceUnderTest.addfollowup(request, userModel);


    }

    @Test
    public void testSaveCallRecord() {
        // Setup
        final AmqueHistoryAddCallRecordRequest request = new AmqueHistoryAddCallRecordRequest();
        request.setCallId("bizSerial");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("name");
        request.setContPhone("phone");
        request.setSocialRelation("relationship");
        request.setPhoneType("phoneType");
        request.setCircuit(0);
        request.setConnId("connId");
        request.setCallType("callType");
        request.setDnis("1343-13788889999");
        request.setTelService("code");
        request.setIsSelf("isSelf");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("agentExt")
                .build();
        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);

        // Configure CollectionFeignClient.querySocialRelation(...).
        final QuerySocialRelationResp querySocialRelationResp = QuerySocialRelationResp.builder()
                .id(0L)
                .isSelf(false)
                .relationship("relationship")
                .name("name")
                .phoneType("phoneType")
                .build();
        when(mockCollectionFeignClient.querySocialRelation("caseNumber", "phone")).thenReturn(querySocialRelationResp);

        // Configure CollectionFeignClient.queryPhoneNumber(...).
        final QueryPhoneNumberResp queryPhoneNumberResp = QueryPhoneNumberResp.builder()
                .phoneNumber("phone")
                .name("name")
                .relationship("relationship")
                .phoneType("phoneType")
                .build();
//        when(mockCollectionFeignClient.queryPhoneNumber(0L, "isSelf")).thenReturn(queryPhoneNumberResp);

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

//        when(mockPlcCallRecordServer.virtualCodeNumber("dnis")).thenReturn("1343-13788889999");
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        amqueHistoryServiceUnderTest.saveCallRecord(request, userModel);


    }

    @Test
    public void testSaveCallRecord_PlcCallRecordReposittoryExistsReturnsTrue() {
        // Setup
        final AmqueHistoryAddCallRecordRequest request = new AmqueHistoryAddCallRecordRequest();
        request.setCallId("bizSerial");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("name");
        request.setContPhone("phone");
        request.setSocialRelation("relationship");
        request.setPhoneType("phoneType");
        request.setCircuit(0);
        request.setConnId("connId");
        request.setCallType("callType");
        request.setDnis("1343-13788889999");
        request.setTelService("code");
        request.setIsSelf("isSelf");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("agentExt")
                .build();
        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        amqueHistoryServiceUnderTest.saveCallRecord(request, userModel);

    }

    @Test
    public void testSaveCallRecord_PlcCaseDaycallRepositoryFindAllReturnsNoItems() {
        // Setup
        final AmqueHistoryAddCallRecordRequest request = new AmqueHistoryAddCallRecordRequest();
        request.setCallId("bizSerial");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setContName("name");
        request.setContPhone("phone");
        request.setSocialRelation("relationship");
        request.setPhoneType("phoneType");
        request.setCircuit(0);
        request.setConnId("connId");
        request.setCallType("callType");
        request.setDnis("1234-13788889999");
        request.setTelService("code");
        request.setIsSelf("isSelf");

        final UserModel userModel = UserModel.builder()
                .userName("operator")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .agentId("agentId")
                .agentExt("agentExt")
                .build();
        when(mockPlcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);

        // Configure CollectionFeignClient.querySocialRelation(...).
        final QuerySocialRelationResp querySocialRelationResp = QuerySocialRelationResp.builder()
                .id(0L)
                .isSelf(false)
                .relationship("relationship")
                .name("name")
                .phoneType("phoneType")
                .build();
        when(mockCollectionFeignClient.querySocialRelation("caseNumber", "phone")).thenReturn(querySocialRelationResp);

        when(mockPlcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());
        when(mockPlcCallRecordServer.virtualCodeNumber(anyString())).thenReturn("1234-13788889999");
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        amqueHistoryServiceUnderTest.saveCallRecord(request, userModel);


    }

    /**
     * REQ-34649 增量覆盖：dh_line_callanswer_rate_off / _rt 透传分支
     * 直接通过反射调 private setExtendInfo，让 redisService 返回真实 JSON 触发 parseOrEmptyList parseArray 成功路径。
     */
    @Test
    public void testSetExtendInfo_DhConnectRateTransmissionParsesJson() {
        when(mockPlcRedAlertService.redAlertExists("13800138000")).thenReturn(false);

        final QuerySocialRelationResp socialResp = QuerySocialRelationResp.builder()
                .id(1L)
                .isSelf(true)
                .relationship("SELF")
                .name("name")
                .phoneType("MOBILE")
                .build();
        when(mockCollectionFeignClient.querySocialRelation("case-test", "13800138000")).thenReturn(socialResp);

        when(configs.getDhRateWindowMinutes()).thenReturn(60);

        // REQ-34649：redis 返回真实 JSON，触发 parseOrEmptyList parseArray 成功分支
        String dhJson = "[{\"line_name\":\"1234\",\"line_jtl_value\":0.6667,\"supplier\":\"12333334444\"}]";
        when(redisService.getObjectByKey(anyString())).thenReturn(dhJson);

        CallAssistBo bo = CallAssistBo.builder()
                .uid("uid")
                .caseNumber("case-test")
                .phone("13800138000")
                .operator("operator")
                .outBoundScenes("DIAL_ONE")
                .bizScenes("TEL")
                .build();

        ReflectionTestUtils.invokeMethod(amqueHistoryServiceUnderTest, "setExtendInfo",
                Collections.singletonList(bo), "AOCHUANG");

        assertNotNull(bo.getExtendInfo());
        assertNotNull(bo.getExtendInfo().get("dh_line_callanswer_rate_off"));
        assertNotNull(bo.getExtendInfo().get("dh_line_callanswer_rate_rt"));
    }
}
