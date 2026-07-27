package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.WorkOrderService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 工单
 *
 * @author shijianpeng
 */
@Service
public class WorkOrderApprovalStrategy extends AbstractApprovalStrategy {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private UserRepository userRepository;
    @Resource
    private MessageSource messageSource;

    @Override
    public boolean isCanApproveDepartment(CaseApplyRecord caseApplyRecord, UserModel userModel) {
        // 根据申请人，查询申请人机构
        Long applyUserDeptId = userRepository.findDeptByUser(caseApplyRecord.getApplyUserId());
        // 数据权限：当前所属机构下(+机构负责人)-机构及子机构下面所有人
        List<Long> deptAllUserId = Optional.ofNullable(userModel.getDeptAllUserId()).orElse(Collections.emptyList());
        // 数据权限：当前所属机构下-机构及子机构
        List<Long> subDeptIdList = Optional.ofNullable(userModel.getDeptIds()).orElse(Collections.emptyList());
        if (!deptAllUserId.contains(caseApplyRecord.getApplyUserId()) && !subDeptIdList.contains(applyUserDeptId)) {
            logger.info("not ContainsDept,applyNo:{},userId:{},deptAllUserId:{}", caseApplyRecord.getApplyNo(),
                    userModel.getUserId(), deptAllUserId);
            return false;
        }
        return true;
    }

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        // 工单过期
        workOrderService.overdueWorkOrder(applyNo);
    }

    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        // 获取申请人信息
        User user = userRepository.findById(caseApplyRecord.getApplyUserId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在"));
        Date now = new Date();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseApplyRecord.getCaseNumber());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.WORK_ORDER);
        String message = messageSource.getMessage(NoticeMsgName.WORK_ORDER.getMessageKey(NoticeMsgName.WORK_ORDER), null, Locale.CHINA);
        msgNotice.setMsgContent(user.getRealName() + "发起" + message + "，申请号：" + caseApplyRecord.getApplyNo() + "，请尽快审批！");
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
        msgNotice.setNoticeTime(now);
        msgNotice.setCreatedAt(now);
        msgNotice.setUpdatedAt(now);
        msgNotice.setIsDelete(0);
        return msgNotice;
    }
}
