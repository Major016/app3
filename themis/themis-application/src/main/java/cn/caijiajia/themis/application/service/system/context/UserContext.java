package cn.caijiajia.themis.application.service.system.context;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;

/**
 * UserContext
 *
 * @author shijianpeng
 */
public class UserContext {
    /**
     * 租户配置上下文
     */
    private static final ThreadLocal<SysUserBO> USER_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 获取
     *
     * @return UserBO userBO
     */
    public static SysUserBO get() {
        return USER_THREAD_LOCAL.get();
    }

    /**
     * 校验并获取
     *
     * @return UserBO userBO
     */
    public static SysUserBO checkAndGet() {
        SysUserBO sysUserBO = USER_THREAD_LOCAL.get();
        if (sysUserBO == null) {
            throw new CjjClientException(ResponseCode.VALID_LOGIN_ERROR.getCode(), ResponseCode.VALID_LOGIN_ERROR.getMsg());
        }
        return sysUserBO;
    }

    /**
     * 存放
     *
     * @param sysUserBO 用户
     */
    public static void set(SysUserBO sysUserBO) {
        USER_THREAD_LOCAL.set(sysUserBO);
    }

    /**
     * 移除
     */
    public static void remove() {
        USER_THREAD_LOCAL.remove();
    }
}
