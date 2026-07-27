package cn.caijiajia.themis.domain.asset;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * AssetRepayInfoCsvBO
 *
 * @author shijianpeng
 */
@Data
public class AssetRepayInfoCsvBO implements Serializable {
    private static final long serialVersionUID = -708460885934682372L;
    @ApiModelProperty("订单号")
    @ExcelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty("客户uid")
    @ExcelProperty(value = "uid")
    private String uid;

    @ApiModelProperty("期数")
    @ExcelProperty(value = "期数")
    private Integer stgNo;

    @ApiModelProperty("分期计划号")
    @ExcelProperty(value = "分期计划号")
    private String stgPlnNo;

    @ApiModelProperty("到期日")
    @ExcelProperty(value = "到期日")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date dueDte;

    @ApiModelProperty("当期最新还款日期")
    @ExcelProperty(value = "当期最新还款日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date repDte;

    @ApiModelProperty("当期最新还款方式")
    @ExcelProperty(value = "当期最新还款方式")
    private String dedTyp;

    @ApiModelProperty("当期逾期阶段")
    @ExcelProperty(value = "当期逾期阶段")
    private String ovdStt;

    @ApiModelProperty("分期计划状态")
    @ExcelProperty(value = "分期计划状态")
    private String stgStt;

    @ApiModelProperty("应还本金")
    @ExcelProperty(value = "应还本金")
    @NumberFormat("##.00")
    private double prcAmt;

    @ApiModelProperty("应还利息")
    @ExcelProperty(value = "应还利息")
    @NumberFormat("##.00")
    private double schPayInt;

    @ApiModelProperty("应还担保费")
    @ExcelProperty(value = "应还担保费")
    @NumberFormat("##.00")
    private double schPayGurAmt;

    @ApiModelProperty("应还罚息")
    @ExcelProperty(value = "应还罚息")
    @NumberFormat("##.00")
    private double itsFee;

    @ApiModelProperty("应还滞纳金")
    @ExcelProperty(value = "应还滞纳金")
    @NumberFormat("##.00")
    private double latFee;

    @ApiModelProperty("应还总额")
    @ExcelProperty(value = "应还总额")
    @NumberFormat("##.00")
    private double shdSum;

    @ApiModelProperty("已还本金")
    @ExcelProperty(value = "已还本金")
    @NumberFormat("##.00")
    private double repPrc;

    @ApiModelProperty("已还利息")
    @ExcelProperty(value = "已还利息")
    @NumberFormat("##.00")
    private double repFee;

    @ApiModelProperty("已还担保费")
    @ExcelProperty(value = "已还担保费")
    @NumberFormat("##.00")
    private double repWryFee;

    @ApiModelProperty("已还罚息")
    @ExcelProperty(value = "已还罚息")
    @NumberFormat("##.00")
    private double repIts;

    @ApiModelProperty("已还滞纳金")
    @ExcelProperty(value = "已还滞纳金")
    @NumberFormat("##.00")
    private double repLatFee;

    @ApiModelProperty("已还总额")
    @ExcelProperty(value = "已还总额")
    @NumberFormat("##.00")
    private double repSum;

    @ApiModelProperty("剩余应还本金")
    @ExcelProperty(value = "剩余应还本金")
    @NumberFormat("##.00")
    private double lftPayPrc;

    @ApiModelProperty("剩余应还利息")
    @ExcelProperty(value = "剩余应还利息")
    @NumberFormat("##.00")
    private double lftPayInt;

    @ApiModelProperty("剩余应还担保费")
    @ExcelProperty(value = "剩余应还担保费")
    @NumberFormat("##.00")
    private double lftPayGurAmt;

    @ApiModelProperty("剩余应还罚息")
    @ExcelProperty(value = "剩余应还罚息")
    @NumberFormat("##.00")
    private double lftPayIts;

    @ApiModelProperty("剩余应还滞纳金")
    @ExcelProperty(value = "剩余应还滞纳金")
    @NumberFormat("##.00")
    private double lftPayLatFee;

    @ApiModelProperty("剩余应还总额")
    @ExcelProperty(value = "剩余应还总额")
    @NumberFormat("##.00")
    private double lftPaySum;
}
