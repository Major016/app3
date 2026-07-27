package cn.caijiajia.themis.dto.resp.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * SysRoleResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysRoleResp", description = "角色响应")
@Data
public class SysRoleResp implements Serializable {
    private static final long serialVersionUID = 2359609229846389449L;
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("角色名称")
    private String roleName;
}
