package cn.caijiajia.collectionchannel.dto.vo.loan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单分期
 *
 * @author shijianpeng
 */
@ApiModel("订单分期")
@Data
public class LoanStageVO implements Serializable {
    private static final long serialVersionUID = -8889202437890080488L;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("分期数")
    private String stageNo;
    @ApiModelProperty("分期计划号")
    private String stagePlanNo;
    @ApiModelProperty("年化利率")
    private String yearRatio;
    @ApiModelProperty("到期日")
    private Date repaymentDate;
    @ApiModelProperty("应还金额")
    private String requireAmount;
    @ApiModelProperty("单期本金")
    private String principal;
    @ApiModelProperty("单期利息")
    private String interest;
    @ApiModelProperty("担保费")
    private String warrentyFee;
    @ApiModelProperty("违约金")
    private String lateFee;
    @ApiModelProperty("资产管理咨询费")
    private String amcFee;
    @ApiModelProperty("罚息")
    private String fee;
    @ApiModelProperty("复利")
    private String compoundInterest;
    @ApiModelProperty("提前结清手续费")
    private String prepaymentFee;
    @ApiModelProperty("还款日")
    private Date repaidAt;
    @ApiModelProperty("已还本金")
    private String repaidPrincipal;
    @ApiModelProperty("已还金额")
    private String repaidAmount;
    @ApiModelProperty("已还利息")
    private String repaidInterest;
    @ApiModelProperty("已还担保费")
    private String repaidWarrentyFee;
    @ApiModelProperty("已还违约金")
    private String repaidLateFee;
    @ApiModelProperty("已还资产管理咨询费")
    private String repaidAmcFee;
    @ApiModelProperty("已还罚息")
    private String repaidFee;
    @ApiModelProperty("已还复利")
    private String repaidCompoundInterest;
    @ApiModelProperty("已还提前结清手续费")
    private String repaidPrepaymentFee;
    @ApiModelProperty("服务费")
    private String serviceFee;
    @ApiModelProperty("已还服务费")
    private String repaidServiceFee;
    @ApiModelProperty("还款方式")
    private String repaymentWay;
    @ApiModelProperty("还款状态")
    private String repaymentStatus;
    @ApiModelProperty("期供状态")
    private String termStatus;
    @ApiModelProperty("逾期状态")
    private String overDueStatus;
    @ApiModelProperty("资产归属")
    private String handleTagType;
}
