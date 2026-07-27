package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * WaterInjectionAlgorithmContext
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WaterInjectionAlgorithmContext {

    /**
     * 待分配总金额
     */
    private BigDecimal totalWaitAllotAmount;

    /**
     * 存量总金额
     */
    private BigDecimal totalStockAmount;

    /**
     * 总系数
     */
    private BigDecimal totalProportion;
}
