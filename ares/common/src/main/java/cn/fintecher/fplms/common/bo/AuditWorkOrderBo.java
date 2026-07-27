package cn.fintecher.fplms.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * AuditWorkOrderBo
 */
@Data
public class AuditWorkOrderBo {

    @ApiModelProperty("工单编号")
    private String bpmNo;

    @ApiModelProperty("审批申请号")
    private String applyNo;
    @ApiModelProperty("当前步数")
    private Integer step;
}
