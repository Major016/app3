package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 诉前保全
 * @author andone1024
 */
@Data
public class PreLitigationPreservationExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;


    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("法院信息")
    private String sqbq_courtInfo;

    @ExcelProperty("裁定日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String sqbq_rulingDate;

    @ExcelProperty("财保号")
    private String sqbq_warrantyNum;

    @ExcelProperty("状态")
    private String sqbq_status;

    @ExcelProperty("保全金额")
    private BigDecimal sqbq_saveMoney;

    @ExcelProperty("冻结金额")
    private BigDecimal sqbq_freezeMoney;

    @ExcelProperty("冻结开始日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String sqbq_freezeStartDate;

    @ExcelProperty("冻结失效日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String sqbq_freezeEndDate;


}
