package cn.caijiajia.collectionmeasure.dto.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 对账单汇总
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatementAccountSumVo {
    @ApiModelProperty("对账单金额汇总")
    private BigDecimal statementAmountSum;

    @ApiModelProperty("供应商对账单金额汇总")
    private BigDecimal supplierStatementAmountSum;

    @ApiModelProperty("计提金额汇总")
    private BigDecimal accrualAmountSum;
}
