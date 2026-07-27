package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 账单汇总
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatementAccountSumResp {
    @ApiModelProperty("对账单金额汇总")
    private String statementAmountSum;

    @ApiModelProperty("供应商对账单金额汇总")
    private String supplierStatementAmountSum;

    @ApiModelProperty("计提金额汇总")
    private String accrualAmountSum;
}
