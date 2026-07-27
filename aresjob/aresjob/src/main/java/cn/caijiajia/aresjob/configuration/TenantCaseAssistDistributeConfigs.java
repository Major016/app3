package cn.caijiajia.aresjob.configuration;

import lombok.Data;

import java.io.Serializable;

/**
 * 租户协催分案配置
 *
 * @author shijianpeng
 */
@Data
public class TenantCaseAssistDistributeConfigs implements Serializable {
    private static final long serialVersionUID = 6571159129776352926L;
    /**
     * 保存父Job等待锁时间（毫秒）
     */
    private Integer saveFatherJobLockWaitMillis = 1000;
    /**
     * 保存数据等待锁时间（毫秒）
     */
    private Integer saveDataLockWaitMillis = 1000;
    /**
     * 保存数据最大重试次数
     */
    private Integer saveDataRetryTimes = 3;
    /**
     * 保存数据重试间隔(单位:S)
     */
    private Integer saveDataRetryInterval = 3;
}