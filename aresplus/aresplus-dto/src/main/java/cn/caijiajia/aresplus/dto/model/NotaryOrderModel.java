package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 诉讼订单基础类
 * @author liuyafei
 */
@Data
public class NotaryOrderModel{

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "本金")
    private BigDecimal unpaidPrincipal;

    @ApiModelProperty(value = "利息")
    private BigDecimal interest;

    @ApiModelProperty(value = "罚息")
    private BigDecimal fee;

    @ApiModelProperty(value = "违约金")
    private BigDecimal lateFee;

    @ApiModelProperty(value = "担保费")
    private BigDecimal warrentyFee;

    @ApiModelProperty(value = "提前结清手续费")
    private BigDecimal prepaymentFee;

    @ApiModelProperty(value = "其他费用")
    private BigDecimal otherFee;

    @ApiModelProperty(value = "欠款总额")
    private BigDecimal unpaidAmount;
}
