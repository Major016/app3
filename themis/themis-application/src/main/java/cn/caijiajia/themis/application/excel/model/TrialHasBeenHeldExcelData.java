package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

/**
 * 已开庭
 * @author andone1024
 */
@Data
public class TrialHasBeenHeldExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("开庭日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String ykt_startDate;

    @ExcelProperty("庭审明细")
    private String ykt_tingshenmingxi;


}
