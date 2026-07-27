package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class CaseRecombineModel {

    @ApiModelProperty(value = "日期")
    @ReportAnno(name = "日期", sort = 1)
    private Date date;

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
    @ReportAnno(name = "委案月", sort = 6)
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

    @ApiModelProperty("重组结果")
    @ReportAnno(name = "重组结果", sort = 10)
    private String recombineResult;

    @ApiModelProperty("重组原因")
    @ReportAnno(name = "重组原因", sort = 11)
    private String recombineReason;
}
