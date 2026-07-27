package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;


/**
 * The type Consult loan info query req.
 *
 * @author andone1024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "ConsultLoanInfoQueryReq",description = "协商还款减免信息自动计算")
public class ConsultLoanInfoQueryReq {

    @ApiModelProperty("订单号")
    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @ApiModelProperty("协商还款金额")
    @NotNull(message = "协商还款金额不能为空（单位元）")
    private BigDecimal consultTotalAmt;


}
