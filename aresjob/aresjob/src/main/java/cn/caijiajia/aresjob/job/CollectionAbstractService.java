package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChildExample;
import cn.caijiajia.aresjob.ares.domain.PlcDayJobLog;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcDayJobLogMapper;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CollectionAbstractJob
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 2:44 PM
 * @description: 入催链路抽象类
 * T -> 建议使用job上下文类 {@link JobContext}
 */
@Slf4j
@Component
public abstract class CollectionAbstractService<T extends JobContext, V> {
    @Resource
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Resource
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;
    @Resource
    private PlcDayJobLogMapper plcDayJobLogMapper;
    @Resource
    protected DistributedLock distributedLock;

    /**
     * 获取并设置批次号
     *
     * @param context context
     * @return String
     */
    public abstract String getBatchNo(T context);

    /**
     * job是否可以执行
     *
     * @param t t
     * @return boolean true 是 false 否
     */
    public abstract boolean isExecute(T t);

    /**
     * 获取跑批数据
     *
     * @param batchNo 批次号
     * @param context 上下文
     * @return List<V>
     */
    public abstract List<V> getData(String batchNo, T context);

    /**
     * 处理数据
     *
     * @param context 上下文
     * @param list    数据
     */
    public abstract void dealData(T context, List<V> list);

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    public abstract void postExecute(T context);

    /**
     * 设置跑批前拆分数据的bounds
     *
     * @return 数值
     */
    public abstract int dataSplitQuantity();

    /**
     * job执行 -> 模板方法
     */
    public void runJob(T context) {
        //获取批次号
        String batchNo = this.getBatchNo(context);

        // job是否可以运行
        if (!this.isExecute(context)) {
            return;
        }
        // 加载数据
        List<V> dataList = this.getData(batchNo, context);
        if (CollectionUtils.isEmpty(dataList)) {
            this.postExecute(context);
            return;
        }
        // 拆分数据
        List<List<V>> lists = SplitIndexUtil.groupListByQuantity(dataList, this.dataSplitQuantity());
       CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(list -> {
            AsyncProcessQueue.execute(() -> {
                try {
                    log.info("当前线程:{}", Thread.currentThread().getName());
                    this.dealData(context, list);
                } catch (Exception e) {
                    log.error("导入数据源异常,具体id为：{}", list, e);
                } finally {
                    countDownLatch.countDown();
                }
            });
        });
        try {
            countDownLatch.await();
        } catch (Exception e) {
            log.error("线程同步异常,", e);
        }
        this.postExecute(context);

    }

    /**
     * job执行 -> 单线程模板方法
     */
    public void runSingleJob(T context) {
        //获取批次号
        String batchNo = this.getBatchNo(context);

        // job是否可以运行
        if (!this.isExecute(context)) {
            return;
        }
        // 加载数据
        List<V> dataList = this.getData(batchNo, context);
        if (CollectionUtils.isEmpty(dataList)) {
            this.postExecute(context);
            return;
        }

        try {
            log.info("当前线程:{}", Thread.currentThread().getName());
            this.dealData(context, dataList);
        } catch (Exception e) {
            log.error("导入数据源异常{},具体id为：{}", e, dataList);
        }

        this.postExecute(context);

    }

    /**
     * job执行 -> 单线程模板方法，使用 watch dog 保障并发控制
     *
     * @param context context
     */
    public void runSingleJobV2(T context) {
        // 获取批次号
        String batchNo = this.getBatchNo(context);
        // Job类型
        String jobType = context.getCollectionJobEnum().name();
        // 租户Code
        String tenantCode = context.getTenantCode();
        // 分片号
        Integer shardingItem = context.getShardingItem();
        // 加锁：aresjob:{jobType}:{batchNo}:{tenantCode}:{shardingItem}
        String lockKey = String.join(Constants.COLON_EN,
                RedisConstant.REDIS_KEY_PREFIX, jobType, batchNo, tenantCode, String.valueOf(shardingItem));
        // tryLock with watch dog
        boolean isLock = distributedLock.tryLockV1(lockKey, -1, -1);
        if (!isLock) {
            log.warn("Failed to acquire lock, lockKey: {}, context: {}", lockKey, context);
            return;
        }
        try {
            // job是否可以运行
            if (!this.isExecute(context)) {
                log.info("Job is not executable, context:{}", context);
                return;
            }
            // 加载数据
            List<V> dataList = this.getData(batchNo, context);
            if (CollectionUtils.isEmpty(dataList)) {
                log.info("Data list is empty, skipping processing, context:{}", context);
                // 后续
                this.postExecute(context);
                return;
            }
            try {
                // 处理数据
                this.dealData(context, dataList);
            } catch (Exception e) {
                log.error("error,context:{},dataList:{}", context, dataList, e);
            }
            // 后续
            this.postExecute(context);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 初始化父job实体,并入库,注意此时job为running状态
     */
    public PlcBatchJobStatus initParentJob(String batchNo, String jobType,String tenantCode) {
        PlcBatchJobStatus batchJobStatus = new PlcBatchJobStatus();
        batchJobStatus.setStatus(CollectionJobStatusEnum.RUN_ING.name());
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(0L);
        Date now = new Date();
        batchJobStatus.setDay(now);
        batchJobStatus.setCreatedAt(now);
        batchJobStatus.setUpdatedAt(now);
        batchJobStatus.setTenantCode(tenantCode);
        plcBatchJobStatusMapper.insertSelective(batchJobStatus);
        return batchJobStatus;
    }

    /**
     * 初始化父job实体,并入库
     *
     * @param batchNo    批次号
     * @param jobType    Job类型
     * @param status     状态
     * @param tenantCode 租户
     * @return PlcBatchJobStatus
     */
    public PlcBatchJobStatus initParentJob(String batchNo, String jobType, String status, String tenantCode) {
        PlcBatchJobStatus plcBatchJobStatus = new PlcBatchJobStatus();
        plcBatchJobStatus.setBatchNo(batchNo);
        plcBatchJobStatus.setCompleteCount(0L);
        Date now = new Date();
        plcBatchJobStatus.setDay(now);
        plcBatchJobStatus.setJobType(jobType);
        plcBatchJobStatus.setStatus(status);
        plcBatchJobStatus.setTenantCode(tenantCode);
        plcBatchJobStatusMapper.insertSelective(plcBatchJobStatus);
        return plcBatchJobStatus;
    }

    /**
     * 初始化父级Job
     *
     * @param batchNo       批次号
     * @param completeCount 完成数量
     * @param jobType       Job类型
     * @param tenantCode    租户
     */
    public void initParentJob(String batchNo, long completeCount, String jobType, String tenantCode) {
        PlcBatchJobStatus plcBatchJobStatus = new PlcBatchJobStatus();
        plcBatchJobStatus.setBatchNo(batchNo);
        plcBatchJobStatus.setCompleteCount(completeCount);
        plcBatchJobStatus.setDay(new Date());
        plcBatchJobStatus.setJobType(jobType);
        plcBatchJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
        plcBatchJobStatus.setCreatedAt(new Date());
        plcBatchJobStatus.setUpdatedAt(new Date());
        plcBatchJobStatus.setTenantCode(tenantCode);
        plcBatchJobStatusMapper.insertSelective(plcBatchJobStatus);
    }

    /**
     * 初始化子job实体,并入库
     *
     * @param batchNo      批次号
     * @param jobType      job名字
     * @param shardingItem 分片号
     */
    public PlcBatchJobStatusChild initChildJob(String batchNo, String jobType, int shardingItem,String tenantCode) {
        PlcBatchJobStatusChild childJobStatus = new PlcBatchJobStatusChild();
        childJobStatus.setStatus(CollectionJobStatusEnum.RUN_ING.name());
        childJobStatus.setShardingItem(shardingItem + "");
        childJobStatus.setBatchNo(batchNo);
        childJobStatus.setJobType(jobType);
        childJobStatus.setCompleteCount(0L);
        Date now = new Date();
        childJobStatus.setDay(now);
        childJobStatus.setCreatedAt(now);
        childJobStatus.setUpdatedAt(now);
        childJobStatus.setTenantCode(tenantCode);
        plcBatchJobStatusChildMapper.insertSelective(childJobStatus);
        return childJobStatus;
    }

    public void updateChildJobStatus(String batchNo, String jobType, int shardingItem, String tenantCode,
                                                       String status, Long completeCount) {
        PlcBatchJobStatusChildExample example = new PlcBatchJobStatusChildExample();
        example.createCriteria().andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andShardingItemEqualTo(String.valueOf(shardingItem)).
                andTenantCodeEqualTo(tenantCode);
        PlcBatchJobStatusChild plcBatchJobStatusChild = new PlcBatchJobStatusChild();
        plcBatchJobStatusChild.setCompleteCount(completeCount);
        plcBatchJobStatusChild.setStatus(status);
        plcBatchJobStatusChildMapper.updateByExampleSelective(plcBatchJobStatusChild, example);
    }

    public void saveJobLog(String batchNo, String jobType, String runJobLog){
        Date begin = plcBatchJobStatusMapper.findBeginDateByType(batchNo, jobType);
        if (begin == null) {
            log.info("未查到类型：{},批次号：{}的开始时间", jobType, batchNo);
            return;
        }
        Date date = new Date();
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(jobType);
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000)));
        dayJobLog.setRunJobLog(runJobLog);
        plcDayJobLogMapper.insertSelective(dayJobLog);
    }

}
