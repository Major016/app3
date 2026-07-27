package cn.caijiajia.collectionchannel.dto.resp.caseInfo;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

/**
 * The type Case outsource info resp.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CaseOutsourceInfoResp extends BaseResp {
    private static final long serialVersionUID = -5754055345178982636L;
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
}
