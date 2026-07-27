package cn.caijiajia.themis.consumer.approval.impl;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.themis.application.service.asset.AssetBatchService;
import cn.caijiajia.themis.consumer.approval.ApprovalResultHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 资产包批次封包-审批后
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class AssetBatchPacketHandler implements ApprovalResultHandler {
    @Resource
    private AssetBatchService assetBatchService;

    @Override
    public void handle(ApprovalResultResp approvalResultResp) {
        try {
            // 批次封包申请审批后
            assetBatchService.tryBatchPacketAfterApproval(approvalResultResp);
        } catch (Exception e) {
            log.error("error,resp:{}", approvalResultResp, e);
        }
    }

}