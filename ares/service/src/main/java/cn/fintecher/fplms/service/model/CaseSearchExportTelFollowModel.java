package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.RuleCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件查找的跟进记录导出
 * @Date 2019/3/19
 */
@Data
public class CaseSearchExportTelFollowModel {

    @ApiModelProperty("日期")
    @ExcelAnno(cellName = "日期")
    private Date createDay;

    @ApiModelProperty(value = "委案批次号")
    @ExcelAnno(cellName = "委案批次号")
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @ExcelAnno(cellName = "委案月")
    private String month;

    @ApiModelProperty(value = "客户号")
    @ExcelAnno(cellName = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @ExcelAnno(cellName = "实体号")
    private String entityNo;

    @ApiModelProperty(value = "账户号")
    @ExcelAnno(cellName = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    @ExcelAnno(cellName = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @ExcelAnno(cellName = "证件类型")
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    @ExcelAnno(cellName = "证件号码")
    private String idCard;

    @ApiModelProperty("时间")
    @ExcelAnno(cellName = "时间")
    private Date timeCreated;

    @ApiModelProperty(value = "渠道码")
    @ExcelAnno(cellName = "渠道码")
    private RuleCategory ruleCategory;

    @ApiModelProperty(value = "客观码")
    @ExcelAnno(cellName = "客观码")
    private String objectiveCode;

    @ApiModelProperty(value = "修饰码")
    @ExcelAnno(cellName = "修饰码")
    private String modifierCode;

    @ApiModelProperty("行动备注")
    @ExcelAnno(cellName = "行动备注")
    private String followContent;

    @ApiModelProperty("机构号")
    @ExcelAnno(cellName = "机构号")
    private String companyCode;

    @ApiModelProperty("组别号")
    @ExcelAnno(cellName = "组别号")
    private String collectorDeptNo;

    @ApiModelProperty("经办号")
    @ExcelAnno(cellName = "经办号")
    private String currentCollectorCode;

    @ApiModelProperty("操作人号")
    @ExcelAnno(cellName = "操作员号")
    private String operatorCode;

}
