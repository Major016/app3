package cn.caijiajia.themis.dto.resp.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * SysUserResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "SysUserResp", description = "登录用户信息响应")
@Data
public class SysUserResp implements Serializable {
    private static final long serialVersionUID = 4749530034689738548L;
    @ApiModelProperty("用户ID")
    private String userId;
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("用户真实姓名")
    private String realName;
    @ApiModelProperty("域账号uid")
    private String uid;
    @ApiModelProperty("密码剩余过期天数")
    private Integer passwordOverdueDay;
    @ApiModelProperty("拥有的角色名称")
    private List<SysRoleResp> roles;
    @ApiModelProperty("所属部门ID")
    private String deptId;
    @ApiModelProperty("所属部门名称")
    private String deptName;
    @ApiModelProperty("角色权限类型")
    private String dataAuth;
    @ApiModelProperty("数据权限：根据角色权限类型，获取可看的机构Id")
    private List<Long> dataAuthDeptId;
    @ApiModelProperty("数据权限：根据角色权限类型，获取可看的公司Code")
    private List<String> dataAuthCompanyCode;
    @ApiModelProperty("数据权限：根据角色权限类型，获取可看的用户Id")
    private List<Long> dataAuthUserId;
}
