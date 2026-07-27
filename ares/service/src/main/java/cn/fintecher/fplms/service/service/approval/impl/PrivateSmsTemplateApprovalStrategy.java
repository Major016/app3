package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.ApplyContentModel;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.repository.SmsTemplateRepository;
import cn.fintecher.fplms.service.service.PrivateSmsTemplateService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 私有短信模板审批
 *
 * @author shijianpeng
 */
@Service
public class PrivateSmsTemplateApprovalStrategy extends AbstractApprovalStrategy {
    @Resource
    private PrivateSmsTemplateService privateSmsTemplateService;
    @Resource
    private SmsTemplateRepository smsTemplateRepository;

    @Override
    public ApplyDetailResponse getApproval(String applyNo, UserModel userModel) {
        // 获取审批内容
        ApplyDetailResponse applyDetailResponse = super.getApproval(applyNo, userModel);
        // 获取审批内容
        SmsTemplate smsTemplate = smsTemplateRepository.queryByApplyNo(applyNo);
        if (smsTemplate != null) {
            // 设置审批内容
            ApplyContentModel applyContentModel = ApplyContentModel.builder()
                    .templateName(smsTemplate.getTemplateName())
                    .templateContent(smsTemplate.getTemplateContent())
                    .build();
            applyDetailResponse.setApplyContent(applyContentModel);
        }
        return applyDetailResponse;
    }

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        // 处理审批通过
        privateSmsTemplateService.dealApplyPass(approvalResultDTO.getApplyNo(), approvalResultDTO.getApplyStatus());
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        // 审批过期
        privateSmsTemplateService.overdueSmsTemplate(applyNo);
    }

    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        // 构建待审批消息
        return super.assemblePendingMsg(caseApplyRecord, NoticeMsgName.PRIVATE_SMS_TEMPLATE);
    }

}
