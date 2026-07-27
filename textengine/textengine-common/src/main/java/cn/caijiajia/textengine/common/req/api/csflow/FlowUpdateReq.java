package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 更新流程请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "FlowUpdateReq", description = "更新流程请求")
public class FlowUpdateReq {

    @ApiModelProperty(value = "流程编码，全局唯一", required = true)
    @NotBlank(message = "流程编码不能为空")
    private String flowCode;

    @ApiModelProperty(value = "流程名称", required = true)
    @NotBlank(message = "流程名称不能为空")
    private String flowName;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "流程类型：MAIN-主流程,SUB-子流程", required = true)
    @NotBlank(message = "流程类型不能为空")
    private String flowType;

    @ApiModelProperty(value = "流程级别：SMART-智能,EXCLUSIVE-专属", required = true)
    @NotBlank(message = "流程级别不能为空")
    private String flowLevel;

    @ApiModelProperty(value = "业务域", required = true)
    @NotBlank(message = "业务域不能为空")
    private String bizDomain;

}
