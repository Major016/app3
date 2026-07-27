package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 新建API服务请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ServiceCreateReq", description = "新建API服务请求")
public class ServiceCreateReq {

    @NotBlank(message = "服务编码不能为空")
    @ApiModelProperty(value = "服务编码", required = true)
    private String serviceCode;

    @ApiModelProperty(value = "服务配置内容（YAML格式）")
    private String configContent;
}
