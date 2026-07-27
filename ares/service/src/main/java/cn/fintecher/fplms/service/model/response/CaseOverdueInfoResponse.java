package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CaseOverdueInfoResponse extends CaseBaseInfoResponse {

    @ApiModelProperty("账户总金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("逾期本金")
    private BigDecimal overdueCapital;

    @ApiModelProperty("逾期利息")
    private BigDecimal overdueInterest;

    @ApiModelProperty("逾期罚息")
    private BigDecimal overdueFine;

    @ApiModelProperty("逾期复利")
    private BigDecimal overdueCompound;

    @ApiModelProperty("逾期其他费用")
    private BigDecimal overdueOtherFee;

    @ApiModelProperty("M0账户总金额")
    private BigDecimal m0Amount;

    @ApiModelProperty("逾期1-30天金额")
    private BigDecimal m1Amount;

    @ApiModelProperty("逾期31-60天金额")
    private BigDecimal m2Amount;

    @ApiModelProperty("逾期61-90天金额")
    private BigDecimal m3Amount;

    @ApiModelProperty("逾期91-120天金额")
    private BigDecimal m4Amount;

    @ApiModelProperty("逾期120-150天金额")
    private BigDecimal m5Amount;

    @ApiModelProperty("逾期150-180天金额")
    private BigDecimal m6Amount;

    @ApiModelProperty("逾期180天以上金额")
    private BigDecimal afterM6Amount;
}
