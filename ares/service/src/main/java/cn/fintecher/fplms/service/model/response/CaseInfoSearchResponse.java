package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 案件查询返回实体
 * @Date 2020/12/01
 */
@Data
public class CaseInfoSearchResponse {

    @ApiModelProperty(value = "案件ID")
    private Long id;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "客户类型 个人｜企业")
    private PersonalType personalType;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "证件号")
    private String idCard;

    @ApiModelProperty(value = "逾期总金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "账户总金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "还款日")
    private Date payDate;

    @ApiModelProperty("账单日")
    private Date billDate;

    @ApiModelProperty("产品类型")
    private String productType;

    @ApiModelProperty("产品编号")
    private String productNo;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty(value = "渠道码")
    private RuleCategory channelCode;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty(notes = "分配状态")
    private AllocatedStatus allocatedStatus;

    @ApiModelProperty("机构号")
    private String companyCode;

    @ApiModelProperty("组别号")
    private String deptNo;

    @ApiModelProperty("催收员代号（经办代号）")
    private String currentCollectorCode;

    @ApiModelProperty(value = "锁定时间")
    private Date lockTime;

    @ApiModelProperty(value = "留案到期日期")
    private Date leaveDueDate;

    @ApiModelProperty("队列时间")
    private Date queueDate;

    //结案码待定
    @ApiModelProperty("最新跟进时间")
    private Date followupTime;

    @ApiModelProperty(value = "案件状态")
    private InnerCaseState innerCaseState;

    @ApiModelProperty("进入渠道时间")
    private Date inChannelDate;

    @ApiModelProperty(notes = "渠道类型")
    private RuleCategory ruleCategory;

    @ApiModelProperty("客观码")
    private String objectiveCode;

    @ApiModelProperty("修饰码")
    private String modifierCode;

}
