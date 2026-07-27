package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ReasonCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CaseEntityInfoResponse extends CaseBaseInfoResponse {

    @ApiModelProperty("实体类型码")
    private String entityTypeCode;

    @ApiModelProperty("实体ID(实体标识号)")
    private String entityId;

    @ApiModelProperty("实体账户数")
    private Integer entityAccountNum;

    @ApiModelProperty("实体逾期账户数")
    private Integer entityOverdueAccountNum;

    @ApiModelProperty("实体逾期账户总金额")
    private BigDecimal entityOverdueCaseMoney;

    @ApiModelProperty("实体下总金额>0的账户数")
    private Integer entityGreZeroAccountNum;

    @ApiModelProperty("实体应还金额>0的账户数")
    private Integer entityShouldGreZeroAccountNum;

    @ApiModelProperty("实体逾期金额>0的账户数")
    private Integer entityOverdueAmountGreZeroAccountNum;

    @ApiModelProperty("实体总金额")
    private BigDecimal entityCaseMoney;

    @ApiModelProperty("实体逾期金额")
    private BigDecimal entityOverdueAmount;

    @ApiModelProperty("实体未到期金额")
    private BigDecimal entityUnexpiredAmount;

    @ApiModelProperty("实体下最高逾期期数")
    private Integer entityMaxOverduePeriod;

    @ApiModelProperty("实体下最低逾期期数")
    private Integer entityMinOverduePeriod;

    @ApiModelProperty("实体下最高逾期阶段入催原因码")
    private ReasonCode entityMaxOverduePeriodReason;
}
