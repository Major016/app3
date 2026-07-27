package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NameListEliminateModel {
    @ApiModelProperty(notes = "序号")
    @ReportAnno(name = "序号", sort = 1)
    private String id;

    @ApiModelProperty(notes = "客户号")
    @ReportAnno(name = "客户号", sort = 2)
    private String custNo;

    @ApiModelProperty(notes = "账户号")
    @ReportAnno(name = "账户号", sort = 3)
    private String caseNumber;

    @ApiModelProperty(notes = "剔除渠道")
    @ReportAnno(name = "剔除渠道", sort = 4)
    private String channelType;

    @ApiModelProperty("有效日期")
    @ReportAnno(name = "有效日期" ,sort = 5)
    private String effectiveTime;

    @ApiModelProperty("剔除原因")
    @ReportAnno(name = "剔除原因", sort = 6)
    private String remark;

    @ApiModelProperty("剔除类型")
    @ReportAnno(name = "剔除类型", sort = 7)
    private String strategyEliminateType;
}
