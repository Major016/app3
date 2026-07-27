package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.ApplyFlowModel;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * ApprovalPlusStrategy
 *
 * @author shijianpeng
 */
@Service
public class ApprovalPlusStrategy extends AbstractApprovalStrategy<String> {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private ModelMapper modelMapper;

    @Override
    public ApplyResponse createApproval(CaseApplyRecordCommonRequest caseApplyRecordCommonRequest, UserModel userModel) {
        ApplyCategory applyCategory = caseApplyRecordCommonRequest.getApplyCategory();
        ApprovalCreateReq req = new ApprovalCreateReq();
        req.setApplyCategory(applyCategory.name());
        req.setApplyDescription(caseApplyRecordCommonRequest.getApplyDescription());
        req.setRemark(caseApplyRecordCommonRequest.getRemark());
        req.setApplyUserId(userModel.getUserId());
        req.setData(caseApplyRecordCommonRequest.getData());
        req.setCaseNumber(caseApplyRecordCommonRequest.getCaseNumber());
        ApprovalCreateResp resp = aresPlusFeignClient.createApproval(req);
        if (resp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "发起审批申请失败！");
        }
        String applyNo = resp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "发起审批申请失败！");
        }
        return ApplyResponse.returnApplyResponse(applyNo);
    }

    @Override
    public ApplyDetailResponse<String> getApproval(String applyNo, UserModel userModel) {
        ApprovalDetailResp resp = aresPlusFeignClient.getApproval(applyNo);
        if (resp == null) {
            return null;
        }
        ApplyDetailResponse<String> response = modelMapper.map(resp, new TypeToken<ApplyDetailResponse<String>>() {
        }.getType());
        List<ApprovalFlowResp> applyFlows = resp.getApplyFlows();
        List<ApplyFlowModel> applyFlowModelList = modelMapper.map(applyFlows, new TypeToken<List<ApplyFlowModel>>() {
        }.getType());
        response.setData(resp.getData());
        response.setApplyFlows(applyFlowModelList);
        return response;
    }

    /**
     * 获取审批敏感数据
     *
     * @param req       req
     * @param userModel 用户
     * @return ApprovalSensitiveDetailResp
     */
    @Override
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req, UserModel userModel) {
        req.setUserId(userModel.getUserId());
        // 获取文件
        return aresPlusFeignClient.getApprovalSensitiveData(req);
    }

    /**
     * 获取审批文件
     *
     * @param req       入参
     * @param userModel 用户
     * @return ApprovalFileResp
     */
    @Override
    public ApprovalFileResp getApprovalFile(ApprovalFileReq req, UserModel userModel) {
        req.setUserId(userModel.getUserId());
        // 获取文件
        return aresPlusFeignClient.getApprovalFile(req);
    }

    @Override
    public void approve(ApprovalDTO approvalDTO, UserModel userModel) {
        ApprovalReq req = new ApprovalReq();
        req.setApplyNo(approvalDTO.getApplyNo());
        req.setStep(approvalDTO.getStep());
        ApplyStatus applyStatus = approvalDTO.getApplyStatus();
        if (applyStatus != null) {
            req.setApplyStatus(applyStatus.name());
        }
        req.setApprovalOpinion(approvalDTO.getApprovalOpinion());
        aresPlusFeignClient.approve(req, userModel.getToken());
    }

    @Override
    public void tryAutoApprove(String applyNo, UserModel userModel) {
        ApprovalAutoReq req = new ApprovalAutoReq();
        req.setApplyNo(applyNo);
        req.setApprovalUserId(userModel.getUserId());
        aresPlusFeignClient.tryAutoApprove(req);
    }

    @Override
    public void overdue(String applyNo) {
        ApprovalOverdueReq req = new ApprovalOverdueReq();
        req.setApplyNo(applyNo);
        aresPlusFeignClient.overdueApproval(req);
    }

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批内部错误，请联系系统管理员！");
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批内部错误，请联系系统管理员！");
    }
}
