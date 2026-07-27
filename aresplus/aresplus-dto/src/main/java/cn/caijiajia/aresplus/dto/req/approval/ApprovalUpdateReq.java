package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 更新审批
 *
 * @author shijianpeng
 */
@ApiModel(description = "更新审批")
@Data
public class ApprovalUpdateReq {
    @ApiModelProperty(notes = "申请号")
    @NotBlank(message = "申请号不能为空")
    private String applyNo;
    @ApiModelProperty(value = "申请数据[Json]")
    private String data;
}
