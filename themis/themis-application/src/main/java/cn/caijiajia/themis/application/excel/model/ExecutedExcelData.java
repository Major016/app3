package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 已执行
 * @author andone1024
 */
@Data
public class ExecutedExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;


    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("执行日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String yzx_zhixingriqi;

    @ExcelProperty("已划扣金额")
    private BigDecimal yzx_yihuakoujine;

    @ExcelProperty("执行结果")
    private String yzx_zhixingjieguo;

    @ExcelProperty("执行明细")
    private String yzx_zhixingmingxi;





}
