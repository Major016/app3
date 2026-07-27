package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 删除服务请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ServiceDeleteReq", description = "删除服务请求")
public class ServiceDeleteReq {

    @NotBlank(message = "服务编码不能为空")
    @ApiModelProperty(value = "服务编码", required = true)
    private String serviceCode;
}
