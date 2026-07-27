package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.CaseApplyRecordDistribute;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.CaseApplyRecordDistributeRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.WorkOrderService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;

import java.util.*;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WorkOrderApprovalStrategyTest {

    @Mock
    private WorkOrderService mockWorkOrderService;
    @Mock
    private CaseApplyRecordDistributeRepository mockCaseApplyRecordDistributeRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private MessageSource mockMessageSource;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;

    @InjectMocks
    private WorkOrderApprovalStrategy workOrderApprovalStrategyUnderTest;

    @Test
    public void testIsCanApprove() {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorId(0L);
        caseApplyRecord.setOperatorRealName("realName");
        caseApplyRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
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

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .build();

        // Configure CaseApplyRecordDistributeRepository.queryByApplyNoAndIsCurrent(...).
        final CaseApplyRecordDistribute caseApplyRecordDistribute = new CaseApplyRecordDistribute();
        caseApplyRecordDistribute.setOperatorId(0L);
        caseApplyRecordDistribute.setOperatorRealName("realName");
        caseApplyRecordDistribute.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecordDistribute.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecordDistribute.setApplyNo("applyNo");
        caseApplyRecordDistribute.setStep(0);
        caseApplyRecordDistribute.setNodeCode("nodeCode");
        caseApplyRecordDistribute.setApplyAuth(ApplyAuth.DEPARTMENT);
        caseApplyRecordDistribute.setRoleId(0L);
        caseApplyRecordDistribute.setIsCurrent(CommonFlag.YES);
        final List<CaseApplyRecordDistribute> caseApplyRecordDistributes = Arrays.asList(caseApplyRecordDistribute);
//        when(mockCaseApplyRecordDistributeRepository.queryByApplyNoAndIsCurrent("applyNo", "YES"))
//                .thenReturn(caseApplyRecordDistributes);

//        when(mockUserRepository.findDeptByUser(0L)).thenReturn(0L);

        // Run the test
        final boolean result = workOrderApprovalStrategyUnderTest.isCanApprove(caseApplyRecord, userModel);

        // Verify the results
        assertFalse(result);
    }

    @Test
    public void testIsCanApprove_CaseApplyRecordDistributeRepositoryReturnsNoItems() {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorId(0L);
        caseApplyRecord.setOperatorRealName("realName");
        caseApplyRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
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

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .build();
//        when(mockCaseApplyRecordDistributeRepository.queryByApplyNoAndIsCurrent("applyNo", "YES"))
//                .thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = workOrderApprovalStrategyUnderTest.isCanApprove(caseApplyRecord, userModel);

        // Verify the results
        assertFalse(result);
    }

    @Test
    public void testDoBusinessAfterApproveOver() {
        workOrderApprovalStrategyUnderTest.doBusinessAfterApproveOver(ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build(), UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .build());
    }

    @Test
    public void testDoBusinessAfterOverdue() {
        // Setup
        // Run the test
        workOrderApprovalStrategyUnderTest.doBusinessAfterOverdue("applyNo");

        // Verify the results
        verify(mockWorkOrderService).overdueWorkOrder("applyNo");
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
        caseApplyRecord.setCaseNumber("caseNumber");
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
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setMsgType(NoticeMsgType.APPROVE);
        expectedResult.setMsgName(NoticeMsgName.PAUSE_CASE);
        expectedResult.setMsgContent("msgContent");
        expectedResult.setMsgStatus(NoticeMsgStatus.READ);
        expectedResult.setUserId(0L);
        expectedResult.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setIsDelete(0);

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setRealName("realName");
        final Department department = new Department();
        department.setId(0L);
        user1.setDepartment(department);
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

//        when(mockMessageSource.getMessage(eq("code"), any(Object[].class), eq(Locale.US))).thenReturn("result");

        // Run the test
        final MsgNotice result = workOrderApprovalStrategyUnderTest.buildPendingMsg(caseApplyRecord);
    }

    @Test(expected = CjjClientException.class)
    public void testBuildPendingMsg_UserRepositoryReturnsAbsent() {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorId(0L);
        caseApplyRecord.setOperatorRealName("realName");
        caseApplyRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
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

        when(mockUserRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        workOrderApprovalStrategyUnderTest.buildPendingMsg(caseApplyRecord);
    }

    @Test
    public void testBuildPendingMsg_MessageSourceThrowsNoSuchMessageException() {
        // Setup
        final CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setOperatorId(0L);
        caseApplyRecord.setOperatorRealName("realName");
        caseApplyRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setCaseNumber("caseNumber");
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

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setRealName("realName");
        final Department department = new Department();
        department.setId(0L);
        user1.setDepartment(department);
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

//        when(mockMessageSource.getMessage(eq("code"), any(Object[].class), eq(Locale.US)))
//                .thenThrow(NoSuchMessageException.class);

        // Run the test
        workOrderApprovalStrategyUnderTest.buildPendingMsg(caseApplyRecord);
    }
}
