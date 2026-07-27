package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 客户停催解除审批
 *
 * @author shijianpeng
 */
@Service
public class CaseStopRemoveApprovalStrategy extends AbstractApprovalStrategy {
    @Resource
    private CasePauseActiveService casePauseActiveService;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Resource
    private CaseInfoRepository caseInfoRepository;

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        // 客户停催解除
        casePauseActiveService.caseStopRemoveComplete(approvalResultDTO.getApplyNo(), userModel);
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        // 审批过期
        casePauseActiveService.overdueCaseStopRemove(applyNo);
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
        // 获取客户姓名
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepositoryOne.get();
        String customerName = caseInfoRecord.getCaseInfo().getCustomerName();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseNumber);
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCustomerName(customerName);
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(this.getNoticeMsgName(caseApplyRecord.getApplyCategory()));
        msgNotice.setMsgContent("客户\"" + customerName + "\"" + String.format(Constant.MSG_FORMAT, caseNumber) + "客户解除" + this.getStopOrMediateMsg(caseApplyRecord.getApplyCategory()) + "申请审批发起");
        return msgNotice;
    }

    @Override
    protected MsgNotice buildOverdueMsg(CaseApplyRecord caseApplyRecord) {
        // 获取客户信息
        String caseNumber = caseApplyRecord.getCaseNumber();
        Optional<CaseInfo> caseInfoRecordRepositoryOne = caseInfoRepository.findOne(
                QCaseInfo.caseInfo.caseNumber.eq(caseNumber)
        );
        CaseInfo caseInfoRecord = caseInfoRecordRepositoryOne.orElse(new CaseInfo());
        // 发送消息
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getUid());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCustomerName(caseInfoRecord.getCustomerName());
        msgNotice.setMsgName(this.getNoticeMsgName(caseApplyRecord.getApplyCategory()));
        msgNotice.setMsgContent("客户\"" + caseInfoRecord.getCustomerName() + "\""
                + String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseNumber()) + "客户解除" + this.getStopOrMediateMsg(caseApplyRecord.getApplyCategory()) + "申请审批拒绝");
        return msgNotice;
    }

    /**
     * 获取消息类型
     *
     * @param applyCategory applyCategory
     * @return NoticeMsgName
     */
    private NoticeMsgName getNoticeMsgName(ApplyCategory applyCategory) {
        return ApplyCategory.CASE_STOP_REMOVE.equals(applyCategory) ?
                NoticeMsgName.PAUSE_CASE_ACTIVE : NoticeMsgName.CASE_MEDIATE_REMOVE;
    }

    /**
     * 获取消息文字
     *
     * @param applyCategory applyCategory
     * @return NoticeMsgName
     */
    private String getStopOrMediateMsg(ApplyCategory applyCategory) {
        return ApplyCategory.CASE_STOP_REMOVE.equals(applyCategory) ?
                "停催" : "停调";
    }
}
