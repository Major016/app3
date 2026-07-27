package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.service.CaseTagAdjustApplyService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 客户标签调整
 *
 * @author shijianpeng
 */
@Service
public class TagUserApprovalStrategy extends AbstractApprovalStrategy {
    @Resource
    private CaseTagAdjustApplyService caseTagAdjustApplyService;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        // 更新客户标签调整申请状态
        caseTagAdjustApplyService.updateApplyStatus(approvalResultDTO.getApplyStatus(), approvalResultDTO.getApplyNo(), userModel);
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        // 审批过期
        caseTagAdjustApplyService.caseTagAdjustApplyIsOverdue(applyNo);
    }

    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        String caseNumber = caseApplyRecord.getCaseNumber();
        if (StringUtils.isBlank(caseNumber)) {
            logger.info("caseNumber is null,applyNo:{}", caseApplyRecord.getApplyNo());
            return null;
        }
        // 获取客户信息
        Optional<CaseInfoRecord> caseInfoRecordRepositoryOne = caseInfoRecordRepository.findOne(
                QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber)
        );
        if (!caseInfoRecordRepositoryOne.isPresent()) {
            logger.info("caseInfoRecord is null,applyNo:{}", caseApplyRecord.getApplyNo());
            return null;
        }
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepositoryOne.get();
        String customerName = caseInfoRecord.getCaseInfo().getCustomerName();
        MsgNotice msgNotice= super.assemblePendingMsg(caseApplyRecord, NoticeMsgName.USER_TAG);
        msgNotice.setCaseNumber(caseNumber);
        msgNotice.setCustomerName(customerName);
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        return msgNotice;
    }
}
