package cn.caijiajia.collectionengine.req;

import lombok.Data;

/**
 * CloudMobileWechatExecStrategyReq
 */
@Data
public class CloudMobileWechatExecStrategyReq {
    private String uid;
    private String custPhoneSha256;
    private String strangerId;
    private String aochuangUserName;
    private String wechatAccountId;
    private String msgContent;
    private String operateType;
}
