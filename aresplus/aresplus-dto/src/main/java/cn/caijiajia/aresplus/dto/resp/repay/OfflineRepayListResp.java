package cn.caijiajia.aresplus.dto.resp.repay;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * OfflineRepayRecordListResp
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayListResp {
    @ApiModelProperty(value = "预约单号")
    private String reserveNo;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "客户手机号")
    private String phoneNum;
    @ApiModelProperty(value = "客户Uid")
    private String uid;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "状态描述")
    private String statusDesc;
    @ApiModelProperty(value = "预约日期,格式yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;
    @ApiModelProperty(value = "订单号/账单号")
    private String orderNo;
    @ApiModelProperty(value = "入账时间,格式yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date incomeTime;
    @ApiModelProperty(value = "失败原因")
    private String failMsg;
    @ApiModelProperty(value = "是否部分还款，Y-是")
    private String parRepaymentFlag;
    @ApiModelProperty(value = "是否部分还款描述，Y-是")
    private String parRepaymentFlagDesc;
    @ApiModelProperty(value = "应还金额：单位元")
    private BigDecimal amount;
    @ApiModelProperty(value = "还款金额：单位元")
    private BigDecimal repayAmount;
    @ApiModelProperty(value = "外部操作人")
    private String extraOperator;
    @ApiModelProperty(value = "备注")
    private String remark;
}
