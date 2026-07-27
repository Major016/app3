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
public class FinalStatementInfoSumResp {

    @ApiModelProperty("计提金额汇总")
    private String settleAmountSum;
}
