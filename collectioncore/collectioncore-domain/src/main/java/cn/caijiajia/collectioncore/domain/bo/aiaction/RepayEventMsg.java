package cn.caijiajia.collectioncore.domain.bo.aiaction;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 还款事件消息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayEventMsg {

    /**
     * 支付结果明细
     */
    private List<PayResultItem> payResultItemList;

    /**
     * 减免金额
     */
    private Long reduceAmount;

    /**
     * 业务流业务值
     */
    private String bizFlowBusinessValue;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 分期订单号列表
     */
    private List<String> stageOrderNoList;

    /**
     * 失败金额
     */
    private Long failureAmount;

    /**
     * 还款标签
     */
    private String repayTag;

    /**
     * 还款类型
     */
    private String repayType;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 还款方式
     */
    private String repayWay;

    /**
     * 事件追踪ID
     */
    @JSONField(name = "_EVENT_TRACK_ID")
    private String eventTrackId;

    /**
     * 还款增强明细
     */
    private List<RepayEnhanceDetail> repayEnhanceDetailList;

    /**
     * 场景编码
     */
    private String sceneCode;

    /**
     * 标准码列表
     */
    private List<String> standardCodeList;

    /**
     * 退回金额
     */
    private Long rebackAmount;

    /**
     * 业务流业务类型
     */
    private String bizFlowBusinessType;

    /**
     * 退回渠道
     */
    private String rebackChannel;

    /**
     * 锁定流水号
     */
    private String lockSerial;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 消息
     */
    private String message;

    /**
     * 成功金额
     */
    private Long successAmount;

    /**
     * 是否还款申请拆分
     */
    private Boolean repayApplySplit;

    /**
     * 扩展信息
     */
    private Map<String, String> extInfoMap;

    /**
     * 分期计划号列表
     */
    private List<String> stagePlanNoList;

    /**
     * 还款渠道
     */
    private String repayChannel;

    /**
     * 完成时间
     */
    private Long finishedTime;

    /**
     * 还款申请号
     */
    private String repayApplyNo;

    /**
     * 还款明细列表
     */
    private List<Object> repayDetailList;

    /**
     * 状态
     */
    private String status;

    /**
     * 支付结果明细
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayResultItem {

        /**
         * 支付类型
         */
        private String payType;

        /**
         * 支付工具号
         */
        private String payInstrumentNo;

        /**
         * 还款渠道
         */
        private String repayChannel;

        /**
         * 失败金额
         */
        private Long failureAmount;

        /**
         * 消息
         */
        private String message;

        /**
         * 成功金额
         */
        private Long successAmount;
    }

    /**
     * 还款增强明细
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayEnhanceDetail {

        /**
         * 已还资管服务费
         */
        private Long repaymentAmcFee;

        /**
         * 已还总金额
         */
        private Long repaymentAmount;

        /**
         * 扣款类型
         */
        private String deductType;

        /**
         * 担保费
         */
        private Long warrantyFee;

        /**
         * 手续费
         */
        private Long fee;

        /**
         * 订单状态
         */
        private String orderStatus;

        /**
         * 计划状态
         */
        private String planStatus;

        /**
         * 剩余逾期费
         */
        private Long leftLateFee;

        /**
         * 已还担保费
         */
        private Long repaymentWarrantyFee;

        /**
         * 已还利息
         */
        private Long repaymentInterest;

        /**
         * 本金
         */
        private Long principal;

        /**
         * 用户ID
         */
        private String uid;

        /**
         * 银行
         */
        private String bank;

        /**
         * 剩余本金
         */
        private Long leftPrincipal;

        /**
         * 利息
         */
        private Long interest;

        /**
         * 资产ID
         */
        private String assetId;

        /**
         * 还款日期
         */
        private Long repaymentDate;

        /**
         * 账号
         */
        private String accountNo;

        /**
         * 剩余总金额
         */
        private Long leftAmount;

        /**
         * 剩余利息
         */
        private Long leftInterest;

        /**
         * 已还本金
         */
        private Long repaymentPrincipal;

        /**
         * 已还复利
         */
        private Long repaymentCompoundInterest;

        /**
         * 是否支持任意还
         */
        private String supportAnyRepayInd;

        /**
         * 总金额
         */
        private Long amount;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 计划逾期状态
         */
        private String planExceedStatus;

        /**
         * 年化费率
         */
        private BigDecimal annualFeeRate;

        /**
         * 已还逾期费
         */
        private Long repaymentLateFee;

        /**
         * 剩余资管服务费
         */
        private Long leftAmcFee;

        /**
         * 已还提前结清费
         */
        private Long repaymentEarlySettleFee;

        /**
         * 已还手续费
         */
        private Long repaymentFee;

        /**
         * 分期计划号
         */
        private String stagePlanNo;

        /**
         * 剩余手续费
         */
        private Long leftFee;

        /**
         * 期数
         */
        private Integer stage;

        /**
         * 提前结清费
         */
        private Long earlySettleFee;

        /**
         * 逾期费
         */
        private Long lateFee;

        /**
         * 资管服务费
         */
        private Long amcFee;

        /**
         * 业务类型
         */
        private String businessType;

        /**
         * 剩余提前结清费
         */
        private Long leftEarlySettleFee;

        /**
         * 剩余担保费
         */
        private Long leftWarrantyFee;

        /**
         * 产品编码
         */
        private String productCd;
    }
}
