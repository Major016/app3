package cn.caijiajia.collectionmeasure.dto.vo;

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
public class CheckInfoSumVo {
    @ApiModelProperty("计数汇总")
    private BigDecimal chargingNumSum;

    @ApiModelProperty("计费金额汇总")
    private BigDecimal chargingAmountSum;

    @ApiModelProperty("账单金额汇总")
    private BigDecimal checkAmountSum;
}
