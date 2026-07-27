package cn.caijiajia.aresplus.dto.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * OfflineRepayChargeListResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayChargeListResp {
    @ApiModelProperty(value = "转账日期: 格式yyyy-MM-dd")
    private String transDate;
    @ApiModelProperty(value = "转账时间: 格式HH:mm:ss")
    private String transTime;
    @ApiModelProperty(value = "转账金额：单位元")
    private BigDecimal transAmount;
    @ApiModelProperty(value = "摘要")
    private String abstr;
    @ApiModelProperty(value = "流水号")
    private String bankSerial;
    @ApiModelProperty(value = "付方名称")
    private String paymentName;
    @ApiModelProperty(value = "付方账号")
    private String paymentAccount;
    @ApiModelProperty(value = "还款渠道")
    private String channel;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "状态描述")
    private String statusDesc;
    @ApiModelProperty(value = "入账金额：单位元")
    private BigDecimal enterAmount;
    @ApiModelProperty(value = "退款金额：单位元")
    private BigDecimal refundAmount;
    @ApiModelProperty(value = "溢缴款：单位元")
    private BigDecimal overFlowAmount;
    @ApiModelProperty(value = "客户Uid")
    private String uid;
    @ApiModelProperty(value = "流水备注")
    private String matchRemark;
    @ApiModelProperty(value = "异常描述")
    private String remark;
    @ApiModelProperty(value = "挂账日期: 格式yyyy-MM-dd")
    private String chargeUpDate;
    @ApiModelProperty(value = "销账日期: 格式yyyy-MM-dd")
    private String chargeOffDate;
}
