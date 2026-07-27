package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.*;

/**
 * Bpo订单信息
 *
 * @author shijianpeng
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoOrderInfo extends BpoExcelRowData {
    private static final long serialVersionUID = 3810935070573288439L;
    /**
     *
     */
    private String channelCustomerNumber;
    /**
     *
     */
    private String orderNo;
    /**
     *
     */
    private String totalStage;
    /**
     *
     */
    private String minOverdueStage;
    /**
     *
     */
    private String overdueDays;
    /**
     *
     */
    private String overdueStatus;
    /**
     *
     */
    private String createTime;
    /**
     *
     */
    private String totalOrderAmount;
    /**
     *
     */
    private String unpaidAmount;
    /**
     *
     */
    private String unpaidPrincipal;
    /**
     *
     */
    private String fundChannel;
    /**
     *
     */
    private String orderType;
    /**
     *
     */
    private String corporateAccountInfo;
    /**
     *
     */
    private String applyId;
    /**
     *
     */
    private String outDate;
    /**
     *
     */
    private String extendInfo;
}
