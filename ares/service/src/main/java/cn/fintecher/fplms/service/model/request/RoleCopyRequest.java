package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 角色复制
 *
 * @author shijianpeng
 */
@Data
public class RoleCopyRequest implements Serializable {
    private static final long serialVersionUID = -8371957254243245529L;
    @NotNull
    @ApiModelProperty("原角色Id")
    private Long sourceRoleId;
    @NotBlank
    @ApiModelProperty("角色名称")
    private String roleName;
    @NotNull
    @ApiModelProperty("角色状态")
    private CommonState roleStatus;
    @ApiModelProperty("描述")
    private String description;
}
