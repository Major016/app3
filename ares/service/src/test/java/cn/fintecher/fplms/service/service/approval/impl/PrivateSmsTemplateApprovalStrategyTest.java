package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.PrivateSmsTemplateService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.MessageSource;

import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PrivateSmsTemplateApprovalStrategyTest {

    @Mock
    private PrivateSmsTemplateService mockPrivateSmsTemplateService;
    @Mock
    private SmsTemplateRepository mockSmsTemplateRepository;
    @Mock
    private CaseApplyRecordRepository mockCaseApplyRecordRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private MessageSource mockMessageSource;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private MsgNoticeService msgNoticeService;
    @Mock
    private FlowTaskRepository flowTaskRepository;
    @Mock
    private FlowNodeRepository flowNodeRepository;
    @Mock
    private FlowNodeRoleRepository flowNodeRoleRepository;
    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    private CaseApplyRecordDistributeRepository caseApplyRecordDistributeRepository;
    @Mock
    private CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private PrivateSmsTemplateApprovalStrategy privateSmsTemplateApprovalStrategyUnderTest;

    @Test
    public void testGetApproval_SmsTemplateRepositoryReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();
        when(mockSmsTemplateRepository.queryByApplyNo("applyNo")).thenReturn(null);

        // Run the test
        final ApplyDetailResponse result = privateSmsTemplateApprovalStrategyUnderTest.getApproval("applyNo",
                userModel);

        // Verify the results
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

        // Run the test
        privateSmsTemplateApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);

        // Verify the results
        verify(mockPrivateSmsTemplateService).dealApplyPass("applyNo", ApplyStatus.NOTAPPLY);
    }

    @Test
    public void testDoBusinessAfterOverdue() {
        // Setup
        // Run the test
        privateSmsTemplateApprovalStrategyUnderTest.doBusinessAfterOverdue("applyNo");

        // Verify the results
        verify(mockPrivateSmsTemplateService).overdueSmsTemplate("applyNo");
    }

}
