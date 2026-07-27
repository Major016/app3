package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan.
 * @date 2021/4/30.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseDecisionConfigBo {
    /**
     * 线程数
     */
    private Integer threadNum = 20;
    /**
     * 分案的分页数
     */
    private Integer caseNum = 1000;
    /**
     * 分案的重试次数
     */
    private Integer tryNum = 5;
    /**
     * 分案的业务流key
     */
    private String bizKey;
    /**
     * 限流的重试间隔
     */
    private Integer rateLimitRetryInterval = 2000;
    /**
     * 分案失败阀值
     */
    private Integer caseDecisionFailThreshold = 100;
    /**
     * 模型切换时间阈值
     */
    private String modelScoreToggleTimeThreshold = "04:30:00";
    /**
     * 离线特征最晚等待时间
     */
    private String offlineFeatureTagToggleTimeThreshold = "04:30:00";
    /**
     * 规则码拦截是否空跑：true是，false否
     */
    private Boolean ruleCodeInterceptEmptyRun = true;
    /**
     * 规则码拦截是否开启：true是，false否
     */
    private Boolean ruleCodeInterceptOpen = true;
}
