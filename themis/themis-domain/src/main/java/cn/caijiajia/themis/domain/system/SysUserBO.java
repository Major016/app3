package cn.caijiajia.themis.domain.system;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * SysUserBO
 *
 * @author shijianpeng
 */
@Data
public class SysUserBO implements Serializable {
    private static final long serialVersionUID = 5446263124879115490L;
    /**
     * token
     */
    private String token;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户名
     */
    private String userName;
    /**
     * 用户真实姓名
     */
    private String realName;
    /**
     * 域账号uid
     */
    private String uid;
    /**
     * 密码剩余过期天数
     */
    private Integer passwordOverdueDay;
    /**
     * 拥有的角色
     */
    private List<SysRoleBO> roles;
    /**
     * 拥有的资源
     */
    private List<SysResourceBO> resources;
    /**
     * 所属部门ID
     */
    private Long deptId;
    /**
     * 所属部门名称
     */
    private String deptName;
    /**
     * 角色权限类型
     *
     * @see cn.caijiajia.aresplus.dto.enums.DataAuthType
     */
    private String dataAuth;
    /**
     * 数据权限：根据角色权限类型，获取可看的机构Id
     * <p>
     * 全部：空
     * 当前机构及子机构：所在直属机构+所负责的机构（机构负责人）
     * 本人: 空
     */
    private List<Long> dataAuthDeptId;
    /**
     * 数据权限：根据角色权限类型，获取可看的公司Code
     * <p>
     * 全部：空
     * 当前机构及子机构：依赖dataAuthDeptId，查询dataAuthDeptId下所有的公司Code
     * 本人: 空
     */
    private List<String> dataAuthCompanyCode;
    /**
     * 数据权限：根据角色权限类型，获取可看的用户Id
     * <p>
     * 全部：空
     * 当前机构及子机构：依赖dataAuthDeptId，查询dataAuthDeptId下所有的人
     * 本人: 仅自己
     */
    private List<Long> dataAuthUserId;
}
