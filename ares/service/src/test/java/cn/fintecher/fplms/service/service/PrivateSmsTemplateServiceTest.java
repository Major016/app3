package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ContentTypeEnum;
import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.PrivateSmsTemplateApplyRequest;
import cn.fintecher.fplms.service.model.request.PrivateSmsTemplateCheckRequest;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.SmsTemplateRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PrivateSmsTemplateServiceTest {

    @Mock
    private SmsTemplateRepository mockSmsTemplateRepository;
    @Mock
    private CaseApplyRecordService mockCaseApplyRecordService;
    @Mock
    private ConstantConfigService mockConstantConfigService;

    @InjectMocks
    private PrivateSmsTemplateService privateSmsTemplateServiceUnderTest;

    @Test
    public void testApplyTemplate() {
        // Setup
        final PrivateSmsTemplateApplyRequest request = new PrivateSmsTemplateApplyRequest();
        request.setId(0L);
        request.setTemplateName("applyDescription");
        request.setTemplateContent("templateContent");
        request.setChannel("channel");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure ConstantConfigService.findByParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("2");
        when(mockConstantConfigService.findByParamCode(anyString())).thenReturn(constantConfig);

        // Configure SmsTemplateRepository.findAll(...).
        final SmsTemplate smsTemplate = new SmsTemplate();
        smsTemplate.setId(0L);
        smsTemplate.setTemplateCode("templateCode");
        smsTemplate.setTemplateName("applyDescription");
        smsTemplate.setConfinedNumber(0);
        smsTemplate.setStartOverdue(0);
        smsTemplate.setEndOverdue(0);
        smsTemplate.setArchive(0);
        smsTemplate.setTemplateContent("templateContent");
        smsTemplate.setDeleteStatus(0);
        smsTemplate.setChannel("channel");
        smsTemplate.setDraftRelationId(0L);
        smsTemplate.setApplyNo("applyNo");
        smsTemplate.setOperatorId(0L);
        smsTemplate.setOperatorRealName("userName");
        smsTemplate.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsTemplate.setUpdatedId(0L);
        smsTemplate.setUpdatedRealName("userName");
        smsTemplate.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsTemplate.setTenantCode("selectTenantCode");
        smsTemplate.setContentType(ContentTypeEnum.TEMPLATE);
        smsTemplate.setPrivatization(SmsPrivatizationEnum.PRIVATE);
        final Iterable<SmsTemplate> smsTemplates = Arrays.asList(smsTemplate);
        when(mockSmsTemplateRepository.findAll(any(Predicate.class))).thenReturn(smsTemplates);

        when(mockSmsTemplateRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure SmsTemplateRepository.findById(...).
//        final SmsTemplate smsTemplate2 = new SmsTemplate();
//        smsTemplate2.setId(0L);
//        smsTemplate2.setTemplateCode("templateCode");
//        smsTemplate2.setTemplateName("applyDescription");
//        smsTemplate2.setConfinedNumber(0);
//        smsTemplate2.setStartOverdue(0);
//        smsTemplate2.setEndOverdue(0);
//        smsTemplate2.setArchive(0);
//        smsTemplate2.setTemplateContent("templateContent");
//        smsTemplate2.setDeleteStatus(0);
//        smsTemplate2.setChannel("channel");
//        smsTemplate2.setDraftRelationId(0L);
//        smsTemplate2.setApplyNo("applyNo");
//        smsTemplate2.setOperatorId(0L);
//        smsTemplate2.setOperatorRealName("userName");
//        smsTemplate2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate2.setUpdatedId(0L);
//        smsTemplate2.setUpdatedRealName("userName");
//        smsTemplate2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate2.setTenantCode("selectTenantCode");
//        smsTemplate2.setContentType(ContentTypeEnum.TEMPLATE);
//        smsTemplate2.setPrivatization(SmsPrivatizationEnum.PRIVATE);
//        final Optional<SmsTemplate> smsTemplate1 = Optional.of(smsTemplate2);
//        when(mockSmsTemplateRepository.findById(anyLong())).thenReturn(smsTemplate1);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyCategoryType("5");
        request1.setCaseIds(Arrays.asList(0L));
        request1.setApplyDescription("applyDescription");
        request1.setRelationId("relationId");
        when(mockCaseApplyRecordService.createApproval(any(CaseApplyRecordCommonRequest.class), any(UserModel.class))).thenReturn(applyResponse);

        // Run the test
        privateSmsTemplateServiceUnderTest.applyTemplate(request, userModel);


    }





    @Test
    public void testDealApplyPass() {
        // Setup
        // Configure SmsTemplateRepository.findAll(...).
//        final SmsTemplate smsTemplate = new SmsTemplate();
//        smsTemplate.setId(0L);
//        smsTemplate.setTemplateCode("templateCode");
//        smsTemplate.setTemplateName("applyDescription");
//        smsTemplate.setConfinedNumber(0);
//        smsTemplate.setStartOverdue(0);
//        smsTemplate.setEndOverdue(0);
//        smsTemplate.setArchive(0);
//        smsTemplate.setTemplateContent("templateContent");
//        smsTemplate.setDeleteStatus(0);
//        smsTemplate.setChannel("channel");
//        smsTemplate.setDraftRelationId(0L);
//        smsTemplate.setApplyNo("applyNo");
//        smsTemplate.setOperatorId(0L);
//        smsTemplate.setOperatorRealName("userName");
//        smsTemplate.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate.setUpdatedId(0L);
//        smsTemplate.setUpdatedRealName("userName");
//        smsTemplate.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate.setTenantCode("selectTenantCode");
//        smsTemplate.setContentType(ContentTypeEnum.TEMPLATE);
//        smsTemplate.setPrivatization(SmsPrivatizationEnum.PRIVATE);
//        final Iterable<SmsTemplate> smsTemplates = Arrays.asList(smsTemplate);
//        when(mockSmsTemplateRepository.findAll(new BooleanBuilder(null))).thenReturn(smsTemplates);

        // Configure SmsTemplateRepository.findById(...).
//        final SmsTemplate smsTemplate2 = new SmsTemplate();
//        smsTemplate2.setId(0L);
//        smsTemplate2.setTemplateCode("templateCode");
//        smsTemplate2.setTemplateName("applyDescription");
//        smsTemplate2.setConfinedNumber(0);
//        smsTemplate2.setStartOverdue(0);
//        smsTemplate2.setEndOverdue(0);
//        smsTemplate2.setArchive(0);
//        smsTemplate2.setTemplateContent("templateContent");
//        smsTemplate2.setDeleteStatus(0);
//        smsTemplate2.setChannel("channel");
//        smsTemplate2.setDraftRelationId(0L);
//        smsTemplate2.setApplyNo("applyNo");
//        smsTemplate2.setOperatorId(0L);
//        smsTemplate2.setOperatorRealName("userName");
//        smsTemplate2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate2.setUpdatedId(0L);
//        smsTemplate2.setUpdatedRealName("userName");
//        smsTemplate2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate2.setTenantCode("selectTenantCode");
//        smsTemplate2.setContentType(ContentTypeEnum.TEMPLATE);
//        smsTemplate2.setPrivatization(SmsPrivatizationEnum.PRIVATE);
//        final Optional<SmsTemplate> smsTemplate1 = Optional.of(smsTemplate2);
//        when(mockSmsTemplateRepository.findById(0L)).thenReturn(smsTemplate1);

        // Run the test
        privateSmsTemplateServiceUnderTest.dealApplyPass("applyNo", ApplyStatus.NOTAPPLY);


    }

    @Test
    public void testDealApplyPass_SmsTemplateRepositoryFindAllReturnsNoItems() {
        // Setup
//        when(mockSmsTemplateRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        privateSmsTemplateServiceUnderTest.dealApplyPass("applyNo", ApplyStatus.NOTAPPLY);

    }



    @Test
    public void testCheckTemplateModify() {
        // Setup
        final PrivateSmsTemplateCheckRequest request = new PrivateSmsTemplateCheckRequest();
        request.setType(0);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure ConstantConfigService.findByParamCode(...).
//        final ConstantConfig constantConfig = new ConstantConfig();
//        constantConfig.setId(0L);
//        constantConfig.setParamCode("paramCode");
//        constantConfig.setParamName("paramName");
//        constantConfig.setParamStatus(0);
//        constantConfig.setParamValue("paramValue");
//        when(mockConstantConfigService.findByParamCode("smsTemplateSaveLimit")).thenReturn(constantConfig);

        // Configure SmsTemplateRepository.findAll(...).
//        final SmsTemplate smsTemplate = new SmsTemplate();
//        smsTemplate.setId(0L);
//        smsTemplate.setTemplateCode("templateCode");
//        smsTemplate.setTemplateName("applyDescription");
//        smsTemplate.setConfinedNumber(0);
//        smsTemplate.setStartOverdue(0);
//        smsTemplate.setEndOverdue(0);
//        smsTemplate.setArchive(0);
//        smsTemplate.setTemplateContent("templateContent");
//        smsTemplate.setDeleteStatus(0);
//        smsTemplate.setChannel("channel");
//        smsTemplate.setDraftRelationId(0L);
//        smsTemplate.setApplyNo("applyNo");
//        smsTemplate.setOperatorId(0L);
//        smsTemplate.setOperatorRealName("userName");
//        smsTemplate.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate.setUpdatedId(0L);
//        smsTemplate.setUpdatedRealName("userName");
//        smsTemplate.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        smsTemplate.setTenantCode("selectTenantCode");
//        smsTemplate.setContentType(ContentTypeEnum.TEMPLATE);
//        smsTemplate.setPrivatization(SmsPrivatizationEnum.PRIVATE);
//        final Iterable<SmsTemplate> smsTemplates = Arrays.asList(smsTemplate);
//        when(mockSmsTemplateRepository.findAll(new BooleanBuilder(null))).thenReturn(smsTemplates);

        // Run the test
        final boolean result = privateSmsTemplateServiceUnderTest.checkTemplateModify(request, userModel);


    }

    @Test
    public void testCheckTemplateModify_SmsTemplateRepositoryReturnsNoItems() {
        // Setup
        final PrivateSmsTemplateCheckRequest request = new PrivateSmsTemplateCheckRequest();
        request.setType(0);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure ConstantConfigService.findByParamCode(...).
//        final ConstantConfig constantConfig = new ConstantConfig();
//        constantConfig.setId(0L);
//        constantConfig.setParamCode("paramCode");
//        constantConfig.setParamName("paramName");
//        constantConfig.setParamStatus(0);
//        constantConfig.setParamValue("paramValue");
//        when(mockConstantConfigService.findByParamCode("smsTemplateSaveLimit")).thenReturn(constantConfig);

//        when(mockSmsTemplateRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = privateSmsTemplateServiceUnderTest.checkTemplateModify(request, userModel);


    }

    @Test
    public void testOverdueSmsTemplate() {
        // Setup
        // Configure SmsTemplateRepository.queryByApplyNo(...).
        final SmsTemplate smsTemplate = new SmsTemplate();
        smsTemplate.setId(0L);
        smsTemplate.setTemplateCode("templateCode");
        smsTemplate.setTemplateName("applyDescription");
        smsTemplate.setConfinedNumber(0);
        smsTemplate.setStartOverdue(0);
        smsTemplate.setEndOverdue(0);
        smsTemplate.setArchive(0);
        smsTemplate.setTemplateContent("templateContent");
        smsTemplate.setDeleteStatus(0);
        smsTemplate.setChannel("channel");
        smsTemplate.setDraftRelationId(0L);
        smsTemplate.setApplyNo("applyNo");
        smsTemplate.setOperatorId(0L);
        smsTemplate.setOperatorRealName("userName");
        smsTemplate.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsTemplate.setUpdatedId(0L);
        smsTemplate.setUpdatedRealName("userName");
        smsTemplate.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        smsTemplate.setTenantCode("selectTenantCode");
        smsTemplate.setContentType(ContentTypeEnum.TEMPLATE);
        smsTemplate.setPrivatization(SmsPrivatizationEnum.PRIVATE);
        when(mockSmsTemplateRepository.queryByApplyNo("applyNo")).thenReturn(smsTemplate);

        // Run the test
        privateSmsTemplateServiceUnderTest.overdueSmsTemplate("applyNo");


    }

    @Test
    public void testOverdueSmsTemplate_SmsTemplateRepositoryQueryByApplyNoReturnsNull() {
        // Setup
        when(mockSmsTemplateRepository.queryByApplyNo("applyNo")).thenReturn(null);

        // Run the test
        privateSmsTemplateServiceUnderTest.overdueSmsTemplate("applyNo");

    }
}
