package cn.caijiajia.aresplus.application.service.approval;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecord;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 审批
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ApprovalImpl implements Approval {
    @Resource
    private ApprovalService approvalService;
    @Resource
    private DistributedLock distributedLock;

    @Override
    public ApprovalUploadFileResp uploadFile(ApprovalUploadFileReq req) {
        return approvalService.uploadFile(req);
    }

    @Override
    public ApprovalCreateResp createApproval(ApprovalCreateReq req) {
        return approvalService.createApproval(req);
    }

    @Override
    public ApprovalUpdateResp updateApproval(ApprovalUpdateReq req) {
        return approvalService.updateApproval(req);
    }

    @Override
    public ApprovalDetailResp getApproval(String applyNo) {
        return approvalService.getApproval(applyNo);
    }

    @Override
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req) {
        return approvalService.getApprovalSensitiveData(req);
    }

    @Override
    public ApprovalFileResp getApprovalFile(ApprovalFileReq req) {
        return approvalService.getApprovalFile(req);
    }

    @Override
    public ApprovalResultResp approve(ApprovalReq req, UserModel userModel) {
        // 在审批之前
        approvalService.doBeforeApproveByRole(req, userModel);
        // 审批
        ApprovalResultResp resp = approvalService.doApproveByRole(req, userModel);
        // 在审批之后
        approvalService.doAfterApproveByRole(resp);
        return resp;
    }

    @Override
    public ApprovalResultResp tryAutoApprove(ApprovalAutoReq req) {
        // 自动审批
        ApprovalResultResp resp = approvalService.autoApproval(req);
        // 在审批之后
        approvalService.doAfterApproveByRole(resp);
        return resp;
    }

    @Override
    public ApprovalResultResp tryAutoApproveAction(ApproveActionReq req) {
        // 审批号
        String applyNo = req.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请号必传");
        }
        // 加锁
        String lockKey = RedisLockKey.APPROVE.getCode() + applyNo;
        boolean isLock = distributedLock.tryLockV1(lockKey, -1, -1);
        if (!isLock) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 在审批之前
            PlcCaseApplyRecord plcCaseApplyRecord = approvalService.doBeforeApproveBySystem(req);
            // 审批
            ApprovalResultResp resp = approvalService.doApproveBySystem(req, plcCaseApplyRecord);
            // 在审批之后
            approvalService.doAfterApproveBySystem(resp);
            return resp;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public void rejectApproval(ApprovalRejectReq req) {
        String applyNo = req.getApplyNo();
        // 在拒绝之前
        PlcCaseApplyRecord caseApplyRecord = approvalService.doBeforeReject(applyNo);
        // 审批
        String approvalOpinion = "系统审批拒绝。";
        ApprovalResultResp resp = approvalService.doReject(caseApplyRecord, approvalOpinion);
        // 在审批之后
        approvalService.doAfterApproveByRole(resp);
    }

    @Override
    public void overdueApproval(String applyNo) {
        // 过期处理
        String applyCategory = approvalService.doOverdue(applyNo);
        // 在过期之后
        approvalService.doAfterOverdue(applyNo, applyCategory);
    }

    @Override
    public PageResponse<ApprovalMyRecordResp> getMyApprovalRecord(ApprovalMyRecordReq req) {
        return approvalService.getMyApprovalRecord(req);
    }

}
