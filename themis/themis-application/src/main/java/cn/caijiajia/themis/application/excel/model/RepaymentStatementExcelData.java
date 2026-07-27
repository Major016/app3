package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 还款流水
 * @author andone1024
 */
@Data
public class RepaymentStatementExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("还款日期")
    @DateTimeFormat("yyyy-MM-dd")
    @ExcelFieldValid(message = "还款日期不能为空")
    private String repayDate;

    @ExcelProperty("还款总额")
    @ExcelFieldValid(message = "还款总额不能为空")
    private BigDecimal repayAmt;

    @ExcelProperty("官费金额")
    @ExcelFieldValid(message = "官费金额不能为空")
    private BigDecimal governmentFee;

    @ExcelProperty("是否结清")
    @ExcelFieldValid(message = "是否结清不能为空")
    private String paidOffFlag;


}
