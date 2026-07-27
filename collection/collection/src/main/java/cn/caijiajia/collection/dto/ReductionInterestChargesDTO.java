package cn.caijiajia.collection.dto;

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
public class ReductionInterestChargesDTO implements Serializable {
    /**
     * 逾期息费
     */
    private Integer overdueInterestChargesAmount;
    /**
     * 逾期及最近一期M0息费
     */
    private Integer currentInterestChargesAmount;
    /**
     * 全部息费
     */
    private Integer allInterestChargesAmount;
}
