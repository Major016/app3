package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回调通知中心req
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DxCallbackMessageCoreReq {

    /**
     * 外呼名单ID
     */
    private String orderId;

    /**
     * 第三方callId
     */
    private String thirdCallId;

    /**
     * 手机号
     */
    private String mobile;
    /**
     * 通话结果 3：为接通；4：为未接通；
     */
    private String status;

    /**
     * 通话时长
     */
    private String duration;

    /**
     * 录音地址
     */
    private String fullAudioUrl;

    /**
     * 未接通原因
     */
    private String disconnDesc;

    /**
     * 拨打时间
     */
    private String dialAt;

    /**
     * 电话接通时间
     */
    private String connectedAt;

    /**
     * 拨打时间
     */
    private String hangupAt;

    /**
     * 业务结果
     */
    private String worResult;

    /**
     * 第三方业务结果
     */
    private String thirdWorResult;

    /**
     * 挂断方
     */
    private String hangupBy;

    /**
     * 交互次数
     */
    private Integer interactNum;

    /**
     * 外呼文本
     */
    private String callDetail;
}
