package cn.caijiajia.aresjob.job.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * AssistCaseDistributeContext
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AssistCaseDistributeContext extends CollectionContext {
    /**
     * 保存父Job等待锁时间（毫秒）
     */
    private Integer saveFatherJobLockWaitMillis = 1000;
    /**
     * 保存数据等待锁时间（毫秒）
     */
    private Integer saveDataLockWaitMillis;
    /**
     * 保存数据最大重试次数
     */
    private Integer saveDataRetryTimes;
    /**
     * 保存数据重试间隔(单位:S)
     */
    private Integer saveDataRetryInterval;

    /**
     * 需要重新跑的协催规则码
     */
    private Set<String> rerunAssistRuleCodes;
    /**
     * 是否空跑：true是，false否
     */
    private boolean emptyRun = false;

}