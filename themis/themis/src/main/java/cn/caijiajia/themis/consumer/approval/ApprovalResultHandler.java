package cn.caijiajia.themis.consumer.approval;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;

/**
 * The interface Approval result handler.
 *
 * @author liuxiang2640
 * @date 2023 /11/10 description: 审批结果处理器
 */
public interface ApprovalResultHandler {

    /**
     * Handle.
     *
     * @param approvalResultResp the approval result resp
     */
    void handle(ApprovalResultResp approvalResultResp);
}
