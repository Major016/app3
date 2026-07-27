package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@ToString(callSuper = true)
public class CaseDetailInfoResponse extends CaseBaseInfoResponse {


    @ApiModelProperty(notes = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "最近一次还款日")
    private Date latelyPayDate;

    @ApiModelProperty("历史最大逾期总额")
    private BigDecimal historyMaxOverdueAmount;

    @ApiModelProperty("历史最大逾期天数")
    private Long historyMaxOverduePeriodDays;

    @ApiModelProperty(value = "最近6个月入催次数")
    private Long collectionAllCount;
    @ApiModelProperty(value = "最近6个月M2以上次数")
    private Long collectionM2Count;
    @ApiModelProperty(value = "规则名称")
    private String ruleName;
    @ApiModelProperty(value = "催收员id")
    private String currentCollectorId;

    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "协催催收员")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "协催催收员id")
    private String assistCollectorId;


    @ApiModelProperty(value = "自定义任务标记")
    private String tab;
    @ApiModelProperty(value = "客户管制码")
    private String controlCode;
    @ApiModelProperty(value = "客户管制码中文")
    private String controlName;
    @ApiModelProperty(value = "疫情风险标识")
    private String mark;
    @ApiModelProperty(value = "特殊资方更新完成状态")
    private String specialManagement;
    @ApiModelProperty(value = "注记")
    private String lastRemark;

    @ApiModelProperty(value = "性别")
    private String sex;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty(value = "线下还款时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date lastPublicTransferTime;

    @ApiModelProperty(value = "线下还款金额")
    private BigDecimal surplusPublicTransferAmount;

    @ApiModelProperty(value = "线下还款入账金额")
    private BigDecimal offlineIncomingAmount;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

    @ApiModelProperty("是否是分润客户")
    private String frFundSource;

    @ApiModelProperty("还款标签")
    private String repayLabel;

    @ApiModelProperty("当天还款金额")
    private BigDecimal  todayMoney;
    @ApiModelProperty("渠道编码")
    private String tenantCode;
    @ApiModelProperty("-7天内到期金额")
    private BigDecimal amountDueWithInSevDays;
    @ApiModelProperty("外部客户号")
    private String externalCaseNumber;

    @ApiModelProperty("调解案件号")
    private String medNo;
    @ApiModelProperty("案件状态")
    private String caseStatus;
    @ApiModelProperty("调解案件状态描述")
    private String caseStatusDesc;
    @ApiModelProperty("调解立案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medFilingDate;
    @ApiModelProperty("调解截至日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medExpiryDate;
    @ApiModelProperty("申请人名称")
    private String applyName;
    @ApiModelProperty("申请调解金额（单位：元）")
    private BigDecimal medMoney;
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;
    @ApiModelProperty("是否有过协商还款")
    private String consultRepaymentFlag;
    @ApiModelProperty("是否有报送中失联修复:Y-是,N-否")
    private String lostContactRepairFlag = "N";
}
