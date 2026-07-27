package cn.caijiajia.collection.bo;

import cn.caijiajia.collection.bo.colcrm.BankCardSerializer;
import cn.caijiajia.collection.common.serialzer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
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

	@JSONField(serializeUsing = BankCardSerializer.class)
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
	@JSONField(serializeUsing = PriceToYuanSerializer.class)
	private Integer principal;

	@ApiModelProperty(value = "来源") private String source;

	@ApiModelProperty(value = "受让方") private String soldTo;
	@ApiModelProperty(value="订单逾期状态") private String overDueStatus;

    @ApiModelProperty(value = "手续费合计")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer allFee = 0;
    @ApiModelProperty(value = "担保费合计")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer allWarrantyFee = 0;
    @ApiModelProperty(value = "资产管理咨询费合计")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer allAmcFee = 0;

    @ApiModelProperty(value = "未还本金")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftPrincipal = 0;
    @ApiModelProperty(value = "未还手续费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftFee = 0;
    @ApiModelProperty(value = "未还担保费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftWarrantyFee = 0;
    @ApiModelProperty(value = "未还违约金")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftLateFee = 0;
    @ApiModelProperty(value = "未还资产管理咨询费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftAmcFee = 0;
    @ApiModelProperty(value = "未还罚息")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftInterest = 0;
    @ApiModelProperty(value = "未还复利")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftCompoundInterest = 0;
    @ApiModelProperty(value = "未还提前结清手续费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftPrepaymentFee = 0;
    @ApiModelProperty(value = "未还总额")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftAmount = 0;

    @ApiModelProperty(value = "已还本金")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidPrincipal = 0;
    @ApiModelProperty(value = "已还手续费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidFee = 0;
    @ApiModelProperty(value = "已还担保费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidWarrentyFee = 0;
    @ApiModelProperty(value = "已还违约金")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidLateFee = 0;
    @ApiModelProperty(value = "已还资产管理咨询费")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidAmcFee = 0;
    @ApiModelProperty(value = "已还罚息")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidInterest = 0;
    @ApiModelProperty(value = "已还复利")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidCompoundInterest = 0;
    @ApiModelProperty(value = "已还总额")
    @Builder.Default
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidAmount = 0;
    // 应返现总金额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer schdTotRebatePrinAmtTotal = 0;
    // 已返现总金额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer rebatedPrinAmtTotal = 0;
    // 未返现总金额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftRebatePrinAmtTotal = 0;

}
