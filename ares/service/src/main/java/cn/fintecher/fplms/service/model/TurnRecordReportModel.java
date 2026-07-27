package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class TurnRecordReportModel {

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
    private String entityId;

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

    @ApiModelProperty("流转前队列代码")
    @ReportAnno(name = "流转前队列代码", sort = 11)
    private String beforeQueueCode;

    @ApiModelProperty("流转后队列代码")
    @ReportAnno(name = "流转后队列代码", sort = 12)
    private String afterQueueCode;

    @ApiModelProperty("流转前机构号")
    @ReportAnno(name = "流转前机构号", sort = 13)
    private String lastDeptNo;

    @ApiModelProperty("流转后机构号")
    @ReportAnno(name = "流转后机构号", sort = 14)
    private String deptNo;

    @ApiModelProperty("流转前经办")
    @ReportAnno(name = "流转前经办", sort = 15)
    private String lastCollectorCode;

    @ApiModelProperty("流转后经办")
    @ReportAnno(name = "流转后经办", sort = 16)
    private String currentCollectorCode;
}
