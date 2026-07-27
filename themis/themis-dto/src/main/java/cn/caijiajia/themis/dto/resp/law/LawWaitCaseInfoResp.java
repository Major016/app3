package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 待分配案件池查询响应实体
 *
 * @author shijianpeng
 */
@Data
@ApiModel("待分配案件池查询响应实体")
public class LawWaitCaseInfoResp implements Serializable {
    private static final long serialVersionUID = 8242705141372963693L;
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
    @ExcelProperty(value = "案件状态")
    private String caseStatus;
    @ApiModelProperty("债权主体")
    @ExcelProperty(value = "债权主体")
    private String subMai;
    @ApiModelProperty("资金方名称")
    @ExcelProperty(value = "资金名称")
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
    @ApiModelProperty("借款期数")
    @ExcelProperty(value = "借款期数")
    private Integer stgNum;
    @ApiModelProperty("已还期数")
    @ExcelProperty(value = "已还期数")
    private Integer payOffCnt;
    @ApiModelProperty("委案总额")
    @ExcelProperty(value = "委案总额")
    @NumberFormat("##.00")
    private double unpaidAmt;
    @ApiModelProperty("委案本金")
    @ExcelProperty(value = "委案本金")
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
    @ApiModelProperty("备注")
    private String remark;
}
