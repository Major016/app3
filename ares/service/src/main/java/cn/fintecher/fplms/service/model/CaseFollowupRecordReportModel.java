package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.RuleCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 批注流水报表
 * @Date 2020/12/07
 */
@Data
public class CaseFollowupRecordReportModel {

    @ApiModelProperty("日期")
    @ReportAnno(name = "日期")
    private Date createDay;

    @ApiModelProperty(value = "委案批次号")
    @ReportAnno(name = "委案批次号", sort = 2)
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @ReportAnno(name = "委案月", sort = 3)
    private String month;

    @ApiModelProperty(value = "客户号")
    @ReportAnno(name = "客户号", sort = 4)
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @ReportAnno(name = "实体号", sort = 5)
    private String entityNo;

    @ApiModelProperty(value = "账户号")
    @ReportAnno(name = "账户号", sort = 6)
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    @ReportAnno(name = "客户姓名", sort = 7)
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @ReportAnno(name = "证件类型", sort = 8)
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    @ReportAnno(name = "证件号码", sort = 9)
    private String idCard;

    @ApiModelProperty("时间")
    @ReportAnno(name = "时间", sort = 10, patten = "yyyy-MM-dd HH:mm:ss")
    private Date timeCreated;

    @ApiModelProperty(value = "渠道码")
    @ReportAnno(name = "渠道码", sort = 11)
    private RuleCategory ruleCategory;

    @ApiModelProperty(value = "客观码")
    @ReportAnno(name = "客观码", sort = 12)
    private String objectiveCode;

    @ApiModelProperty(value = "修饰码")
    @ReportAnno(name = "修饰码", sort = 13)
    private String modifierCode;

    @ApiModelProperty("行动备注")
    @ReportAnno(name = "行动备注", sort = 14)
    private String followContent;

    @ApiModelProperty("机构号")
    @ReportAnno(name = "机构号", sort = 15)
    private String companyCode;

    @ApiModelProperty("组别号")
    @ReportAnno(name = "组别号", sort = 16)
    private String collectorDeptNo;

    @ApiModelProperty("经办号")
    @ReportAnno(name = "经办号", sort = 17)
    private String currentCollectorCode;

    @ApiModelProperty("操作人号")
    @ReportAnno(name = "操作员号", sort = 18)
    private String operatorCode;

}
