package cn.caijiajia.collectionengine.bo;


import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionengine.dto.AddEmptyTaskRequest;
import cn.caijiajia.collectionengine.enums.ModelScoreTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @author xiongzixuan.
 * @date 2021/4/25.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseDecisionContext {

    /**
     * 分片总数
     */
    private Integer shardingTotal;

    /**
     * 分片项
     */
    private Integer shardingItem;

    /**
     * 分页数
     */
    private Integer pageSize;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 处理总数
     */
    private Integer batchSum;

    /**
     * job类型
     */
    private String jobType;

    /**
     * 案件失败标志
     * 如果为true代表案件分案有异常
     */
    private boolean caseFailed = false;


    /**
     * 分案成功数
     */
    private AtomicLong successTotal;

    /**
     * taskId
     */
    private String taskId;

    /**
     * param
     */
    private AddEmptyTaskRequest addEmptyTaskRequest;
    /**
     * 模型评分类型：primary-主评分，backup-备评分
     */
    private ModelScoreTypeEnum modelScoreType = ModelScoreTypeEnum.PRIMARY;
    /**
     * 离线特征标签跳过标志:YES-跳过，NO-不跳过
     */
    private CommonFlag offlineFeatureTagSkipFlg = CommonFlag.NO;

    // 配置参数
    /**
     * 分案的重试次数
     */
    private Integer tryNum;
    /**
     * 分案的业务流key
     */
    private String bizKey;
    /**
     * 限流的重试间隔
     */
    private Integer rateLimitRetryInterval;
    /**
     * 分案失败阀值
     */
    private Integer caseDecisionFailThreshold;
    /**
     * 模型切换时间阈值
     */
    private String modelScoreToggleTimeThreshold;
    /**
     * 离线特征最晚等待时间
     */
    private String offlineFeatureTagToggleTimeThreshold;
    /**
     * 规则码拦截是否空跑：true是，false否
     */
    private boolean ruleCodeInterceptEmptyRun = true;
    /**
     * 规则码拦截是否开启：true是，false否
     */
    private boolean ruleCodeInterceptOpen = true;
    /**
     * 分案依赖的离线特证
     */
    private List<CaseDecisionOfflineTagConfigBo> caseDecisionOfflineTagConfigBoList;
    /**
     * 分案依赖的离线特证-未完成
     */
    private List<String> offlineFeatureTagSkipKey;

    // 调度参数
    /**
     * 是否重新跑案件：true是，false否
     */
    private boolean caseDecisionRerun = false;
}
