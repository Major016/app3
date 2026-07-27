package cn.fintecher.fplms.entity.managentment;

import lombok.Data;

import java.io.Serializable;

/**
 * RoleResource主键
 *
 * @author shijianpeng
 * @see RoleResource
 */
@Data
public class RoleResourceIdKey implements Serializable {
    private static final long serialVersionUID = -8960043594594303020L;
    private Long roleId;
    private Long resoId;
}
