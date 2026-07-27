package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.service.OutSourceCheckService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 委外审批
 *
 * @author shijianpeng
 */
@Service
public class AdjustmentOutApprovalStrategy extends AbstractApprovalStrategy {
    @Resource
    private OutSourceCheckService outSourceCheckService;

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        // 委外审批
        outSourceCheckService.outSourceAllotCheck(approvalResultDTO.getApplyStatus(), approvalResultDTO.getApplyNo(), userModel);
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        // 审批过期
        outSourceCheckService.approvalExpire(applyNo);
    }

    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        // 组装消息
        return super.assemblePendingMsg(caseApplyRecord, NoticeMsgName.ADJUSTMENT_OUT);
    }
}
