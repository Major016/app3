package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author
 */
@Data
public class ManualCaseData implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "案件ID")
    private Long id;

    @ApiModelProperty(value = "案件欠款金额")
    private BigDecimal amt = BigDecimal.ZERO;

    @ApiModelProperty(value = "案件逾期本金")
    private BigDecimal capital;

    @ApiModelProperty(value = "案件分案金额")
    private BigDecimal outAmount;

    @ApiModelProperty(value = "案件逾期本金")
    private BigDecimal overdueCapital;
}
