package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpChannelMsgBo {

    /**
     * 外部自增ID
     */
    private Long etlId;

    /**
     * 批次号
     */
    private String batNo;

    /**
     * 客户号
     */
    private String cusNo;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 客户总贷款余额
     */
    private String totLonAmt;

    /**
     * 客户额度使用率
     */
    private String lmtRat;

    /**
     * 客户总欠款金额
     */
    private String debSum;

    /**
     * 客户A-CODE余额
     */
    private String aCodSum;

    /**
     * 客户M6余额
     */
    private String inM6;

    /**
     * 客户M5余额
     */
    private String inM5;

    /**
     * 客户M4余额
     */
    private String inM4;

    /**
     * 客户M3余额
     */
    private String inM3;

    /**
     * 客户M2余额
     */
    private String inM2;

    /**
     * 客户M1余额
     */
    private String inM1;

    /**
     * 客户M0余额
     */
    private String inM0;

    /**
     * 历史最大逾期金额
     */
    private String maxOvdAmt;

    /**
     * 订单层数据
     */
    private List<OrderInfo> ordeBody;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderInfo {
        /**
         * 外部自增ID
         */
        private Long etlId;

        /**
         * 批次号
         */
        private String batNo;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 客户号
         */
        private String cusNo;

        /**
         * 账户号
         */
        private String actNo;

        /**
         * 逾期本金
         */
        private String ovdPrc;

        /**
         * 手续费
         */
        private String ovdFee;

        /**
         * 滞纳金
         */
        private String ovdLatFee;

        /**
         * 逾期利息
         */
        private String ovdIts;

        /**
         * 复利
         */
        private String reIts;

        /**
         * 逾期总金额
         */
        private String ovdSum;

        /**
         * 贷款余额
         */
        private String lonSum;

        /**
         * 订单金额
         */
        private String ordAmt;
    }
}
