package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件查找的跟进记录导出
 * @Date 2019/3/19
 */
@Data
public class CaseSearchExportVisitFollowModel {

    @ApiModelProperty(value = "案件编号")
    @ExcelAnno(cellName = "案件编号")
    private String caseNumber;

    @ApiModelProperty(value = "逾期阶段")
    @ExcelAnno(cellName = "逾期阶段")
    private String overdueStage;

    @ApiModelProperty(value = "催记类型")
    @ExcelAnno(cellName = "催记类型")
    private String followupType;

    @ApiModelProperty("外访日期")
    @ExcelAnno(cellName = "外访日期")
    private Date createTime;

    @ApiModelProperty("外访人员")
    @ExcelAnno(cellName = "外访人员")
    private String operatorRealName;

    @ApiModelProperty("地址类型")
    @ExcelAnno(cellName = "地址类型")
    private String addressType;

    @ApiModelProperty("外访地址")
    @ExcelAnno(cellName = "外访地址")
    private String addressDetail;

    @ApiModelProperty("定位地址")
    @ExcelAnno(cellName = "定位地址")
    private String addressGps;

    @ApiModelProperty("地址核实")
    @ExcelAnno(cellName = "地址核实")
    private String addressStatus;

    @ApiModelProperty("外访对象")
    @ExcelAnno(cellName = "外访对象")
    private String custType;

    @ApiModelProperty("姓名")
    @ExcelAnno(cellName = "姓名")
    private String targetName;

    @ApiModelProperty("关系")
    @ExcelAnno(cellName = "关系")
    private String relationship;

    @ApiModelProperty("债务人情况")
    @ExcelAnno(cellName = "债务人情况")
    private String debtorStatus;

    @ApiModelProperty("车辆情况")
    @ExcelAnno(cellName = "车辆情况")
    private String carStatus;

    @ApiModelProperty("还款情况")
    @ExcelAnno(cellName = "还款情况")
    private String repaymentStatus;

    @ApiModelProperty("风险评估")
    @ExcelAnno(cellName = "风险评估")
    private String riskAssessment;

    @ApiModelProperty("跟进时间")
    @ExcelAnno(cellName = "跟进时间")
    private Date followTime;

    @ApiModelProperty("财产线索")
    @ExcelAnno(cellName = "财产线索")
    private String propertyClues;

    @ApiModelProperty("签署文件")
    @ExcelAnno(cellName = "签署文件")
    private String signPaperType;

    @ApiModelProperty("外访描述")
    @ExcelAnno(cellName = "外访描述")
    private String followContent;

    @ApiModelProperty("个人处理意见")
    @ExcelAnno(cellName = "个人处理意见")
    private String personalOpinions;
}
