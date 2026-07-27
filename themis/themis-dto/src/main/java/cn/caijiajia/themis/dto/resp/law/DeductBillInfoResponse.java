package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * The type Deduct bill info response.
 */
@Data
public class DeductBillInfoResponse {

    @ApiModelProperty("总金额")
    private BigDecimal deductAmount;

    @ApiModelProperty("成功金额")
    private BigDecimal realDeductAmount;

    @ApiModelProperty("订单号")
    private String stageOrderNoList;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("还款卡号")
    private String payInstrumentNo;

    @ApiModelProperty("还款银行")
    private String bankName;

    @ApiModelProperty("扣款渠道")
    private String repayChannel;

    @ApiModelProperty("扣款方")
    private String payChannel;

    @ApiModelProperty("扣款结果")
    private String deductStatus;

    @ApiModelProperty("流水号")
    private String incomeSerialNo;
}
