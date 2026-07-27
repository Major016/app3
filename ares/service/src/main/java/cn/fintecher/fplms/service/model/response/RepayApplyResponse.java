package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class RepayApplyResponse {

    @ApiModelProperty("还款申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;
    @ApiModelProperty("还款申请更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updateAt;
    @ApiModelProperty("订单号")
    private String loanNo;
    @ApiModelProperty("还款总金额")
    private BigDecimal repayAmount;
    @ApiModelProperty("还款成功金额")
    private BigDecimal repaySuccessAmount;
    @ApiModelProperty("还款失败金额")
    private BigDecimal repayFailureAmount;
    @ApiModelProperty("还款状态")
    private String repayStatus;
    @ApiModelProperty("还款状态描述")
    private String statusDesc;
    @ApiModelProperty("还款途径")
    private String repayWay;
    @ApiModelProperty("失败原因")
    private String failDesc;
    @ApiModelProperty("扣款通道")
    private String deductChannel;
    @ApiModelProperty("还款卡银行")
    private String bankName;
    @ApiModelProperty("还款卡卡号")
    private String cardNo;
    @ApiModelProperty("交易日志编号")
    private String repayApplyNo;
}
