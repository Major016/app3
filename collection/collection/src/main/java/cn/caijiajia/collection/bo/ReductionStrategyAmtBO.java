package cn.caijiajia.collection.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * ReductionStrategyAmtBO
 *
 * @author shijianpeng
 */
@Data
public class ReductionStrategyAmtBO implements Serializable {
    private static final long serialVersionUID = -4330274917122926239L;
    /**
     * 本金
     */
    private Integer principle;
    /**
     * 利息
     */
    private Integer interest;
    /**
     * 罚息
     */
    private Integer penalty;
    /**
     * 担保费
     */
    private Integer guaranteeFee;
    /**
     * 滞纳金（违约金）
     */
    private Integer lateFee;
    /**
     * 资产管理咨询费
     */
    private Integer amcFee;

    /**
     * 初始化
     */
    public void init() {
        // 本金
        principle = 0;
        // 利息
        interest = 0;
        // 罚息
        penalty = 0;
        // 担保费
        guaranteeFee = 0;
        // 滞纳金（违约金）
        lateFee = 0;
        // 资产管理咨询费
        amcFee = 0;
    }

    /**
     * addPrinciple
     *
     * @param amt amt
     */
    public void addPrinciple(Integer amt) {
        if (amt == null) {
            return;
        }
        principle = principle + amt;
    }

    /**
     * addInterest
     *
     * @param amt amt
     */
    public void addInterest(Integer amt) {
        if (amt == null) {
            return;
        }
        interest = interest + amt;
    }

    /**
     * addPenalty
     *
     * @param amt amt
     */
    public void addPenalty(Integer amt) {
        if (amt == null) {
            return;
        }
        penalty = penalty + amt;
    }

    /**
     * addGuaranteeFee
     *
     * @param amt amt
     */
    public void addGuaranteeFee(Integer amt) {
        if (amt == null) {
            return;
        }
        guaranteeFee = guaranteeFee + amt;
    }

    /**
     * addLateFee
     *
     * @param amt amt
     */
    public void addLateFee(Integer amt) {
        if (amt == null) {
            return;
        }
        lateFee = lateFee + amt;
    }

    /**
     * addAmcFee
     *
     * @param amt amt
     */
    public void addAmcFee(Integer amt) {
        if (amt == null) {
            return;
        }
        amcFee = amcFee + amt;
    }
}
