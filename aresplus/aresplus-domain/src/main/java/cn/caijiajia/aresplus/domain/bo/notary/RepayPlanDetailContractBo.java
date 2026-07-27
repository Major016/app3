package cn.caijiajia.aresplus.domain.bo.notary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款计划明细bo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanDetailContractBo {

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 期数
     */
    private String termNo;
    /**
     * 还款日期
     */
    private String pmtDueDate;
    /**
     * 还款状态
     */
    private String termStatus;
    /**
     * 当期应还金额
     */
    private String schdTotAmt;

    /**
     * 当期实还金额
     */
    private String paidAmt;

    /**
     * 应还本金
     */
    private String schdPrinAmt;

    /**
     * 应还利息
     */
    private String schdInterestAmt;
    /**
     * 应还罚息
     */
    private String schdPenaltyAmt;

    /**
     * 应还复利
     */
    private String schdFeeAmt;



}
