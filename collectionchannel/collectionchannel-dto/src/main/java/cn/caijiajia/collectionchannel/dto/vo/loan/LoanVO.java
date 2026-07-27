package cn.caijiajia.collectionchannel.dto.vo.loan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单
 *
 * @author shijianpeng
 */
@ApiModel("订单")
@Data
public class LoanVO implements Serializable {
    private static final long serialVersionUID = -5906220302463882984L;
    @ApiModelProperty("欠款订单")
    private String loanNo;
    @ApiModelProperty("最近一次缴费日")
    private Date lastRepaymentTime;
    @ApiModelProperty("放款时间")
    private Date crtTime;
    @ApiModelProperty("放款金额")
    private BigDecimal orderAmount;
    @ApiModelProperty("放款卡银行")
    private String loanCardBank;
    @ApiModelProperty("放款卡号")
    private String loanCardNo;
    @ApiModelProperty("逾期起始日期")
    private Date dueDate;
    @ApiModelProperty("逾期阶段")
    private String overdueStatus;
    @ApiModelProperty("订单总期数")
    private Integer totalStage;
    @ApiModelProperty("入逾期数")
    private Integer minOverdueStage;
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;
    @ApiModelProperty(value = "订单状态-描述")
    private String orderStatusDesc;
    @ApiModelProperty("逾期天数")
    private Integer overdueDays;
    @ApiModelProperty("订单类型")
    private String orderType;
    @ApiModelProperty("资金渠道")
    private String fundChannel;
    @ApiModelProperty("订单渠道")
    private String orderChannel;
    @ApiModelProperty("复利")
    private String leftCompoundInterest;
    @ApiModelProperty("应还金额")
    private BigDecimal schdTotAmt;
    @ApiModelProperty("欠款金额")
    private BigDecimal leftAmount;
    @ApiModelProperty("逾期金额")
    private BigDecimal arrears;
    @ApiModelProperty("本金:应还")
    private BigDecimal principalSchdTotAmt;
    @ApiModelProperty("本金:未还")
    private BigDecimal principalUnpaidAmt;
    @ApiModelProperty("本金:逾期")
    private BigDecimal principal;
    @ApiModelProperty("罚息:应还")
    private BigDecimal feeSchdTotAmt;
    @ApiModelProperty("罚息:未还")
    private BigDecimal feeUnpaidAmt;
    @ApiModelProperty("罚息:逾期")
    private BigDecimal fee;
    @ApiModelProperty("资产管理咨询费:应还")
    private BigDecimal amcFeeSchdTotAmt;
    @ApiModelProperty("资产管理咨询费:未还")
    private BigDecimal amcFeeUnpaidAmt;
    @ApiModelProperty("资产管理咨询费:逾期")
    private BigDecimal amcFee;
    @ApiModelProperty("利息:应还")
    private BigDecimal interestSchdTotAmt;
    @ApiModelProperty("利息:未还")
    private BigDecimal interestUnpaidAmt;
    @ApiModelProperty("利息:逾期")
    private BigDecimal interest;
    @ApiModelProperty("违约金:应还")
    private BigDecimal lateFeeSchdTotAmt;
    @ApiModelProperty("违约金:未还")
    private BigDecimal lateFeeUnpaidAmt;
    @ApiModelProperty("违约金:逾期")
    private BigDecimal lateFee;
    @ApiModelProperty("担保费:应还")
    private BigDecimal warrantySchdTotAmt;
    @ApiModelProperty("担保费:未还")
    private BigDecimal warrantyUnpaidAmt;
    @ApiModelProperty("担保费:逾期")
    private BigDecimal warrentyFee;
    @ApiModelProperty("进件ID")
    private String applyId;
    @ApiModelProperty("对公账户")
    private String corporateAccountInfo;
    @ApiModelProperty(value = "标签")
    private List<TagVO> tags;
    @ApiModelProperty("订单分期")
    private List<LoanStageVO> loanStageVOList;
}
