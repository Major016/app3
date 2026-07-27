package cn.caijiajia.themis.dto.bo.mediate;

import lombok.Data;

import java.util.Map;

/**
 *调解生成uid发送mq
 */
@Data
public class MedMqUidMsgBo {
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
