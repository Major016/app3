package cn.caijiajia.themis.application.service.system.context;

/**
 * IpContext
 *
 * @author shijianpeng
 */
public class IpContext {
    /**
     * 租户配置上下文
     */
    private static final ThreadLocal<String> IP_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 获取
     *
     * @return String
     */
    public static String get() {
        return IP_THREAD_LOCAL.get();
    }

    /**
     * 存放
     *
     * @param ip ip
     */
    public static void set(String ip) {
        IP_THREAD_LOCAL.set(ip);
    }

    /**
     * 移除
     */
    public static void remove() {
        IP_THREAD_LOCAL.remove();
    }
}
