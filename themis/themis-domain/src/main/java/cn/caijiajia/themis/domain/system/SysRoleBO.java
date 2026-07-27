package cn.caijiajia.themis.domain.system;

import lombok.Data;

import java.io.Serializable;

/**
 * SysRoleBO
 *
 * @author shijianpeng
 */
@Data
public class SysRoleBO implements Serializable {
    private static final long serialVersionUID = 1678358853650594499L;
    /**
     * id
     */
    private Long id;
    /**
     * 角色名称
     */
    private String roleName;
}
