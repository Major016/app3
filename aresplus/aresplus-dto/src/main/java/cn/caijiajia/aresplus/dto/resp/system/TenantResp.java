package cn.caijiajia.aresplus.dto.resp.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 租户响应
 *
 * @author shijianpeng
 */
@Data
public class TenantResp {
    @ApiModelProperty("租户代码")
    private String code;
    @ApiModelProperty("租户名称")
    private String name;
    @ApiModelProperty("业务类型")
    private String type;
    @ApiModelProperty("集成方式")
    private String integrationMode;
    @ApiModelProperty("租户状态")
    private String status;
}