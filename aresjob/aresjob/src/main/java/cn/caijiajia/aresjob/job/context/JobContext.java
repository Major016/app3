package cn.caijiajia.aresjob.job.context;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import lombok.Data;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: JobContext
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 4:22 PM
 * @description: job上下文
 */
@Data
public class JobContext {
    /**
     * job枚举(通常作为job名字)
     */
    private CollectionJobEnum collectionJobEnum;
    /**
     * 依赖的前置Job
     */
    private List<String> dependenceCollectionJobs;
    /**
     * 租户编号
     */
    private String tenantCode;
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
     * 当前分片处理数据的数量
     */
    private Long currentShardingDataNum = 0L;

    /**
     * 当前分片处理数据成功数量
     */
    private Long successDataNum = 0L;

    /**
     * 当前分片处理数据失败数量
     */
    private Long failedDataNum = 0L;

    /**
     * 执行数量
     */
    private AtomicLong completeCount = new AtomicLong(0);

    /**
     * 失败数量
     */
    private AtomicLong errorCount = new AtomicLong(0);
    /**
     * 是否重跑Job
     */
    private boolean isRerunJob = false;
}
