package cn.caijiajia.collection.common.vo;

import cn.caijiajia.collection.common.serialzer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@ApiModel(value="放款订单分期详情VO-value",description="放款订单分期详情VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendStagePlanVo {
	@ApiModelProperty(value="订单号") private String orderNo;
	@ApiModelProperty(value="分期数") private String stageNo;
	@ApiModelProperty(value="分期计划号") private String stagePlanNo;

	@ApiModelProperty(value="年化利率") private String yearRatio;

	@ApiModelProperty(value="到期日") private Long repaymentDate;
	
	@ApiModelProperty(value="应还金额") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String requireAmount;

	@ApiModelProperty(value="单期本金") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String principal;
	@ApiModelProperty(value="单期利息") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String interest;
	@ApiModelProperty(value="担保费") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String warrentyFee;
	@ApiModelProperty(value="违约金") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String lateFee;
	@ApiModelProperty("资产管理咨询费")
	@JSONField(serializeUsing = PriceToYuanSerializer.class)
	private String amcFee;
	@ApiModelProperty(value="罚息") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String fee;
	@ApiModelProperty(value="复利") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String compoundInterest;
	@ApiModelProperty(value="提前结清手续费") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String prepaymentFee;

	@ApiModelProperty(value="还款日") private Long repaidAt;
	@ApiModelProperty(value="已还本金") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidPrincipal;
	@ApiModelProperty(value="已还金额") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidAmount;
	@ApiModelProperty(value="已还利息") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidInterest;
	@ApiModelProperty(value="已还担保费") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidWarrentyFee;
	@ApiModelProperty(value="已还违约金") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidLateFee;
	@ApiModelProperty("已还资产管理咨询费")
	@JSONField(serializeUsing = PriceToYuanSerializer.class)
	private String repaidAmcFee;
	@ApiModelProperty(value="已还罚息") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidFee;
	@ApiModelProperty(value="已还复利") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidCompoundInterest;
	@ApiModelProperty(value="已还提前结清手续费") @JSONField(serializeUsing = PriceToYuanSerializer.class) private String repaidPrepaymentFee;
	@ApiModelProperty(value="服务费") private String serviceFee;
	@ApiModelProperty(value="已还服务费") private String repaidServiceFee;

	@ApiModelProperty(value="还款方式") private String repaymentWay;
	@ApiModelProperty(value="还款状态") private String repaymentStatus;
	@ApiModelProperty(value="逾期状态") private String overDueStatus;
	@ApiModelProperty(value="资产归属") private String handleTagType;

	@ApiModelProperty(value="本金应返现金额") @JSONField(serializeUsing = PriceToYuanSerializer.class) private Integer schdTotRebatePrinAmt;
	@ApiModelProperty(value="本金未返现金额") @JSONField(serializeUsing = PriceToYuanSerializer.class) private Integer leftRebatePrinAmt;
	@ApiModelProperty(value="本金已返现金额") @JSONField(serializeUsing = PriceToYuanSerializer.class) private Integer rebatedPrinAmt;
	
}
