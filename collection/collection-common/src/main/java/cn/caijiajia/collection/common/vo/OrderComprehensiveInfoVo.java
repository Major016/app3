package cn.caijiajia.collection.common.vo;

import cn.caijiajia.collection.common.serialzer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@ApiModel(value="放款订单综合信息",description="放款订单综合信息VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderComprehensiveInfoVo {
    // 手续费合计
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer allFee;
    // 担保费合计
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer allWarrantyFee;
    // 资产管理咨询费合计
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer allAmcFee;

    // 未还本金
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftPrincipal;
    // 未还手续费
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftFee;
    // 未还担保费
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftWarrantyFee;
    // 未还违约金
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftLateFee;
    // 未还资产管理咨询费
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftAmcFee;
    // 未还罚息
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftInterest;
    // 未还复利
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftCompoundInterest;
    // 未还总额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftAmount;

    // 已还本金
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidPrincipal;
    // 已还手续费
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidFee;
    // 已还担保费
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidWarrentyFee;
    // 已还违约金
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidLateFee;
    // 已还资产管理咨询费
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidAmcFee;
    // 已还罚息
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidInterest;
    // 已还复利
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidCompoundInterest;
    // 已还总额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer paidAmount;
    // 应返现总金额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer schdTotRebatePrinAmtTotal;
    // 已返现总金额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer rebatedPrinAmtTotal;
    // 未返现总金额
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private Integer leftRebatePrinAmtTotal;
}
