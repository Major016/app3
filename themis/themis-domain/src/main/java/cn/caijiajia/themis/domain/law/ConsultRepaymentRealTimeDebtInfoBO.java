package cn.caijiajia.themis.domain.law;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


/**
 * The type Consult repayment real time debt info bo.
 *
 * @author andone1024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultRepaymentRealTimeDebtInfoBO  {
    /**
     * 订单号
     */
    private String orderNo;


    /**
     * 协商还款金额(单位:元)
     */
    private BigDecimal consultTotalAmt;

    /**
     * 减免金额(单位:元)
     */
    private BigDecimal exemptionAmt;

    /**
     * 协商还款金额占未还本金比例，ex:0.9524
     */
    private BigDecimal consultAmtProportion;

    /**
     * 剩余未还总额,(单位:元)
     */
    private BigDecimal unpaidAmt;

    /**
     *剩余未还本金，(单位:元)
     */
    private BigDecimal principalUnpaidAmt;

    private Integer consultFirstPayDateNumLimit;



}