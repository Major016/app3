package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallStrategyReq {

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
    /**
     * 渠道编码
     */
    private String tenantCode;

    /**
     * 页码
     */
    Integer pageNum;

    /**
     *
     */
    Integer pageSize;


}
