package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Example;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseStopRemoveApprovalStrategyTest {

    @Mock
    private CasePauseActiveService mockCasePauseActiveService;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;

    @InjectMocks
    private CaseStopRemoveApprovalStrategy caseStopRemoveApprovalStrategyUnderTest;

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

        // Run the test
        caseStopRemoveApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);

        // Verify the results
        verify(mockCasePauseActiveService).caseStopRemoveComplete("applyNo", UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build());
    }

    @Test
    public void testDoBusinessAfterOverdue() {
        // Setup
        // Run the test
        caseStopRemoveApprovalStrategyUnderTest.doBusinessAfterOverdue("applyNo");

        // Verify the results
        verify(mockCasePauseActiveService).overdueCaseStopRemove("applyNo");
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
        expectedResult.setUid("uid");
        expectedResult.setNoticeType(MsgNoticeType.TASK);
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setMsgType(NoticeMsgType.APPROVE);
        expectedResult.setMsgName(NoticeMsgName.PAUSE_CASE);
        expectedResult.setMsgContent("msgContent");
        expectedResult.setMsgStatus(NoticeMsgStatus.READ);
        expectedResult.setUserId(0L);
        expectedResult.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setIsDelete(0);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfoRecord1.setCaseInfo(caseInfo);
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
//        when(mockCaseInfoRecordRepository.findOne((Example<CaseInfoRecord>) null)).thenReturn(caseInfoRecord);

        // Run the test
        final MsgNotice result = caseStopRemoveApprovalStrategyUnderTest.buildPendingMsg(caseApplyRecord);
    }

    @Test
    public void testBuildPendingMsg_CaseInfoRecordRepositoryReturnsAbsent() {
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

//        when(mockCaseInfoRecordRepository.findOne((Example<CaseInfoRecord>) null)).thenReturn(Optional.empty());

        // Run the test
        final MsgNotice result = caseStopRemoveApprovalStrategyUnderTest.buildPendingMsg(caseApplyRecord);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testBuildOverdueMsg() {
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
        expectedResult.setUid("uid");
        expectedResult.setNoticeType(MsgNoticeType.TASK);
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setMsgType(NoticeMsgType.APPROVE);
        expectedResult.setMsgName(NoticeMsgName.PAUSE_CASE);
        expectedResult.setMsgContent("msgContent");
        expectedResult.setMsgStatus(NoticeMsgStatus.READ);
        expectedResult.setUserId(0L);
        expectedResult.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setIsDelete(0);

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setCustomerName("customerName");
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne((Example<CaseInfo>) null)).thenReturn(caseInfo);

        // Run the test
        final MsgNotice result = caseStopRemoveApprovalStrategyUnderTest.buildOverdueMsg(caseApplyRecord);
    }

    @Test
    public void testBuildOverdueMsg_CaseInfoRepositoryReturnsAbsent() {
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
        expectedResult.setUid("uid");
        expectedResult.setNoticeType(MsgNoticeType.TASK);
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setMsgType(NoticeMsgType.APPROVE);
        expectedResult.setMsgName(NoticeMsgName.PAUSE_CASE);
        expectedResult.setMsgContent("msgContent");
        expectedResult.setMsgStatus(NoticeMsgStatus.READ);
        expectedResult.setUserId(0L);
        expectedResult.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setIsDelete(0);

//        when(mockCaseInfoRepository.findOne((Example<CaseInfo>) null)).thenReturn(Optional.empty());

        // Run the test
        final MsgNotice result = caseStopRemoveApprovalStrategyUnderTest.buildOverdueMsg(caseApplyRecord);
    }
}
