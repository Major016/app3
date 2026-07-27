package cn.caijiajia.aresplus.dto.resp.negotiate;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentListResp implements Serializable {
    private static final long serialVersionUID = 1650473975703342302L;
    @ApiModelProperty(value = "bpm审批订单号")
    private String bpmNo;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "客户姓名")
    private String name;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "发起人姓名")
    private String applyName;
    @ApiModelProperty(value = "申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    @ApiModelProperty(value = "协商还款金额")
    private BigDecimal negotiateAmount;
    @ApiModelProperty(value = "协商还款期数")
    private Integer stageNo;
    @ApiModelProperty(value = "bpm审首期还款日批订单号")
    @JSONField(format = "yyyy-MM-dd")
    private Date firstRepaymentDate;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "状态-描述")
    private String statusDesc;
    @ApiModelProperty(value = "失败原因")
    private String failReason;
    @ApiModelProperty(value = "协商还款流水号")
    private String negotiateNo;
}
