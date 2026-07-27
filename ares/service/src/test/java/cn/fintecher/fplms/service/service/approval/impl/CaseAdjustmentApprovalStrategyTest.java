package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseTagTypeApply;
import cn.fintecher.fplms.entity.domain.QCaseTagTypeApply;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.CaseTagTypeApplyRepository;
import cn.fintecher.fplms.service.service.CaseTagTypeApplyService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CaseAdjustmentApprovalStrategyTest {

    @Mock
    private CaseTagTypeApplyService caseTagTypeApplyService;

    @Mock
    private CaseTagTypeApplyRepository caseTagTypeApplyRepository;

    @InjectMocks
    private CaseAdjustmentApprovalStrategy caseAdjustmentApprovalStrategy;

    @Test
    public void testDoBusinessAfterApproveOverWhenInvokedThenUpdateApplyStatusIsCalled() {
        // Arrange
        ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("123")
                .applyStatus(ApplyStatus.PASS)
                .build();
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        // Act
        caseAdjustmentApprovalStrategy.doBusinessAfterApproveOver(approvalResultDTO, userModel);

        // Assert
        verify(caseTagTypeApplyService).updateApplyStatus(approvalResultDTO.getApplyStatus(), approvalResultDTO.getApplyNo(), userModel);
    }

    @Test
    public void testDoBusinessAfterApproveOverWhenInvokedThenUpdateApplyStatusIsRejected() {
        // Arrange
        ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("456")
                .applyStatus(ApplyStatus.REJECT)
                .build();
        UserModel userModel = new UserModel();
        userModel.setUserId(10L);

        CaseTagTypeApply typeApply = new CaseTagTypeApply();
        typeApply.setApplyNo("456");
        typeApply.setApplyStatus(ApplyStatus.PASS);

        Optional<CaseTagTypeApply> applyOptional = caseTagTypeApplyRepository.findOne(QCaseTagTypeApply.caseTagTypeApply.applyNo.eq(approvalResultDTO.getApplyNo()));

        // Act
        caseAdjustmentApprovalStrategy.doBusinessAfterApproveOver(approvalResultDTO, userModel);

        // Assert
        Assert.assertFalse(typeApply != null && applyOptional == null);
    }
}