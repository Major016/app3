package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 已立案
 * @author andone1024
 */
@Data
public class ArbRegisteredExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("立案日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String yla_date;

    @ExcelProperty("仲裁立案号")
    private String yla_num;

    @ExcelProperty("仲裁费")
    private BigDecimal yla_legalFare;


}
