package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeductBillQueryResponse {

    @ApiModelProperty("流水号")
    private String serialNo;

    @ApiModelProperty("待扣款金额")
    private String deductAmount;

    @ApiModelProperty("交易金额")
    private String realDeductAmount;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("资金方")
    private String assetBank;

    @ApiModelProperty("还款卡号")
    private String cardNo;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("还款卡银行")
    private String bankName;

    @ApiModelProperty("扣款通道")
    private String deductionChannel;

    @ApiModelProperty("扣款结果")
    private String deductionResult;

    @ApiModelProperty("失败原因")
    private String failureReason;

    @ApiModelProperty("第三方支付流水号")
    private String paymentSerialNo;

    @ApiModelProperty("原始失败原因")
    private String rawMsg;
}
