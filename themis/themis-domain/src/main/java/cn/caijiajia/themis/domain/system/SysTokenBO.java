package cn.caijiajia.themis.domain.system;

import lombok.Data;

import java.io.Serializable;

/**
 * SysTokenBO
 *
 * @author shijianpeng
 */
@Data
public class SysTokenBO implements Serializable {
    private static final long serialVersionUID = -2952321482316392016L;
    /**
     * 用户Id
     */
    private Long userId;
    /**
     * 登录时间
     */
    private Long loginTime;
}
