package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Description: 剔除案件池查询返回实体
 * @Date 2021/02/26
 */
@Data
public class EliminateCaseSearchResponse {

    @ApiModelProperty(value = "案件ID")
    private Long id;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty("个人姓名或企业名称")
    private String personalName;

    @ApiModelProperty(value = "手机号码")
    private String mobileNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "产品编号")
    private String productNo;

    @ApiModelProperty(value = "逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "账户总金额")
    private BigDecimal caseMoney;

    @ApiModelProperty(value = "账户逾期总金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty(value = "队列代码")
    private String queueCode;

    @ApiModelProperty(value = "剔除渠道")
    private ChannelType eliminateChannel;

    @ApiModelProperty("策略剔除类型")
    private StrategyEliminateType strategyEliminateType;

    @ApiModelProperty(value = "策略代码")
    private String strategyNo;

    @ApiModelProperty(value = "账单日")
    private Date billDate;

    @ApiModelProperty(value = "应还款日")
    private Date payDate;

    @ApiModelProperty(value = "生效日期")
    private Date effectiveDate;

    @ApiModelProperty(value = "失效日期")
    private Date expirationDate;
}
