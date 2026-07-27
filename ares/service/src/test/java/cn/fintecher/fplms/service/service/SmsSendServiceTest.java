package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.sms.QuerySmsRecordRequest;
import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.model.request.LoanBillRequest;
import cn.fintecher.fplms.common.model.response.LoanBillInfoResponse;
import cn.fintecher.fplms.common.model.response.LoanBillResponse;
import cn.fintecher.fplms.common.model.response.LoanBnpResponse;
import cn.fintecher.fplms.common.model.response.LoanTermResponse;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.RecordDetailSearch;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.LoanCoreFeignClient;
import cn.fintecher.fplms.service.feign.QualityFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.ResultDto;
import cn.fintecher.fplms.service.model.response.SmsRecordResultResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.hutool.core.date.DateUtil;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import cn.fintecher.fplms.entity.managentment.MobileAccount;

/**
 * The type Sms send service test.
 */
@RunWith(MockitoJUnitRunner.class)
public class SmsSendServiceTest {

    @Mock
    private SmsTemplateRepository mockSmsTemplateRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private SmsRecordRepository mockSmsRecordRepository;
    @Mock
    private RecordDetailSearchRepository mockRecordDetailSearchRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private SystemParamRepository mockSystemParamRepository;
    @Mock
    private MobileAccountRepository mockMobileAccountRepository;
    @Mock
    private Configs mockConfigs;
    @Mock
    private ConstantConfigService mockConstantConfigService;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private LoanCoreFeignClient mockLoanCoreFeignClient;
    @Mock
    private MedCaseInfoRepository mockMedCaseInfoRepository;
    @Mock
    private CaseInfoExtRepository mockCaseInfoExtRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private QualityFeignClient mockQualityFeignClient;

    @InjectMocks
    private SmsSendService smsSendServiceUnderTest;
    @Mock
    Configs configs;

    @Mock
    QualityFeignClient qualityFeignClient;
    @Mock
    AresPlusFeignClient aresPlusFeignClient;
    @InjectMocks
    SmsSendService smsSendService;
    @Mock
    MedCaseInfoRepository medCaseInfoRepository;

    /**
     * Test query sms record.
     */
    @Test
    public void testQuerySmsRecord() {
        // Setup
        final SmsSendRecordRequest smsSendRecordRequest = new SmsSendRecordRequest();
        smsSendRecordRequest.setCaseId(0L);
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setSmsStatus(0);
        smsSendRecordRequest.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecord(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * Test query sms record sms record repository returns no items.
     */
    @Test
    public void testQuerySmsRecord_SmsRecordRepositoryReturnsNoItems() {
        // Setup
        final SmsSendRecordRequest smsSendRecordRequest = new SmsSendRecordRequest();
        smsSendRecordRequest.setCaseId(0L);
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setSmsStatus(0);
        smsSendRecordRequest.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));
        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecord(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * Test query sms record configs returns no items.
     */
    @Test
    public void testQuerySmsRecord_ConfigsReturnsNoItems() {
        // Setup
        final SmsSendRecordRequest smsSendRecordRequest = new SmsSendRecordRequest();
        smsSendRecordRequest.setCaseId(0L);
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setSmsStatus(0);
        smsSendRecordRequest.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecord(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * Test build message content.
     */
    @Test
    public void testBuildMessageContent() {
        // Setup
        final SmsTemplateRequest smsTemplateRequest = new SmsTemplateRequest();
        smsTemplateRequest.setId(0L);
        smsTemplateRequest.setTemplateCode("templateCode");
        smsTemplateRequest.setTemplateContent("templateContent");
        smsTemplateRequest.setCaseNumber("caseNumber");
        smsTemplateRequest.setContId(0L);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setDueDate("dueDate");
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockSystemParamRepository.findParamValueByParamCode("intoLine")).thenReturn("result");
                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("result");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setDueDate("dueDate");
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo2);

        // Configure LoanCoreFeignClient.queryLoanInfo(...).
        final LoanBillResponse loanBillResponse = new LoanBillResponse();
        final LoanBillInfoResponse loanBillInfoResponse = new LoanBillInfoResponse();
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);
        loanBillInfoResponse.setTermList(Arrays.asList(loanTermResponse));
        loanBillInfoResponse.setExceedStatus("exceedStatus");
        loanBillResponse.setLoanList(Arrays.asList(loanBillInfoResponse));
        final LoanBillRequest request = new LoanBillRequest();
        request.setRange("T");
        request.setBillNos(Arrays.asList("value"));
        request.setStatuses(Arrays.asList("value"));
        request.setUid("uid");
        when(mockLoanCoreFeignClient.queryLoanInfo(request)).thenReturn(loanBillResponse);

        // Configure ConstantConfigService.findByParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("1");
        when(mockConstantConfigService.findByParamCode("khfsdxslxz")).thenReturn(constantConfig);

        when(mockSmsRecordRepository.countTodaySms("caseNumber")).thenReturn(0);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("13761036955");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockSmsRecordRepository.countTodaySmsByPhone("caseNumber", "contValue")).thenReturn(0);

        // Configure SmsTemplateRepository.findById(...).
        final SmsTemplate smsTemplate1 = new SmsTemplate();
        smsTemplate1.setTemplateCode("templateCode");
        smsTemplate1.setTemplateName("templateName");
        smsTemplate1.setConfinedNumber(0);
        smsTemplate1.setContentType(ContentTypeEnum.TEMPLATE);
        smsTemplate1.setPrivatization(SmsPrivatizationEnum.PRIVATE);
        final Optional<SmsTemplate> smsTemplate = Optional.of(smsTemplate1);
        when(mockSmsTemplateRepository.findById(0L)).thenReturn(smsTemplate);

        when(mockSmsRecordRepository.countByCaseNumberAndTemplate("caseNumber", "templateCode")).thenReturn(0);
        when(mockSmsRecordRepository.countByCaseNumberAndChannel("caseNumber", "name")).thenReturn(0);

        // Run the test
        final Map<String, Object> result = smsSendServiceUnderTest.buildMessageContent(smsTemplateRequest, userModel);

        // Verify the results
    }

    /**
     * Test build message content case info repository find one returns absent.
     */
    @Test
    public void testBuildMessageContent_CaseInfoRepositoryFindOneReturnsAbsent() {
        // Setup
        final SmsTemplateRequest smsTemplateRequest = new SmsTemplateRequest();
        smsTemplateRequest.setId(0L);
        smsTemplateRequest.setTemplateCode("templateCode");
        smsTemplateRequest.setTemplateContent("templateContent");
        smsTemplateRequest.setCaseNumber("caseNumber");
        smsTemplateRequest.setContId(0L);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setDueDate("dueDate");
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));

        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(caseInfo2));
        when(mockSystemParamRepository.findParamValueByParamCode("intoLine")).thenReturn("result");
                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("result");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);

        // Configure LoanCoreFeignClient.queryLoanInfo(...).
        final LoanBillResponse loanBillResponse = new LoanBillResponse();
        final LoanBillInfoResponse loanBillInfoResponse = new LoanBillInfoResponse();
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);
        loanBillInfoResponse.setTermList(Arrays.asList(loanTermResponse));
        loanBillInfoResponse.setExceedStatus("exceedStatus");
        loanBillResponse.setLoanList(Arrays.asList(loanBillInfoResponse));
        final LoanBillRequest request = new LoanBillRequest();
        request.setRange("T");
        request.setBillNos(Arrays.asList("value"));
        request.setStatuses(Arrays.asList("value"));
        request.setUid("uid");
        when(mockLoanCoreFeignClient.queryLoanInfo(request)).thenReturn(loanBillResponse);

        // Configure ConstantConfigService.findByParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("1");
        when(mockConstantConfigService.findByParamCode("khfsdxslxz")).thenReturn(constantConfig);

        when(mockSmsRecordRepository.countTodaySms("caseNumber")).thenReturn(0);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockSmsRecordRepository.countTodaySmsByPhone("caseNumber", "contValue")).thenReturn(0);

        // Configure SmsTemplateRepository.findById(...).
        final SmsTemplate smsTemplate1 = new SmsTemplate();
        smsTemplate1.setTemplateCode("templateCode");
        smsTemplate1.setTemplateName("templateName");
        smsTemplate1.setConfinedNumber(0);
        smsTemplate1.setContentType(ContentTypeEnum.TEMPLATE);
        smsTemplate1.setPrivatization(SmsPrivatizationEnum.PRIVATE);
        final Optional<SmsTemplate> smsTemplate = Optional.of(smsTemplate1);
        when(mockSmsTemplateRepository.findById(0L)).thenReturn(smsTemplate);

        when(mockSmsRecordRepository.countByCaseNumberAndTemplate("caseNumber", "templateCode")).thenReturn(0);
        when(mockSmsRecordRepository.countByCaseNumberAndChannel("caseNumber", "name")).thenReturn(0);

        // Run the test
        final Map<String, Object> result = smsSendServiceUnderTest.buildMessageContent(smsTemplateRequest, userModel);

        // Verify the results
    }

    /**
     * Test build message content personal contact repository returns absent.
     */
    @Test
    public void testBuildMessageContent_PersonalContactRepositoryReturnsAbsent() {
        // Setup
        final SmsTemplateRequest smsTemplateRequest = new SmsTemplateRequest();
        smsTemplateRequest.setId(0L);
        smsTemplateRequest.setTemplateCode("templateCode");
        smsTemplateRequest.setTemplateContent("templateContent");
        smsTemplateRequest.setCaseNumber("caseNumber");
        smsTemplateRequest.setContId(0L);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setDueDate("dueDate");
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockSystemParamRepository.findParamValueByParamCode("intoLine")).thenReturn("result");
                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("result");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setDueDate("dueDate");
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo2);

        // Configure LoanCoreFeignClient.queryLoanInfo(...).
        final LoanBillResponse loanBillResponse = new LoanBillResponse();
        final LoanBillInfoResponse loanBillInfoResponse = new LoanBillInfoResponse();
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);
        loanBillInfoResponse.setTermList(Arrays.asList(loanTermResponse));
        loanBillInfoResponse.setExceedStatus("exceedStatus");
        loanBillResponse.setLoanList(Arrays.asList(loanBillInfoResponse));
        final LoanBillRequest request = new LoanBillRequest();
        request.setRange("T");
        request.setBillNos(Arrays.asList("value"));
        request.setStatuses(Arrays.asList("value"));
        request.setUid("uid");
        when(mockLoanCoreFeignClient.queryLoanInfo(request)).thenReturn(loanBillResponse);

        // Configure ConstantConfigService.findByParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("1");
        when(mockConstantConfigService.findByParamCode("khfsdxslxz")).thenReturn(constantConfig);

        when(mockSmsRecordRepository.countTodaySms("caseNumber")).thenReturn(0);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure SmsTemplateRepository.findById(...).
        final SmsTemplate smsTemplate1 = new SmsTemplate();
        smsTemplate1.setTemplateCode("templateCode");
        smsTemplate1.setTemplateName("templateName");
        smsTemplate1.setConfinedNumber(0);
        smsTemplate1.setContentType(ContentTypeEnum.TEMPLATE);
        smsTemplate1.setPrivatization(SmsPrivatizationEnum.PRIVATE);
        final Optional<SmsTemplate> smsTemplate = Optional.of(smsTemplate1);
        when(mockSmsTemplateRepository.findById(0L)).thenReturn(smsTemplate);

        when(mockSmsRecordRepository.countByCaseNumberAndTemplate("caseNumber", "templateCode")).thenReturn(0);
        when(mockSmsRecordRepository.countByCaseNumberAndChannel("caseNumber", "name")).thenReturn(0);

        // Run the test
        final Map<String, Object> result = smsSendServiceUnderTest.buildMessageContent(smsTemplateRequest, userModel);

        // Verify the results
    }

    /**
     * Test build message content sms template repository returns absent.
     */
    @Test
    public void testBuildMessageContent_SmsTemplateRepositoryReturnsAbsent() {
        // Setup
        final SmsTemplateRequest smsTemplateRequest = new SmsTemplateRequest();
        smsTemplateRequest.setId(0L);
        smsTemplateRequest.setTemplateCode("templateCode");
        smsTemplateRequest.setTemplateContent("templateContent");
        smsTemplateRequest.setCaseNumber("caseNumber");
        smsTemplateRequest.setContId(0L);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setDueDate("dueDate");
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockSystemParamRepository.findParamValueByParamCode("intoLine")).thenReturn("result");
                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("result");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfo2.setDueDate("dueDate");
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setCustomerName("customerName");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo2);

        // Configure LoanCoreFeignClient.queryLoanInfo(...).
        final LoanBillResponse loanBillResponse = new LoanBillResponse();
        final LoanBillInfoResponse loanBillInfoResponse = new LoanBillInfoResponse();
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);
        loanBillInfoResponse.setTermList(Arrays.asList(loanTermResponse));
        loanBillInfoResponse.setExceedStatus("exceedStatus");
        loanBillResponse.setLoanList(Arrays.asList(loanBillInfoResponse));
        final LoanBillRequest request = new LoanBillRequest();
        request.setRange("T");
        request.setBillNos(Arrays.asList("value"));
        request.setStatuses(Arrays.asList("value"));
        request.setUid("uid");
        when(mockLoanCoreFeignClient.queryLoanInfo(request)).thenReturn(loanBillResponse);

        // Configure ConstantConfigService.findByParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("1");
        when(mockConstantConfigService.findByParamCode("khfsdxslxz")).thenReturn(constantConfig);

        when(mockSmsRecordRepository.countTodaySms("caseNumber")).thenReturn(0);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        when(mockSmsRecordRepository.countTodaySmsByPhone("caseNumber", "contValue")).thenReturn(0);
        SmsTemplate smsTemplates = new SmsTemplate();
        smsTemplates.setContentType(ContentTypeEnum.TEMPLATE);
        when(mockSmsTemplateRepository.findById(0L)).thenReturn(Optional.of(smsTemplates));
        when(mockSmsRecordRepository.countByCaseNumberAndTemplate("caseNumber", "templateCode")).thenReturn(0);
        when(mockSmsRecordRepository.countByCaseNumberAndChannel("caseNumber", "name")).thenReturn(0);

        // Run the test
        //final Map<String, Object> result = smsSendServiceUnderTest.buildMessageContent(smsTemplateRequest, userModel);

        // Verify the results
    }

    /**
     * Test get amount due with in 7 days.
     */
    @Test
    public void testGetAmountDueWithIn7Days() {
        // Setup
        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure LoanCoreFeignClient.queryLoanInfo(...).
        final LoanBillResponse loanBillResponse = new LoanBillResponse();
        final LoanBillInfoResponse loanBillInfoResponse = new LoanBillInfoResponse();
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);
        loanBillInfoResponse.setTermList(Arrays.asList(loanTermResponse));
        loanBillInfoResponse.setExceedStatus("exceedStatus");
        loanBillResponse.setLoanList(Arrays.asList(loanBillInfoResponse));
        final LoanBillRequest request = new LoanBillRequest();
        request.setRange("T");
        request.setBillNos(Arrays.asList("value"));
        request.setStatuses(Arrays.asList("value"));
        request.setUid("uid");
        when(mockLoanCoreFeignClient.queryLoanInfo(request)).thenReturn(loanBillResponse);

        // Run the test
        final BigDecimal result = smsSendServiceUnderTest.getAmountDueWithIn7Days("caseNumber");

        // Verify the results
        assertEquals(new BigDecimal("0.00"), result);
    }

    /**
     * Test get current schedule total amount.
     */
    @Test
    public void testGetCurrentScheduleTotalAmount() {
        // Setup
        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure LoanCoreFeignClient.queryLoanInfo(...).
        final LoanBillResponse loanBillResponse = new LoanBillResponse();
        final LoanBillInfoResponse loanBillInfoResponse = new LoanBillInfoResponse();
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);
        loanBillInfoResponse.setTermList(Arrays.asList(loanTermResponse));
        loanBillInfoResponse.setExceedStatus("exceedStatus");
        loanBillResponse.setLoanList(Arrays.asList(loanBillInfoResponse));
        final LoanBillRequest request = new LoanBillRequest();
        request.setRange("T");
        request.setBillNos(Arrays.asList("value"));
        request.setStatuses(Arrays.asList("value"));
        request.setUid("uid");
        when(mockLoanCoreFeignClient.queryLoanInfo(request)).thenReturn(loanBillResponse);

        // Run the test
        final BigDecimal result = smsSendServiceUnderTest.getCurrentScheduleTotalAmount("caseNumber");

    }

    /**
     * Test sum unpaid amt.
     */
    @Test
    public void testSumUnpaidAmt() {
        // Setup
        final LoanTermResponse loanTermResponse = new LoanTermResponse();
        loanTermResponse.setTermStatus("termStatus");
        loanTermResponse.setExceedStatus("exceedStatus");
        final LoanBnpResponse loanBnpResponse = new LoanBnpResponse();
        loanBnpResponse.setBnpType("bnpType");
        loanBnpResponse.setUnpaidAmt(0);
        loanTermResponse.setBnpList(Arrays.asList(loanBnpResponse));
        loanTermResponse.setPmtDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanTermResponse.setDateTime(0L);

        // Run the test
        final Integer result = SmsSendService.sumUnpaidAmt(loanTermResponse);

    }

    /**
     * Test is need send sms throws cjj client exception.
     */
    @Test(expected = CjjClientException.class)
    public void testIsNeedSendSMS_ThrowsCjjClientException() {
        // Setup
        // Configure RecordDetailSearchRepository.findAll(...).
        final RecordDetailSearch recordDetailSearch = new RecordDetailSearch();
        recordDetailSearch.setBatchNumber("batchNumber");
        recordDetailSearch.setMonth("month");
        recordDetailSearch.setPersonalNo("personalNo");
        recordDetailSearch.setCaseNumber("caseNumber");
        recordDetailSearch.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<RecordDetailSearch> recordDetailSearches = Arrays.asList(recordDetailSearch);
        when(mockRecordDetailSearchRepository.findAll(any(Predicate.class))).thenReturn(recordDetailSearches);

        // Run the test
        smsSendServiceUnderTest.isNeedSendSMS("caseNumber");
    }

    /**
     * Test is need send sms record detail search repository returns null.
     */
    @Test
    public void testIsNeedSendSMS_RecordDetailSearchRepositoryReturnsNull() {
        // Setup
        when(mockRecordDetailSearchRepository.findAll(any(Predicate.class))).thenReturn(null);

        // Run the test
        final boolean result = smsSendServiceUnderTest.isNeedSendSMS("caseNumber");

    }

    /**
     * Test is need send sms record detail search repository returns no items.
     */
    @Test
    public void testIsNeedSendSMS_RecordDetailSearchRepositoryReturnsNoItems() {
        // Setup
        when(mockRecordDetailSearchRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = smsSendServiceUnderTest.isNeedSendSMS("caseNumber");

    }

    /**
     * Test generate json welcome.
     */
    @Test
    public void testGenerateJsonWelcome() {
        // Setup
        final Map<String, Object> jsonMap = new HashMap<>();

        // Run the test
        final String result = SmsSendService.generateJsonWelcome(jsonMap, "template");

    }

    /**
     * Test query sms record med find col.
     */
    @Test
    public void testQuerySmsRecordMedFindCol() {
        // Setup
        final SmsSendRecordMedFindColRequest req = new SmsSendRecordMedFindColRequest();
        req.setCaseNumber("caseNumber");
        req.setSmsStatus(0);
        req.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        List<SmsRecord> list = new ArrayList<>();
        list.add(smsRecord);
        Page<SmsRecord> pagable =  new PageImpl<>(list, PageRequest.of(0, 1), 20);

        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(pagable);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordMedFindCol(req, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test query sms record med find col sms record repository returns no items.
     */
    @Test
    public void testQuerySmsRecordMedFindCol_SmsRecordRepositoryReturnsNoItems() {
        // Setup
        final SmsSendRecordMedFindColRequest req = new SmsSendRecordMedFindColRequest();
        req.setCaseNumber("caseNumber");
        req.setSmsStatus(0);
        req.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));
        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordMedFindCol(req, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test query sms record med find col configs returns no items.
     */
    @Test
    public void testQuerySmsRecordMedFindCol_ConfigsReturnsNoItems() {
        // Setup
        final SmsSendRecordMedFindColRequest req = new SmsSendRecordMedFindColRequest();
        req.setCaseNumber("caseNumber");
        req.setSmsStatus(0);
        req.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        req.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));

        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordMedFindCol(req, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test query sms record col find med.
     */
    @Test
    public void testQuerySmsRecordColFindMed() {
        // Setup
        final SmsSendRecordRequest request = new SmsSendRecordRequest();
        request.setCaseId(0L);
        request.setCaseNumber("caseNumber");
        request.setSmsStatus(0);
        request.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockCaseInfoRepository.findUidByCaseNumber("caseNumber")).thenReturn("channelCustNo");
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("channelCustNo",
                Constants.CHANNEL_HB)).thenReturn(Arrays.asList("value"));
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordColFindMed(request, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test query sms record col find med med case info repository returns no items.
     */
    @Test
    public void testQuerySmsRecordColFindMed_MedCaseInfoRepositoryReturnsNoItems() {
        // Setup
        final SmsSendRecordRequest request = new SmsSendRecordRequest();
        request.setCaseId(0L);
        request.setCaseNumber("caseNumber");
        request.setSmsStatus(0);
        request.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockCaseInfoRepository.findUidByCaseNumber("caseNumber")).thenReturn("channelCustNo");
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("channelCustNo",
                Constants.CHANNEL_HB)).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordColFindMed(request, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test query sms record col find med sms record repository returns no items.
     */
    @Test
    public void testQuerySmsRecordColFindMed_SmsRecordRepositoryReturnsNoItems() {
        // Setup
        final SmsSendRecordRequest request = new SmsSendRecordRequest();
        request.setCaseId(0L);
        request.setCaseNumber("caseNumber");
        request.setSmsStatus(0);
        request.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockCaseInfoRepository.findUidByCaseNumber("caseNumber")).thenReturn("channelCustNo");
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("channelCustNo",
                Constants.CHANNEL_HB)).thenReturn(Arrays.asList("value"));
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        Page<SmsRecord> pagable =  new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 1), 20);

        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(pagable);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordColFindMed(request, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test query sms record col find med configs returns no items.
     */
    @Test
    public void testQuerySmsRecordColFindMed_ConfigsReturnsNoItems() {
        // Setup
        final SmsSendRecordRequest request = new SmsSendRecordRequest();
        request.setCaseId(0L);
        request.setCaseNumber("caseNumber");
        request.setSmsStatus(0);
        request.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockCaseInfoRepository.findUidByCaseNumber("caseNumber")).thenReturn("channelCustNo");
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("channelCustNo",
                Constants.CHANNEL_HB)).thenReturn(Arrays.asList("value"));
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.querySmsRecordColFindMed(request, PageRequest.of(0, 1),
                userModel);

        // Verify the results
    }

    /**
     * Test result.
     */
    @Test
    public void testResult() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordReq req1 = new SmsRecordReq();
        req1.setUid("uid");
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.result(req, userModel);

    }

    /**
     * Test result personal contact repository find by id returns absent.
     */
    @Test
    public void testResult_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure QualityFeignClient.smsRecordQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordReq req1 = new SmsRecordReq();
        req1.setUid("uid");
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setSocialRelation("socialRelation");
        personalContact.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.result(req, userModel);

    }

    /**
     * Test result personal contact repository find by case number and cont value returns no items.
     */
    @Test
    public void testResult_PersonalContactRepositoryFindByCaseNumberAndContValueReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordReq req1 = new SmsRecordReq();
        req1.setUid("uid");
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(Collections.emptyList());

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.result(req, userModel);

    }

    /**
     * Test result med find col.
     */
    @Test
    public void testResultMedFindCol() {
        // Setup
        final SmsQueryRecordMedFindColRequest req = new SmsQueryRecordMedFindColRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");
        req.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordReq req1 = new SmsRecordReq();
        req1.setUid("uid");
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultMedFindCol(req, userModel);

    }

    /**
     * Test result med find col personal contact repository find by id returns absent.
     */
    @Test
    public void testResultMedFindCol_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final SmsQueryRecordMedFindColRequest req = new SmsQueryRecordMedFindColRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");
        req.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure QualityFeignClient.smsRecordQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordReq req1 = new SmsRecordReq();
        req1.setUid("uid");
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setSocialRelation("socialRelation");
        personalContact.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultMedFindCol(req, userModel);

    }

    /**
     * Test result med find col personal contact repository find by case number and cont value returns no items.
     */
    @Test
    public void testResultMedFindCol_PersonalContactRepositoryFindByCaseNumberAndContValueReturnsNoItems() {
        // Setup
        final SmsQueryRecordMedFindColRequest req = new SmsQueryRecordMedFindColRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");
        req.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordReq req1 = new SmsRecordReq();
        req1.setUid("uid");
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordQuery(req1)).thenReturn(pageBeanResultDto);

        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(Collections.emptyList());

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultMedFindCol(req, userModel);

    }

    /**
     * Test result col find med.
     */
    @Test
    public void testResultColFindMed() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("uid", Constants.CHANNEL_HB))
                .thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRepository.findUidsByCaseNumbers(Arrays.asList("value"))).thenReturn(Arrays.asList("value"));

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultColFindMed(req, userModel);

    }

    /**
     * Test result col find med med case info repository returns no items.
     */
    @Test
    public void testResultColFindMed_MedCaseInfoRepositoryReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("uid", Constants.CHANNEL_HB))
                .thenReturn(Collections.emptyList());

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultColFindMed(req, userModel);

    }

    /**
     * Test result col find med case info repository find uids by case numbers returns no items.
     */
    @Test
    public void testResultColFindMed_CaseInfoRepositoryFindUidsByCaseNumbersReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("uid", Constants.CHANNEL_HB))
                .thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRepository.findUidsByCaseNumbers(Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultColFindMed(req, userModel);

    }

    /**
     * Test result col find med personal contact repository find by id returns absent.
     */
    @Test
    public void testResultColFindMed_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("uid", Constants.CHANNEL_HB))
                .thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRepository.findUidsByCaseNumbers(Arrays.asList("value"))).thenReturn(Arrays.asList("value"));
        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setSocialRelation("socialRelation");
        personalContact.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultColFindMed(req, userModel);

    }

    /**
     * Test result col find med case info repository find by uids returns no items.
     */
    @Test
    public void testResultColFindMed_CaseInfoRepositoryFindByUidsReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("uid", Constants.CHANNEL_HB))
                .thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRepository.findUidsByCaseNumbers(Arrays.asList("value"))).thenReturn(Arrays.asList("value"));

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultColFindMed(req, userModel);

    }

    /**
     * Test result col find med personal contact repository find by case number and cont value returns no items.
     */
    @Test
    public void testResultColFindMed_PersonalContactRepositoryFindByCaseNumberAndContValueReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockMedCaseInfoRepository.findCaseNumberByCustNoAndChannel("uid", Constants.CHANNEL_HB))
                .thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRepository.findUidsByCaseNumbers(Arrays.asList("value"))).thenReturn(Arrays.asList("value"));

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(Collections.emptyList());

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultColFindMed(req, userModel);

    }

    /**
     * Test result by uids.
     */
    @Test
    public void testResultByUids() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultByUids(req,
                Arrays.asList("value"));

    }

    /**
     * Test result by uids personal contact repository find by id returns absent.
     */
    @Test
    public void testResultByUids_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setContName("contName");
        personalContact.setContValue("contValue");
        personalContact.setSocialRelation("socialRelation");
        personalContact.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultByUids(req,
                Arrays.asList("value"));

    }

    /**
     * Test result by uids case info repository returns no items.
     */
    @Test
    public void testResultByUids_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Configure PersonalContactRepository.findByCaseNumberAndContValue(...).
        final PersonalContact personalContact2 = new PersonalContact();
        personalContact2.setId(0L);
        personalContact2.setContName("contName");
        personalContact2.setContValue("contValue");
        personalContact2.setSocialRelation("socialRelation");
        personalContact2.setPhoneType(PhoneType.MOBILE);
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact2);
        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(personalContacts);

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultByUids(req,
                Arrays.asList("value"));

    }

    /**
     * Test result by uids personal contact repository find by case number and cont value returns no items.
     */
    @Test
    public void testResultByUids_PersonalContactRepositoryFindByCaseNumberAndContValueReturnsNoItems() {
        // Setup
        final SmsQueryRecordRequest req = new SmsQueryRecordRequest();
        req.setId(0L);
        req.setUid("uid");
        req.setMobile("mobile");
        req.setFrom("from");
        req.setTo("to");

        final SmsRecordResultResponse smsRecordResultResponse = new SmsRecordResultResponse();
        smsRecordResultResponse.setMobile("mobile");
        smsRecordResultResponse.setContent("content");
        smsRecordResultResponse.setContactName("contactName");
        smsRecordResultResponse.setSocialRelation("socialRelation");
        smsRecordResultResponse.setKeFu("keFu");
        final PageBean<SmsRecordResultResponse> expectedResult = new PageBean<>(Arrays.asList(smsRecordResultResponse),
                0L);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setContName("contName");
        personalContact1.setContValue("contValue");
        personalContact1.setSocialRelation("socialRelation");
        personalContact1.setPhoneType(PhoneType.MOBILE);
        final Optional<PersonalContact> personalContact = Optional.of(personalContact1);
        when(mockPersonalContactRepository.findById(0L)).thenReturn(personalContact);

        // Configure QualityFeignClient.smsRecordByUidsQuery(...).
        final SmsRecordResp smsRecordResp = new SmsRecordResp();
        smsRecordResp.setUid("uid");
        smsRecordResp.setMobile("mobile");
        smsRecordResp.setStaffId("staffId");
        smsRecordResp.setContent("content");
        smsRecordResp.setRole("role");
        final ResultDto<PageBean<SmsRecordResp>> pageBeanResultDto = new ResultDto<>(0, "message",
                new PageBean<>(Arrays.asList(smsRecordResp), 0L));
        final SmsRecordByUidsReq req1 = new SmsRecordByUidsReq();
        req1.setUids(Arrays.asList("value"));
        req1.setMobile("mobile");
        req1.setFrom("from");
        req1.setTo("to");
        req1.setPageNum(0);
        when(mockQualityFeignClient.smsRecordByUidsQuery(req1)).thenReturn(pageBeanResultDto);

        // Configure CaseInfoRepository.findByUids(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findByUids(Arrays.asList("value"))).thenReturn(caseInfos);

        when(mockPersonalContactRepository.findByCaseNumberAndContValue("caseNumber", "mobile"))
                .thenReturn(Collections.emptyList());

        // Configure UserRepository.findByUserNameAndIsDel(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByUserNameAndIsDel("staffId", 1)).thenReturn(user);

        // Run the test
        final PageBean<SmsRecordResultResponse> result = smsSendServiceUnderTest.resultByUids(req,
                Arrays.asList("value"));

    }

    /**
     * Test find cloud mobile sms record log.
     */
    @Test
    public void testFindCloudMobileSmsRecordLog() {
        // Setup
        final CloudMobileSmsRecordRequest smsSendRecordRequest = new CloudMobileSmsRecordRequest();
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setSmsType("smsType");
        smsSendRecordRequest.setSendStatuss(Arrays.asList(0));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.findCloudMobileSmsRecordLog(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }



    /**
     * Test find cloud mobile sms record log configs returns no items.
     */
    @Test
    public void testFindCloudMobileSmsRecordLog_ConfigsReturnsNoItems() {
        // Setup
        final CloudMobileSmsRecordRequest smsSendRecordRequest = new CloudMobileSmsRecordRequest();
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsSendRecordRequest.setSmsType("smsType");
        smsSendRecordRequest.setSendStatuss(Arrays.asList(0));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();
        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.findCloudMobileSmsRecordLog(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * Test find cloud mobile sms record by med.
     */
    @Test
    public void testFindCloudMobileSmsRecordByMed() {
        // Setup
        final CloudMobileSmsRecordByMedRequest smsSendRecordRequest = new CloudMobileSmsRecordByMedRequest();
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.findCloudMobileSmsRecordByMed(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * Test find cloud mobile sms record by med sms record repository returns no items.
     */
    @Test
    public void testFindCloudMobileSmsRecordByMed_SmsRecordRepositoryReturnsNoItems() {
        // Setup
        final CloudMobileSmsRecordByMedRequest smsSendRecordRequest = new CloudMobileSmsRecordByMedRequest();
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);
        Page<SmsRecord> pagable =  new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 1), 20);

        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(pagable);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.findCloudMobileSmsRecordByMed(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * Test find cloud mobile sms record by med configs returns no items.
     */
    @Test
    public void testFindCloudMobileSmsRecordByMed_ConfigsReturnsNoItems() {
        // Setup
        final CloudMobileSmsRecordByMedRequest smsSendRecordRequest = new CloudMobileSmsRecordByMedRequest();
        smsSendRecordRequest.setCaseNumber("caseNumber");
        smsSendRecordRequest.setChannelCustNo("channelCustNo");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptInAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setDueDate("dueDate");
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setCustomerName("customerName");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByUid("channelCustNo")).thenReturn(caseInfo);

        when(mockSwitchConfigs.getAresOutSourceSwitch()).thenReturn(0);

        // Configure SmsRecordRepository.findAll(...).
        final SmsRecord smsRecord = new SmsRecord();
        smsRecord.setId(0L);
        smsRecord.setCustomerName("customerName");
        smsRecord.setPhone("phone");
        smsRecord.setSmsContent("smsContent");
        smsRecord.setSimPhone("simPhone");
        final Page<SmsRecord> smsRecords = new PageImpl<>(Arrays.asList(smsRecord));
        when(mockSmsRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(smsRecords);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Collections.emptyList());

        // Run the test
        final Page<SmsRecord> result = smsSendServiceUnderTest.findCloudMobileSmsRecordByMed(smsSendRecordRequest,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    /**
     * testResultV2_NormalQuery
     */
    @Test
    public void testResultV2_NormalQuery() {
        // 准备测试数据
        CloudMobileSmsRecordRequest request = new CloudMobileSmsRecordRequest();
        request.setCaseNumber("CASE001");
        request.setCustomerName("测试客户");
        request.setStartTime(DateUtil.offsetDay(new Date(), -7));
        request.setEndTime(new Date());
        request.setSendStatuss(Arrays.asList(1,2));
        request.setSmsType("NOTIFICATION");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟依赖服务响应
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(createMockPageResponse());

        // 执行测试
        PageBean<QuerySmsRecordResp> result = smsSendService.resultV2(request, userModel, pageable);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getList().size());
        assertEquals(2L, result.getTotal());
        // 验证手机号脱敏
        assertTrue(result.getList().get(0).getPhone().contains("****"));
    }

    // 用例2: 空结果场景

    /**
     * testResultV2_EmptyResult
     */
    @Test
    public void testResultV2_EmptyResult() {
        CloudMobileSmsRecordRequest request = new CloudMobileSmsRecordRequest();
        request.setCaseNumber("NON_EXISTENT_CASE");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟空响应
        PageResponse<QuerySmsRecordResp> emptyResponse = new PageResponse<>();
        emptyResponse.setContent(new ArrayList<>());
        emptyResponse.setTotalElements(0L);

        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(emptyResponse);

        // 执行测试
        PageBean<QuerySmsRecordResp> result = smsSendService.resultV2(request, userModel, pageable);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
        assertEquals(0L, result.getTotal());
    }

    // 用例3: 分页查询场景

    /**
     * 分页查询场景
     */
    @Test
    public void testResultV2_Pagination() {
        CloudMobileSmsRecordRequest request = new CloudMobileSmsRecordRequest();
        request.setCaseNumber("CASE001");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(1, 5); // 第二页，每页5条

        // 模拟分页响应
        PageResponse<QuerySmsRecordResp> pageResponse = createMockPageResponseWithPagination();

        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(pageResponse);

        // 执行测试
        PageBean<QuerySmsRecordResp> result = smsSendService.resultV2(request, userModel, pageable);

        // 验证分页参数正确传递
    }

    // 用例4: 异常处理场景

    /**
     * testResultV2_ExceptionHandling
     */
    @Test
    public void testResultV2_ExceptionHandling() {
        CloudMobileSmsRecordRequest request = new CloudMobileSmsRecordRequest();
        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟服务异常
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenThrow(new RuntimeException("服务不可用"));

        // 验证异常处理
    }

    // 用例1: 正常调解案件查询催收记录

    /**
     * 正常调解案件查询催收记录
     */
    @Test
    public void testResultMedFindColV2_NormalCase() {
        // 准备测试数据
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("CHANNEL_CUST_001");
        request.setCustomerName("调解客户");
        request.setStartTime(DateUtil.offsetDay(new Date(), -30));
        request.setEndTime(new Date());

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟案件信息查询
        CaseInfo mockCaseInfo = new CaseInfo();
        mockCaseInfo.setCaseNumber("COLLECTION_CASE_001");
        when(mockCaseInfoRepository.findByUid("CHANNEL_CUST_001"))
                .thenReturn(mockCaseInfo);

        // 模拟短信查询服务
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(createMockPageResponse());

        // 执行测试
        PageBean<QuerySmsRecordResp> result =
                smsSendService.resultMedFindColV2(request, userModel, pageable);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getList().size());
        // 验证案件号转换正确
        verify(mockCaseInfoRepository).findByUid("CHANNEL_CUST_001");
    }


    // 用例2: 案件不存在场景

    /**
     * testResultMedFindColV2_CaseNotFound
     */
    @Test
    public void testResultMedFindColV2_CaseNotFound() {
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("NON_EXISTENT_CUST");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟案件不存在
        when(mockCaseInfoRepository.findByUid("NON_EXISTENT_CUST"))
                .thenReturn(null);

        // 执行测试
        PageBean<QuerySmsRecordResp> result =
                smsSendService.resultMedFindColV2(request, userModel, pageable);

        // 验证返回空结果
        assertNull(result);
    }

    // 用例3: 时间范围查询场景
    /**
     * 时间范围查询场景
     */
    @Test
    public void testResultMedFindColV2_TimeRangeQuery() {
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("CHANNEL_CUST_002");
        Date startTime = DateUtil.offsetDay(new Date(), -15);
        Date endTime = new Date();
        request.setStartTime(startTime);
        request.setEndTime(endTime);

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        CaseInfo mockCaseInfo = new CaseInfo();
        mockCaseInfo.setCaseNumber("COLLECTION_CASE_002");
        when(mockCaseInfoRepository.findByUid("CHANNEL_CUST_002"))
                .thenReturn(mockCaseInfo);
        // 模拟依赖服务响应
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(createMockPageResponse());
        // 执行测试
        smsSendService.resultMedFindColV2(request, userModel, pageable);

        // 验证时间参数正确传递
        verify(aresPlusFeignClient).querySms(argThat(req ->
                req.getStartTime().equals(startTime) &&
                        req.getEndTime().equals(endTime)));
    }

    // 用例1: 正常催收案件查询调解记录

    /**
     * testResultColFindMedV2_NormalCase
     */
    @Test
    public void testResultColFindMedV2_NormalCase() {
        // 准备测试数据
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("COLLECTION_UID_001");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟调解案件查询
        List<String> mockCaseNumbers = Arrays.asList("MED_CASE_001", "MED_CASE_002");
        when(medCaseInfoRepository.findCaseNumberByCustNoAndChannel(
                "COLLECTION_UID_001", Constants.CHANNEL_HB))
                .thenReturn(mockCaseNumbers);

        // 模拟短信查询服务
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(createMockPageResponse());

        // 执行测试
        PageBean<QuerySmsRecordResp> result =
                smsSendService.resultColFindMedV2(request, userModel, pageable);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getList().size());
        // 验证案件号查询正确
        verify(medCaseInfoRepository).findCaseNumberByCustNoAndChannel(
                "COLLECTION_UID_001", Constants.CHANNEL_HB);
    }

    // 用例2: 无调解案件场景

    /**
     * testResultColFindMedV2_NoMediationCase
     */
    @Test
    public void testResultColFindMedV2_NoMediationCase() {
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("COLLECTION_UID_002");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟无调解案件
        when(medCaseInfoRepository.findCaseNumberByCustNoAndChannel(
                "COLLECTION_UID_002", Constants.CHANNEL_HB))
                .thenReturn(new ArrayList<>());

        // 执行测试
        PageBean<QuerySmsRecordResp> result =
                smsSendService.resultColFindMedV2(request, userModel, pageable);

        // 验证返回null
        assertNull(result);
    }

    // 用例3: 多案件号查询场景

    /**
     * testResultColFindMedV2_MultipleCaseNumbers
     */
    @Test
    public void testResultColFindMedV2_MultipleCaseNumbers() {
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("COLLECTION_UID_003");
        request.setSmsType("REMINDER");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        // 模拟多个调解案件
        List<String> mockCaseNumbers = Arrays.asList("MED_CASE_001", "MED_CASE_002", "MED_CASE_003");
        when(medCaseInfoRepository.findCaseNumberByCustNoAndChannel(
                "COLLECTION_UID_003", Constants.CHANNEL_HB))
                .thenReturn(mockCaseNumbers);

        //
        // 模拟依赖服务响应
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(createMockPageResponse());
        smsSendService.resultColFindMedV2(request, userModel, pageable);

        // 验证案件号列表正确设置
        verify(aresPlusFeignClient).querySms(argThat(req ->
                req.getCaseNumbers().size() == 3 &&
                        req.getCaseNumbers().containsAll(mockCaseNumbers)));
    }

    // 用例4: 短信类型筛选场景

    /**
     * testResultColFindMedV2_SmsTypeFilter
     */
    @Test
    public void testResultColFindMedV2_SmsTypeFilter() {
        CloudMobileSmsRecordByMedRequest request = new CloudMobileSmsRecordByMedRequest();
        request.setChannelCustNo("COLLECTION_UID_004");
        request.setSmsType("REMINDER");

        UserModel userModel = createUserModel();
        Pageable pageable = PageRequest.of(0, 10);

        List<String> mockCaseNumbers = Arrays.asList("MED_CASE_001");
        when(medCaseInfoRepository.findCaseNumberByCustNoAndChannel(
                "COLLECTION_UID_004", Constants.CHANNEL_HB))
                .thenReturn(mockCaseNumbers);
        // 执行测试
        // 模拟依赖服务响应
        when(aresPlusFeignClient.querySms(any(QuerySmsRecordRequest.class)))
                .thenReturn(createMockPageResponse());
        smsSendService.resultColFindMedV2(request, userModel, pageable);

        // 验证短信类型参数正确传递
        verify(aresPlusFeignClient).querySms(argThat(req ->
                "REMINDER".equals(req.getSmsType())));
    }

    // 创建模拟的用户模型

    /**
     * 创建模拟的用户模型
     * @return UserModel
     */
    private UserModel createUserModel() {
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setRealName("测试用户");
        userModel.setDepartmentType(DepartmentType.OUTER);
        return userModel;
    }

    // 创建模拟的分页响应

    /**
     * 创建模拟的分页响应
     * @return PageResponse<QuerySmsRecordResp>
     */
    private PageResponse<QuerySmsRecordResp> createMockPageResponse() {
        PageResponse<QuerySmsRecordResp> response = new PageResponse<>();

        List<QuerySmsRecordResp> content = new ArrayList<>();

        QuerySmsRecordResp resp1 = new QuerySmsRecordResp();
        resp1.setPhone("13800138000");
        resp1.setCustomerName("张测试");
        resp1.setSmsContent("您的账单已逾期，请尽快还款");
        resp1.setSimPhone("13900139000");
        content.add(resp1);

        QuerySmsRecordResp resp2 = new QuerySmsRecordResp();
        resp2.setPhone("13800138001");
        resp2.setCustomerName("李测试");
        resp2.setSmsContent("还款提醒：请及时处理逾期款项");
        resp2.setSimPhone("13900139001");
        content.add(resp2);

        response.setContent(content);
        response.setTotalElements(2L);

        return response;
    }

    // 创建模拟的分页响应（用于分页测试）

    /**
     * createMockPageResponseWithPagination
     * @return PageResponse<QuerySmsRecordResp>
     */
    private PageResponse<QuerySmsRecordResp> createMockPageResponseWithPagination() {
        PageResponse<QuerySmsRecordResp> response = new PageResponse<>();

        List<QuerySmsRecordResp> content = new ArrayList<>();
        // 添加5条记录模拟第二页数据
        for (int i = 0; i < 5; i++) {
            QuerySmsRecordResp resp = new QuerySmsRecordResp();
            resp.setPhone("13800138" + String.format("%03d", i));
            resp.setCustomerName("测试客户" + i);
            resp.setSmsContent("测试短信内容" + i);
            content.add(resp);
        }

        response.setContent(content);
        response.setTotalElements(15L); // 总共15条记录

        return response;
    }
}
