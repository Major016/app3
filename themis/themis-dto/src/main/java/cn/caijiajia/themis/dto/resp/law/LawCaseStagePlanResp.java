package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Law case stage plan resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/18
 */
@Data
@ApiModel(value = "LawCaseStagePlanResp",description = "案件详情-分期计划详情响应实体")
public class LawCaseStagePlanResp {
    @ApiModelProperty("期数")
    private Integer stgNo;

    @ApiModelProperty("分期计划号")
    private String stgPlnNo;

    @ApiModelProperty("到期日")
    @JSONField(format = "yyyy-MM-dd")
    private Date dueDte;

    @ApiModelProperty("当期最新还款日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date repDte;

    @ApiModelProperty("当期最新还款方式")
    private String dedTyp;

    @ApiModelProperty("当期逾期阶段")
    private String ovdStt;

    @ApiModelProperty("分期计划状态")
    private String stgStt;

    @ApiModelProperty("应还本金")
    private double prcAmt;

    @ApiModelProperty("应还利息")
    private double schPayInt;

    @ApiModelProperty("应还担保费")
    private double schPayGurAmt;

    @ApiModelProperty("应还罚息")
    private double itsFee;

    @ApiModelProperty("应还滞纳金")
    private double latFee;

    @ApiModelProperty("应还总额")
    private double shdSum;

    @ApiModelProperty("已还本金")
    private double repPrc;

    @ApiModelProperty("已还利息")
    private double repFee;

    @ApiModelProperty("已还担保费")
    private double repWryFee;

    @ApiModelProperty("已还罚息")
    private double repIts;

    @ApiModelProperty("已还滞纳金")
    private double repLatFee;

    @ApiModelProperty("已还总额")
    private double repSum;

    @ApiModelProperty("剩余应还本金")
    private double lftPayPrc;

    @ApiModelProperty("剩余应还利息")
    private double lftPayInt;

    @ApiModelProperty("剩余应还担保费")
    private double lftPayGurAmt;

    @ApiModelProperty("剩余应还罚息")
    private double lftPayIts;

    @ApiModelProperty("剩余应还滞纳金")
    private double lftPayLatFee;

    @ApiModelProperty("剩余应还总额")
    private double lftPaySum;
}
