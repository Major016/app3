package cn.caijiajia.themis.application.excel.model;

import cn.caijiajia.themis.application.excel.ExcelFieldValid;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 诉前调解
 *
 * @author andone1024
 */
@Data
public class PreLitigationMediationExcelData {
    @ExcelProperty("订单号")
    @ExcelFieldValid(message = "订单号不能为空")
    private String orderNo;

    @ExcelProperty("案件进展")
    @ExcelFieldValid(message = "案件进展不能为空")
    private String progressType;

    /**
     * 以下字段兼容一期前端已定义的key
     */
    @ExcelProperty("调解机构")
    private String sqtj_tiaojiejigou;

    @ExcelProperty("调解号")
    private String sqtj_tiaojiehao;

    @ExcelProperty("调解日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String sqtj_tiaojieDate;

    @ExcelProperty("状态")
    private String sqtj_zhuangtai;

    @ExcelProperty("还款方式")
    private String sqtj_huankuanfangshi;

    @ExcelProperty("还款日期")
    @DateTimeFormat("yyyy-MM-dd")
    private String sqtj_date;

    @ExcelProperty("期数")
    private String sqtj_qishu;

    @ExcelProperty("首次还款金额")
    private BigDecimal sqtj_shoucijine;

}
