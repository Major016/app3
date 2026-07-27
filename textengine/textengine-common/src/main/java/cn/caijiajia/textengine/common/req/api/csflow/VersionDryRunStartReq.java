package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 开始空跑请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "VersionDryRunStartReq", description = "开始空跑请求")
public class VersionDryRunStartReq {

    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;

    @NotNull(message = "版本号不能为空")
    @ApiModelProperty(value = "版本号", required = true)
    private Integer version;

    @NotNull(message = "空跑天数不能为空")
    @Min(value = 1, message = "空跑天数最小为1天")
    @Max(value = 7, message = "空跑天数最大为7天")
    @ApiModelProperty(value = "空跑持续天数", required = true)
    private Integer durationDays;

    @NotBlank(message = "采样类型不能为空")
    @ApiModelProperty(value = "采样类型", required = true)
    private String samplingType;

    @NotNull(message = "采样值不能为空")
    @Min(value = 0, message = "采样值不能小于0")
    @ApiModelProperty(value = "采样值", required = true)
    private Integer samplingValue;
}
