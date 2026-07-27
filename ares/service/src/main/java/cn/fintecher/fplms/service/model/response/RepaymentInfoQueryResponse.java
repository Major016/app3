package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class RepaymentInfoQueryResponse {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("交易类型")
    private String businessType;

    @ApiModelProperty("交易期数")
    private String stage;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("卡片类型")
    private String cardType;

    @ApiModelProperty("还款卡号")
    private String cardNo;

    @ApiModelProperty("支付方式")
    private String principle;

    @ApiModelProperty("第三方交易信息")
    private String thirdPartyResult;

    @ApiModelProperty("扣款通道")
    private String transResult;

    @ApiModelProperty("放款银行")
    private String bank;

    @ApiModelProperty("银行放款流水号")
    private String merchSerial;

    @ApiModelProperty("第三方支付流水号")
    private String paymentSerialNo;

    @ApiModelProperty("结果")
    private String result;

    @ApiModelProperty("logid")
    private String transLogId;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("扣款方式")
    private String deductType;

    @ApiModelProperty("客户ID")
    private String uid;

    @ApiModelProperty("产品类型")
    private String productType;

    private Date updatedAt;

    private Date createdAt;
}
