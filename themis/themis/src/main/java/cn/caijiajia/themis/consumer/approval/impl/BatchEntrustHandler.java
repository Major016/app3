package cn.caijiajia.themis.consumer.approval.impl;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.service.law.LawBatchService;
import cn.caijiajia.themis.consumer.approval.ApprovalResultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * The type Batch entrust handler.
 *
 * @author liuxiang2640
 * @date 2023 /11/10 description: 批次委案审批结果处理器
 */
@Component
@Slf4j
public class BatchEntrustHandler implements ApprovalResultHandler {
    @Resource
    private LawBatchService lawBatchService;
    @Override
    public void handle(ApprovalResultResp approvalResultResp) {
        try {
            lawBatchService.tryBatchEntrustAfterApproval(approvalResultResp);
        } catch (Exception e) {
            log.error("error,resp:{}", approvalResultResp, e);
        }
    }
}
