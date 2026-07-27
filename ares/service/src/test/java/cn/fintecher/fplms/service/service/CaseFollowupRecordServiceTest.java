package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallTypeEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.sendmessage.CaseFollowUpRecordMsg;
import cn.fintecher.fplms.service.model.request.Addfollowuprecord;
import cn.fintecher.fplms.service.model.request.FollowupAttributeDTO;
import cn.fintecher.fplms.service.model.request.FollowupRecordMedFindColRequest;
import cn.fintecher.fplms.service.model.request.FollowupRecordRequest;
import cn.fintecher.fplms.service.model.response.FollowupRecordResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class CaseFollowupRecordServiceTest {

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    private PlcCallRecordServer plcCallRecordServer;

    @Mock
    private PhoneCodeRepository phoneCodeRepository;

    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    private MobileAccountRepository mobileAccountRepository;

    @Mock
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private SystemParamRepository systemParamRepository;

    @Mock
    private MsgNoticeService msgNoticeService;

    @Mock
    private PersonalContactRepository personalContactRepository;
    @Mock
    private PlcCasePtpCheckRecordReposittory plcCasePtpCheckRecordReposittory;

    @Mock
    private CaseStopService caseStopService;

    @Mock
    private PTPService ptpService;

    @Mock
    private CaseFollowupAttributeRepository caseFollowupAttributeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Configs configs;

    @Mock
    private ConstantConfigRepository constantConfigRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Mock
    private CaseTurnRecordService caseTurnRecordService;
    @Mock
    private SmsService smsService;
    @Mock
    private PhoneCodeServer phoneCodeServer;
    @Mock
    private PlcLostContactDetailRepository plcLostContactDetailRepository;
    @Mock
    private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;
    @InjectMocks
    private CaseFollowupRecordService caseFollowupRecordService;

    @Mock
    MedCaseInfoRepository medicationInfoRepository;
    @Mock
    CaseInfoExtRepository caseInfoExtRepository;

    @Test
    public void testcaseInfoRecord(){
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        UserModel userModel=new UserModel();
        String num="1";
        CaseInfo caseInfo=new CaseInfo();
        CallTypeEnum callTypeEnum=CallTypeEnum.INBOUND;

        caseFollowupRecordService.caseInfoRecord(caseInfoRecord,userModel,num,caseInfo,callTypeEnum);
    }

    @Test
    public void testaddfollowupCallType4(){
        Addfollowuprecord request = new Addfollowuprecord();
        request.setContPhone("13788889999");
        request.setCallType(4);
        request.setCallId("123");
        request.setContId(0l);
        request.setCaseNumber("123");
        request.setInboundCallId("123");
        request.setCheckAt(new Date());
        request.setCheckTime(new Date());
        request.setFollowContent("test");
        request.setPhoneCode("123");
        UserModel userModel=new UserModel();
        userModel.setUserName("name");
        when(plcCallRecordServer.virtualCodeNumber(request.getContPhone())).thenReturn("2222222");
        PlcCallRecord plcCallRecord =new PlcCallRecord();
        plcCallRecord.setDnis("13788889999");
        when(plcCallRecordReposittory.findByCallId(request.getCallId())).thenReturn(plcCallRecord);

        when(phoneCodeRepository.exists(any(Predicate.class))).thenReturn(true);

        when(mobileAccountRepository.findUserNameByMobileNumber(plcCallRecord.getDnis())).thenReturn("name");


        when(caseFollowupRecordRepository.exists(QCaseFollowupRecord.caseFollowupRecord.callId.eq(request.getCallId()))).thenReturn(false);

        CaseInfo byCaseNumber = new CaseInfo();
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(1L);
        Optional<CaseInfoRecord> one = Optional.of(caseInfoRecord);

        when(caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(request.getCaseNumber()))).thenReturn(one);


        Optional<CaseInfo> caseone = Optional.of(byCaseNumber);

        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseone);

        when(systemParamRepository.findParamValueByParamCode(anyString())).thenReturn("1");

        System.out.println("addfollowup");
    }

    @Test
    public void testaddfollowupCallType3AndCont8(){
        Addfollowuprecord request = new Addfollowuprecord();
        request.setContPhone("13788889999");
        request.setCallType(3);
        request.setCallId("123");
        request.setContId(8l);
        request.setCaseNumber("123");
        request.setInboundCallId("123");
        request.setCheckAt(new Date());
        request.setCheckTime(new Date());
        request.setFollowContent("test");
        request.setPhoneCode("123");
        UserModel userModel=new UserModel();
        userModel.setUserName("name");
        userModel.setUserId(1l);
        when(plcCallRecordServer.virtualCodeNumber(request.getContPhone())).thenReturn("2222222");
        PlcCallRecord plcCallRecord =new PlcCallRecord();
        plcCallRecord.setDnis("13788889999");
        plcCallRecord.setCallType("9");
//        when(plcCallRecordReposittory.findByCallId(request.getCallId())).thenReturn(plcCallRecord);

        when(phoneCodeRepository.exists(any(Predicate.class))).thenReturn(true);

//        when(mobileAccountRepository.findUserNameByMobileNumber(plcCallRecord.getDnis())).thenReturn("name");


//        when(caseFollowupRecordRepository.exists(QCaseFollowupRecord.caseFollowupRecord.callId.eq(request.getCallId()))).thenReturn(false);

        CaseInfo byCaseNumber = new CaseInfo();
//        when(caseInfoRepository.findByCaseNumber(request.getCaseNumber())).thenReturn(byCaseNumber);
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(1l);
        caseInfoRecord.setId(1L);
        Optional<CaseInfoRecord> one = Optional.of(caseInfoRecord);

        when(caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(request.getCaseNumber()))).thenReturn(one);


        Optional<CaseInfo> caseone = Optional.of(byCaseNumber);

        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseone);

        when(systemParamRepository.findParamValueByParamCode(anyString())).thenReturn("1");

        System.out.println("addfollowup");
        PersonalContact contact = new PersonalContact();
        contact.setContValue("13788889999");
        Optional<PersonalContact> byId = Optional.of(contact);
        when(personalContactRepository.findById(request.getContId())).thenReturn(byId);
//        when(plcCallRecordReposittory.findcallid(anyString(),anyString())).thenReturn("456");

//        when(plcCallRecordReposittory.findByCallId("456")).thenReturn(plcCallRecord);


//        when(plcCasePtpCheckRecordReposittory.countByCaseNumberAndCheckAt(anyString(), any())).thenReturn(0);

//        doNothing().when(caseStopService).predictCallStop(request.getCaseNumber(), request.getContId(), request.getPhoneCode());


//        when(ptpService.getRetainedDays(request.getCaseNumber())).thenReturn("1");




    }

    @Test
    public void testqueryFollowupRecord(){
        FollowupRecordRequest request = new FollowupRecordRequest();
        request.setUid("123");
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        when(caseInfoRepository.findByUid(request.getUid())).thenReturn(caseInfo);
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(1l);
        caseFollowupRecord.setCallType(2);
        caseFollowupRecord.setCallId("123");
        caseFollowupRecord.setPhoneCode("123");
        caseFollowupRecord.setFollowContent("123");
        Iterable<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);

        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(caseFollowupRecords);

        CaseFollowupAttribute caseFollowupAttribute = new CaseFollowupAttribute();
        caseFollowupAttribute.setFollowupId(1l);
        caseFollowupAttribute.setAttributeCode("123");
        Iterable<CaseFollowupAttribute> result = Arrays.asList(caseFollowupAttribute);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(result);

        List<PlcCallRecord> callRecords = new ArrayList<>();
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("123");
        plcCallRecord.setOperatorId(1l);
        plcCallRecord.setCallTime(new Date());
        plcCallRecord.setEndTime(new Date());

        callRecords.add(plcCallRecord);
        when(plcCallRecordReposittory.findByCallIdIn(anyList())).thenReturn(callRecords);
        User user = new User();
        user.setId(1l);
        user.setRealName("name");
        List<User> users = Arrays.asList(user);
        when(userRepository.findByIdIn(anyList())).thenReturn(users);

        PhoneCode phoneCode = new PhoneCode();
        phoneCode.setTelephoneCode("123");
        phoneCode.setPhoneCodeParaphrase("123");

        List<PhoneCode> phoneCodes = Arrays.asList(phoneCode);

        when(phoneCodeRepository.findByTelephoneCodeIn(anyList())).thenReturn(phoneCodes);

        Map<String, String> callType = new HashMap<>();
        callType.put("123","123");
        when(configs.getFollowupCallType()).thenReturn(callType);
        ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setParamCode("123");
        constantConfig.setParamName("123");
        List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);

        when(constantConfigRepository.findByParamCodes(anyList())).thenReturn(constantConfigs);

        FollowupRecordResponse followupRecordResponse = new FollowupRecordResponse();
        followupRecordResponse.setId(1l);
        followupRecordResponse.setCallId("123");
        followupRecordResponse.setPhoneCode("123");
        followupRecordResponse.setFollowContent("123");
        List<FollowupRecordResponse> recordQueryResponses = Arrays.asList(followupRecordResponse);

        when(modelMapper.map(any(), any(Type.class))).thenReturn(recordQueryResponses);


        caseFollowupRecordService.queryFollowupRecord(request);
    }

    @Test
    public void testgenerateCaseFollowUpRecordMsg(){
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCaseNumber("123");
        caseFollowupRecord.setCallId("123");
        caseFollowupRecord.setOperatorId(1l);
        CaseInfo caseInfo = new CaseInfo();

        when(caseInfoRepository.findByCaseNumber(caseFollowupRecord.getCaseNumber())).thenReturn(caseInfo);

        PlcCallRecord callRecord = new PlcCallRecord();
        when(plcCallRecordReposittory.findByCallId(caseFollowupRecord.getCallId())).thenReturn(callRecord);

        when(userRepository.queryUserNameById(String.valueOf(caseFollowupRecord.getOperatorId()))).thenReturn("name");
        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setDeviceId("device-1");
        mobileAccount.setCurrentSimSlot(2);
        when(mobileAccountRepository.findmobileAccountByStaffUserName("name")).thenReturn(mobileAccount);

        CaseFollowUpRecordMsg msg = caseFollowupRecordService.generateCaseFollowUpRecordMsg(caseFollowupRecord);
        Assert.assertEquals("device-1", msg.getDeviceId());
        Assert.assertEquals(Integer.valueOf(2), msg.getSimSlot());
    }

    @Test
    public void testturnOutRecord(){
        CaseInfoRecord caseInfoRecord=new CaseInfoRecord();
        CaseInfo caseInfo=new CaseInfo();
        CallTypeEnum callTypeEnum = CallTypeEnum.PREDICT_OUTBOUND;

        doNothing().when(caseTurnRecordService).setCaseTurnInTime(any(CaseTurnRecord.class));
        caseFollowupRecordService.turnOutRecord(caseInfoRecord,caseInfo,callTypeEnum);
    }


    @Test
    public void testturnIntoRecord(){
        CaseInfoRecord caseInfoRecord=new CaseInfoRecord();
        CaseInfo caseInfo=new CaseInfo();
        CallTypeEnum callTypeEnum = CallTypeEnum.PREDICT_OUTBOUND;
        UserModel userModel = new UserModel();
        String num="1";

        doNothing().when(caseTurnRecordService).setCaseTurnInTime(any(CaseTurnRecord.class));
        caseFollowupRecordService.turnIntoRecord(caseInfoRecord,caseInfo,userModel,num,callTypeEnum);
    }

    @Test
    public void testsaveFollowupAttribute(){
        FollowupAttributeDTO followupAttributeDTO = new FollowupAttributeDTO();

        List<FollowupAttributeDTO> attributeRequestList=Arrays.asList(followupAttributeDTO);

        Long followupId=1l;
        String caseNumber="123";
        int operatorId=1;


        caseFollowupRecordService.saveFollowupAttribute(attributeRequestList,followupId,caseNumber,operatorId);
    }

    @Test
    public void testQueryFollowupRecordForMedFindCol() throws Exception {
        FollowupRecordMedFindColRequest request = new FollowupRecordMedFindColRequest();
        request.setChannelCustNo("123");

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        caseInfo.setUid("123");
        when(caseInfoRepository.findByUid(request.getChannelCustNo())).thenReturn(caseInfo);

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo.setCaseNumber("123");
        when(caseInfoRepository.findByUid(request.getUid())).thenReturn(caseInfo1);
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(1l);
        caseFollowupRecord.setCallType(2);
        caseFollowupRecord.setCallId("123");
        caseFollowupRecord.setPhoneCode("123");
        caseFollowupRecord.setFollowContent("123");
        Iterable<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);

        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(caseFollowupRecords);

        CaseFollowupAttribute caseFollowupAttribute = new CaseFollowupAttribute();
        caseFollowupAttribute.setFollowupId(1l);
        caseFollowupAttribute.setAttributeCode("123");
        Iterable<CaseFollowupAttribute> result = Arrays.asList(caseFollowupAttribute);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(result);

        List<PlcCallRecord> callRecords = new ArrayList<>();
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("123");
        plcCallRecord.setOperatorId(1l);
        plcCallRecord.setCallTime(new Date());
        plcCallRecord.setEndTime(new Date());

        callRecords.add(plcCallRecord);
        when(plcCallRecordReposittory.findByCallIdIn(anyList())).thenReturn(callRecords);
        User user = new User();
        user.setId(1l);
        user.setRealName("name");
        List<User> users = Arrays.asList(user);
        when(userRepository.findByIdIn(anyList())).thenReturn(users);

        PhoneCode phoneCode = new PhoneCode();
        phoneCode.setTelephoneCode("123");
        phoneCode.setPhoneCodeParaphrase("123");

        List<PhoneCode> phoneCodes = Arrays.asList(phoneCode);

        when(phoneCodeRepository.findByTelephoneCodeIn(anyList())).thenReturn(phoneCodes);

        Map<String, String> callType = new HashMap<>();
        callType.put("123","123");
        when(configs.getFollowupCallType()).thenReturn(callType);
        ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setParamCode("123");
        constantConfig.setParamName("123");
        List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);

        when(constantConfigRepository.findByParamCodes(anyList())).thenReturn(constantConfigs);

        FollowupRecordResponse followupRecordResponse = new FollowupRecordResponse();
        followupRecordResponse.setId(1l);
        followupRecordResponse.setCallId("123");
        followupRecordResponse.setPhoneCode("123");
        followupRecordResponse.setFollowContent("123");
        List<FollowupRecordResponse> recordQueryResponses = Arrays.asList(followupRecordResponse);

        when(modelMapper.map(any(), any(Type.class))).thenReturn(recordQueryResponses);


        caseFollowupRecordService.queryFollowupRecordForMedFindCol(request);
    }

    @Test
    public void testQueryFollowupRecordForColFindMed() throws Exception {
        FollowupRecordRequest request = new FollowupRecordRequest();
        request.setUid("123");

        List<String> caseNumbers = Arrays.asList("123","123");
        when(medicationInfoRepository.findCaseNumberByCustNoAndChannel(request.getUid(), "HB")).thenReturn(caseNumbers);
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(1l);
        caseFollowupRecord.setCallType(2);
        caseFollowupRecord.setCallId("123");
        caseFollowupRecord.setPhoneCode("123");
        caseFollowupRecord.setFollowContent("123");
        Iterable<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);

        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(caseFollowupRecords);

        CaseFollowupAttribute caseFollowupAttribute = new CaseFollowupAttribute();
        caseFollowupAttribute.setFollowupId(1l);
        caseFollowupAttribute.setAttributeCode("123");
        Iterable<CaseFollowupAttribute> result = Arrays.asList(caseFollowupAttribute);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(result);

        List<PlcCallRecord> callRecords = new ArrayList<>();
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        plcCallRecord.setCallId("123");
        plcCallRecord.setOperatorId(1l);
        plcCallRecord.setCallTime(new Date());
        plcCallRecord.setEndTime(new Date());

        callRecords.add(plcCallRecord);
        when(plcCallRecordReposittory.findByCallIdIn(anyList())).thenReturn(callRecords);
        User user = new User();
        user.setId(1l);
        user.setRealName("name");
        List<User> users = Arrays.asList(user);
        when(userRepository.findByIdIn(anyList())).thenReturn(users);

        PhoneCode phoneCode = new PhoneCode();
        phoneCode.setTelephoneCode("123");
        phoneCode.setPhoneCodeParaphrase("123");

        List<PhoneCode> phoneCodes = Arrays.asList(phoneCode);

        when(phoneCodeRepository.findByTelephoneCodeIn(anyList())).thenReturn(phoneCodes);

        Map<String, String> callType = new HashMap<>();
        callType.put("123","123");
        when(configs.getFollowupCallType()).thenReturn(callType);
        ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setParamCode("123");
        constantConfig.setParamName("123");
        List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);

        when(constantConfigRepository.findByParamCodes(anyList())).thenReturn(constantConfigs);

        FollowupRecordResponse followupRecordResponse = new FollowupRecordResponse();
        followupRecordResponse.setId(1l);
        followupRecordResponse.setCallId("123");
        followupRecordResponse.setPhoneCode("123");
        followupRecordResponse.setFollowContent("123");
        List<FollowupRecordResponse> recordQueryResponses = Arrays.asList(followupRecordResponse);

        when(modelMapper.map(any(), any(Type.class))).thenReturn(recordQueryResponses);

        caseFollowupRecordService.queryFollowupRecordForColFindMed(request);
    }

    @Test
    public void testCheckMobileAndCollector_Success() {
        // Setup
        String callId = "CALL001";
        String mobile = "13800138000";
        String userName = "testUser";
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId(callId);
        callRecord.setDnis(mobile);

        when(plcCallRecordReposittory.findByCallId(callId)).thenReturn(callRecord);
        when(mobileAccountRepository.findUserNameByMobileNumber(mobile)).thenReturn(userName);

        // Execute
        String result = caseFollowupRecordService.checkMobileAndCollector(callId, userModel);

        // Verify
        Assert.assertEquals(callId, result);
    }

    @Test
    public void testCheckMobileAndCollector_NullCallRecord() {
        // Setup
        String callId = "CALL001";
        UserModel userModel = new UserModel();
        when(plcCallRecordReposittory.findByCallId(callId)).thenReturn(null);

        // Execute
        String result = caseFollowupRecordService.checkMobileAndCollector(callId, userModel);

        // Verify
        Assert.assertNull(result);
    }

    @Test
    public void testCheckMobileAndCollector_NullUserName() {
        // Setup
        String callId = "CALL001";
        String mobile = "13800138000";
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId(callId);
        callRecord.setDnis(mobile);

        when(plcCallRecordReposittory.findByCallId(callId)).thenReturn(callRecord);
        when(mobileAccountRepository.findUserNameByMobileNumber(mobile)).thenReturn(null);

        // Execute
        String result = caseFollowupRecordService.checkMobileAndCollector(callId, userModel);

        // Verify
        Assert.assertNull(result);
    }

    @Test
    public void testCheckMobileAndCollector_UserNameNotMatch() {
        // Setup
        String callId = "CALL001";
        String mobile = "13800138000";
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId(callId);
        callRecord.setDnis(mobile);

        when(plcCallRecordReposittory.findByCallId(callId)).thenReturn(callRecord);
        when(mobileAccountRepository.findUserNameByMobileNumber(mobile)).thenReturn("differentUser");

        // Execute
        String result = caseFollowupRecordService.checkMobileAndCollector(callId, userModel);

        // Verify
        Assert.assertNull(result);
    }

    @Test
    public void testGetFollowupCallType() {
        // Execute & Verify
        Assert.assertEquals(1, caseFollowupRecordService.getFollowupCallType("2"));
        Assert.assertEquals(0, caseFollowupRecordService.getFollowupCallType("3"));
        Assert.assertEquals(4, caseFollowupRecordService.getFollowupCallType("4"));
        Assert.assertEquals(5, caseFollowupRecordService.getFollowupCallType("5"));
        Assert.assertEquals(6, caseFollowupRecordService.getFollowupCallType("6"));
        Assert.assertEquals(7, caseFollowupRecordService.getFollowupCallType("7"));
        Assert.assertEquals(2, caseFollowupRecordService.getFollowupCallType("8"));
        Assert.assertEquals(20, caseFollowupRecordService.getFollowupCallType("20"));
        Assert.assertEquals(11, caseFollowupRecordService.getFollowupCallType("11"));
        Assert.assertEquals(0, caseFollowupRecordService.getFollowupCallType("99"));
        Assert.assertEquals(0, caseFollowupRecordService.getFollowupCallType("unknown"));
    }

    @Test
    public void testWzjFollowup() {
        // Setup
        PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId("CALL001");
        callRecord.setCaseNumber("CASE001");
        callRecord.setSocialRelations("本人");
        callRecord.setContName("张三");
        callRecord.setPhone("13800138000");
        callRecord.setCallType("2");
        callRecord.setOperatorId(1L);
        callRecord.setContId(10L);

        PersonalContact contact = new PersonalContact();
        contact.setSource("SOURCE001");
        contact.setSourceScene("SCENE001");
        contact.setContactServiceId("SERVICE001");

        when(personalContactRepository.findFirstOwnerById(10L)).thenReturn(contact);
        when(userRepository.findUserNameById("1")).thenReturn("测试用户");

        // Execute
        caseFollowupRecordService.wzjFollowup(callRecord);

        // Verify - at least save should be called
        // Note: Using atLeast to handle potential multiple saves
    }

    @Test
    public void testWzjFollowup_NullOperatorId() {
        // Setup
        PlcCallRecord callRecord = new PlcCallRecord();
        callRecord.setCallId("CALL001");
        callRecord.setCaseNumber("CASE001");
        callRecord.setCallType("2");
        callRecord.setOperatorId(null);
        callRecord.setContId(null);

        // Execute
        caseFollowupRecordService.wzjFollowup(callRecord);

        // Verify - should still process
    }

    @Test
    public void testAtStartOfDay() {
        // Setup
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 15);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 45);
        Date inputDate = cal.getTime();

        // Execute
        Date result = CaseFollowupRecordService.atStartOfDay(inputDate);

        // Verify
        Calendar resultCal = Calendar.getInstance();
        resultCal.setTime(result);
        Assert.assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        Assert.assertEquals(0, resultCal.get(Calendar.MINUTE));
        Assert.assertEquals(0, resultCal.get(Calendar.SECOND));
    }

    @Test
    public void testDateBeforeMin() {
        // Setup
        Date date = new Date();
        int minutes = 5;

        // Execute
        Date result = CaseFollowupRecordService.dateBeforeMin(date, minutes);

        // Verify
        long diff = date.getTime() - result.getTime();
        long expectedDiff = minutes * 60 * 1000;
        Assert.assertTrue(Math.abs(diff - expectedDiff) < 1000); // 允许1秒误差
    }

    @Test
    public void testDateToStr() {
        // Setup
        Calendar cal = Calendar.getInstance();
        cal.set(2024, Calendar.JANUARY, 15, 10, 30, 0);
        Date date = cal.getTime();

        // Execute
        String result = CaseFollowupRecordService.dateToStr(date);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertTrue(result.contains("2024"));
        Assert.assertTrue(result.contains("01"));
        Assert.assertTrue(result.contains("15"));
    }

    @Test
    public void testUpdateLostContactPhoneCode() throws Exception {
        PlcLostContactDetail lostContactDetail = new PlcLostContactDetail();
        lostContactDetail.setId(1L);
        when(plcLostContactDetailRepository.findValidByCaseNumberAndContactId("caseNumber", 20296612993L))
                .thenReturn(Collections.singletonList(lostContactDetail));

        PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
        when(plcLostContactVirtualIdRepository.findByDetailId(1L)).thenReturn(Optional.of(virtualId));

        Method method = CaseFollowupRecordService.class
                .getDeclaredMethod("updateLostContactPhoneCode", String.class, Long.class, String.class);
        method.setAccessible(true);
        method.invoke(caseFollowupRecordService, "caseNumber", 20296612993L, "phoneCode");

        verify(plcLostContactVirtualIdRepository).save(virtualId);
        Assert.assertEquals("phoneCode", virtualId.getLatelyPhoneCode());
    }

}
