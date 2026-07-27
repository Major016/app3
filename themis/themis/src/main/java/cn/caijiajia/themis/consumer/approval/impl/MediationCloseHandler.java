package cn.caijiajia.themis.consumer.approval.impl;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.consumer.approval.ApprovalResultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 调解结案
 *
 * @author qiumingli
 */
@Component
@Slf4j
public class MediationCloseHandler implements ApprovalResultHandler {
    @Resource
    private MediateCaseInfoService mediateCaseInfoService;

    @Override
    public void handle(ApprovalResultResp approvalResultResp) {
        try {
            // 调解结案
            mediateCaseInfoService.medCloseAfterApproval(approvalResultResp);
        } catch (Exception e) {
            // 日志
            log.error("error,resp:{}", approvalResultResp, e);
        }
    }
}
