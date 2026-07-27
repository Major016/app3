package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 扣款订单
 *
 * @author shijianpeng
 */
@ApiModel("扣款订单")
@Data
public class DeductLoanModel implements Serializable {
    private static final long serialVersionUID = 8385554618419482488L;
    @ApiModelProperty(value = "订单号")
    private String loanNo;
    @ApiModelProperty(value = "订单扣款金额")
    private BigDecimal orderDeductAmount;
    @ApiModelProperty(value = "订单扣款金额-最小可扣款范围")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal orderDeductAmountMin;
    @ApiModelProperty(value = "订单扣款金额-最大可扣款范围")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal orderDeductAmountMax;
    @ApiModelProperty(value = "是否默认选中：NO-否，YES-是")
    private String isDefaultSelect;
    @ApiModelProperty(value = "扣款类型：OVERDUE_REPAY-逾期扣款，EARLY_SETTLE-结清扣款")
    private String deductType;
}
