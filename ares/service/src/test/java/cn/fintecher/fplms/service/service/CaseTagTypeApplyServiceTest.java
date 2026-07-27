package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.CaseTypeSingleAdjustmentRequest;
import cn.fintecher.fplms.service.model.request.FindAllApplyRequest;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseTagTypeApplyServiceTest {

    @Mock
    private CaseTagTypeApplyRepository mockCaseTagTypeApplyRepository;
    @Mock
    private CaseApplyRecordService mockCaseApplyRecordService;
    @Mock
    private CaseAdjustTypeRepository mockCaseAdjustTypeRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private UserTagRepository mockUserTagRepository;
    @Mock
    private TagLogRepository mockTagLogRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;

    @InjectMocks
    private CaseTagTypeApplyService caseTagTypeApplyServiceUnderTest;

    @Test(expected = CjjClientException.class)
    public void testSingleAdjustment_ThrowsCjjClientException() {
        // Setup
        final CaseTypeSingleAdjustmentRequest request = new CaseTypeSingleAdjustmentRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalId("personalId");
        request.setTypeId(0L);
        request.setTypeName("typeName");
        request.setNote("applyDescription");

        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .deptNo("deptNo")
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagTypeApplyRepository.findOne(...).
        final CaseTagTypeApply caseTagTypeApply1 = new CaseTagTypeApply();
        caseTagTypeApply1.setApplyNo("applyNo");
        caseTagTypeApply1.setCaseNumber("caseNumber");
        caseTagTypeApply1.setPhoneNo("customerName");
        caseTagTypeApply1.setIdCard("idCard");
        caseTagTypeApply1.setTypeId(0L);
        caseTagTypeApply1.setTypeName("typeName");
        caseTagTypeApply1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagTypeApply1.setAgentId(0L);
        caseTagTypeApply1.setAgentCode("agentCode");
        caseTagTypeApply1.setAgentName("agentName");
        caseTagTypeApply1.setDepartmentId(0L);
        caseTagTypeApply1.setDepartmentNo("deptNo");
        caseTagTypeApply1.setDepartmentName("deptName");
        caseTagTypeApply1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setReviewerId(0L);
        caseTagTypeApply1.setReviewerCode("userCode");
        caseTagTypeApply1.setReviewerName("agentName");
        caseTagTypeApply1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setTenantCode("selectTenantCode");
        final Optional<CaseTagTypeApply> caseTagTypeApply = Optional.of(caseTagTypeApply1);
//        when(mockCaseTagTypeApplyRepository.findOne(new BooleanBuilder(null))).thenReturn(caseTagTypeApply);

        // Run the test
        caseTagTypeApplyServiceUnderTest.singleAdjustment(request, userModel);
    }

    @Test
    public void testSingleAdjustment_CaseTagTypeApplyRepositoryFindOneReturnsAbsent() {
        // Setup
        final CaseTypeSingleAdjustmentRequest request = new CaseTypeSingleAdjustmentRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalId("personalId");
        request.setTypeId(0L);
        request.setTypeName("typeName");
        request.setNote("applyDescription");
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .deptNo("deptNo")
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
//        when(mockCaseTagTypeApplyRepository.findOne(new BooleanBuilder(null))).thenReturn(Optional.empty());

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setCustomerName("phoneNo");
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setPriority(0);
        userTag.setDescription("currentMaxAt");
        userTag.setTagLevel(TagLevel.AT);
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
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseApplyRecordService.createApproval(...).
        final ApplyResponse applyResponse = ApplyResponse.returnApplyResponse("applyNo");
        final CaseApplyRecordCommonRequest request1 = new CaseApplyRecordCommonRequest();
        request1.setApplyNo("applyNo");
        request1.setApplyCategory(ApplyCategory.CASE_STOP);
        request1.setApplyDescription("applyDescription");
        request1.setCaseNumber("caseNumber");
        request1.setData("data");
        when(mockCaseApplyRecordService.createApproval(any(CaseApplyRecordCommonRequest.class), any(UserModel.class))).thenReturn(applyResponse);

        // Run the test
        caseTagTypeApplyServiceUnderTest.singleAdjustment(request, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testSingleAdjustment_CaseInfoRepositoryReturnsAbsent() {
        // Setup
        final CaseTypeSingleAdjustmentRequest request = new CaseTypeSingleAdjustmentRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalId("personalId");
        request.setTypeId(0L);
        request.setTypeName("typeName");
        request.setNote("applyDescription");

        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .deptNo("deptNo")
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
//        when(mockCaseTagTypeApplyRepository.findOne(new BooleanBuilder(null))).thenReturn(Optional.empty());
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseTagTypeApplyServiceUnderTest.singleAdjustment(request, userModel);
    }

    @Test
    public void testUpdateApplyStatus() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .deptNo("deptNo")
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagTypeApplyRepository.findOne(...).
        final CaseTagTypeApply caseTagTypeApply1 = new CaseTagTypeApply();
        caseTagTypeApply1.setApplyNo("applyNo");
        caseTagTypeApply1.setCaseNumber("caseNumber");
        caseTagTypeApply1.setPhoneNo("customerName");
        caseTagTypeApply1.setIdCard("idCard");
        caseTagTypeApply1.setTypeId(0L);
        caseTagTypeApply1.setTypeName("typeName");
        caseTagTypeApply1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagTypeApply1.setAgentId(0L);
        caseTagTypeApply1.setAgentCode("agentCode");
        caseTagTypeApply1.setAgentName("agentName");
        caseTagTypeApply1.setDepartmentId(0L);
        caseTagTypeApply1.setDepartmentNo("deptNo");
        caseTagTypeApply1.setDepartmentName("deptName");
        caseTagTypeApply1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setReviewerId(0L);
        caseTagTypeApply1.setReviewerCode("userCode");
        caseTagTypeApply1.setReviewerName("agentName");
        caseTagTypeApply1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setTenantCode("selectTenantCode");
        final Optional<CaseTagTypeApply> caseTagTypeApply = Optional.of(caseTagTypeApply1);
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(caseTagTypeApply);

        // Configure CaseAdjustTypeRepository.findById(...).
        final CaseAdjustType caseAdjustType1 = new CaseAdjustType();
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setPriority(0);
        userTag.setDescription("currentMaxAt");
        userTag.setTagLevel(TagLevel.AT);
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
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAdjustType1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setPriority(0);
        userTag1.setDescription("currentMaxAt");
        userTag1.setTagLevel(TagLevel.AT);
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
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAdjustType1.setDelTags(new HashSet<>(Arrays.asList(userTag1)));
        final Optional<CaseAdjustType> caseAdjustType = Optional.of(caseAdjustType1);
//        when(mockCaseAdjustTypeRepository.findById(0L)).thenReturn(caseAdjustType);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setCustomerName("phoneNo");
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setPriority(0);
        userTag2.setDescription("currentMaxAt");
        userTag2.setTagLevel(TagLevel.AT);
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
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag2)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag3 = new UserTag();
        userTag3.setId(0L);
        userTag3.setTagStatus(CommonState.ENABLED);
        userTag3.setPriority(0);
        userTag3.setDescription("currentMaxAt");
        userTag3.setTagLevel(TagLevel.AT);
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
        userTag3.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag3));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        // Run the test
        caseTagTypeApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testUpdateApplyStatus_CaseTagTypeApplyRepositoryFindOneReturnsAbsent() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .deptNo("deptNo")
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseTagTypeApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);
    }




    @Test
    public void testUpdateApplyStatus_UserTagRepositoryFindUserTagSetByCaseIdReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("agentName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .deptNo("deptNo")
                .userCode("userCode")
                .handCode("agentCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure CaseTagTypeApplyRepository.findOne(...).
        final CaseTagTypeApply caseTagTypeApply1 = new CaseTagTypeApply();
        caseTagTypeApply1.setApplyNo("applyNo");
        caseTagTypeApply1.setCaseNumber("caseNumber");
        caseTagTypeApply1.setPhoneNo("customerName");
        caseTagTypeApply1.setIdCard("idCard");
        caseTagTypeApply1.setTypeId(0L);
        caseTagTypeApply1.setTypeName("typeName");
        caseTagTypeApply1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagTypeApply1.setAgentId(0L);
        caseTagTypeApply1.setAgentCode("agentCode");
        caseTagTypeApply1.setAgentName("agentName");
        caseTagTypeApply1.setDepartmentId(0L);
        caseTagTypeApply1.setDepartmentNo("deptNo");
        caseTagTypeApply1.setDepartmentName("deptName");
        caseTagTypeApply1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setReviewerId(0L);
        caseTagTypeApply1.setReviewerCode("userCode");
        caseTagTypeApply1.setReviewerName("agentName");
        caseTagTypeApply1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setTenantCode("selectTenantCode");
        final Optional<CaseTagTypeApply> caseTagTypeApply = Optional.of(caseTagTypeApply1);
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(caseTagTypeApply);

        // Configure CaseAdjustTypeRepository.findById(...).
        final CaseAdjustType caseAdjustType1 = new CaseAdjustType();
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setTagStatus(CommonState.ENABLED);
        userTag.setPriority(0);
        userTag.setDescription("currentMaxAt");
        userTag.setTagLevel(TagLevel.AT);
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
        userTag.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAdjustType1.setUserTags(new HashSet<>(Arrays.asList(userTag)));
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setTagStatus(CommonState.ENABLED);
        userTag1.setPriority(0);
        userTag1.setDescription("currentMaxAt");
        userTag1.setTagLevel(TagLevel.AT);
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
        userTag1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAdjustType1.setDelTags(new HashSet<>(Arrays.asList(userTag1)));
        final Optional<CaseAdjustType> caseAdjustType = Optional.of(caseAdjustType1);
//        when(mockCaseAdjustTypeRepository.findById(0L)).thenReturn(caseAdjustType);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setCustomerName("phoneNo");
        final UserTag userTag2 = new UserTag();
        userTag2.setId(0L);
        userTag2.setTagStatus(CommonState.ENABLED);
        userTag2.setPriority(0);
        userTag2.setDescription("currentMaxAt");
        userTag2.setTagLevel(TagLevel.AT);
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
        userTag2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setUserTags(new HashSet<>(Arrays.asList(userTag2)));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(Collections.emptySet());

        // Run the test
        caseTagTypeApplyServiceUnderTest.updateApplyStatus(ApplyStatus.NOTAPPLY, "applyNo", userModel);


    }

    @Test
    public void testOverdueCaseTagTypeApply() {
        // Setup
        // Configure CaseTagTypeApplyRepository.findOne(...).
        final CaseTagTypeApply caseTagTypeApply1 = new CaseTagTypeApply();
        caseTagTypeApply1.setApplyNo("applyNo");
        caseTagTypeApply1.setCaseNumber("caseNumber");
        caseTagTypeApply1.setPhoneNo("customerName");
        caseTagTypeApply1.setIdCard("idCard");
        caseTagTypeApply1.setTypeId(0L);
        caseTagTypeApply1.setTypeName("typeName");
        caseTagTypeApply1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagTypeApply1.setAgentId(0L);
        caseTagTypeApply1.setAgentCode("agentCode");
        caseTagTypeApply1.setAgentName("agentName");
        caseTagTypeApply1.setDepartmentId(0L);
        caseTagTypeApply1.setDepartmentNo("deptNo");
        caseTagTypeApply1.setDepartmentName("deptName");
        caseTagTypeApply1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setReviewerId(0L);
        caseTagTypeApply1.setReviewerCode("userCode");
        caseTagTypeApply1.setReviewerName("agentName");
        caseTagTypeApply1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setTenantCode("selectTenantCode");
        final Optional<CaseTagTypeApply> caseTagTypeApply = Optional.of(caseTagTypeApply1);
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(caseTagTypeApply);

        // Run the test
        caseTagTypeApplyServiceUnderTest.overdueCaseTagTypeApply("applyNo");


    }

    @Test
    public void testOverdueCaseTagTypeApply_CaseTagTypeApplyRepositoryFindOneReturnsAbsent() {
        // Setup
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseTagTypeApplyServiceUnderTest.overdueCaseTagTypeApply("applyNo");

    }

    @Test
    public void testFindAllApply() {
        // Setup
        final FindAllApplyRequest request = new FindAllApplyRequest();
        request.setTypeName("typeName");
        request.setAgentName("agentName");
        request.setReviewerName("reviewerName");
        request.setApplyStatus(ApplyStatus.NOTAPPLY);
        request.setTenantCode("tenantCode");

        // Configure CaseTagTypeApplyRepository.findAll(...).
        final CaseTagTypeApply caseTagTypeApply = new CaseTagTypeApply();
        caseTagTypeApply.setApplyNo("applyNo");
        caseTagTypeApply.setCaseNumber("caseNumber");
        caseTagTypeApply.setPhoneNo("customerName");
        caseTagTypeApply.setIdCard("idCard");
        caseTagTypeApply.setTypeId(0L);
        caseTagTypeApply.setTypeName("typeName");
        caseTagTypeApply.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagTypeApply.setAgentId(0L);
        caseTagTypeApply.setAgentCode("agentCode");
        caseTagTypeApply.setAgentName("agentName");
        caseTagTypeApply.setDepartmentId(0L);
        caseTagTypeApply.setDepartmentNo("deptNo");
        caseTagTypeApply.setDepartmentName("deptName");
        caseTagTypeApply.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply.setReviewerId(0L);
        caseTagTypeApply.setReviewerCode("userCode");
        caseTagTypeApply.setReviewerName("agentName");
        caseTagTypeApply.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply.setTenantCode("selectTenantCode");
        final Page<CaseTagTypeApply> caseTagTypeApplies = new PageImpl<>(Arrays.asList(caseTagTypeApply));
//        when(mockCaseTagTypeApplyRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(caseTagTypeApplies);

        // Run the test
        final Page<CaseTagTypeApply> result = caseTagTypeApplyServiceUnderTest.findAllApply(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testFindAllApply_CaseTagTypeApplyRepositoryReturnsNoItems() {
        // Setup
        final FindAllApplyRequest request = new FindAllApplyRequest();
        request.setTypeName("typeName");
        request.setAgentName("agentName");
        request.setReviewerName("reviewerName");
        request.setApplyStatus(ApplyStatus.NOTAPPLY);
        request.setTenantCode("tenantCode");

//        when(mockCaseTagTypeApplyRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<CaseTagTypeApply> result = caseTagTypeApplyServiceUnderTest.findAllApply(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetCaseTagApplyByNo() {
        // Setup
        final CaseTagTypeApply expectedResult = new CaseTagTypeApply();
        expectedResult.setApplyNo("applyNo");
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setPhoneNo("customerName");
        expectedResult.setIdCard("idCard");
        expectedResult.setTypeId(0L);
        expectedResult.setTypeName("typeName");
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setAgentId(0L);
        expectedResult.setAgentCode("agentCode");
        expectedResult.setAgentName("agentName");
        expectedResult.setDepartmentId(0L);
        expectedResult.setDepartmentNo("deptNo");
        expectedResult.setDepartmentName("deptName");
        expectedResult.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setReviewerId(0L);
        expectedResult.setReviewerCode("userCode");
        expectedResult.setReviewerName("agentName");
        expectedResult.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setTenantCode("selectTenantCode");

        // Configure CaseTagTypeApplyRepository.findOne(...).
        final CaseTagTypeApply caseTagTypeApply1 = new CaseTagTypeApply();
        caseTagTypeApply1.setApplyNo("applyNo");
        caseTagTypeApply1.setCaseNumber("caseNumber");
        caseTagTypeApply1.setPhoneNo("customerName");
        caseTagTypeApply1.setIdCard("idCard");
        caseTagTypeApply1.setTypeId(0L);
        caseTagTypeApply1.setTypeName("typeName");
        caseTagTypeApply1.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseTagTypeApply1.setAgentId(0L);
        caseTagTypeApply1.setAgentCode("agentCode");
        caseTagTypeApply1.setAgentName("agentName");
        caseTagTypeApply1.setDepartmentId(0L);
        caseTagTypeApply1.setDepartmentNo("deptNo");
        caseTagTypeApply1.setDepartmentName("deptName");
        caseTagTypeApply1.setMaintainDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setReviewerId(0L);
        caseTagTypeApply1.setReviewerCode("userCode");
        caseTagTypeApply1.setReviewerName("agentName");
        caseTagTypeApply1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTagTypeApply1.setTenantCode("selectTenantCode");
        final Optional<CaseTagTypeApply> caseTagTypeApply = Optional.of(caseTagTypeApply1);
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(caseTagTypeApply);

        // Run the test
        final CaseTagTypeApply result = caseTagTypeApplyServiceUnderTest.getCaseTagApplyByNo("applyNo");

    }

    @Test(expected = CjjClientException.class)
    public void testGetCaseTagApplyByNo_CaseTagTypeApplyRepositoryReturnsAbsent() {
        // Setup
        when(mockCaseTagTypeApplyRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseTagTypeApplyServiceUnderTest.getCaseTagApplyByNo("applyNo");
    }
}
