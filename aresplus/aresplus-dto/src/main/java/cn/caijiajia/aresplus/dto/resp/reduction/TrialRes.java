package cn.caijiajia.aresplus.dto.resp.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialRes {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("资金方")
    private String bankName;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("逾期状态")
    private String orderOverDueStatus;

    @ApiModelProperty("订单剩余应还总本金")
    private BigDecimal totalLeftPrincipal;

    @ApiModelProperty("订单减免金额")
    private BigDecimal adjustAmount;

    @ApiModelProperty("订单最高可减免金额")
    private BigDecimal maxAdjustAmount;

    @ApiModelProperty("订单总息费")
    private BigDecimal feeTotal;
    @ApiModelProperty(value = "是否支持赋强公证:是-YES，否-NO")
    private String supportNotary;
    @ApiModelProperty(value = "是否赋强公证中:是-YES，否-NO")
    private String inNotary;
}
