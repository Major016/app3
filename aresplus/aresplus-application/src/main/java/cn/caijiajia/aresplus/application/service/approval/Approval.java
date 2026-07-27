package cn.caijiajia.aresplus.application.service.approval;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import org.apache.commons.lang3.StringUtils;

/**
 * 审批
 *
 * @author shijianpeng
 */
public interface Approval {

    /**
     * 审批文件上传
     *
     * @param req req
     * @return ApprovalUploadFileResp
     */
    ApprovalUploadFileResp uploadFile(ApprovalUploadFileReq req);

    /**
     * 创建审批
     *
     * @param req 入参
     * @return ApprovalResp
     */
    ApprovalCreateResp createApproval(ApprovalCreateReq req);

    /**
     * 更新审批
     *
     * @param req req
     * @return ApprovalUpdateResp
     */
    ApprovalUpdateResp updateApproval(ApprovalUpdateReq req);

    /**
     * 获取审批申请
     *
     * @param applyNo 申请号
     * @return ApprovalDetailResp
     */
    ApprovalDetailResp getApproval(String applyNo);

    /**
     * 获取审批敏感数据
     *
     * @param req req
     * @return ApprovalSensitiveDetailResp
     */
    ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req);

    /**
     * 获取审批文件
     *
     * @param req       入参
     * @return ApprovalFileResp
     */
    ApprovalFileResp getApprovalFile(ApprovalFileReq req);

    /**
     * 审批
     *
     * @param req       审批
     * @param userModel 用户
     * @return ApprovalResultResp
     */
    ApprovalResultResp approve(ApprovalReq req, UserModel userModel);

    /**
     * 尝试自动审批通过
     *
     * @param req 审批
     * @return ApprovalResultResp
     */
    ApprovalResultResp tryAutoApprove(ApprovalAutoReq req);

    /**
     * 尝试自动审批-动作
     *
     * @param req req
     * @return ApprovalResultResp
     */
    ApprovalResultResp tryAutoApproveAction(ApproveActionReq req);

    /**
     * 系统审批拒绝
     *
     * @param req 审批号
     */
    void rejectApproval(ApprovalRejectReq req);

    /**
     * 系统审批过期
     *
     * @param applyNo 审批号
     */
    void overdueApproval(String applyNo);

    /**
     * 我的申请
     *
     * @param req req
     * @return PageResponse<ApprovalMyRecordResp>
     */
    PageResponse<ApprovalMyRecordResp> getMyApprovalRecord(ApprovalMyRecordReq req);

    /**
     * 创建并且自动审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    default ApprovalResultResp createAndAutoApproval(ApprovalCreateReq req) {
        // 创建审批
        ApprovalCreateResp approvalCreateResp = this.createApproval(req);
        if (approvalCreateResp == null) {
            // 创建失败
            return null;
        }
        String applyNo = approvalCreateResp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            // 创建失败
            return null;
        }
        ApprovalAutoReq approvalAutoReq = new ApprovalAutoReq();
        approvalAutoReq.setApplyNo(applyNo);
        approvalAutoReq.setApprovalUserId(req.getApplyUserId());
        // 自动审批
        ApprovalResultResp approvalResultResp = this.tryAutoApprove(approvalAutoReq);
        if (approvalResultResp == null) {
            // 自动审批失败
            approvalResultResp = new ApprovalResultResp();
            approvalResultResp.setApplyNo(applyNo);
            return approvalResultResp;
        }
        // 自动审批成功
        return approvalResultResp;
    }

}
