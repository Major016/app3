package cn.caijiajia.themis.consumer.approval.impl;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.service.law.LawSupplementEvidenceService;
import cn.caijiajia.themis.consumer.approval.ApprovalResultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * SupplementEvidenceHandler
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class SupplementEvidenceHandler implements ApprovalResultHandler {

    @Resource
    private LawSupplementEvidenceService lawSupplementEvidenceService;

    @Override
    public void handle(ApprovalResultResp approvalResultResp) {
        try {
            lawSupplementEvidenceService.trySupplementEvidenceAfterApproval(approvalResultResp);
        } catch (Exception e) {
            log.error("error,resp:{}", approvalResultResp, e);
        }
    }
}