package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 角色分配资源
 *
 * @author shijianpeng
 */
@Data
public class RoleAllotAuthRequest implements Serializable {
    private static final long serialVersionUID = 3411232748787204869L;
    @NotNull
    @ApiModelProperty("角色Id")
    private Long roleId;
    @ApiModelProperty("资源Id（菜单、按钮）")
    private List<Long> resourceIds;
    @ApiModelProperty("租户Code")
    private List<String> tenants;
    @ApiModelProperty("角色关联常量：用于控制联系人的号码类型")
    private List<String> contactRelations;
    @NotBlank
    @ApiModelProperty("数据权限类型")
    private String dataAuth;
}
