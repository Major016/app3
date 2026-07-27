package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.ReasonCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description 队列案件查询相应实体
 * @Date 2020/11/26 19:16
 **/
@Data
public class QueueCasesResponse {

    @ApiModelProperty(value = "案件ID")
    private Long id;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty("应还金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "总剩余金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(notes = "委托方id")
    private Long principalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty("账单日")
    private Date billDate;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("应还款日")
    private Date payDate;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "客戶號")
    private String personalNo;

    @ApiModelProperty(value = "渠道码")
    private RuleCategory channelCode;

    @ApiModelProperty("客群代码")
    private String customersCode;

    @ApiModelProperty("队列时间")
    private Date queueDate;

    @ApiModelProperty(value = "证件号")
    private String idCard;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "还款日")
    private String perDueDate;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty("是否管理员")
    private Integer isAdmin;
}
