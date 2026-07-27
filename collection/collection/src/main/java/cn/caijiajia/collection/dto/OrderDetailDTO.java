package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailDTO {

    // 轻、重资产均从 loan 取值
    private String accountNo;
    // 年化利率
    private BigDecimal annualFeeRate;
    private String businessType;
    private String product;
    private String bank;
    private String assetId;
    private String orderNo;
    private String lendCardId;
    private Integer stage;
    private String channel;
    private String soldTo;
    private Integer exceedDay;
    private String status;
    // 借款时间
    private Date createdAt;
    // 轻资产从 bankgateway 取值，重资产从 loan 取值
    // 资产类型：轻、重资产 (参考：cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum)
    private String assetAttribute;

    // 订单逾期状态
    private String overDueStatus;

    private Integer principal;
    // 手续费合计
    private Integer allFee;
    // 担保费合计
    private Integer allWarrantyFee;
    // 资产管理咨询费合计
    private Integer allAmcFee;

    // 未还本金
    private Integer leftPrincipal;
    // 未还手续费
    private Integer leftFee;
    // 未还担保费
    private Integer leftWarrantyFee;
    // 未还违约金
    private Integer leftLateFee;
    // 未还资产管理咨询费
    private Integer leftAmcFee;
    // 未还罚息
    private Integer leftInterest;
    // 未还复利
    private Integer leftCompoundInterest;
    // 未还提前结清手续费
    private Integer leftPrepaymentFee;
    // 未还总额
    private Integer leftAmount;

    // 已还本金
    private Integer paidPrincipal;
    // 已还手续费
    private Integer paidFee;
    // 已还担保费
    private Integer paidWarrentyFee;
    // 已还违约金
    private Integer paidLateFee;
    // 已还资产管理咨询费
    private Integer paidAmcFee;
    // 已还罚息
    private Integer paidInterest;
    // 已还复利
    private Integer paidCompoundInterest;
    // 已还总额
    private Integer paidAmount;
    /**
     * 本金应返现金额
     */
    private Integer schdTotRebatePrinAmt;
    /**
     * 本金未返现金额
     */
    private Integer leftRebatePrinAmt;
    /**
     * 本金已返现金额
     */
    private Integer rebatedPrinAmt;

}
