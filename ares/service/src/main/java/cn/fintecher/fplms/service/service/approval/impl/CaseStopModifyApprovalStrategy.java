package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 客户停催修改审批
 *
 * @author shijianpeng
 */
@Service
public class CaseStopModifyApprovalStrategy extends AbstractApprovalStrategy {
    @Resource
    private CasePauseActiveService casePauseActiveService;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        // 停催修改完成
        casePauseActiveService.caseStopUpdateComplete(approvalResultDTO.getApplyNo(), userModel);
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
    }


    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        String caseNumber = caseApplyRecord.getCaseNumber();
        if (StringUtils.isBlank(caseNumber)) {
            logger.info("caseNumber is null,applyNo:{}", caseApplyRecord.getApplyNo());
            return null;
        }
        // 查询案件信息
        Optional<CaseInfoRecord> caseInfoRecordRepositoryOne = caseInfoRecordRepository.findOne(
                QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber)
        );
        if (!caseInfoRecordRepositoryOne.isPresent()) {
            logger.info("caseInfoRecord is null,applyNo:{}", caseApplyRecord.getApplyNo());
            return null;
        }
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepositoryOne.get();
        String customerName = caseInfoRecord.getCaseInfo().getCustomerName();
        // 封装消息
        MsgNotice msgNotice= super.assemblePendingMsg(caseApplyRecord, this.getNoticeMsgName(caseApplyRecord.getApplyCategory()));
        msgNotice.setCaseNumber(caseNumber);
        msgNotice.setCustomerName(customerName);
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        return msgNotice;
    }

    /**
     * 获取消息类型
     *
     * @param applyCategory applyCategory
     * @return NoticeMsgName
     */
    private NoticeMsgName getNoticeMsgName(ApplyCategory applyCategory) {
        // 停催修改
        return ApplyCategory.CASE_STOP_MODIFY.equals(applyCategory) ?
                NoticeMsgName.CASE_STOP_MODIFY : NoticeMsgName.CASE_MEDIATE_MODIFY;
    }

}
