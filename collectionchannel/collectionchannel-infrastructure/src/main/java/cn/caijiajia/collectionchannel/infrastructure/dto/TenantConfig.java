package cn.caijiajia.collectionchannel.infrastructure.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 租户配置
 *
 * @author shijianpeng
 */
@Data
public class TenantConfig implements Serializable {
    private static final long serialVersionUID = -5983491967952210889L;
    /**
     * channel租户Code
     */
    private String channelTenantCode;
    /**
     * 全局租户Code
     */
    private String tenantCode;
    /**
     * 名称
     */
    private String name;
    /**
     * 商户号
     */
    private String partnerOrg;
}
