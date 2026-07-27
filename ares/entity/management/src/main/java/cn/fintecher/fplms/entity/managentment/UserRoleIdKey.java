package cn.fintecher.fplms.entity.managentment;

import lombok.Data;

import java.io.Serializable;

/**
 * UserRoleIdKey
 *
 * @author shijianpeng
 */
@Data
public class UserRoleIdKey implements Serializable {
    private static final long serialVersionUID = -6370333850123646858L;
    private Long userId;
    private Long roleId;
}
