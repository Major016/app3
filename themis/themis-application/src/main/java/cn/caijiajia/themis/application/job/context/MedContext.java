package cn.caijiajia.themis.application.job.context;

import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import lombok.Data;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * MedContext 类充当一个中间件上下文，用于管理中间件的相关配置和服务。
 *
 * @author shijianpeng
 */
@Data
public class MedContext {
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 分片总数
     */
    private Integer shardingTotal;
    /**
     * 当前分片号
     */
    private Integer shardingItem;
    /**
     * 执行数量
     */
    private AtomicLong completeCount = new AtomicLong(0);
    /**
     * 失败数量
     */
    private AtomicLong errorCount = new AtomicLong(0);
    /**
     * JobType
     */
    private MedJobTypeEnum medJobTypeEnum;
    /**
     * 依赖的前置Job
     */
    private List<String> dependenceJobs;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 是否空跑策略
     */
    private Boolean isEmptyRun = false;

    /**
     * 是否在空跑
     *
     * @return boolean true 是 false 否
     */
    public boolean isEmptyRun() {
        return isEmptyRun == null || isEmptyRun;
    }

}
