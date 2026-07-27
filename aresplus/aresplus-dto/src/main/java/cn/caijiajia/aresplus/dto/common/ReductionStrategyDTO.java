package cn.caijiajia.aresplus.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 减免策略数据
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReductionStrategyDTO implements Serializable {
    private static final long serialVersionUID = 2739246447065383634L;
    /**
     * 客户评级
     */
    private String customerLevel;
    /**
     * 本次是否可进行逾期计划调整或逾期及最近一期M0调整
     */
    private Boolean canCurrentPlanAdjust;
    /**
     * 本次是否可进行全部计划调整
     */
    private Boolean canAllPlanAdjust;
    /**
     * 近6月历史贡献总息费(单位：分)
     */
    private Integer lastSixInterestChargesAmount;
}
