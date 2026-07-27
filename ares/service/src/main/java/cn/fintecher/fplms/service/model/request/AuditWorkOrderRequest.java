package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.bo.AuditWorkOrderBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class AuditWorkOrderRequest {

    @ApiModelProperty("bpmNo, applyNo")
    @NotNull(message = "申请号不能为空")
    private List<AuditWorkOrderBo> auditWorkOrder;

    @ApiModelProperty("审批结果")
    @NotNull(message = "审批结果不能为空")
    private String auditResult;

    @ApiModelProperty("审批结果备注")
    private String auditRemark;



}
