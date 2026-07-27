package cn.caijiajia.collection.bo;

import lombok.Data;

import java.util.Date;

/**
 * 挂账通知
 *
 * @author shijianpeng
 */
@Data
public class CollectionChargeUpMsgBo {
    /**
     * 挂账订单号
     */
    private String bankSerial;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 还款用户id
     */
    private String repayUid;
    /**
     * 还款订单号
     */
    private String repayOrderNo;
    /**
     * 挂账金额
     */
    private Integer transAmount;
    /**
     * 挂账日期
     */
    private Date chargeUpDate;
}