package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.service.model.ApplyApprovalModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批request
 * @Date 2018/10/11
 */
@Data
public class DealApplyRequest {
    @ApiModelProperty(value = "申请")
    private List<ApplyApprovalModel> applys;
    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;
    @ApiModelProperty(value = "审核结果")
    @NotNull(message = "{caseApplyRecord.applyStatus.is.required}")
    private ApplyStatus applyStatus;
}
