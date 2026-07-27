package cn.caijiajia.aresplus.dto.req.system;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 租户配置新增请求
 *
 * @author shijianpeng
 */
@Data
public class TenantAddReq {
    @ApiModelProperty("租户代码")
    @NotBlank(message = "租户代码不能为空")
    private String code;
    @ApiModelProperty("租户名称")
    @NotBlank(message = "租户名称不能为空")
    private String name;
    @ApiModelProperty("业务类型")
    @NotBlank(message = "业务类型不能为空")
    private String type;
    @ApiModelProperty("集成方式")
    @NotBlank(message = "集成方式不能为空")
    private String integrationMode;
    @ApiModelProperty("租户状态")
    @NotBlank(message = "租户状态不能为空")
    private String status;

    @ApiModelProperty(value = "当前用户信息", hidden = true)
    private BaseUserModel baseUserModel;
}
