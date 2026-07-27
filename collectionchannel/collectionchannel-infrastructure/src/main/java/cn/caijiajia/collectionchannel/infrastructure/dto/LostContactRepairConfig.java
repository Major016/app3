package cn.caijiajia.collectionchannel.infrastructure.dto;

import lombok.Data;

/**
 * 失联修复配置 - 中间号接口相关配置
 *
 * @Author generated
 * @Date 2026/03/09
 * @Desc 配置来自: collection_channel_lost_contact_reparit_config
 *       {
 *           "PINAN": {
 *               "userName": "ShuHeSL",
 *               "opCode": "ShuHeSL",
 *               "paKey": "xxxx"
 *           }
 *       }
 */
@Data
public class LostContactRepairConfig {

    /**
     * 用户名 - 调用平安中间号接口时使用
     */
    private String userName;

    /**
     * 操作编码
     */
    private String opCode;

    /**
     * 密钥 - 用于签名 MD5(userName + virtualId + showNumber + paKey)
     */
    private String paKey;

    /**
     * AES密钥 - 用于加密敏感字段 (cardId, phone)
     */
    private String aesKey;

}
