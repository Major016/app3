package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 庭前调解
 * @author andone1024
 */
@Data
public class PreCourtMediationExcelData {

    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("调解号")
    private String tqtj_tiaojiehao;

    @ExcelProperty("调解日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String tqdj_date;

    @ExcelProperty("状态")
    private String tqdj_status;

    @ExcelProperty("还款方式")
    private String tqdj_rembursementWay;

    @ExcelProperty("还款日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String tqdj_rembursementDate;


    @ExcelProperty("期数")
    private String tqdj_qishu;

    @ExcelProperty("首次还款金额")
    private BigDecimal tqdj_shoucihuankuanjine;





}
