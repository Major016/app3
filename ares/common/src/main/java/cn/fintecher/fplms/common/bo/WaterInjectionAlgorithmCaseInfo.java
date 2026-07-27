package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * WaterInjectionAlgorithmCaseInfo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WaterInjectionAlgorithmCaseInfo {

    private Long id;

    private String uid;

    private String caseNumber;

    private BigDecimal  totalOverdueAmount=BigDecimal.ZERO;

    private BigDecimal  totalUnpaidPrincipal=BigDecimal.ZERO;

    private BigDecimal  totalUnpaidAmount=BigDecimal.ZERO;

    /**
     * 待分配金额
     */
    private BigDecimal  waitAllotAmount=BigDecimal.ZERO;

    private Integer overdueDays;

    private String tenantCode;
}
