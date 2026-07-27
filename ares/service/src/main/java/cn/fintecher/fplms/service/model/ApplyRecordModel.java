package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ApplyRecordModel {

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

    @ApiModelProperty("审批流水号")
    @ReportAnno(name = "审批流水号", sort = 11)
    private Long applyId;

    @ApiModelProperty("审批类型")
    @ReportAnno(name = "审批类型", sort = 12)
    private ApplyCategory applyCategory;

    @ApiModelProperty("发起人")
    @ReportAnno(name = "发起人", sort = 13)
    private String applyRealName;

    @ApiModelProperty("机构号")
    @ReportAnno(name = "机构号", sort = 14)
    private String companyCode;

    @ApiModelProperty("经办号")
    @ReportAnno(name = "经办号", sort = 15)
    private String collectorCode;

    @ApiModelProperty("发起日期")
    @ReportAnno(name = "发起日期", sort = 16)
    private String applyDate;

    @ApiModelProperty("发起时间")
    @ReportAnno(name = "发起时间", sort = 17)
    private String applyTime;

    @ApiModelProperty("审批环节")
    @ReportAnno(name = "审批环节", sort = 18)
    private ApplyStatus applyStatus;

    @ApiModelProperty("进入当前环节时间")
    @ReportAnno(name = "进入当前环节时间", sort = 19)
    private Date approvalTime;

    @ApiModelProperty("当前审批人")
    @ReportAnno(name = "当前审批人", sort = 20)
    private String approvalRealName;

    @ApiModelProperty("上一审批人")
    @ReportAnno(name = "上一审批人", sort = 21)
    private String lastApprovalRealName;

    @ApiModelProperty("上一审批结论")
    @ReportAnno(name = "上一审批结论", sort = 22)
    private String lastApprovalOpinion;

    @ApiModelProperty("上一审批时间")
    @ReportAnno(name = "上一审批时间", sort = 23)
    private Date lastApprovalTime;

    @ApiModelProperty("审批备注")
    @ReportAnno(name = "审批备注", sort = 24)
    private String approvalOpinion;

}
