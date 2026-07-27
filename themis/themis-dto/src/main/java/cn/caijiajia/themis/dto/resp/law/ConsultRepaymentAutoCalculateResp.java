package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


/**
 * The type Consult repayment auto calculate resp.
 *
 * @author andone1024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ConsultRepaymentAutoCalculateResp",description = "协商还款自动计算响应实体")
public class ConsultRepaymentAutoCalculateResp {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("协商还款金额(单位:元)")
    private BigDecimal consultTotalAmt;

    @ApiModelProperty("减免金额(单位:元)")
    private BigDecimal exemptionAmt;

    @ApiModelProperty("协商还款金额占未还本金比例")
    private BigDecimal consultAmtProportion;

    @ApiModelProperty("首期还款日最大天数限制")
    private Integer consultFirstPayDateNumLimit;





}
