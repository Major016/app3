package cn.caijiajia.aresjob.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 获取Job完成情况
 *
 * @author shijianpeng
 */
@Data
@ApiModel("获取Job完成情况")
public class GetJobStatusReq {
    @ApiModelProperty(value = "批次号", required = true)
    @NotBlank(message = "批次号不能为空")
    private String batchNo;
    @ApiModelProperty(value = "任务类型", required = true)
    @NotBlank(message = "任务类型不能为空")
    private String jobType;
    @ApiModelProperty(value = "租户编码", required = true)
    @NotBlank(message = "租户编码不能为空")
    private String tenantCode;
}
