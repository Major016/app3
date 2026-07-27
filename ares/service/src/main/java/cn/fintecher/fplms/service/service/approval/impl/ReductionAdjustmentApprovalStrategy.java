package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.aresplus.dto.req.reduction.ReductionReq;
import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import cn.caijiajia.aresplus.dto.resp.reduction.ApplyDetailResp;
import cn.caijiajia.aresplus.feignclient.ReductionFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.ApplyContentModel;
import cn.fintecher.fplms.service.model.ReductionFileModel;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.utils.PriceFormatUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 减免审批
 */
@Service
public class ReductionAdjustmentApprovalStrategy extends ApprovalPlusStrategy {

    @Autowired
    private ReductionFeignClient reductionFeignClient;

    @Override
    public ApplyDetailResponse getApproval(String applyNo, UserModel userModel) {
        // 获取减免申请详情
        ApplyDetailResponse applyDetailResponse = super.getApproval(applyNo, userModel);
        ReductionReq req = new ReductionReq();
        req.setApplyNo(applyNo);
        ApplyDetailResp resp = reductionFeignClient.getApplyDetail(req, userModel.getToken());
        if (resp == null) {
            // 减免申请不存在
            throw new CjjClientException(ErrorResponseConstant.REDICTION_APPLY_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REDICTION_APPLY_IS_NOT_EXISTS_MSG);
        }
        // 封装减免申请内容
        ApplyContentModel.ReductionApplyContentModel reductionApplyContentModel = ApplyContentModel.ReductionApplyContentModel.builder()
                .customerName(resp.getCustomerName())
                .uid(resp.getUid())
                .adjustExceed(resp.getAdjustExceedDesc())
                .adjustType(resp.getAdjustType())
                .adjustReason(resp.getAdjustReason())
                .uidMaxAdjustAmount(PriceFormatUtils.transformRmb(resp.getUidMaxAdjustAmount()))
                .adjustTotalAmount(PriceFormatUtils.transformRmb(resp.getAdjustTotalAmount()))
                .description(resp.getDescription())
                .needNotary(resp.getNeedNotary())
                .build();
        // 封装减免申请文件
        List<FileResp> reductionFiles = resp.getReductionFiles();
        if (CollectionUtils.isNotEmpty(reductionFiles)) {
            List<ReductionFileModel> reductionFileList = reductionFiles.stream()
                    .map(reductionFile -> {
                        ReductionFileModel reductionFileModel = new ReductionFileModel();
                        reductionFileModel.setId(reductionFile.getFileIdEn());
                        reductionFileModel.setFileName(reductionFile.getFileName());
                        return reductionFileModel;
                    })
                    .collect(Collectors.toList());
            reductionApplyContentModel.setReductionFile(reductionFileList);
        }
        // 封装减免申请内容
        ApplyContentModel applyContentModel = ApplyContentModel.builder().reductionApplyContentModel(reductionApplyContentModel).build();
        applyDetailResponse.setApplyContent(applyContentModel);
        return applyDetailResponse;
    }

}
