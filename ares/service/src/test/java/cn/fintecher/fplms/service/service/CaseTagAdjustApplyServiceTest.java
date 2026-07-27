package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseTagAdjustApply;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.TagModel;
import cn.fintecher.fplms.service.model.request.AllTagRequest;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.FindTagAdjustApplyRequest;
import cn.fintecher.fplms.service.model.request.TagSingleAdjustmentRequest;
import cn.fintecher.fplms.service.model.response.AllTagResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.batch.CaseTagAdjustApplyBatchRepository;
import cn.fintecher.fplms.service.repository.jdbc.CaseTagJdbcTemplate;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.fintecher.fplms.service.service.magic.MagicService;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseTagAdjustApplyServiceTest {

    @Mock
    private CaseTagAdjustApplyRepository mockCaseTagAdjustApplyRepository;
    @Mock
    private CaseApplyRecordService mockCaseApplyRecordService;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private UserTagRepository mockUserTagRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private TagLogRepository mockTagLogRepository;
    @Mock
    private UploadFileService mockUploadFileService;
    @Mock
    private CaseTagJdbcTemplate mockCaseTagJdbcTemplate;
    @Mock
    private MagicService mockMagicService;
    @Mock
    private FeaturehubService mockFeaturehubService;
    @Mock
    private Configs mockConfigs;
    @Mock
    private CaseTagAdjustApplyBatchRepository mockCaseTagAdjustApplyBatchRepository;
    @Mock
    private CaseInfoExtRepository mockCaseInfoExtRepository;

    @InjectMocks
    private CaseTagAdjustApplyService caseTagAdjustApplyServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(caseTagAdjustApplyServiceUnderTest, "baseUrl", "baseUrl");
    }

    @Test
    public void testSingleAdjustment() {
        // Setup
        final TagSingleAdjustmentRequest request = new TagSingleAdjustmentRequest();
        request.setCaseNumber("caseNumber");
        final TagModel tagModel = new TagModel();
        tagModel.setTagId(0L);
        tagModel.setTagName("tagName");
        request.setAddTags(Arrays.asList(tagModel));
        final TagModel tagModel1 = new TagModel();
        tagModel1.setTagId(0L);
        tagModel1.setTagName("tagName");
        request.setDelTags(Arrays.asList(tagModel1));
        request.setNote("note");

        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
//        when(mockCaseTagAdjustApplyRepository.exists(any(Predicate.class))).thenReturn(false);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyNo("applyNo");
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyDescription("note");
        request1.setCaseNumber("caseNumber");
        request1.setData("data");
//        when(mockCaseApplyRecordService.createApproval(request1, UserModel.builder()
//                .realName("agentName")
//                .userId(0L)
//                .userCode("userCode")
//                .handCode("agentCode")
//                .selectTenantCode("selectTenantCode")
//                .build())).thenReturn(applyResponse);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);


    }

    @Test(expected = CjjClientException.class)
    public void testSingleAdjustment_CaseTagAdjustApplyRepositoryExistsReturnsTrue() {
        // Setup
        final TagSingleAdjustmentRequest request = new TagSingleAdjustmentRequest();
        request.setCaseNumber("caseNumber");
        final TagModel tagModel = new TagModel();
        tagModel.setTagId(0L);
        tagModel.setTagName("tagName");
        request.setAddTags(Arrays.asList(tagModel));
        final TagModel tagModel1 = new TagModel();
        tagModel1.setTagId(0L);
        tagModel1.setTagName("tagName");
        request.setDelTags(Arrays.asList(tagModel1));
        request.setNote("note");

        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseTagAdjustApplyRepository.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        caseTagAdjustApplyServiceUnderTest.singleAdjustment(request, userModel);
    }


    @Test
    public void testUpdateApplyStatus() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagAdjustApplyRepository.findAll(...).
        final CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        caseTagAdjustApply.setApplyNo("applyNo");
        caseTagAdjustApply.setCaseNumber("caseNumber");
        caseTagAdjustApply.setCustomerName("customerName");
        caseTagAdjustApply.setPhoneNo("phoneNo");
        caseTagAdjustApply.setIdCard("idCard");
        caseTagAdjustApply.setAddTagIds("1");
        caseTagAdjustApply.setAddTagNames("addTagNames");
        caseTagAdjustApply.setDelTagIds("1");
        caseTagAdjustApply.setDelTagNames("delTagNames");
        caseTagAdjustApply.setNote("note");
        caseTagAdjustApply.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagAdjustApply.setIsUpload(CommonFlag.YES);
        caseTagAdjustApply.setAgentId(0L);
        caseTagAdjustApply.setAgentCode("agentCode");
        caseTagAdjustApply.setAgentName("agentName");
        caseTagAdjustApply.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setReviewerId(0L);
        caseTagAdjustApply.setReviewerCode("userCode");
        caseTagAdjustApply.setReviewerName("agentName");
        caseTagAdjustApply.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setTenantCode("selectTenantCode");
        final Iterable<CaseTagAdjustApply> caseTagAdjustApplies = Arrays.asList(caseTagAdjustApply);
        when(mockCaseTagAdjustApplyRepository.findAll(any(Predicate.class))).thenReturn(caseTagAdjustApplies);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(BooleanBuilder.class))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        // Configure UserTagRepository.findAllById(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final List<UserTag> userTags1 = Arrays.asList(userTag2);
//        when(mockUserTagRepository.findAllById(Arrays.asList(0L))).thenReturn(userTags1);

        // Configure UserTagRepository.saveAll(...).
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setCode("code");
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag3.setNote("note");
        userTag3.setPriority(0);
        userTag3.setDescription("tagName");
        userTag3.setSystemGroup(SystemGroup.MANUAL);
        userTag3.setProperty(CommonFlag.YES);
        userTag3.setTagLevel(TagLevel.AT);
        userTag3.setIsMaintain(CommonFlag.YES);
        userTag3.setExpireType(ExpireType.FOREVER);
        userTag3.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setExpirationMonth(1);
        userTag3.setIsSystem(CommonFlag.YES);
        userTag3.setAgentId(0L);
        userTag3.setAgentCode("agentCode");
        userTag3.setAgentName("agentName");
        userTag3.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setReviewerId(0L);
        userTag3.setReviewerCode("userCode");
        userTag3.setReviewerName("agentName");
        userTag3.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setTagSource(TagSourceCategory.SYSTEM);
        userTag3.setVisible(0);
        userTag3.setTenantCode("selectTenantCode");
        final List<UserTag> userTags2 = Arrays.asList(userTag3);
        final UserTag userTag4 = new UserTag();
        userTag4.setId(0L);
        userTag4.setCode("code");
        userTag4.setTagStatus(CommonState.ENABLED);
        userTag4.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag4.setNote("note");
        userTag4.setPriority(0);
        userTag4.setDescription("tagName");
        userTag4.setSystemGroup(SystemGroup.MANUAL);
        userTag4.setProperty(CommonFlag.YES);
        userTag4.setTagLevel(TagLevel.AT);
        userTag4.setIsMaintain(CommonFlag.YES);
        userTag4.setExpireType(ExpireType.FOREVER);
        userTag4.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag4.setExpirationMonth(1);
        userTag4.setIsSystem(CommonFlag.YES);
        userTag4.setAgentId(0L);
        userTag4.setAgentCode("agentCode");
        userTag4.setAgentName("agentName");
        userTag4.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag4.setReviewerId(0L);
        userTag4.setReviewerCode("userCode");
        userTag4.setReviewerName("agentName");
        userTag4.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag4.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag4.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag4.setTagSource(TagSourceCategory.SYSTEM);
        userTag4.setVisible(0);
        userTag4.setTenantCode("selectTenantCode");
        final List<UserTag> iterable = Arrays.asList(userTag4);
//        when(mockUserTagRepository.saveAll(iterable)).thenReturn(userTags2);

        // Run the test
        caseTagAdjustApplyServiceUnderTest.updateApplyStatus(ApplyStatus.PASS, "applyNo", userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testUpdateApplyStatus_CaseTagAdjustApplyRepositoryFindAllReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseTagAdjustApplyRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        caseTagAdjustApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);
    }



    @Test
    public void testUpdateApplyStatus_UserTagRepositoryFindUserTagSetByCaseIdReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagAdjustApplyRepository.findAll(...).
        final CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        caseTagAdjustApply.setApplyNo("applyNo");
        caseTagAdjustApply.setCaseNumber("caseNumber");
        caseTagAdjustApply.setCustomerName("customerName");
        caseTagAdjustApply.setPhoneNo("phoneNo");
        caseTagAdjustApply.setIdCard("idCard");
        caseTagAdjustApply.setAddTagIds("addTagIds");
        caseTagAdjustApply.setAddTagNames("addTagNames");
        caseTagAdjustApply.setDelTagIds("delTagIds");
        caseTagAdjustApply.setDelTagNames("delTagNames");
        caseTagAdjustApply.setNote("note");
        caseTagAdjustApply.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagAdjustApply.setIsUpload(CommonFlag.YES);
        caseTagAdjustApply.setAgentId(0L);
        caseTagAdjustApply.setAgentCode("agentCode");
        caseTagAdjustApply.setAgentName("agentName");
        caseTagAdjustApply.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setReviewerId(0L);
        caseTagAdjustApply.setReviewerCode("userCode");
        caseTagAdjustApply.setReviewerName("agentName");
        caseTagAdjustApply.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setTenantCode("selectTenantCode");
        final Iterable<CaseTagAdjustApply> caseTagAdjustApplies = Arrays.asList(caseTagAdjustApply);
        when(mockCaseTagAdjustApplyRepository.findAll(any(Predicate.class))).thenReturn(caseTagAdjustApplies);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(Collections.emptySet());

        // Configure UserTagRepository.findAllById(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        final List<UserTag> userTags = Arrays.asList(userTag1);
//        when(mockUserTagRepository.findAllById(Arrays.asList(0L))).thenReturn(userTags);

        // Configure UserTagRepository.saveAll(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final List<UserTag> userTags1 = Arrays.asList(userTag2);
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setCode("code");
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag3.setNote("note");
        userTag3.setPriority(0);
        userTag3.setDescription("tagName");
        userTag3.setSystemGroup(SystemGroup.MANUAL);
        userTag3.setProperty(CommonFlag.YES);
        userTag3.setTagLevel(TagLevel.AT);
        userTag3.setIsMaintain(CommonFlag.YES);
        userTag3.setExpireType(ExpireType.FOREVER);
        userTag3.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setExpirationMonth(1);
        userTag3.setIsSystem(CommonFlag.YES);
        userTag3.setAgentId(0L);
        userTag3.setAgentCode("agentCode");
        userTag3.setAgentName("agentName");
        userTag3.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setReviewerId(0L);
        userTag3.setReviewerCode("userCode");
        userTag3.setReviewerName("agentName");
        userTag3.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setTagSource(TagSourceCategory.SYSTEM);
        userTag3.setVisible(0);
        userTag3.setTenantCode("selectTenantCode");
        final List<UserTag> iterable = Arrays.asList(userTag3);
//        when(mockUserTagRepository.saveAll(iterable)).thenReturn(userTags1);

        // Run the test
        caseTagAdjustApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);


    }

    @Test
    public void testUpdateApplyStatus_UserTagRepositoryFindAllByIdReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagAdjustApplyRepository.findAll(...).
        final CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        caseTagAdjustApply.setApplyNo("applyNo");
        caseTagAdjustApply.setCaseNumber("caseNumber");
        caseTagAdjustApply.setCustomerName("customerName");
        caseTagAdjustApply.setPhoneNo("phoneNo");
        caseTagAdjustApply.setIdCard("idCard");
        caseTagAdjustApply.setAddTagIds("addTagIds");
        caseTagAdjustApply.setAddTagNames("addTagNames");
        caseTagAdjustApply.setDelTagIds("delTagIds");
        caseTagAdjustApply.setDelTagNames("delTagNames");
        caseTagAdjustApply.setNote("note");
        caseTagAdjustApply.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagAdjustApply.setIsUpload(CommonFlag.YES);
        caseTagAdjustApply.setAgentId(0L);
        caseTagAdjustApply.setAgentCode("agentCode");
        caseTagAdjustApply.setAgentName("agentName");
        caseTagAdjustApply.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setReviewerId(0L);
        caseTagAdjustApply.setReviewerCode("userCode");
        caseTagAdjustApply.setReviewerName("agentName");
        caseTagAdjustApply.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setTenantCode("selectTenantCode");
        final Iterable<CaseTagAdjustApply> caseTagAdjustApplies = Arrays.asList(caseTagAdjustApply);
        when(mockCaseTagAdjustApplyRepository.findAll(any(Predicate.class))).thenReturn(caseTagAdjustApplies);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

//        when(mockUserTagRepository.findAllById(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Configure UserTagRepository.saveAll(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final List<UserTag> userTags1 = Arrays.asList(userTag2);
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setCode("code");
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag3.setNote("note");
        userTag3.setPriority(0);
        userTag3.setDescription("tagName");
        userTag3.setSystemGroup(SystemGroup.MANUAL);
        userTag3.setProperty(CommonFlag.YES);
        userTag3.setTagLevel(TagLevel.AT);
        userTag3.setIsMaintain(CommonFlag.YES);
        userTag3.setExpireType(ExpireType.FOREVER);
        userTag3.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setExpirationMonth(1);
        userTag3.setIsSystem(CommonFlag.YES);
        userTag3.setAgentId(0L);
        userTag3.setAgentCode("agentCode");
        userTag3.setAgentName("agentName");
        userTag3.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setReviewerId(0L);
        userTag3.setReviewerCode("userCode");
        userTag3.setReviewerName("agentName");
        userTag3.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setTagSource(TagSourceCategory.SYSTEM);
        userTag3.setVisible(0);
        userTag3.setTenantCode("selectTenantCode");
        final List<UserTag> iterable = Arrays.asList(userTag3);
//        when(mockUserTagRepository.saveAll(iterable)).thenReturn(userTags1);

        // Run the test
        caseTagAdjustApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);


    }

    @Test
    public void testUpdateApplyStatus_UserTagRepositorySaveAllReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagAdjustApplyRepository.findAll(...).
        final CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        caseTagAdjustApply.setApplyNo("applyNo");
        caseTagAdjustApply.setCaseNumber("caseNumber");
        caseTagAdjustApply.setCustomerName("customerName");
        caseTagAdjustApply.setPhoneNo("phoneNo");
        caseTagAdjustApply.setIdCard("idCard");
        caseTagAdjustApply.setAddTagIds("addTagIds");
        caseTagAdjustApply.setAddTagNames("addTagNames");
        caseTagAdjustApply.setDelTagIds("delTagIds");
        caseTagAdjustApply.setDelTagNames("delTagNames");
        caseTagAdjustApply.setNote("note");
        caseTagAdjustApply.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagAdjustApply.setIsUpload(CommonFlag.YES);
        caseTagAdjustApply.setAgentId(0L);
        caseTagAdjustApply.setAgentCode("agentCode");
        caseTagAdjustApply.setAgentName("agentName");
        caseTagAdjustApply.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setReviewerId(0L);
        caseTagAdjustApply.setReviewerCode("userCode");
        caseTagAdjustApply.setReviewerName("agentName");
        caseTagAdjustApply.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setTenantCode("selectTenantCode");
        final Iterable<CaseTagAdjustApply> caseTagAdjustApplies = Arrays.asList(caseTagAdjustApply);
        when(mockCaseTagAdjustApplyRepository.findAll(any(Predicate.class))).thenReturn(caseTagAdjustApplies);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        // Configure UserTagRepository.findAllById(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final List<UserTag> userTags1 = Arrays.asList(userTag2);
//        when(mockUserTagRepository.findAllById(Arrays.asList(0L))).thenReturn(userTags1);

        // Configure UserTagRepository.saveAll(...).
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setCode("code");
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag3.setNote("note");
        userTag3.setPriority(0);
        userTag3.setDescription("tagName");
        userTag3.setSystemGroup(SystemGroup.MANUAL);
        userTag3.setProperty(CommonFlag.YES);
        userTag3.setTagLevel(TagLevel.AT);
        userTag3.setIsMaintain(CommonFlag.YES);
        userTag3.setExpireType(ExpireType.FOREVER);
        userTag3.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setExpirationMonth(1);
        userTag3.setIsSystem(CommonFlag.YES);
        userTag3.setAgentId(0L);
        userTag3.setAgentCode("agentCode");
        userTag3.setAgentName("agentName");
        userTag3.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setReviewerId(0L);
        userTag3.setReviewerCode("userCode");
        userTag3.setReviewerName("agentName");
        userTag3.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setTagSource(TagSourceCategory.SYSTEM);
        userTag3.setVisible(0);
        userTag3.setTenantCode("selectTenantCode");
        final List<UserTag> iterable = Arrays.asList(userTag3);
//        when(mockUserTagRepository.saveAll(iterable)).thenReturn(Collections.emptyList());

        // Run the test
        caseTagAdjustApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);


    }

    @Test
    public void testFindAllCaseTagAdjustApply() {
        // Setup
        final FindTagAdjustApplyRequest request = new FindTagAdjustApplyRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalId("personalId");
        request.setAgentName("agentName");
        request.setReviewerName("reviewerName");
        request.setApplyStatus(ApplyStatus.NOTAPPLY);

        // Configure CaseTagAdjustApplyRepository.findAll(...).
        final CaseTagAdjustApply caseTagAdjustApply = new CaseTagAdjustApply();
        caseTagAdjustApply.setApplyNo("applyNo");
        caseTagAdjustApply.setCaseNumber("caseNumber");
        caseTagAdjustApply.setCustomerName("customerName");
        caseTagAdjustApply.setPhoneNo("phoneNo");
        caseTagAdjustApply.setIdCard("idCard");
        caseTagAdjustApply.setAddTagIds("addTagIds");
        caseTagAdjustApply.setAddTagNames("addTagNames");
        caseTagAdjustApply.setDelTagIds("delTagIds");
        caseTagAdjustApply.setDelTagNames("delTagNames");
        caseTagAdjustApply.setNote("note");
        caseTagAdjustApply.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagAdjustApply.setIsUpload(CommonFlag.YES);
        caseTagAdjustApply.setAgentId(0L);
        caseTagAdjustApply.setAgentCode("agentCode");
        caseTagAdjustApply.setAgentName("agentName");
        caseTagAdjustApply.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setReviewerId(0L);
        caseTagAdjustApply.setReviewerCode("userCode");
        caseTagAdjustApply.setReviewerName("agentName");
        caseTagAdjustApply.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply.setTenantCode("selectTenantCode");
        final Page<CaseTagAdjustApply> caseTagAdjustApplies = new PageImpl<>(Arrays.asList(caseTagAdjustApply));
//        when(mockCaseTagAdjustApplyRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(caseTagAdjustApplies);

        // Run the test
        final Page<CaseTagAdjustApply> result = caseTagAdjustApplyServiceUnderTest.findAllCaseTagAdjustApply(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testFindAllCaseTagAdjustApply_CaseTagAdjustApplyRepositoryReturnsNoItems() {
        // Setup
        final FindTagAdjustApplyRequest request = new FindTagAdjustApplyRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalId("personalId");
        request.setAgentName("agentName");
        request.setReviewerName("reviewerName");
        request.setApplyStatus(ApplyStatus.NOTAPPLY);

//        when(mockCaseTagAdjustApplyRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<CaseTagAdjustApply> result = caseTagAdjustApplyServiceUnderTest.findAllCaseTagAdjustApply(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testFindAllCaseTags() {
        // Setup
        final AllTagRequest request = new AllTagRequest();
        request.setCaseNumber("caseNumber");
        request.setTagName("tagName");
        request.setMinReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMaxReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMinExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMaxExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMax("max");
        request.setTagSource(TagSourceCategory.SYSTEM);

        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure UserTagRepository.findOne(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final Optional<UserTag> userTag1 = Optional.of(userTag2);
//        when(mockUserTagRepository.findOne(any(Predicate.class))).thenReturn(userTag1);

//        when(mockMagicService.getValue("identifier", Arrays.asList("value"), new HashMap<>()))
//                .thenReturn(new HashMap<>());
//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());

        // Run the test
        final Page<AllTagResponse> result = caseTagAdjustApplyServiceUnderTest.findAllCaseTags(request,
                PageRequest.of(0, 1), userModel);

    }



    @Test
    public void testFindAllCaseTags_CaseTagJdbcTemplateReturnsNoItems() {
        // Setup
        final AllTagRequest request = new AllTagRequest();
        request.setCaseNumber("caseNumber");
        request.setTagName("tagName");
        request.setMinReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMaxReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMinExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMaxExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setMax("max");
        request.setTagSource(TagSourceCategory.SYSTEM);

        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagJdbcTemplate.pageQuery(...).
        final AllTagRequest request1 = new AllTagRequest();
        request1.setCaseNumber("caseNumber");
        request1.setTagName("tagName");
        request1.setMinReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request1.setMaxReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request1.setMinExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request1.setMaxExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request1.setMax("max");
        request1.setTagSource(TagSourceCategory.SYSTEM);
        when(mockCaseTagJdbcTemplate.pageQuery(request1)).thenReturn(Collections.emptyList());

        // Run the test
        final Page<AllTagResponse> result = caseTagAdjustApplyServiceUnderTest.findAllCaseTags(request,
                PageRequest.of(0, 1), userModel);

    }




    @Test
    public void testGetApplyByNo() {
        // Setup
        final CaseTagAdjustApply expectedResult = new CaseTagAdjustApply();
        expectedResult.setApplyNo("applyNo");
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setPhoneNo("phoneNo");
        expectedResult.setIdCard("idCard");
        expectedResult.setAddTagIds("addTagIds");
        expectedResult.setAddTagNames("addTagNames");
        expectedResult.setDelTagIds("delTagIds");
        expectedResult.setDelTagNames("delTagNames");
        expectedResult.setNote("note");
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setIsUpload(CommonFlag.YES);
        expectedResult.setAgentId(0L);
        expectedResult.setAgentCode("agentCode");
        expectedResult.setAgentName("agentName");
        expectedResult.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setReviewerId(0L);
        expectedResult.setReviewerCode("userCode");
        expectedResult.setReviewerName("agentName");
        expectedResult.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setTenantCode("selectTenantCode");

        // Configure CaseTagAdjustApplyRepository.findOne(...).
        final CaseTagAdjustApply caseTagAdjustApply1 = new CaseTagAdjustApply();
        caseTagAdjustApply1.setApplyNo("applyNo");
        caseTagAdjustApply1.setCaseNumber("caseNumber");
        caseTagAdjustApply1.setCustomerName("customerName");
        caseTagAdjustApply1.setPhoneNo("phoneNo");
        caseTagAdjustApply1.setIdCard("idCard");
        caseTagAdjustApply1.setAddTagIds("addTagIds");
        caseTagAdjustApply1.setAddTagNames("addTagNames");
        caseTagAdjustApply1.setDelTagIds("delTagIds");
        caseTagAdjustApply1.setDelTagNames("delTagNames");
        caseTagAdjustApply1.setNote("note");
        caseTagAdjustApply1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagAdjustApply1.setIsUpload(CommonFlag.YES);
        caseTagAdjustApply1.setAgentId(0L);
        caseTagAdjustApply1.setAgentCode("agentCode");
        caseTagAdjustApply1.setAgentName("agentName");
        caseTagAdjustApply1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply1.setReviewerId(0L);
        caseTagAdjustApply1.setReviewerCode("userCode");
        caseTagAdjustApply1.setReviewerName("agentName");
        caseTagAdjustApply1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagAdjustApply1.setTenantCode("selectTenantCode");
        final Optional<CaseTagAdjustApply> caseTagAdjustApply = Optional.of(caseTagAdjustApply1);
        when(mockCaseTagAdjustApplyRepository.findOne(any(Predicate.class))).thenReturn(caseTagAdjustApply);

        // Run the test
        final CaseTagAdjustApply result = caseTagAdjustApplyServiceUnderTest.getApplyByNo("applyNo");

    }

    @Test(expected = CjjClientException.class)
    public void testGetApplyByNo_CaseTagAdjustApplyRepositoryReturnsAbsent() {
        // Setup
        when(mockCaseTagAdjustApplyRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseTagAdjustApplyServiceUnderTest.getApplyByNo("applyNo");
    }

    @Test
    public void testGetCaseTags() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        final List<UserTag> expectedResult = Arrays.asList(userTag);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag1)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag2));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        // Configure UserTagRepository.findAll(...).
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setCode("code");
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag3.setNote("note");
        userTag3.setPriority(0);
        userTag3.setDescription("tagName");
        userTag3.setSystemGroup(SystemGroup.MANUAL);
        userTag3.setProperty(CommonFlag.YES);
        userTag3.setTagLevel(TagLevel.AT);
        userTag3.setIsMaintain(CommonFlag.YES);
        userTag3.setExpireType(ExpireType.FOREVER);
        userTag3.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setExpirationMonth(1);
        userTag3.setIsSystem(CommonFlag.YES);
        userTag3.setAgentId(0L);
        userTag3.setAgentCode("agentCode");
        userTag3.setAgentName("agentName");
        userTag3.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setReviewerId(0L);
        userTag3.setReviewerCode("userCode");
        userTag3.setReviewerName("agentName");
        userTag3.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setTagSource(TagSourceCategory.SYSTEM);
        userTag3.setVisible(0);
        userTag3.setTenantCode("selectTenantCode");
        final Iterable<UserTag> userTags1 = Arrays.asList(userTag3);
        when(mockUserTagRepository.findAll(any(Predicate.class))).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("identifier", Arrays.asList("value"), new HashMap<>()))
//                .thenReturn(new HashMap<>());
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Run the test
        final List<UserTag> result = caseTagAdjustApplyServiceUnderTest.getCaseTags("caseNumber", userModel);

    }

    @Test(expected = CjjClientException.class)
    public void testGetCaseTags_CaseInfoRepositoryReturnsAbsent() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseTagAdjustApplyServiceUnderTest.getCaseTags("caseNumber", userModel);
    }

    @Test
    public void testGetCaseTags_UserTagRepositoryFindUserTagSetByCaseIdReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        final List<UserTag> expectedResult = Arrays.asList(userTag);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag1)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(Collections.emptySet());

        // Configure UserTagRepository.findAll(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final Iterable<UserTag> userTags = Arrays.asList(userTag2);
        when(mockUserTagRepository.findAll(any(Predicate.class))).thenReturn(userTags);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("identifier", Arrays.asList("value"), new HashMap<>()))
//                .thenReturn(new HashMap<>());
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Run the test
        final List<UserTag> result = caseTagAdjustApplyServiceUnderTest.getCaseTags("caseNumber", userModel);

    }

    @Test
    public void testGetCaseTags_UserTagRepositoryFindAllReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        final List<UserTag> expectedResult = Arrays.asList(userTag);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag1)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag2));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        when(mockUserTagRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());
//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("identifier", Arrays.asList("value"), new HashMap<>()))
//                .thenReturn(new HashMap<>());
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Run the test
        final List<UserTag> result = caseTagAdjustApplyServiceUnderTest.getCaseTags("caseNumber", userModel);

    }

    @Test
    public void testGetCaseTags_ConfigsReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag.setNote("note");
        userTag.setPriority(0);
        userTag.setDescription("tagName");
        userTag.setSystemGroup(SystemGroup.MANUAL);
        userTag.setProperty(CommonFlag.YES);
        userTag.setTagLevel(TagLevel.AT);
        userTag.setIsMaintain(CommonFlag.YES);
        userTag.setExpireType(ExpireType.FOREVER);
        userTag.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setExpirationMonth(1);
        userTag.setIsSystem(CommonFlag.YES);
        userTag.setAgentId(0L);
        userTag.setAgentCode("agentCode");
        userTag.setAgentName("agentName");
        userTag.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setReviewerId(0L);
        userTag.setReviewerCode("userCode");
        userTag.setReviewerName("agentName");
        userTag.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag.setTagSource(TagSourceCategory.SYSTEM);
        userTag.setVisible(0);
        userTag.setTenantCode("selectTenantCode");
        final List<UserTag> expectedResult = Arrays.asList(userTag);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("identifier");
        caseInfo1.setCustomerName("customerName");
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag1.setNote("note");
        userTag1.setPriority(0);
        userTag1.setDescription("tagName");
        userTag1.setSystemGroup(SystemGroup.MANUAL);
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setTagLevel(TagLevel.AT);
        userTag1.setIsMaintain(CommonFlag.YES);
        userTag1.setExpireType(ExpireType.FOREVER);
        userTag1.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setExpirationMonth(1);
        userTag1.setIsSystem(CommonFlag.YES);
        userTag1.setAgentId(0L);
        userTag1.setAgentCode("agentCode");
        userTag1.setAgentName("agentName");
        userTag1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setReviewerId(0L);
        userTag1.setReviewerCode("userCode");
        userTag1.setReviewerName("agentName");
        userTag1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag1.setTagSource(TagSourceCategory.SYSTEM);
        userTag1.setVisible(0);
        userTag1.setTenantCode("selectTenantCode");
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag1)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setCode("code");
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag2.setNote("note");
        userTag2.setPriority(0);
        userTag2.setDescription("tagName");
        userTag2.setSystemGroup(SystemGroup.MANUAL);
        userTag2.setProperty(CommonFlag.YES);
        userTag2.setTagLevel(TagLevel.AT);
        userTag2.setIsMaintain(CommonFlag.YES);
        userTag2.setExpireType(ExpireType.FOREVER);
        userTag2.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setExpirationMonth(1);
        userTag2.setIsSystem(CommonFlag.YES);
        userTag2.setAgentId(0L);
        userTag2.setAgentCode("agentCode");
        userTag2.setAgentName("agentName");
        userTag2.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setReviewerId(0L);
        userTag2.setReviewerCode("userCode");
        userTag2.setReviewerName("agentName");
        userTag2.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag2.setTagSource(TagSourceCategory.SYSTEM);
        userTag2.setVisible(0);
        userTag2.setTenantCode("selectTenantCode");
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag2));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        // Configure UserTagRepository.findAll(...).
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setCode("code");
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setApplyStatus(ApplyStatus.NOTAPPLY);
        userTag3.setNote("note");
        userTag3.setPriority(0);
        userTag3.setDescription("tagName");
        userTag3.setSystemGroup(SystemGroup.MANUAL);
        userTag3.setProperty(CommonFlag.YES);
        userTag3.setTagLevel(TagLevel.AT);
        userTag3.setIsMaintain(CommonFlag.YES);
        userTag3.setExpireType(ExpireType.FOREVER);
        userTag3.setExpirationDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setExpirationMonth(1);
        userTag3.setIsSystem(CommonFlag.YES);
        userTag3.setAgentId(0L);
        userTag3.setAgentCode("agentCode");
        userTag3.setAgentName("agentName");
        userTag3.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setReviewerId(0L);
        userTag3.setReviewerCode("userCode");
        userTag3.setReviewerName("agentName");
        userTag3.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userTag3.setTagSource(TagSourceCategory.SYSTEM);
        userTag3.setVisible(0);
        userTag3.setTenantCode("selectTenantCode");
        final Iterable<UserTag> userTags1 = Arrays.asList(userTag3);
        when(mockUserTagRepository.findAll(any(Predicate.class))).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("identifier", Arrays.asList("value"), new HashMap<>()))
//                .thenReturn(new HashMap<>());
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Collections.emptyList());

        // Run the test
        final List<UserTag> result = caseTagAdjustApplyServiceUnderTest.getCaseTags("caseNumber", userModel);

    }

    @Test
    public void testDownloadCaseTemplate() throws Exception {
        // Setup
        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = caseTagAdjustApplyServiceUnderTest.downloadCaseTemplate();

    }

    @Test(expected = CjjServerException.class)
    public void testDownloadCaseTemplate_UploadFileServiceThrowsException() throws Exception {
        // Setup
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenThrow(Exception.class);

        // Run the test
        caseTagAdjustApplyServiceUnderTest.downloadCaseTemplate();
    }





    @Test
    public void testCaseTagAdjustApplyIsOverdue() {
        // Setup
        // Run the test
        caseTagAdjustApplyServiceUnderTest.caseTagAdjustApplyIsOverdue("applyNo");
    }
}
