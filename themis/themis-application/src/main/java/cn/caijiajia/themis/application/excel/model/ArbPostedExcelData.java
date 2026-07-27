package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

/**
 * 庭前调解
 * @author andone1024
 */
@Data
public class ArbPostedExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("裁决书编号")
    private String tqtj_tiaojiehao;

    @ExcelProperty("裁决日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String tqdj_date;

    @ExcelProperty("裁决结果")
    private String tqdj_status;

    @ExcelProperty("裁决明细")
    private String tqdj_detail;







}
