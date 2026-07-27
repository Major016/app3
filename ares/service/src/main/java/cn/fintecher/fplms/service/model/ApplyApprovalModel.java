package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author shijianpeng
 */
@Data
public class ApplyApprovalModel {
    @ApiModelProperty("审批申请号")
    @NotNull(message = "{applyNo.is.required}")
    private String applyNo;
    @ApiModelProperty("当前步数")
    private Integer step;
}
