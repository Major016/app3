package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.ApplyFlowModel;
import cn.fintecher.fplms.service.model.CaseStopRecordModel;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CaseStopService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.MessageSource;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PhoneCaseStopRemoveApprovalStrategyTest {

    @Mock
    private CaseStopService mockCaseStopService;
    @Mock
    private StopCollectionRepository mockStopCollectionRepository;
    @Mock
    private StopCollectionRecordRepository mockStopCollectionRecordRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private CaseApplyRecordRepository mockCaseApplyRecordRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private MessageSource mockMessageSource;

    @InjectMocks
    private PhoneCaseStopRemoveApprovalStrategy phoneCaseStopRemoveApprovalStrategyUnderTest;

    @Test
    public void testGetApproval() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();
        final ApplyDetailResponse<List<CaseStopRecordModel>> expectedResult = new ApplyDetailResponse<>();
        expectedResult.setApplyNo("applyNo");
        expectedResult.setApplyCategory("applyCategory");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ApplyFlowModel applyFlowModel = new ApplyFlowModel();
        applyFlowModel.setStep(0);
        applyFlowModel.setRoleNames(Arrays.asList("value"));
        applyFlowModel.setOperatorRealName("realName");
        applyFlowModel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        applyFlowModel.setApplyStatus("applyCategory");
        applyFlowModel.setApprovalOpinion("approvalOpinion");
        expectedResult.setApplyFlows(Arrays.asList(applyFlowModel));
        expectedResult.setApplyUserDynamicDeptName("applyUserDynamicDeptName");
        final CaseStopRecordModel caseStopRecordModel = new CaseStopRecordModel();
        expectedResult.setData(Arrays.asList(caseStopRecordModel));

        // Configure CaseStopService.getCaseStopRecordModel(...).
        final CaseStopRecordModel caseStopRecordModel1 = new CaseStopRecordModel();
        caseStopRecordModel1.setCaseNumber("caseNumber");
        caseStopRecordModel1.setCustomerName("customerName");
        caseStopRecordModel1.setStopExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseStopRecordModel1.setApplyReason("applyReason");
        caseStopRecordModel1.setRemark("remark");
        final List<CaseStopRecordModel> caseStopRecordModels = Arrays.asList(caseStopRecordModel1);
//        when(mockCaseStopService.getCaseStopRecordModel("applyNo")).thenReturn(caseStopRecordModels);

        // Run the test
        final ApplyDetailResponse<List<CaseStopRecordModel>> result = phoneCaseStopRemoveApprovalStrategyUnderTest.getApproval(
                "applyNo", userModel);
    }

    @Test
    public void testGetApproval_CaseStopServiceReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();
        final ApplyDetailResponse<List<CaseStopRecordModel>> expectedResult = new ApplyDetailResponse<>();
        expectedResult.setApplyNo("applyNo");
        expectedResult.setApplyCategory("applyCategory");
        expectedResult.setApplyRealName("realName");
        expectedResult.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ApplyFlowModel applyFlowModel = new ApplyFlowModel();
        applyFlowModel.setStep(0);
        applyFlowModel.setRoleNames(Arrays.asList("value"));
        applyFlowModel.setOperatorRealName("realName");
        applyFlowModel.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        applyFlowModel.setApplyStatus("applyCategory");
        applyFlowModel.setApprovalOpinion("approvalOpinion");
        expectedResult.setApplyFlows(Arrays.asList(applyFlowModel));
        expectedResult.setApplyUserDynamicDeptName("applyUserDynamicDeptName");
        final CaseStopRecordModel caseStopRecordModel = new CaseStopRecordModel();
        expectedResult.setData(Arrays.asList(caseStopRecordModel));

//        when(mockCaseStopService.getCaseStopRecordModel("applyNo")).thenReturn(Collections.emptyList());

        // Run the test
        final ApplyDetailResponse<List<CaseStopRecordModel>> result = phoneCaseStopRemoveApprovalStrategyUnderTest.getApproval(
                "applyNo", userModel);
    }

    @Test
    public void testDoBusinessAfterApproveOver() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();

        // Configure StopCollectionRecordRepository.findByApplyNo(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setStopType("stopType");
        stopCollectionRecord.setApplyUserName("applyUserName");
        stopCollectionRecord.setApplyRealName("applyRealName");
        stopCollectionRecord.setFromSystem("fromSystem");
        stopCollectionRecord.setReason("reason");
        stopCollectionRecord.setRemark("remark");
        final List<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findByApplyNo("applyNo")).thenReturn(stopCollectionRecords);

        // Configure CaseStopService.getPersonalContacts(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockCaseStopService.getPersonalContacts(0L, "caseNumber")).thenReturn(personalContacts);

        // Configure StopCollectionRepository.findByContId(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus("status");
        stopCollection.setStopReason("reason");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("applyUserName");
        stopCollection.setRemoveRealName("applyRealName");
        stopCollection.setRemoveFromSystem("fromSystem");
        stopCollection.setRemoveReason("reason");
        stopCollection.setRemoveRemark("remark");
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
//        when(mockStopCollectionRepository.findByContId(Arrays.asList(0L), "stopType", "status"))
//                .thenReturn(stopCollections);

        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);
    }

    @Test
    public void testDoBusinessAfterApproveOver_StopCollectionRecordRepositoryReturnsNoItems() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();
        when(mockStopCollectionRecordRepository.findByApplyNo("applyNo")).thenReturn(Collections.emptyList());

        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);

        // Verify the results
    }

    @Test
    public void testDoBusinessAfterApproveOver_CaseStopServiceGetPersonalContactsReturnsNull() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();

        // Configure StopCollectionRecordRepository.findByApplyNo(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setStopType("stopType");
        stopCollectionRecord.setApplyUserName("applyUserName");
        stopCollectionRecord.setApplyRealName("applyRealName");
        stopCollectionRecord.setFromSystem("fromSystem");
        stopCollectionRecord.setReason("reason");
        stopCollectionRecord.setRemark("remark");
        final List<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findByApplyNo("applyNo")).thenReturn(stopCollectionRecords);

//        when(mockCaseStopService.getPersonalContacts(0L, "caseNumber")).thenReturn(null);

        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);
    }

    @Test
    public void testDoBusinessAfterApproveOver_CaseStopServiceGetPersonalContactsReturnsNoItems() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();

        // Configure StopCollectionRecordRepository.findByApplyNo(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setStopType("stopType");
        stopCollectionRecord.setApplyUserName("applyUserName");
        stopCollectionRecord.setApplyRealName("applyRealName");
        stopCollectionRecord.setFromSystem("fromSystem");
        stopCollectionRecord.setReason("reason");
        stopCollectionRecord.setRemark("remark");
        final List<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findByApplyNo("applyNo")).thenReturn(stopCollectionRecords);

//        when(mockCaseStopService.getPersonalContacts(0L, "caseNumber")).thenReturn(Collections.emptyList());

        // Configure StopCollectionRepository.findByContId(...).
        final StopCollection stopCollection = new StopCollection();
        stopCollection.setStopStatus("status");
        stopCollection.setStopReason("reason");
        stopCollection.setRemoveApplyStatus("status");
        stopCollection.setRemoveTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        stopCollection.setRemoveUserName("applyUserName");
        stopCollection.setRemoveRealName("applyRealName");
        stopCollection.setRemoveFromSystem("fromSystem");
        stopCollection.setRemoveReason("reason");
        stopCollection.setRemoveRemark("remark");
        final List<StopCollection> stopCollections = Arrays.asList(stopCollection);
//        when(mockStopCollectionRepository.findByContId(Arrays.asList(0L), "stopType", "status"))
//                .thenReturn(stopCollections);

        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);
    }

    @Test
    public void testDoBusinessAfterApproveOver_StopCollectionRepositoryFindByContIdReturnsNull() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();

        // Configure StopCollectionRecordRepository.findByApplyNo(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setStopType("stopType");
        stopCollectionRecord.setApplyUserName("applyUserName");
        stopCollectionRecord.setApplyRealName("applyRealName");
        stopCollectionRecord.setFromSystem("fromSystem");
        stopCollectionRecord.setReason("reason");
        stopCollectionRecord.setRemark("remark");
        final List<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findByApplyNo("applyNo")).thenReturn(stopCollectionRecords);

        // Configure CaseStopService.getPersonalContacts(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockCaseStopService.getPersonalContacts(0L, "caseNumber")).thenReturn(personalContacts);

//        when(mockStopCollectionRepository.findByContId(Arrays.asList(0L), "stopType", "status")).thenReturn(null);

        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);
    }

    @Test
    public void testDoBusinessAfterApproveOver_StopCollectionRepositoryFindByContIdReturnsNoItems() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();

        // Configure StopCollectionRecordRepository.findByApplyNo(...).
        final StopCollectionRecord stopCollectionRecord = new StopCollectionRecord();
        stopCollectionRecord.setCaseNumber("caseNumber");
        stopCollectionRecord.setContId(0L);
        stopCollectionRecord.setStopType("stopType");
        stopCollectionRecord.setApplyUserName("applyUserName");
        stopCollectionRecord.setApplyRealName("applyRealName");
        stopCollectionRecord.setFromSystem("fromSystem");
        stopCollectionRecord.setReason("reason");
        stopCollectionRecord.setRemark("remark");
        final List<StopCollectionRecord> stopCollectionRecords = Arrays.asList(stopCollectionRecord);
        when(mockStopCollectionRecordRepository.findByApplyNo("applyNo")).thenReturn(stopCollectionRecords);

        // Configure CaseStopService.getPersonalContacts(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPausePhoneDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personalContact.setPausePhoneDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockCaseStopService.getPersonalContacts(0L, "caseNumber")).thenReturn(personalContacts);

//        when(mockStopCollectionRepository.findByContId(Arrays.asList(0L), "stopType", "status"))
//                .thenReturn(Collections.emptyList());

        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);
    }

    @Test
    public void testDoBusinessAfterOverdue() {
        // Setup
        // Run the test
        phoneCaseStopRemoveApprovalStrategyUnderTest.doBusinessAfterOverdue("applyNo");
    }

    @Test
    public void testBuildPendingMsg() {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorId(0L);
        caseApplyRecord.setOperatorRealName("realName");
        caseApplyRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setApplyCategory(ApplyCategory.CASE_STOP);
        caseApplyRecord.setApplyUserId(0L);
        caseApplyRecord.setApplyRealName("realName");
        caseApplyRecord.setApplyUserDeptId(0L);
        caseApplyRecord.setApplyUserDeptName("deptName");
        caseApplyRecord.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyStatus(ApplyStatus.NOTAPPLY);
        caseApplyRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setStep(0);
        caseApplyRecord.setTaskCode("taskCode");
        caseApplyRecord.setOverdueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyUserDynamicDeptName("applyUserDynamicDeptName");

        final MsgNotice expectedResult = new MsgNotice();
        expectedResult.setNoticeType(MsgNoticeType.TASK);
        expectedResult.setMsgType(NoticeMsgType.APPROVE);
        expectedResult.setMsgName(NoticeMsgName.PAUSE_CASE);
        expectedResult.setMsgContent("msgContent");
        expectedResult.setMsgStatus(NoticeMsgStatus.READ);
        expectedResult.setUserId(0L);
        expectedResult.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setIsDelete(0);
        User user = new User();
        when(mockUserRepository.findById(caseApplyRecord.getApplyUserId())).thenReturn(Optional.of(user));

        // Run the test
        final MsgNotice result = phoneCaseStopRemoveApprovalStrategyUnderTest.buildPendingMsg(caseApplyRecord);
    }
}
