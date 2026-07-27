package cn.caijiajia.aresplus.dto.req;

import lombok.Data;

/**
 * 生成uid
 */
@Data
public class TenantMqUidReq {
    /**
     * 租户号
     */
    private String tenantCode;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道客户唯一标识
     */
    private String channelCustNo;
    /**
     * 业务流水号
     */
    private String bizSerial;
}
