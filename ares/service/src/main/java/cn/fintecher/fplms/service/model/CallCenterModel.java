package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.Relationship;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class CallCenterModel {

    @ApiModelProperty(value = "日期")
    @ReportAnno(name = "日期", sort = 1)
    private Date createDate;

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

    @ApiModelProperty(value = "队列号")
    @ReportAnno(name = "队列号", sort = 6)
    private String queueCode;

    @ApiModelProperty(value = "账户号")
    @ReportAnno(name = "账户号", sort = 7)
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    @ReportAnno(name = "客户姓名", sort = 8)
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @ReportAnno(name = "证件类型", sort = 9)
    private PersonalIdType idType;

    @ApiModelProperty("证件号码")
    @ReportAnno(name = "证件号码", sort = 10)
    private String idCard;

    @ApiModelProperty("时间")
    @ReportAnno(name = "时间", sort = 11)
    private String time;

    @ApiModelProperty("外显号码")
    @ReportAnno(name = "外显号码", sort = 12)
    private String showTel;

    @ApiModelProperty("呼叫号码")
    @ReportAnno(name = "呼叫号码", sort = 13)
    private String sendAccount;

    @ApiModelProperty("与客户关系")
    @ReportAnno(name = "与客户关系", sort = 14)
    private Relationship personalRelation;

    @ApiModelProperty("通话时间")
    @ReportAnno(name = "通话时间", sort = 15)
    private String talkLength;

    @ApiModelProperty("行动码")
    @ReportAnno(name = "行动码", sort = 16)
    private RuleCategory followupBack;

    @ApiModelProperty("客观码")
    @ReportAnno(name = "客观码", sort = 17)
    private String objectiveCode;

    @ApiModelProperty("修饰码")
    @ReportAnno(name = "修饰码", sort = 18)
    private String modifierCode;

    @ApiModelProperty("机构号")
    @ReportAnno(name = "机构号", sort = 19)
    private String companyCode;

    @ApiModelProperty("组别号")
    @ReportAnno(name = "组别号", sort = 20)
    private String deptNo;

    @ApiModelProperty("经办号")
    @ReportAnno(name = "经办号", sort = 21)
    private String collectorCode;

    @ApiModelProperty("操作员号")
    @ReportAnno(name = "操作员号", sort = 22)
    private String operatorCode;

}
