package cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单
 *
 * @author shijianpeng
 */
@Data
public class LendingResp implements Serializable {
    private static final long serialVersionUID = 461522987116208648L;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 复利
     */
    private String leftCompoundInterest;
    /**
     * 渠道
     */
    private String bankName;
}
