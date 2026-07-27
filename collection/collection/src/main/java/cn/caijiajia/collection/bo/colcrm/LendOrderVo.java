package cn.caijiajia.collection.bo.colcrm;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@ApiModel(value="放款订单信息VO-value",description="放款订单信息VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendOrderVo {
	@ApiModelProperty(value = "账户号") private String accountNo;
	@ApiModelProperty(value = "订单号") private String orderNo;
	@ApiModelProperty(value = "产品类型") private String product;
	@ApiModelProperty(value = "交易期数") private Integer stage;
	@ApiModelProperty(value = "年化利率") private String yearRatio;

	@ApiModelProperty(value = "借款卡-卡号") private String cardNo;

	@ApiModelProperty(value = "借款时间") private Long createdAt;
	@ApiModelProperty(value = "订单状态") private String status;
	@ApiModelProperty(value = "放款机构") private String bank;
	@ApiModelProperty(value = "放款机构名称") private String bankName;

	@ApiModelProperty(value = "第三方交易信息") private String transResultThirdParty;
	@ApiModelProperty(value = "还呗交易信息") private String transResultFirstParty;

	@ApiModelProperty(value = "借款卡-ID") private String cardId;
	@ApiModelProperty(value = "借款卡-银行名称") private String cardBank;
	@ApiModelProperty(value = "借款卡-卡片类型") private String cardType;

	@ApiModelProperty(value = "借款金额")
	private Integer principal;

	@ApiModelProperty(value = "来源") private String source;

	@ApiModelProperty(value = "受让方") private String soldTo;
	@ApiModelProperty(value="订单逾期状态") private String overDueStatus;

    @ApiModelProperty(value = "手续费合计")
    private Integer allFee;
    @ApiModelProperty(value = "担保费合计")
    private Integer allWarrantyFee;

    @ApiModelProperty(value = "未还本金")
    private Integer leftPrincipal;
    @ApiModelProperty(value = "未还手续费")
    private Integer leftFee;
    @ApiModelProperty(value = "未还担保费")
    private Integer leftWarrantyFee;
    @ApiModelProperty(value = "未还违约金")
    private Integer leftLateFee;
    @ApiModelProperty(value = "未还罚息")
    private Integer leftInterest;
    @ApiModelProperty(value = "未还复利")
    private Integer leftCompoundInterest;
    @ApiModelProperty(value = "未还提前结清手续费")
    private Integer leftPrepaymentFee;
    @ApiModelProperty(value = "未还总额")
    private Integer leftAmount;

    @ApiModelProperty(value = "已还本金")
    private Integer paidPrincipal;
    @ApiModelProperty(value = "已还手续费")
    private Integer paidFee;
    @ApiModelProperty(value = "已还担保费")
    private Integer paidWarrentyFee;
    @ApiModelProperty(value = "已还违约金")
    private Integer paidLateFee;
    @ApiModelProperty(value = "已还罚息")
    private Integer paidInterest;
    @ApiModelProperty(value = "已还复利")
    private Integer paidCompoundInterest;
    @ApiModelProperty(value = "已还总额")
    private Integer paidAmount;
    // 应返现总金额
    private Integer schdTotRebatePrinAmtTotal;
    // 已返现总金额
    private Integer rebatedPrinAmtTotal;
    // 未返现总金额
    private Integer leftRebatePrinAmtTotal;

}
