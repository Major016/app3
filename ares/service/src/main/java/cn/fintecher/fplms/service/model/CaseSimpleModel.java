package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.enums.RecombinationState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 账户simple model
 * @Date 2020/12/4 9:32
 **/
@Data
public class CaseSimpleModel {

    @ApiModelProperty(notes = "账户ID")
    private Long id;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty("实体ID")
    private String entityId;

    @ApiModelProperty("应还金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "总剩余金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty("前经办Code")
    private String priorHandlerCode;

    @ApiModelProperty("重组标识")
    private RecombinationState recombinationState;

    @ApiModelProperty("经办ID")
    private Long currentCollectorId;

}
