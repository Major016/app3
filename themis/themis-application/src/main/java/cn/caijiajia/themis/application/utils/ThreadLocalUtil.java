package cn.caijiajia.themis.application.utils;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.system.SysUserBO;

import java.util.concurrent.Callable;

/**
 * ThreadLocalUtil
 *
 * @author shijianpeng
 */
public class ThreadLocalUtil {

    /**
     * wrapperSysUserBO
     *
     * @param runnable  runnable
     * @param sysUserBO sysUserBO
     */
    public static void wrapperSysUserBO(Runnable runnable, SysUserBO sysUserBO) {
        // 获取旧值
        SysUserBO oldSysUserBO = UserContext.get();
        // 设置新值
        UserContext.set(sysUserBO);
        try {
            runnable.run();
        } finally {
            // 还原
            UserContext.set(oldSysUserBO);
        }
    }

    /**
     * wrapperSysUserBO
     *
     * @param callable  callable
     * @param sysUserBO sysUserBO
     * @return T
     * @throws Exception e
     */
    public static <T> T wrapperSysUserBOCallable(Callable<T> callable, SysUserBO sysUserBO) throws Exception {
        // 获取旧值
        SysUserBO oldSysUserBO = UserContext.get();
        // 设置新值
        UserContext.set(sysUserBO);
        try {
            return callable.call();
        } finally {
            // 还原
            UserContext.set(oldSysUserBO);
        }
    }

    /**
     * wrapperUid
     *
     * @param runnable  runnable
     * @param sysUserBO sysUserBO
     * @return T
     * @throws Exception e
     */
    public static <T> T wrapperUid(Callable<T> runnable, SysUserBO sysUserBO) throws Exception {
        // 获取旧值
        String uid = ParameterThreadLocal.getUid();
        // 设置新值
        ParameterThreadLocal.setUid(sysUserBO.getUid());
        try {
            return runnable.call();
        } finally {
            // 还原
            ParameterThreadLocal.setUid(uid);
        }
    }

}
