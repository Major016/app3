package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 诉中保全
 * @author andone1024
 */
@Data
public class PreservationInLitigationExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;
    /**
     * 以下字段兼容一期前端已定义的key
     */

    @ExcelProperty("裁定日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String szbq_rulingDate;

    @ExcelProperty("财保号")
    private String szbq_warrantyNum;

    @ExcelProperty("状态")
    private String szbq_status;

    @ExcelProperty("保全金额")
    private BigDecimal szbq_saveMoney;

    @ExcelProperty("冻结金额")
    private BigDecimal szbq_freezeMoney;

    @ExcelProperty("冻结开始日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String szbq_freezeStartDate;

    @ExcelProperty("冻结失效日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String szbq_freezeEndDate;



}
