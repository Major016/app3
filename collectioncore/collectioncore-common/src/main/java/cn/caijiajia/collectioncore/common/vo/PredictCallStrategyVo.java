package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallStrategyVo {

    /**
     * 策略id
     */
    private Long id;

    /**
     * 策略code
     */
    private String strategyCode;

    /**
     * 策略名称
     */
    private String strategyName;

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 状态
     */
    private String status;
}
