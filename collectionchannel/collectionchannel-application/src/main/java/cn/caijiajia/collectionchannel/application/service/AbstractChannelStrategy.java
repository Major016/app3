package cn.caijiajia.collectionchannel.application.service;


import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;

/**
 * 通道策略
 *
 * @author shijianpeng
 */
public abstract class AbstractChannelStrategy {

    /**
     * 获取Channel渠道编码
     *
     * @return ChannelTenant
     */
    public abstract ChannelTenantCode getChannelTenantCode();

    /**
     * 获取渠道编码
     *
     * @return String
     */
    protected final String getTenantCode() {
        TenantConfig tenantConfig = TenantContextHolder.get();
        return tenantConfig.getTenantCode();
    }

    /**
     * 获取合作方机构
     *
     * @return String
     */
    protected final String getPartnerOrg() {
        TenantConfig tenantConfig = TenantContextHolder.get();
        return tenantConfig.getPartnerOrg();
    }

}
