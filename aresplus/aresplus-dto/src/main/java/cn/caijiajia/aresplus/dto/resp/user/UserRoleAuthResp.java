package cn.caijiajia.aresplus.dto.resp.user;

import cn.caijiajia.aresplus.dto.vo.system.ResourceVO;
import cn.caijiajia.aresplus.dto.vo.system.RoleVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 角色权限响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "角色权限响应")
@Data
public class UserRoleAuthResp implements Serializable {
    private static final long serialVersionUID = -3571685719457047249L;
    /**
     * 角色
     */
    @ApiModelProperty(value = "角色")
    private List<RoleVO> roles;
    /**
     * 数据权限
     */
    @ApiModelProperty(value = "数据权限")
    private List<String> dataAuths;
    /**
     * 菜单权限
     */
    @ApiModelProperty(value = "菜单权限")
    private List<ResourceVO> resources;
}
