package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 查询采样配置请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "VersionSamplingGetReq", description = "查询采样配置请求")
public class VersionSamplingGetReq {

    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;

    @NotNull(message = "版本号不能为空")
    @ApiModelProperty(value = "版本号", required = true)
    private Integer version;


    @ApiModelProperty(value = "采用配置类型：DRY_RUN,GRAY")
    private String samplingConfigType;
}
