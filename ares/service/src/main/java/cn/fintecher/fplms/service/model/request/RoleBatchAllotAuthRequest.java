package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 角色批量分配资源
 *
 * @author shijianpeng
 */
@Data
public class RoleBatchAllotAuthRequest implements Serializable {
    private static final long serialVersionUID = -4186554790430422974L;
    @NotBlank
    @ApiModelProperty("操作")
    private String operationType;
    @NotEmpty
    @ApiModelProperty("角色Id")
    private List<Long> roleIds;
    @ApiModelProperty("资源Id（菜单、按钮）")
    private List<Long> resourceIds;
    @ApiModelProperty("租户Code")
    private List<String> tenants;
    @ApiModelProperty("角色关联常量：用于控制联系人的号码类型")
    private List<String> contactRelations;
    @ApiModelProperty("数据权限类型")
    private String dataAuth;
}
