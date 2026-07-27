package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.req.lostcontactrepair.QueryVirtualNumberReq;
import cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair.QueryVirtualNumberResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.LockEndDate;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.constant.ConstantParamCode;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.request.AddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.AiCallRecordReq;
import cn.fintecher.fplms.service.model.request.ModifyCallRecordRequest;
import cn.fintecher.fplms.service.model.response.CallRecordResponse;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@PrepareForTest({HttpUtil.class})
@RunWith(PowerMockRunner.class)
public class PlcCallRecordServerStaticTest {

    @Mock
    private PlcAICallRecordRepository plcAICallRecordRepository;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    private CallAssistService callAssistService;
    @Mock
    private InfoconverterFeignClient infoconverterFeignClient;
    @Mock
    private ConstantConfigRepository constantConfigRepository;
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    private PlcCaseDaycallRepository plcCaseDaycallRepository;
    @Mock
    private PlcLostContactDetailRepository plcLostContactDetailRepository;
    @Mock
    private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;
    @Mock
    private ConstantConfigService constantConfigService;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    private Configs configs;
    @Mock
    private PersonalContactRepository personalContactRepository;
    @Mock
    private RuleCodeRepository ruleCodeRepository;
    @Mock
    private UserRepository userRepository;

    @Mock
    private AllotCaseService allotCaseService;

    @Mock
    private ManualAllotForMajorService manualAllotForMajorService;
    @Mock
    private PlcCallNoAnswerRecordRepository plcCallNoAnswerRecordRepository;

    @Mock
    private CreditcoreFeignClient creditcoreFeignClient;
    @Mock
    private CallRecordService callRecordService;
    @Mock
    private PlcMultiCallStatusRepository plcMultiCallStatusRepository;
    @Mock
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Mock
    private  ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock
    private   PhoneCircuitService phoneCircuitService;
    @Mock
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Mock
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Mock
    private CaseFollowupRecordService caseFollowupRecordService;
    @InjectMocks
    private PlcCallRecordServer plcCallRecordServer;
    @Mock
    private MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Mock
    private PlcRedAlertService plcRedAlertService;

    @Mock
    private MonthAllotRecordService monthAllotRecordService;
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Test
    public void testsaveAiCallRecord(){
        AiCallRecordReq aiCallRecordReq=new AiCallRecordReq();
        UserModel userModel = new UserModel();
        userModel.setUserName("123");
        PowerMockito.mockStatic(HttpUtil.class);

        PowerMockito.when(HttpUtil.doGet(anyString())).thenReturn("13788889999");

        plcCallRecordServer.saveAiCallRecord(aiCallRecordReq,userModel);

    }

    @Test
    public void testsaveCallRecordNumber(){
        AddCallRecordRequest addCallRecordReq=new AddCallRecordRequest();
        addCallRecordReq.setContId(0l);
        addCallRecordReq.setContPhone("13788889999");
        addCallRecordReq.setTelService(CallServiceType.GENESYS.getCode());
        addCallRecordReq.setParamCode("123");
        UserModel userModel=new UserModel();
        userModel.setUserName("123");

        when(switchConfigs.getAresCallRedSwitch()).thenReturn(1);

        when(switchConfigs.getCaseAssistSwitch()).thenReturn(1);

        when(callAssistService.graySwitch(anyString())).thenReturn(true);
        CallAssistBo callAssistBo = new CallAssistBo();
        callAssistBo.setIsAllowCall(true);

        List<CallAssistBo> callAssistBos = Arrays.asList(callAssistBo);

        when(callAssistService.callOutFrequencyControl(any(),anyString())).thenReturn(callAssistBos);

        when(switchConfigs.getCircuitSwitch()).thenReturn(0);

        when(infoconverterFeignClient.generateFakeMobile(any())).thenReturn("13788889999");
        ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setParamValue("123");
        Optional<ConstantConfig> one = Optional.of(constantConfig);
        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(one);


        plcCallRecordServer.saveCallRecordNumber(addCallRecordReq,userModel);
    }

    @Test
    public void testsaveCallRecordNumberLostContactRepair(){
        AddCallRecordRequest addCallRecordReq = new AddCallRecordRequest();
        addCallRecordReq.setContId(20296612993L);
        addCallRecordReq.setBizScenes(BizScenesEnum.SLFZ.name());
        addCallRecordReq.setCaseNumber("013162489437");
        addCallRecordReq.setTelService(CallServiceType.HECC.getCode());
        addCallRecordReq.setParamCode("123");
        addCallRecordReq.setContPhone("test_id");
        UserModel userModel = new UserModel();
        userModel.setUserName("123");
        userModel.setSelectTenantCode("shuhe");

        CallAssistBo callAssistBo = new CallAssistBo();
        callAssistBo.setIsAllowCall(true);
        callAssistBo.setCallingNumber("076987692616");
        callAssistBo.setBusinessCode("02180484695");
        callAssistBo.setPhoneCircuitPrefix("8100");
        when(callAssistService.callOutFrequencyControl(any(), anyString())).thenReturn(Collections.singletonList(callAssistBo));

        QueryVirtualNumberResp virtualNumberResp = PowerMockito.mock(QueryVirtualNumberResp.class);
        when(virtualNumberResp.isSuccess()).thenReturn(true);
        when(virtualNumberResp.getVirtualNo()).thenReturn("99549871545");
        when(collectionChannelFeignClient.queryVirtualNumber(any())).thenReturn(virtualNumberResp);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

        CallRecordResponse response = plcCallRecordServer.saveCallRecordNumber(addCallRecordReq, userModel);
        ArgumentCaptor<QueryVirtualNumberReq> queryReqCaptor = ArgumentCaptor.forClass(QueryVirtualNumberReq.class);

        Assert.assertEquals("8100-99549871545", response.getVirtualCode());
        Assert.assertEquals("99076987692616", response.getCallingNumber());
        Assert.assertEquals("NO", response.getIsNeedSendFlashLetter());
        verify(collectionChannelFeignClient).queryVirtualNumber(queryReqCaptor.capture());
        Assert.assertEquals("076987692616", queryReqCaptor.getValue().getShowNumber());
        verify(valueOperations).set("ares:slfz:virtual:code:mapping:8100-99549871545", "test_id", 2L, TimeUnit.HOURS);
        verify(valueOperations).set("ares:slfz:virtual:no:mapping:99549871545", "test_id", 2L, TimeUnit.HOURS);
    }

    @Test(expected = CjjClientException.class)
    public void testsaveCallRecordNumberLostContactRepairWithoutDetail(){
        AddCallRecordRequest addCallRecordReq = new AddCallRecordRequest();
        addCallRecordReq.setContId(20296612993L);
        addCallRecordReq.setBizScenes(BizScenesEnum.SLFZ.name());
        addCallRecordReq.setCaseNumber("013162489437");
        addCallRecordReq.setTelService(CallServiceType.HECC.getCode());
        addCallRecordReq.setParamCode("123");

        UserModel userModel = new UserModel();
        userModel.setUserName("123");
        userModel.setSelectTenantCode("shuhe");

        PersonalContact personalContact = new PersonalContact();
        personalContact.setContValue("15909778146");
        when(personalContactRepository.findById(addCallRecordReq.getContId())).thenReturn(Optional.of(personalContact));

        CallAssistBo callAssistBo = new CallAssistBo();
        callAssistBo.setIsAllowCall(true);
        callAssistBo.setCallingNumber("22");
        callAssistBo.setBusinessCode("02180484695");
        when(callAssistService.callOutFrequencyControl(any(), anyString())).thenReturn(Collections.singletonList(callAssistBo));
        when(plcLostContactDetailRepository.findValidByCaseNumberAndContactId(addCallRecordReq.getCaseNumber(), addCallRecordReq.getContId()))
                .thenReturn(Collections.emptyList());

        plcCallRecordServer.saveCallRecordNumber(addCallRecordReq, userModel);
    }

    @Test
    public void testcallOutFrequencyControlV1(){
        AddCallRecordRequest request=new AddCallRecordRequest();
        request.setCircuit(1);
        request.setCaseNumber("123");
        request.setParamCode("123");
        request.setSocialRelation("本人");

        CallRecordResponse callRecordResp =new CallRecordResponse();
        String phone="13788889999";

        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setRuleCode("123");

        Optional<CaseInfoRecord> one = Optional.of(caseInfoRecord);

        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(one);

        ConstantConfig config = new ConstantConfig();
        config.setParamCode("123");
        config.setParamValue("123");

        when(infoconverterFeignClient.generateFakeMobile(any())).thenReturn("13788889999");

        Optional<ConstantConfig> config1 = Optional.of(config);

        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(config1);
        PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setTodayDial(1l);
        Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);

        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(plcCaseDaycalls);
        CaseInfo caseInfo = new CaseInfo();
        Optional<CaseInfo> caseInfoOpt = Optional.of(caseInfo);
        when(caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(request.getCaseNumber()))).thenReturn(caseInfoOpt);
        CallAssistBo callAssistBo = new CallAssistBo();
        callAssistBo.setPhone(phone);
        callAssistBo.setCaseNumber("123");

        when(caseInfoRepository.findByCaseNumber(callAssistBo.getCaseNumber())).thenReturn(caseInfo);
        plcCallRecordServer.callOutFrequencyControlV1(callAssistBo);
    }

    @Test
    public void testsaveCallRecord(){
        AddCallRecordRequest request=new AddCallRecordRequest();
        request.setConnId("123");
        request.setCallType("2");
        request.setCaseNumber("123");
        request.setContPhone("123");
        UserModel userModel = new UserModel();
        userModel.setUserId(1l);
        when(plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.connId.eq(request.getConnId()))).thenReturn(false);

        when(configs.getCallTypeSwitch()).thenReturn(Arrays.asList("6"));

        when(plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(anyString()))).thenReturn(false);
        PowerMockito.mockStatic(HttpUtil.class);

        PowerMockito.when(HttpUtil.doGet(anyString())).thenReturn("13788889999");
        PersonalContact personalContact = new PersonalContact();

        Optional<PersonalContact> byId = Optional.of(personalContact);
        when(personalContactRepository.findById(request.getContId())).thenReturn(byId);
        PlcAICallRecord plcAICallRecord = new PlcAICallRecord();
        plcAICallRecord.setCaseNumber("123");
        Optional<PlcAICallRecord> optional = Optional.of(plcAICallRecord);

        when(plcAICallRecordRepository.selectByConnId(anyString())).thenReturn(optional);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setRuleCode("123");
        caseInfo.setOverdueDays(1);
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);


        RuleCode ruleCode = new RuleCode();
        ruleCode.setLockEndDate(LockEndDate.OVERDUE_DAYS);
        ruleCode.setExpireDay(1);
        when(ruleCodeRepository.findFirstByRuleCode(caseInfo.getRuleCode())).thenReturn(ruleCode);
        User user = new User();

        List<User> users = Arrays.asList(user);

        when(userRepository.findByIdIn(Collections.singletonList(userModel.getUserId()))).thenReturn(users);

        HandleResponse handleResponse = new HandleResponse();

        List<HandleResponse> handleResponses = Arrays.asList(handleResponse);
        when(allotCaseService.handleResponses(any())).thenReturn(handleResponses);

        doNothing().when(manualAllotForMajorService).manualAllotNumberAverageForMajor(any(),any(), any(), any(), any());
        plcCallRecordServer.saveCallRecord(request,userModel);
    }

    @Test
    public void testsaveCallRecordLostContactRepair(){
        AddCallRecordRequest request = new AddCallRecordRequest();
        request.setBizScenes(BizScenesEnum.SLFZ.name());
        request.setCallId("call-id");
        request.setCaseNumber("013162489437");
        request.setContId(20296612993L);
        request.setContPhone("8100-99549871545");
        request.setContName("失联联系人");
        request.setSocialRelation("朋友");
        request.setTelService(CallServiceType.HECC.getCode());
        request.setConnId("conn-id");

        UserModel userModel = new UserModel();
        userModel.setAgentId("600038");
        userModel.setAgentExt("600038");
        userModel.setUserId(1L);
        userModel.setDeptId(2L);
        userModel.setDeptName("dept");

        when(plcCallRecordReposittory.exists(any(Predicate.class))).thenReturn(false);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        PlcLostContactDetail lostContactDetail = new PlcLostContactDetail();
        lostContactDetail.setId(1L);
        when(plcLostContactDetailRepository.findValidByCaseNumberAndContactId(request.getCaseNumber(), request.getContId()))
                .thenReturn(Collections.singletonList(lostContactDetail));

        PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
        virtualId.setDetailId(1L);
        virtualId.setVirtualId("test_id");
        when(plcLostContactVirtualIdRepository.findByDetailId(1L)).thenReturn(Optional.of(virtualId));

        plcCallRecordServer.saveCallRecord(request, userModel);

        ArgumentCaptor<PlcCallRecord> callRecordCaptor = ArgumentCaptor.forClass(PlcCallRecord.class);
        verify(plcCallRecordReposittory).save(callRecordCaptor.capture());
        PlcCallRecord savedRecord = callRecordCaptor.getValue();
        Assert.assertEquals(Long.valueOf(-1L), savedRecord.getContId());
        Assert.assertEquals("失联联系人", savedRecord.getContName());
        Assert.assertEquals("朋友", savedRecord.getSocialRelations());
        Assert.assertEquals("失联辅助", savedRecord.getPhoneType());
        Assert.assertEquals("test_id", savedRecord.getPhone());
        Assert.assertEquals("test_id", savedRecord.getDnis());

        ArgumentCaptor<PlcCaseDaycall> daycallCaptor = ArgumentCaptor.forClass(PlcCaseDaycall.class);
        verify(plcCaseDaycallRepository).save(daycallCaptor.capture());
        Assert.assertEquals("013162489437", daycallCaptor.getValue().getCaseNumber());
        Assert.assertEquals("test_id", daycallCaptor.getValue().getPhone());
        Assert.assertEquals(1L, daycallCaptor.getValue().getTodayDial());

        verify(caseFollowupRecordService).wzjFollowup(any(PlcCallRecord.class));
        verify(plcLostContactVirtualIdRepository).save(any(PlcLostContactVirtualId.class));
    }

    @Test
    public void testcallinfoLostContactRepairUpdatesAnswerTime(){
        ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCallId("call-id");
        request.setConnId("conn-id");
        request.setCallUUID("call-uuid");
        request.setCaseNumber("013162489437");
        request.setCallType("3");
        request.setAni("600038");
        request.setDnis("810099549871545");
        request.setCallResult("0");
        request.setCallDialTime(new Date());
        request.setCallAnswerTime(new Date());
        request.setCallEndTime(new Date());

        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("call-id");
        plcCallRecord.setCaseNumber("013162489437");
        plcCallRecord.setContId(20296612993L);
        plcCallRecord.setPhoneType("失联辅助");
        when(plcCallRecordReposittory.findByConnId("conn-id")).thenReturn(plcCallRecord);

        PlcLostContactDetail lostContactDetail = new PlcLostContactDetail();
        lostContactDetail.setId(1L);
        when(plcLostContactDetailRepository.findValidByCaseNumberAndContactId(plcCallRecord.getCaseNumber(), plcCallRecord.getContId()))
                .thenReturn(Collections.singletonList(lostContactDetail));

        PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
        when(plcLostContactVirtualIdRepository.findByDetailId(1L)).thenReturn(Optional.of(virtualId));
        when(personalContactRepository.findById(0L)).thenReturn(Optional.empty());

        plcCallRecordServer.callinfo(request);

        verify(plcCallRecordReposittory).save(plcCallRecord);
        verify(plcLostContactVirtualIdRepository).save(virtualId);
        Assert.assertEquals(request.getCallAnswerTime(), virtualId.getLatelyAnswerTime());
        Assert.assertEquals("8100", plcCallRecord.getPhoneCircuitPrefix());
        Assert.assertEquals("99549871545", plcCallRecord.getPhone());
    }


    @Test
    public void testsaveCallRecordCallType3(){
        AddCallRecordRequest request=new AddCallRecordRequest();
        request.setConnId("123");
        request.setCallType("3");
        request.setCaseNumber("123");
        request.setContPhone("123");
        request.setCallId("123");
        request.setInboundCallId("123");
        request.setContId(0l);
        UserModel userModel = new UserModel();
        userModel.setUserId(1l);
        when(plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.connId.eq(request.getConnId()))).thenReturn(false);

        when(configs.getCallTypeSwitch()).thenReturn(Arrays.asList("6"));

        when(plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(anyString()))).thenReturn(false);
        PowerMockito.mockStatic(HttpUtil.class);

        PowerMockito.when(HttpUtil.doGet(anyString())).thenReturn("13788889999");
        PersonalContact personalContact = new PersonalContact();

        Optional<PersonalContact> byId = Optional.of(personalContact);
        when(personalContactRepository.findById(request.getContId())).thenReturn(byId);
        PlcAICallRecord plcAICallRecord = new PlcAICallRecord();
        plcAICallRecord.setCaseNumber("123");
        Optional<PlcAICallRecord> optional = Optional.of(plcAICallRecord);

        when(plcAICallRecordRepository.selectByConnId(anyString())).thenReturn(optional);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setRuleCode("123");
        caseInfo.setOverdueDays(1);
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);


        RuleCode ruleCode = new RuleCode();
        ruleCode.setLockEndDate(LockEndDate.OVERDUE_DAYS);
        ruleCode.setExpireDay(1);
        when(ruleCodeRepository.findFirstByRuleCode(caseInfo.getRuleCode())).thenReturn(ruleCode);
        User user = new User();

        List<User> users = Arrays.asList(user);

        when(userRepository.findByIdIn(Collections.singletonList(userModel.getUserId()))).thenReturn(users);

        HandleResponse handleResponse = new HandleResponse();

        List<HandleResponse> handleResponses = Arrays.asList(handleResponse);
        when(allotCaseService.handleResponses(any())).thenReturn(handleResponses);

        doNothing().when(manualAllotForMajorService).manualAllotNumberAverageForMajor(any(),any(), any(), any(), any());

        PlcCallNoAnswerRecord plcCallNoAnswerRecord = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord.setRecallStatus((byte)0);
        Optional<PlcCallNoAnswerRecord> noAnswerRecordOptional = Optional.of(plcCallNoAnswerRecord);

        when(plcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(request.getInboundCallId())).thenReturn(noAnswerRecordOptional);

        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setAni("123");
        plcCallRecord.setDnis("123");
        when(plcCallRecordReposittory.findByCallId(request.getInboundCallId())).thenReturn(plcCallRecord);


        PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setTodayDial(1l);
        Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);

        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(plcCaseDaycalls);



        plcCallRecordServer.saveCallRecord(request,userModel);
    }


    @Test
    public void testsaveCallRecordCallType3ContId(){
        AddCallRecordRequest request=new AddCallRecordRequest();
        request.setConnId("123");
        request.setCallType("3");
        request.setCaseNumber("123");
        request.setContPhone("123");
        request.setCallId("123");
        request.setInboundCallId("123");
        request.setContId(1l);
        UserModel userModel = new UserModel();
        userModel.setUserId(1l);
        when(plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.connId.eq(request.getConnId()))).thenReturn(false);

        when(configs.getCallTypeSwitch()).thenReturn(Arrays.asList("6"));

        when(plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.callId.eq(anyString()))).thenReturn(false);
        PowerMockito.mockStatic(HttpUtil.class);

        PowerMockito.when(HttpUtil.doGet(anyString())).thenReturn("13788889999");
        PersonalContact personalContact = new PersonalContact();
        personalContact.setContValue("123");
        personalContact.setCaseNumber("123");
        Optional<PersonalContact> byId = Optional.of(personalContact);
        when(personalContactRepository.findById(request.getContId())).thenReturn(byId);
        PlcAICallRecord plcAICallRecord = new PlcAICallRecord();
        plcAICallRecord.setCaseNumber("123");
        Optional<PlcAICallRecord> optional = Optional.of(plcAICallRecord);

        when(plcAICallRecordRepository.selectByConnId(anyString())).thenReturn(optional);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setRuleCode("123");
        caseInfo.setOverdueDays(1);
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);


        RuleCode ruleCode = new RuleCode();
        ruleCode.setLockEndDate(LockEndDate.OVERDUE_DAYS);
        ruleCode.setExpireDay(1);
        when(ruleCodeRepository.findFirstByRuleCode(caseInfo.getRuleCode())).thenReturn(ruleCode);
        User user = new User();

        List<User> users = Arrays.asList(user);

        when(userRepository.findByIdIn(Collections.singletonList(userModel.getUserId()))).thenReturn(users);

        HandleResponse handleResponse = new HandleResponse();

        List<HandleResponse> handleResponses = Arrays.asList(handleResponse);
        when(allotCaseService.handleResponses(any())).thenReturn(handleResponses);

        doNothing().when(manualAllotForMajorService).manualAllotNumberAverageForMajor(any(),any(), any(), any(), any());

        PlcCallNoAnswerRecord plcCallNoAnswerRecord = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord.setRecallStatus((byte)0);
        Optional<PlcCallNoAnswerRecord> noAnswerRecordOptional = Optional.of(plcCallNoAnswerRecord);

        when(plcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(request.getInboundCallId())).thenReturn(noAnswerRecordOptional);

        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setAni("123");
        plcCallRecord.setDnis("123");
        when(plcCallRecordReposittory.findByCallId(request.getInboundCallId())).thenReturn(plcCallRecord);


        PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setTodayDial(1l);
        Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList();

        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(plcCaseDaycalls);





        plcCallRecordServer.saveCallRecord(request,userModel);
    }


    @Test
    public void testdataCollect(){
        String phone="123";
        String callId="123";
        when(constantConfigRepository.findByParamCode(ConstantParamCode.numberLabelSwitch)).thenReturn(Constant.ONE);

        when(configs.getCreditToken()).thenReturn("123");
        when(configs.getCreditCacheDay()).thenReturn(1);

        CreditDataCollectResp creditDataCollectResp = new CreditDataCollectResp();
        creditDataCollectResp.setCollectStatus(CreditCollectStatusEnum.FAIL);
        when(creditcoreFeignClient.dataCollect(any())).thenReturn(creditDataCollectResp);

        plcCallRecordServer.dataCollect(phone,callId);
    }

    @Test
    public void testcallinfo(){
        ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCaseNumber("123");
        request.setDnis("13788889999");
        request.setCallDuration("12");
        Map<String,Object> userData = new HashMap<>();
        userData.put("batchRequestId","123");
        userData.put("callId","123");
        request.setUserData(JSON.toJSONString(userData));

        request.setConnId("123");
        request.setCallId("123");
        request.setCallType("3");
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setConnId("123");
        when(plcCallRecordReposittory.findByConnId(request.getConnId())).thenReturn(null);

        when(plcCallRecordReposittory.findByCallId(request.getCallId())).thenReturn(plcCallRecord);

        doNothing().when(callRecordService).completionCallRecord2(any());

        PlcMultiCallStatus plcMultiCallStatus = new PlcMultiCallStatus();

        when(plcMultiCallStatusRepository.findByCampaignIdAndCaseNumberAndContValue(anyString(), anyString(), anyString())).thenReturn(plcMultiCallStatus);

        when(configs.getCallTypeSwitch()).thenReturn(Arrays.asList("6"));

        PersonalContact personalContact = new PersonalContact();
        personalContact.setContValue("123");
        personalContact.setCaseNumber("123");
        Optional<PersonalContact> byId = Optional.of(personalContact);
        when(personalContactRepository.findById(request.getContId())).thenReturn(byId);
        Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList();
        when(plcCaseDaycallRepository.findAll(any(Predicate.class),any(Sort.class))).thenReturn(plcCaseDaycalls);

        Optional<PlcCallRecord> plcCallRecord1 = Optional.of(plcCallRecord);
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(plcCallRecord1);
        plcCallRecordServer.callinfo(request);


    }

    @Test
    public void testcallinfoNull(){
        ModifyCallRecordRequest request = new ModifyCallRecordRequest();
        request.setCaseNumber("123");
        request.setDnis("13788889999");
        request.setCallDuration("12");
        Map<String,Object> userData = new HashMap<>();
        userData.put("batchRequestId","123");
        userData.put("callId","123");
        request.setUserData(JSON.toJSONString(userData));

        request.setConnId("123");
        request.setCallId("123");
        request.setCallType("3");
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setConnId("123");
        when(plcCallRecordReposittory.findByConnId(request.getConnId())).thenReturn(null);

        when(plcCallRecordReposittory.findByCallId(request.getCallId())).thenReturn(null);

        doNothing().when(callRecordService).completionCallRecord2(any());

        PlcMultiCallStatus plcMultiCallStatus = new PlcMultiCallStatus();

        when(plcMultiCallStatusRepository.findByCampaignIdAndCaseNumberAndContValue(anyString(), anyString(), anyString())).thenReturn(plcMultiCallStatus);

        when(configs.getCallTypeSwitch()).thenReturn(Arrays.asList("6"));

        PersonalContact personalContact = new PersonalContact();
        personalContact.setContValue("123");
        personalContact.setCaseNumber("123");
        Optional<PersonalContact> byId = Optional.of(personalContact);
        when(personalContactRepository.findById(request.getContId())).thenReturn(byId);
        Iterable<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList();
        when(plcCaseDaycallRepository.findAll(any(Predicate.class),any(Sort.class))).thenReturn(plcCaseDaycalls);

        Optional<PlcCallRecord> plcCallRecord1 = Optional.of(plcCallRecord);
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(plcCallRecord1);


        when(configs.getAresPredictCallInfoConfig()).thenReturn("open");
        when(configs.getAresPredictCallInfoAgent()).thenReturn("1234,123");
        when(personalContactRepository.getOne(any())).thenReturn(personalContact);
        PlcUserAgentRecord plcUserAgentRecord = new PlcUserAgentRecord();

        when(plcUserAgentRecordRepository.findByAgentExt(any())).thenReturn(plcUserAgentRecord);

        User user = new User();
        Optional<User> userOptional = Optional.of(user);

        when(userRepository.findById(anyLong())).thenReturn(userOptional);


        plcCallRecordServer.callinfo(request);


    }
}
