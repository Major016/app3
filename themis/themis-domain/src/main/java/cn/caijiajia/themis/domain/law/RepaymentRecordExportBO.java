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
 * RepaymentRecordExportBO
 *
 * @author shijianpeng
 */
@Data
public class RepaymentRecordExportBO implements Serializable {
    private static final long serialVersionUID = 8741169993121430429L;
    @ApiModelProperty("还款流水号")
    @ExcelProperty(value = "还款流水号")
    private String repayNo;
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
    @ApiModelProperty("还款日期")
    @ExcelProperty(value = "还款日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date repayDate;
    @ApiModelProperty("还款金额")
    @ExcelProperty(value = "还款总额")
    @NumberFormat("##.00")
    private BigDecimal repayAmt;
    @ApiModelProperty("官费金额")
    @ExcelProperty(value = "官费")
    @NumberFormat("##.00")
    private BigDecimal governmentFee;
    @ApiModelProperty("是否结清")
    @ExcelProperty(value = "是否结清")
    private String paidOffFlagDesc;
    @ApiModelProperty("状态")
    @ExcelProperty(value = "状态")
    private String statusDesc;
    @ApiModelProperty("创建人")
    @ExcelProperty(value = "创建人")
    private String createdBy;
    @ApiModelProperty("创建时间")
    @ExcelProperty(value = "创建时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("修改人")
    @ExcelProperty(value = "修改人")
    private String updatedBy;
    @ApiModelProperty("修改时间")
    @ExcelProperty(value = "修改时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}