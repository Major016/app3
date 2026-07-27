package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictListStrategyVo {

    /**
     * id
     */
    private Long id;
    /**
     * 策略名
     */
    private String strategyName;

    /**
     * 规则码
     */
    private String ruleCode;

    /**
     * 总轮次
     */
    private long totalRound;

    /**
     * 状态
     */
    private String status;

    /**
     * 城市
     */
    public String city;

    /**
     * 活动切分标识：活动切分：Y, 活动不切分：N
     */
    public String activeFlag;

}
