package cn.caijiajia.collectioncore.common.req;

import cn.caijiajia.collectioncore.common.vo.RoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.StopCallStrategyVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictStrategyReq {

    /**
     * 	策略id
     */
    public Long id;

    /**
     * 策略名称
     */
    public String strategyName;

    /**
     * 	规则码，多个用逗号分隔
     */
    public String ruleCode;

    /**
     * 状态
     */
    public String status;

    /**
     * 渠道编码
     */
    private String tenantCode;

    /**
     * 轮次策略
     */
    public List<RoundStrategyVo> roundStrategyList;


    /**
     * 停呼策略
     */
    public List<StopCallStrategyVo> stopCallStrategyList;

    /**
     * 操作人
     */
    public String operatorName;

    /**
     * 城市
     */
    public String city;

    /**
     * 活动切分标识：活动切分：Y, 活动不切分：N
     */
    public String activeFlag;
}
