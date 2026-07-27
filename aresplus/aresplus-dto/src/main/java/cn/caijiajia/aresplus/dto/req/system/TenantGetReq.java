package cn.caijiajia.aresplus.dto.req.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 租户获取请求
 *
 * @author shijianpeng
 */
@Data
public class TenantGetReq {
    @ApiModelProperty("租户代码")
    @NotBlank(message = "租户代码不能为空")
    private String code;
}
