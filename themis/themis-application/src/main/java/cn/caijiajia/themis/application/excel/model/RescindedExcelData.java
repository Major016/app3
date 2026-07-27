package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 已撤诉
 * @author andone1024
 */
@Data
public class RescindedExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;


    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("撤诉原因")
    private String ycs_chesuyuanyin;






}
