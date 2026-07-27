package cn.fintecher.fplms.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色
 *
 * @author shijianpeng
 */
@Data
public class RoleDTO implements Serializable {
    private static final long serialVersionUID = 7571058587427054738L;
    @ApiModelProperty("角色Id")
    private Long roleId;
    @ApiModelProperty("角色名称")
    private String roleName;
}
