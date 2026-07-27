package cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单分期
 *
 * @author shijianpeng
 */
@Data
public class LendStagePlanVO implements Serializable {
    private static final long serialVersionUID = -6754337174714334730L;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 分期数
     */
    private String stageNo;
    /**
     * 分期计划号
     */
    private String stagePlanNo;
    /**
     * 年化利率
     */
    private String yearRatio;
    /**
     * 到期日
     */
    private Date repaymentDate;
    /**
     * 应还金额
     */
    private String requireAmount;
    /**
     * 单期本金
     */
    private String principal;
    /**
     * 单期利息
     */
    private String interest;
    /**
     * 担保费
     */
    private String warrentyFee;
    /**
     * 违约金
     */
    private String lateFee;
    /**
     * 资产管理咨询费
     */
    private String amcFee;
    /**
     * 罚息
     */
    private String fee;
    /**
     * 复利
     */
    private String compoundInterest;
    /**
     * 提前结清手续费
     */
    private String prepaymentFee;
    /**
     * 还款日
     */
    private Date repaidAt;
    /**
     * 已还本金
     */
    private String repaidPrincipal;
    /**
     * 已还金额
     */
    private String repaidAmount;
    /**
     * 已还利息
     */
    private String repaidInterest;
    /**
     * 已还担保费
     */
    private String repaidWarrentyFee;
    /**
     * 已还违约金
     */
    private String repaidLateFee;
    /**
     * 已还资产管理咨询费
     */
    private String repaidAmcFee;
    /**
     * 已还罚息
     */
    private String repaidFee;
    /**
     * 已还复利
     */
    private String repaidCompoundInterest;
    /**
     * 已还提前结清手续费
     */
    private String repaidPrepaymentFee;
    /**
     * 服务费
     */
    private String serviceFee;
    /**
     * 已还服务费
     */
    private String repaidServiceFee;
    /**
     * 还款方式
     */
    private String repaymentWay;
    /**
     * 还款状态
     */
    private String repaymentStatus;
    /**
     * 逾期状态
     */
    private String overDueStatus;
    /**
     * 资产归属
     */
    private String handleTagType;
}
