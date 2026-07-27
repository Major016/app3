package cn.caijiajia.collectionmeasure.application.job;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import cn.caijiajia.collectionmeasure.application.job.perform.config.JobConfigDTO;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.JobStatus;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BatchJobStatusDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BatchJobStatus;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BatchJobStatusExample;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Job抽象处理器
 *
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractJobHandler<T extends JobContext> {
    @Resource
    private BatchJobStatusDAO batchJobStatusDAO;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    protected Configs configs;

    /**
     * job执行
     *
     * @param context context
     */
    public void runSingleJob(T context) {
        // 准备Context数据
        log.debug("prepareContext start,context:{}", context);
        this.prepareContext(context);
        // job是否可以运行
        if (!this.isExecute(context)) {
            log.debug("isExecute false,context:{}", context);
            return;
        }
        try {
            // 执行Job
            this.dealData(context);
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
        }
        log.debug("dealData end,context:{}", context);
        // Job后置
        this.postExecute(context);
        log.debug("postExecute end,context:{}", context);
    }

    /**
     * 初始化上下文
     *
     * @param context context
     */
    protected abstract void prepareContext(T context);

    /**
     * job是否可以执行
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    protected abstract boolean isExecute(T context);

    /**
     * 处理数据
     *
     * @param context context
     */
    protected abstract void dealData(T context);

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    protected abstract void postExecute(T context);

    /**
     * 初始化上下文:ds and batchNo
     *
     * @param context context
     */
    protected void prepareBatchNo(T context) {
        String batchNo = context.getBatchNo();
        // 是否传入批次号
        if (StringUtils.isBlank(batchNo)) {
            batchNo = BatchNoUtil.getTodayBatchNo();
            context.setBatchNo(batchNo);
            // 设置非手动执行Job
            context.setIsExecuteByManual(Boolean.FALSE);
            return;
        }
        // 设置手动执行Job
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * 初始化上下文:temporaryField:临时字段。账单补偿和对账单生成job这个字段是scene
     * 判断是自动还是手动
     * @param context 上下文
     */
    protected void prepareField(T context) {
        String temporaryField = context.getTemporaryField();
        // 是否传入业务场景
        if (StringUtils.isBlank(temporaryField)) {
            context.setIsExecuteByManual(Boolean.FALSE);
            return;
        }
        // 设置手动执行Job
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * job是否可以执行-通用
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    protected boolean isExecuteCommon(JobContext context) {
        String key = context.getRedisLockKey().getCode();
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,context:{}", context);
            return false;
        }
        try {
            // manual
            if (context.getIsExecuteByManual()) {
                // 当前Job是否存在
                BatchJobStatus batchJobStatus = this.getJob(context.getBatchNo(), context.getJobType().getCode());
                if (batchJobStatus == null) {
                    this.initRunningJob(context.getBatchNo(), context.getJobType().getCode());
                    return true;
                }
                // 当前Job是否在执行中
                if (JobStatus.RUNNING.getCode().equals(batchJobStatus.getStatus())) {
                    log.info("current job is running,context:{}", context);
                    return false;
                }
                // 手动执行时，更新当前Job：重新执行
                BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
                updateBatchJobStatus.setBatchNo(context.getBatchNo());
                updateBatchJobStatus.setJobType(context.getJobType().getCode());
                updateBatchJobStatus.setCompleteCount(0);
                updateBatchJobStatus.setSuccessCount(0);
                updateBatchJobStatus.setFailedCount(0);
                updateBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                this.updateJobByBatchNoAndJobType(updateBatchJobStatus);
                return true;
            }
            // auto
            // 当前Job是否存在
            boolean isJobExists = this.isJobExists(context.getBatchNo(), context.getJobType().getCode());
            if (isJobExists) {
                log.debug("current job is exists,context:{}", context);
                return false;
            }
            this.initRunningJob(context.getBatchNo(), context.getJobType().getCode());
            return true;
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
            return false;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * job是否可以执行-分片通用
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    protected boolean isExecuteSharding(JobContext context) {
        String key = context.getRedisLockKey().getCode();
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,context:{}", context);
            return false;
        }
        Integer shardingItem = context.getShardingItem();
        String childJobType = context.getJobType().getCode() + Constants.UNDERLINE + shardingItem;
        String parentJobType = context.getJobType().getCode();
        try {
            // manual
            if (context.getIsExecuteByManual()) {
                // 子级Job是否初始化
                BatchJobStatus childBatchJobStatus = this.getJob(context.getBatchNo(), childJobType);
                if (childBatchJobStatus == null) {
                    this.initRunningJob(context.getBatchNo(), childJobType);
                } else {
                    // 当前Job是否在执行中
                    if (JobStatus.RUNNING.getCode().equals(childBatchJobStatus.getStatus())) {
                        log.info("job is running");
                        return false;
                    }
                    // 手动执行时，更新当前Job：重新执行
                    BatchJobStatus updateChildBatchJobStatus = new BatchJobStatus();
                    updateChildBatchJobStatus.setBatchNo(context.getBatchNo());
                    updateChildBatchJobStatus.setJobType(childJobType);
                    updateChildBatchJobStatus.setCompleteCount(0);
                    updateChildBatchJobStatus.setSuccessCount(0);
                    updateChildBatchJobStatus.setFailedCount(0);
                    updateChildBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateChildBatchJobStatus);
                }
                // 父级Job是否初始化
                BatchJobStatus parentBatchJobStatus = this.getJob(context.getBatchNo(), parentJobType);
                if (parentBatchJobStatus == null) {
                    // 初始化父级Job
                    this.initRunningJob(context.getBatchNo(), parentJobType);
                } else {
                    // 手动执行时，更新当前Job：重新执行
                    BatchJobStatus updateParentBatchJobStatus = new BatchJobStatus();
                    updateParentBatchJobStatus.setBatchNo(context.getBatchNo());
                    updateParentBatchJobStatus.setJobType(parentJobType);
                    updateParentBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateParentBatchJobStatus);
                }
                return true;
            }
            // auto
            // 子级Job是否初始化
            boolean isChildJobExists = this.isJobExists(context.getBatchNo(), childJobType);
            if (isChildJobExists) {
                return false;
            }
            // 父级Job是否初始化
            boolean isParentJobExists = this.isJobExists(context.getBatchNo(), parentJobType);
            if (!isParentJobExists) {
                // 初始化父级Job
                this.initRunningJob(context.getBatchNo(), parentJobType);
            }
            // 子级Job
            this.initRunningJob(context.getBatchNo(), childJobType);
            return true;
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
            return false;
        } finally {
            distributedLock.unlock(key);
        }
    }

    protected boolean isExecuteSharding(JobContext context, String parentJobType, String batchNo) {
        String key = context.getRedisLockKey().getCode();
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,context:{}", context);
            return false;
        }
        Integer shardingItem = context.getShardingItem();
        String childJobType = parentJobType + Constants.UNDERLINE + shardingItem;
        batchNo = StringUtils.isEmpty(batchNo) ? context.getBatchNo() : batchNo;
        try {
            // manual
            if (context.getIsExecuteByManual()) {
                // 子级Job是否初始化
                BatchJobStatus childBatchJobStatus = this.getJob(batchNo, childJobType);
                if (childBatchJobStatus == null) {
                    this.initRunningJob(batchNo, childJobType);
                } else {
                    // 当前Job是否在执行中
                    if (JobStatus.RUNNING.getCode().equals(childBatchJobStatus.getStatus())) {
                        log.info("job is running");
                        return false;
                    }
                    // 手动执行时，更新当前Job：重新执行
                    BatchJobStatus updateChildBatchJobStatus = new BatchJobStatus();
                    updateChildBatchJobStatus.setBatchNo(batchNo);
                    updateChildBatchJobStatus.setJobType(childJobType);
                    updateChildBatchJobStatus.setCompleteCount(0);
                    updateChildBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateChildBatchJobStatus);
                }
                // 父级Job是否初始化
                BatchJobStatus parentBatchJobStatus = this.getJob(batchNo, parentJobType);
                if (parentBatchJobStatus == null) {
                    // 初始化父级Job
                    this.initRunningJob(batchNo, parentJobType);
                } else {
                    // 手动执行时，更新当前Job：重新执行
                    BatchJobStatus updateParentBatchJobStatus = new BatchJobStatus();
                    updateParentBatchJobStatus.setBatchNo(batchNo);
                    updateParentBatchJobStatus.setJobType(parentJobType);
                    updateParentBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateParentBatchJobStatus);
                }
                return true;
            }
            // auto
            // 子级Job是否初始化
            boolean isChildJobExists = this.isJobExists(batchNo, childJobType);
            if (isChildJobExists) {
                return false;
            }
            // 父级Job是否初始化
            boolean isParentJobExists = this.isJobExists(batchNo, parentJobType);
            if (!isParentJobExists) {
                // 初始化父级Job
                this.initRunningJob(batchNo, parentJobType);
            }
            // 子级Job
            this.initRunningJob(batchNo, childJobType);
            return true;
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
            return false;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    protected void postExecuteCommon(T context) {
        // 更新当前Job为Done
        BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
        updateBatchJobStatus.setBatchNo(context.getBatchNo());
        updateBatchJobStatus.setJobType(context.getJobType().getCode());
        updateBatchJobStatus.setCompleteCount(context.getSuccessDataNum() + context.getFailedDataNum());
        updateBatchJobStatus.setSuccessCount(context.getSuccessDataNum());
        updateBatchJobStatus.setFailedCount(context.getFailedDataNum());
        updateBatchJobStatus.setCompleteTime(new Date());
        updateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
        this.updateJobByBatchNoAndJobType(updateBatchJobStatus);
    }

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    protected void postExecuteSharding(T context) {
        String key = context.getRedisLockKey().getCode();
        distributedLock.lock(key);
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        String childJobType = context.getJobType().getCode() + Constants.UNDERLINE + shardingItem;
        String childJobTypeLike = context.getJobType().getCode() + Constants.UNDERLINE + Constants.LIKE;
        String parentJobType = context.getJobType().getCode();
        try {
            // 子级Job
            BatchJobStatus childUpdateBatchJobStatus = new BatchJobStatus();
            childUpdateBatchJobStatus.setBatchNo(context.getBatchNo());
            childUpdateBatchJobStatus.setJobType(childJobType);
            childUpdateBatchJobStatus.setCompleteCount(context.getSuccessDataNum() + context.getFailedDataNum());
            childUpdateBatchJobStatus.setSuccessCount(context.getSuccessDataNum());
            childUpdateBatchJobStatus.setFailedCount(context.getFailedDataNum());
            childUpdateBatchJobStatus.setCompleteTime(new Date());
            childUpdateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
            this.updateJobByBatchNoAndJobType(childUpdateBatchJobStatus);
            // 父级Job
            List<BatchJobStatus> childBatchJobStatusList = batchJobStatusDAO.selectListByParam(context.getBatchNo(), childJobTypeLike, JobStatus.DONE.getCode());
            // 是否所有子级Job均完成
            if (shardingTotal != null && shardingTotal <= childBatchJobStatusList.size()) {
                // 统计数量
                AtomicInteger completeCount = new AtomicInteger();
                AtomicInteger successCount = new AtomicInteger();
                AtomicInteger failedCount = new AtomicInteger();
                childBatchJobStatusList.forEach(child -> {
                    completeCount.addAndGet(child.getCompleteCount());
                    successCount.addAndGet(child.getSuccessCount());
                    failedCount.addAndGet(child.getFailedCount());
                });
                // 更新父级Job完成
                BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
                updateBatchJobStatus.setBatchNo(context.getBatchNo());
                updateBatchJobStatus.setJobType(parentJobType);
                updateBatchJobStatus.setCompleteCount(completeCount.get());
                updateBatchJobStatus.setSuccessCount(successCount.get());
                updateBatchJobStatus.setFailedCount(failedCount.get());
                updateBatchJobStatus.setCompleteTime(new Date());
                updateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
                this.updateJobByBatchNoAndJobType(updateBatchJobStatus);
            }
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    protected void postExecuteSharding(T context, String parentJobType) {
        String key = context.getRedisLockKey().getCode();
        distributedLock.lock(key);
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        String childJobType = parentJobType + Constants.UNDERLINE + shardingItem;
        String childJobTypeLike = parentJobType + Constants.UNDERLINE + Constants.LIKE;
        try {
            // 子级Job
            BatchJobStatus childUpdateBatchJobStatus = new BatchJobStatus();
            childUpdateBatchJobStatus.setBatchNo(context.getBatchNo());
            childUpdateBatchJobStatus.setJobType(childJobType);
            childUpdateBatchJobStatus.setCompleteCount(context.getSuccessDataNum() + context.getFailedDataNum());
            childUpdateBatchJobStatus.setCompleteTime(new Date());
            childUpdateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
            this.updateJobByBatchNoAndJobType(childUpdateBatchJobStatus);
            // 父级Job
            List<BatchJobStatus> childBatchJobStatusList = batchJobStatusDAO.selectListByParam(context.getBatchNo(), childJobTypeLike, JobStatus.DONE.getCode());
            // 是否所有子级Job均完成
            if (shardingTotal != null && shardingTotal <= childBatchJobStatusList.size()) {
                // 更新父级Job完成
                int completeCount = childBatchJobStatusList.stream().mapToInt(BatchJobStatus::getCompleteCount).sum();
                BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
                updateBatchJobStatus.setBatchNo(context.getBatchNo());
                updateBatchJobStatus.setJobType(parentJobType);
                updateBatchJobStatus.setCompleteCount(completeCount);
                updateBatchJobStatus.setCompleteTime(new Date());
                updateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
                this.updateJobByBatchNoAndJobType(updateBatchJobStatus);
            }
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 是否Job存在
     *
     * @param batchNo batchNo
     * @param jobType jobType
     * @return boolean true 是 false 否
     */
    protected boolean isJobExists(String batchNo, String jobType) {
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria().andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType);
        return batchJobStatusDAO.countByExample(batchJobStatusExample) > 0;
    }

    /**
     * 是否Job完成
     *
     * @param batchNo batchNo
     * @param jobType jobType
     * @return boolean true 是 false 否
     */
    protected boolean isJobDone(String batchNo, String jobType) {
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria().andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andStatusEqualTo(JobStatus.DONE.getCode());
        return batchJobStatusDAO.countByExample(batchJobStatusExample) > 0;
    }

    /**
     * 初始化job实体,并入库,注意此时job为running状态
     */
    protected BatchJobStatus initRunningJob(String batchNo, String jobType) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(0);
        batchJobStatus.setSuccessCount(0);
        batchJobStatus.setFailedCount(0);
        batchJobStatus.setStatus(JobStatus.RUNNING.getCode());
        batchJobStatusDAO.insertSelective(batchJobStatus);
        return batchJobStatus;
    }

    /**
     * 获取Job
     *
     * @param batchNo batchNo
     * @param jobType jobType
     * @return boolean true 是 false 否
     */
    protected BatchJobStatus getJob(String batchNo, String jobType) {
        return batchJobStatusDAO.selectByBatchNoAndJobType(batchNo, jobType);
    }

    /**
     * 更新Job
     *
     * @param batchJobStatus batchJobStatus
     */
    protected void updateJobByBatchNoAndJobType(BatchJobStatus batchJobStatus) {
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria().andBatchNoEqualTo(batchJobStatus.getBatchNo())
                .andJobTypeEqualTo(batchJobStatus.getJobType());
        batchJobStatusDAO.updateByExampleSelective(batchJobStatus, batchJobStatusExample);
    }

    /**
     * 中断
     *
     * @param context context
     * @throws CjjClientException throw CjjClientException when interrupt
     */
    protected void throwExceptionWhenInterrupt(T context) {
        // Interrupt
        JobConfigDTO jobConfigDTO = configs.getJobConfigDTO();
        if (jobConfigDTO.getInterruptJobType().contains(context.getJobType().getCode())) {
            throw new CjjClientException(ResponseCode.JOB_INTERRUPT_ERROR.getCode(), ResponseCode.JOB_INTERRUPT_ERROR.getMsg());
        }
    }

    /**
     * 因为特殊情况要获取jobType下当天最新的一个batchNo是否为Done状态
     * @param jobType jobType
     * @Param today 当天日期
     * @return List<BatchJobStatus>
     */
    protected List<BatchJobStatus> selectListBatchNoByToday(String jobType, Date today) {
        return batchJobStatusDAO.selectListBatchNoByToday(jobType, today);
    }

}
