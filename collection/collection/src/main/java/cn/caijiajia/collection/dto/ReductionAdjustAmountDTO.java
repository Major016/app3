package cn.caijiajia.collection.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReductionAdjustAmountDTO implements Serializable {
    /**
     * 逾期计划，客户维度最高可减免金额(单位：分)
     */
    private Integer overduePlanMaxAmount;
    /**
     * 逾期及最近一期M0，客户维度最高可减免金额(单位：分)
     */
    private Integer currentPlanMaxAmount;
    /**
     * 全部计划，客户维度最高可减免金额(单位：分)
     */
    private Integer allPlanMaxAmount;
}
