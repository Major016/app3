package cn.caijiajia.themis.domain.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * ConsultRepaymentExportBO
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentExportBO implements Serializable {
    private static final long serialVersionUID = -575485483560939252L;
    @ApiModelProperty("审批单号")
    @ExcelProperty(value = "审批单号")
    private String approvalNo;
    @ApiModelProperty("批次号")
    @ExcelProperty(value = "批次号")
    private String batchNo;
    @ApiModelProperty("公司简称")
    @ExcelProperty(value = "公司简称")
    private String companyShortName;
    @ApiModelProperty("客户uid")
    @ExcelProperty(value = "uid")
    private String uid;
    @ApiModelProperty("订单号")
    @ExcelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty("协商还款金额(单位:元)")
    @ExcelProperty(value = "协商还款金额")
    @NumberFormat("##.00")
    private BigDecimal consultTotalAmt;
    @ApiModelProperty("减免金额(单位:元)")
    @ExcelProperty(value = "减免金额")
    @NumberFormat("##.00")
    private BigDecimal exemptionAmt;
    @ApiModelProperty("协商还款前剩余未还本金(单位:元)")
    @ExcelProperty(value = "协商还款前剩余未还本金")
    @NumberFormat("##.00")
    private BigDecimal lftRepPrc;
    @ApiModelProperty("协商还款金额占剩余未还本金比例")
    @ExcelProperty(value = "协商还款金额占剩余未还本金比例")
    private String consultAmtProportionStr;
    @ApiModelProperty("协商日期")
    @ExcelProperty(value = "协商日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date consultDate;
    @ApiModelProperty("协商期数")
    @ExcelProperty(value = "协商总期数")
    private Integer consultTotalPeriods;
    @ApiModelProperty("首期还款日")
    @ExcelProperty(value = "首期还款日")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date firstRepayDate;
    @ApiModelProperty("创建人")
    @ExcelProperty(value = "创建人")
    private String createdBy;
    @ApiModelProperty("创建时间")
    @ExcelProperty(value = "创建时间")
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("协商期数")
    @ExcelProperty(value = "期数")
    private Integer consultPeriods;
    @ApiModelProperty("协商还款日")
    @ExcelProperty(value = "协商还款日")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date consultRepayDate;
    @ApiModelProperty("应还金额")
    @ExcelProperty(value = "应还金额")
    @NumberFormat("##.00")
    private BigDecimal consultAmt;
    @ApiModelProperty("状态")
    @ExcelProperty(value = "状态")
    private String repayStatusDesc;
    @ApiModelProperty("还款流水号")
    @ExcelProperty(value = "还款流水号")
    private String repayNo;
}