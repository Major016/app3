package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

/**
 * 司法确认/赋强公证
 *
 * @author andone1024
 */
@Data
public class JudicialNegotiateExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    @ExcelProperty("业务模式")
    private String businessMode;

    @ExcelProperty("证书编号")
    private String certCode;

    @ExcelProperty("司法确认/公证日期")
    private String confirmDate;




}
