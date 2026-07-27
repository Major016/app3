package cn.caijiajia.collectionchannel.dto.vo.Repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 还款明细
 *
 */
@Data
public class DeductBillInfoVo {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("流水号")
    private String incomeSerialNo;

    @ApiModelProperty("待扣款金额")
    private BigDecimal deductAmount;

    @ApiModelProperty("真实扣款金额")
    private BigDecimal realDeductAmount;

    @ApiModelProperty("订单列表")
    private String stageOrderNoList;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("支付方式号码")
    private String payInstrumentNo;

    @ApiModelProperty("银行")
    private String bankName;

    @ApiModelProperty("扣款渠道")
    private String repayChannel;

    @ApiModelProperty("当前扣款状态")
    private String deductStatus;

    @ApiModelProperty("原始失败原因")
    private String rawMsg;

    @ApiModelProperty("借款资金方")
    private String assetBank;

    @ApiModelProperty("扣款通道")
    private String payChannel;

}