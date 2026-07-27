package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CreditCardInfoQueryResponse {

    @ApiModelProperty("交易序列号")
    private String transLogId;

    @ApiModelProperty("交易类型")
    private String transType;

    @ApiModelProperty("发起时间")
    private String merchAt;

    @ApiModelProperty("交易结果")
    private String status;

    @ApiModelProperty("交易结果详情")
    private String message;

    @ApiModelProperty("还款金额")
    private String amount;

    @ApiModelProperty("信用卡卡号")
    private String creditCardNo;

    @ApiModelProperty("信用卡银行名称")
    private String creditCardBankName;

    @ApiModelProperty("储蓄卡卡号")
    private String debitCardNo;

    @ApiModelProperty("储蓄卡银行名称")
    private String debitCardBankName;

}
