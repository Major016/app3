package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.RuleCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/17 17:20
 * @Description:
 */
@Data
public class OutSourceAllotCaseInfoResponse{

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("规则码code")
    private String ruleCode;

    @ApiModelProperty("规则码名称")
    private String ruleName;

    @ApiModelProperty("催收方式")
    private RuleCategory ruleCategory;

    @ApiModelProperty("逾期天数")
    private String customerName;

    @ApiModelProperty("逾期总金额")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("欠款总金额")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty(notes = "逾期状态")
    private String overdueStatus;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("订单笔数")
    private Long orderCount;

    @ApiModelProperty("委外-前手公司ID")
    private Long preOutSourceId;

    @ApiModelProperty(value = "租户编号")
    private String tenantCode;



}
