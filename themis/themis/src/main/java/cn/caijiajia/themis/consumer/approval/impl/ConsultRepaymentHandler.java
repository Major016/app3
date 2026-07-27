package cn.caijiajia.themis.consumer.approval.impl;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.service.law.ConsultRepaymentService;
import cn.caijiajia.themis.consumer.approval.ApprovalResultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * The type Consult repayment handler.
 *
 * @author liuxiang2640
 * @date 2023 /11/10 description: 协商还款审批结果处理器
 */
@Component
@Slf4j
public class ConsultRepaymentHandler implements ApprovalResultHandler {

    @Resource
    private ConsultRepaymentService consultRepaymentService;

    @Override
    public void handle(ApprovalResultResp approvalResultResp) {
        try {
            consultRepaymentService.consumeApprovalResult(approvalResultResp);
        } catch (Exception e) {
            log.error("error,resp:{}", approvalResultResp, e);
        }
    }
}
