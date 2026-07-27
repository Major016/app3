package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 全部案件池查询响应实体
 *
 * @author shijianpeng
 */
@ApiModel(value = "LawAllCaseInfoResp", description = "全部案件池查询响应实体")
@Data
@ExcelIgnoreUnannotated
public class LawAllCaseInfoResp {
    @ApiModelProperty("批次号")
    @ExcelProperty(value = "批次号")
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
    @ExcelProperty(value = "案件状态")
    private String caseStatus;

    @ApiModelProperty("打标状态")
    private String tagStatus;

    @ApiModelProperty("打标状态描述")
    @ExcelProperty(value = "打标状态")
    private String tagStatusDesc;

    @ApiModelProperty("打标说明")
    @ExcelProperty(value = "打标说明")
    private String tagDesc;

    @ApiModelProperty("跟进人")
    private String operatorName;

    @ApiModelProperty("分配状态")
    private String allotStatus;

    @ApiModelProperty("分配状态描述")
    private String allotStatusDesc;

    @ApiModelProperty("分配时间:格式 yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private String allotDate;

    @ApiModelProperty("公司简称")
    @ExcelProperty(value = "公司简称")
    private String companyShortName;

    @ApiModelProperty("公司Code")
    private String companyCode;

    @ApiModelProperty("案件进展")
    @ExcelProperty(value = "案件进展")
    private String caseProgress;

    @ApiModelProperty("债权主体")
    @ExcelProperty(value = "债权主体")
    private String subMai;

    @ApiModelProperty("资方名称")
    @ExcelProperty(value = "资方名称")
    private String bnkNam;

    @ApiModelProperty("担保公司")
    @ExcelProperty(value = "担保公司")
    private String guaCmp;

    @ApiModelProperty("备注")
    @ExcelProperty(value = "备注")
    private String remark;

    @ApiModelProperty("放款金额(单位:元)")
    @ExcelProperty(value = "放款金额")
    @NumberFormat("##.00")
    private double prcAmt;

    @ApiModelProperty("逾期天数")
    @ExcelProperty(value = "逾期天数")
    private Integer ovdDay;

    @ApiModelProperty("委案总额")
    @ExcelProperty(value = "委案总额")
    @NumberFormat("##.00")
    private double unpaidAmt;

    @ApiModelProperty("委案本金")
    @ExcelProperty(value = "委案本金")
    @NumberFormat("##.00")
    private double lftRepPrc;

    @ApiModelProperty("借款期限")
    @ExcelProperty(value = "借款期限")
    private Integer stgNum;

    @ApiModelProperty("已还期数")
    @ExcelProperty(value = "已还期数")
    private Integer payOffCnt;

    @ApiModelProperty("委案利息")
    @ExcelProperty(value = "委案利息")
    @NumberFormat("##.00")
    private double lftRepInt;

    @ApiModelProperty("委案担保费")
    @ExcelProperty(value = "委案担保费")
    @NumberFormat("##.00")
    private double lftRepGuaFee;

    @ApiModelProperty("委案罚息")
    @ExcelProperty(value = "委案罚息")
    @NumberFormat("##.00")
    private double lftRepIts;

    @ApiModelProperty("委案滞纳金")
    @ExcelProperty(value = "委案滞纳金")
    @NumberFormat("##.00")
    private double lftRepLatFee;

    @ApiModelProperty("委案到期日")
    @JSONField(format = "yyyy-MM-dd")
    @ExcelProperty(value = "委案到期日")
    @DateTimeFormat(value = "yyyy-MM-dd")
    private Date entrustEndDate;

}
