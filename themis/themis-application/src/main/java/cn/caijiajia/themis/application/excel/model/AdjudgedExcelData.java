package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

/**
 * 已判决
 * @author andone1024
 */
@Data
public class AdjudgedExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    /**
     * 以下字段兼容一期前端已定义的key
     */

    @ExcelProperty("判决书编号")
    private String ypj_pjsNum;

    @ExcelProperty("判决日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String ypj_date;


    @ExcelProperty("判决结果")
    private String ypj_panjuejieguo;

    @ExcelProperty("判决明细")
    private String ypj_mingxi;


}
