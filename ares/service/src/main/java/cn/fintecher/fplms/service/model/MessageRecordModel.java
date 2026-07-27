package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class MessageRecordModel {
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

    @ApiModelProperty(value = "发送号码")
    @ReportAnno(name = "发送号码", sort =11)
    private String mobileNo;

    @ApiModelProperty("与客户关系")
    @ReportAnno(name = "与客户关系", sort = 12)
    private String personalRelation;

    @ApiModelProperty(value = "行动模板")
    @ReportAnno(name = "行动模板", sort = 13)
    private String tempelateName;

    @ApiModelProperty(value = "发送结果")
    @ReportAnno(name = "发送结果", sort = 14)
    private String messageStatus;

    @ApiModelProperty("机构号")
    @ReportAnno(name = "机构号", sort = 15)
    private String companyCode;

    @ApiModelProperty("经办号")
    @ReportAnno(name = "经办号", sort = 16)
    private String collectorCode;

    @ApiModelProperty("操作人号")
    @ReportAnno(name = "操作人号", sort = 17)
    private String operatorCode;
}
