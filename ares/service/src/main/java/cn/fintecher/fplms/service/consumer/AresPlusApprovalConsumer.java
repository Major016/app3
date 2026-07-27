package cn.fintecher.fplms.service.consumer;

import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * 监听aresplusapproval消息
 */
@Slf4j
@Component
public class AresPlusApprovalConsumer {
    @Resource
    private CasePauseActiveService casePauseActiveService;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private UserRepository userRepository;

    /**
     * 客户停催审批之后
     *
     * @param approvalResultResp the call record result msg
     */
    public void caseStopAfterApprove(@Payload ApprovalResultResp approvalResultResp) {
        String applyNo = approvalResultResp.getApplyNo();
        String applyStatus = approvalResultResp.getApplyStatus();
        // 审批通过｜拒绝
        if (ApplyStatus.PASS.name().equals(applyStatus) || ApplyStatus.REJECT.name().equals(applyStatus)) {
            // 查询详情
            ApprovalDetailResp approval = aresPlusFeignClient.getApproval(applyNo);
            if (Objects.isNull(approval)) {
                log.error("AresPlusApprovalConsumer.caseStop.getApproval approval is null,applyNo:{}", applyNo);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批详情为空！");
            }
            // 查询审批操作人
            UserModel userModel = new UserModel();
            Long operatorId = approval.getOperatorId();
            Optional<User> userOptional = userRepository.findById(operatorId);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                // 操作人
                userModel.setUserId(user.getId());
                userModel.setUserName(user.getUserName());
                userModel.setRealName(user.getRealName());
            } else {
                // 系统
                userModel.setUserId(0L);
                userModel.setUserName(Constants.SYSTEM_STR);
                userModel.setRealName(Constants.SYSTEM_STR);
            }
            // 停催处理
            casePauseActiveService.caseStopComplete(applyNo, userModel);
            return;
        }
        if (ApplyStatus.OVERDUE.name().equals(applyStatus)) {
            // 审批过期
            casePauseActiveService.overdueStopCollection(applyNo);
        }
    }
}
