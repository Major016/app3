package cn.caijiajia.collectionchannel.dto.resp.caseInfo;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 案件信息
 *
 * @author shijianpeng
 */
@ApiModel("案件信息响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class CaseInfoResp extends BaseResp {
    private static final long serialVersionUID = -4286710948457489556L;
    @ApiModelProperty("当期应还金额")
    private BigDecimal currentScheduleTotalAmount;
    @ApiModelProperty("逾期天数")
    private Integer overdueDays;
    @ApiModelProperty("逾期状态")
    private String overdueStatus;
    @ApiModelProperty("最近一次缴款日")
    private Date lastRepaymentTime;
    @ApiModelProperty("入账金额")
    private BigDecimal offlineIncomingAmount;
    @ApiModelProperty("欠款总额")
    private BigDecimal totalUnpaidAmount;
    @ApiModelProperty("欠款总本金")
    private BigDecimal totalUnpaidPrincipal;
    @ApiModelProperty("逾期总金额")
    private BigDecimal totalOverdueAmount;
    @ApiModelProperty("线下还款金额")
    private BigDecimal surplusPublicTransferAmount;
    @ApiModelProperty("线下还款时间")
    private Date lastPublicTransferTime;
    @ApiModelProperty("客户管制码")
    private String blockCode;
    @ApiModelProperty("疫情风险标识")
    private String epidemicRiskLevel;
    @ApiModelProperty("特殊资方更新完成状态")
    private String specialCapitalUpdateDoneStatus;
    @ApiModelProperty("性别")
    private String sex;
    @ApiModelProperty("-7天内到期金额")
    private BigDecimal amountDueWithInSevDays;
    @ApiModelProperty(value = "外部客户号")
    private String externalCaseNumber;
}
