package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class TenantAndRoleRequest {

    @ApiModelProperty("角色Id")
    @NotNull
    private Long roleId;

    @ApiModelProperty("租户列表")
    @NotNull
    private List<String> tenants;
}
