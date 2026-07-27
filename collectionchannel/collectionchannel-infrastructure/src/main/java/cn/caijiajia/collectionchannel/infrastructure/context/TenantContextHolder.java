package cn.caijiajia.collectionchannel.infrastructure.context;

import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;

/**
 * 租户上下文
 *
 * @author shijianpeng
 */
public class TenantContextHolder {
    /**
     * 租户配置上下文
     */
    private static final ThreadLocal<TenantConfig> TENANT_CONFIG_THREADLOCAL = new ThreadLocal<>();

    /**
     * 获取
     *
     * @return TenantConfig tenantConfig
     */
    public static TenantConfig get() {
        return TENANT_CONFIG_THREADLOCAL.get();
    }

    /**
     * 存放
     *
     * @param tenantConfig tenantConfig
     */
    public static void set(TenantConfig tenantConfig) {
        TENANT_CONFIG_THREADLOCAL.set(tenantConfig);
    }

    /**
     * 移除
     */
    public static void remove() {
        TENANT_CONFIG_THREADLOCAL.remove();
    }
}
