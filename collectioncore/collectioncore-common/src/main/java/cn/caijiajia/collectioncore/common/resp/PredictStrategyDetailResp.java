package cn.caijiajia.collectioncore.common.resp;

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
public class PredictStrategyDetailResp {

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

}
