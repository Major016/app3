package cn.caijiajia.aresplus.domain.bo.caseinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * 案件池
 */
@Data
public class CaseInfoResultBo {
    @ApiModelProperty(value = "infoRecordId")
    private Long infoRecordId;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "规则名称")
    private String ruleName;
    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;
    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;
    @ApiModelProperty(value = "逾期总金额")
    private BigDecimal totalOverdueAmount;
    @ApiModelProperty(value = "总欠款总额")
    private BigDecimal totalUnpaidAmount;
    @ApiModelProperty(value = "总欠款本金")
    private BigDecimal totalUnpaidPrincipal;
    @ApiModelProperty("外包机构名称")
    private String outsourceName;

    @ApiModelProperty(notes = "分配状态")
    private String allocatedStatus;

    @ApiModelProperty("最近电话码时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date latelyFollowupTime;

    @ApiModelProperty("最近电话码")
    private String phoneCode;

    @ApiModelProperty("当日跟进状态 YES是 NO否")
    private String followupStatus;

    @ApiModelProperty("出催时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date overDate;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

    @ApiModelProperty("承诺还款留案案件标识")
    private Boolean ptpRetainedCaseFlag;

    @ApiModelProperty("案件备注")
    private String caseRemark;

    @ApiModelProperty(value = "停催状态，YES-停催 NO-正常")
    private String stopCollectionStatus;
}
