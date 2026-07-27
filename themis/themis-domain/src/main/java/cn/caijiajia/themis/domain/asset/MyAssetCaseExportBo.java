package cn.caijiajia.themis.domain.asset;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * MyAssetCaseExportBo
 */
@Data
public class MyAssetCaseExportBo {

    @ApiModelProperty("批次号")
    @ExcelProperty(value = "资处包批次号")
    private String batchNo;

    @ApiModelProperty("订单号")
    @ExcelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty("客户uid")
    @ExcelProperty(value = "uid")
    private String uid;

    @ApiModelProperty("客户姓名")
    @ExcelProperty(value = "客户姓名")
    private String cusNam;

    @ApiModelProperty("案件状态")
    @ExcelIgnore
    private String caseStatus;

    @ApiModelProperty("案件状态描述")
    @ExcelProperty(value = "案件状态")
    private String caseStatusDesc;

    @ApiModelProperty("出让时间")
    @ExcelProperty(value = "出让时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date soldTime;

    @ApiModelProperty("公司简称")
    @ExcelProperty(value = "公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    @ExcelProperty(value = "债权主体")
    private String subMai;

    @ApiModelProperty("资方名称")
    @ExcelProperty(value = "资方名称")
    private String bnkNam;

    @ApiModelProperty("担保公司")
    @ExcelProperty(value = "担保公司")
    private String guaCmp;

    @ApiModelProperty("放款金额(单位:元)")
    @ExcelProperty(value = "放款金额")
    @NumberFormat("##.00")
    private double prcAmt;

    @ApiModelProperty("逾期天数")
    @ExcelProperty(value = "逾期天数")
    private Integer ovdDay;

    @ApiModelProperty("借款期限")
    @ExcelProperty(value = "借款期限")
    private Integer stgNum;

    @ApiModelProperty("已还期数")
    @ExcelProperty(value = "已还期数")
    private Integer payOffCnt;

    @ApiModelProperty("剩余总额")
    @ExcelProperty(value = "剩余总额")
    @NumberFormat("##.00")
    private double unpaidAmt;

    @ApiModelProperty("剩余本金")
    @ExcelProperty(value = "剩余本金")
    @NumberFormat("##.00")
    private double lftRepPrc;

    @ApiModelProperty("剩余利息")
    @ExcelProperty(value = "剩余利息")
    @NumberFormat("##.00")
    private double lftRepInt;

    @ApiModelProperty("剩余担保费")
    @ExcelProperty(value = "剩余担保费")
    @NumberFormat("##.00")
    private double lftRepGuaFee;

    @ApiModelProperty("剩余罚息")
    @ExcelProperty(value = "剩余罚息")
    @NumberFormat("##.00")
    private double lftRepIts;

    @ApiModelProperty("剩余滞纳金")
    @ExcelProperty(value = "剩余滞纳金")
    @NumberFormat("##.00")
    private double lftRepLatFee;

    @ApiModelProperty("客户标签")
    @ExcelProperty(value = "客户标签")
    private String userTag;
}
