package cn.caijiajia.themis.consumer.approval.impl;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.service.law.LawCaseInfoService;
import cn.caijiajia.themis.consumer.approval.ApprovalResultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 留案
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class CaseLeaveHandler implements ApprovalResultHandler {
    @Resource
    private LawCaseInfoService lawCaseInfoService;

    @Override
    public void handle(ApprovalResultResp approvalResultResp) {
        try {
            lawCaseInfoService.tryCaseLeaveAfterApproval(approvalResultResp);
        } catch (Exception e) {
            log.error("error,resp:{}", approvalResultResp, e);
        }
    }
}
