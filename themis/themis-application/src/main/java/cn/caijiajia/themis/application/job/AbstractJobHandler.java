package cn.caijiajia.themis.application.job;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.application.job.context.JobContext;
import cn.caijiajia.themis.domain.config.JobConfig;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.infrastructure.themis.dao.BatchJobStatusDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatus;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatusExample;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * Job抽象处理器
 *
 * @param <T> the type parameter
 * @author shijianpeng
 */
@Slf4j
public abstract class AbstractJobHandler<T extends JobContext> {
    @Resource
    private BatchJobStatusDAO batchJobStatusDAO;
    @Resource
    private DistributedLock distributedLock;
    /**
     * The Configs.
     */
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
        if (StringUtils.isBlank(batchNo)) {
            batchNo = UniqueNoUtil.getTodayBatchNo();
            context.setBatchNo(batchNo);
            context.setIsExecuteByManual(Boolean.FALSE);
            return;
        }
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * job是否可以执行-通用
     *
     * @param context context
     * @return boolean true 是 false 否
     */
    @SuppressWarnings("Duplicates")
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
                BatchJobStatus batchJobStatus = this.getJob(context.getBatchNo(), context.getJobType().getCode());
                if (batchJobStatus == null) {
                    this.initRunningJob(context.getBatchNo(), context.getJobType().getCode());
                    return true;
                }
                if (JobStatus.RUNNING.getCode().equals(batchJobStatus.getStatus())) {
                    log.info("job is running");
                    return false;
                }
                BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
                updateBatchJobStatus.setBatchNo(context.getBatchNo());
                updateBatchJobStatus.setJobType(context.getJobType().getCode());
                updateBatchJobStatus.setTotal(0);
                updateBatchJobStatus.setSuccTotal(0);
                updateBatchJobStatus.setFailedTotal(0);
                updateBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                this.updateJobByBatchNoAndJobType(updateBatchJobStatus);
                return true;
            }
            // auto
            boolean isJobExists = this.isJobExists(context.getBatchNo(), context.getJobType().getCode());
            if (isJobExists) {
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
    @SuppressWarnings("Duplicates")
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
                    if (JobStatus.RUNNING.getCode().equals(childBatchJobStatus.getStatus())) {
                        log.info("job is running");
                        return false;
                    }
                    BatchJobStatus updateChildBatchJobStatus = new BatchJobStatus();
                    updateChildBatchJobStatus.setBatchNo(context.getBatchNo());
                    updateChildBatchJobStatus.setJobType(childJobType);
                    updateChildBatchJobStatus.setTotal(0);
                    updateChildBatchJobStatus.setSuccTotal(0);
                    updateChildBatchJobStatus.setFailedTotal(0);
                    updateChildBatchJobStatus.setStatus(JobStatus.RUNNING.getCode());
                    this.updateJobByBatchNoAndJobType(updateChildBatchJobStatus);
                }
                // 父级Job
                BatchJobStatus parentBatchJobStatus = this.getJob(context.getBatchNo(), parentJobType);
                if (parentBatchJobStatus == null) {
                    this.initRunningJob(context.getBatchNo(), parentJobType);
                } else {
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
            // 父级Job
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

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    protected void postExecuteCommon(JobContext context) {
        BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
        updateBatchJobStatus.setBatchNo(context.getBatchNo());
        updateBatchJobStatus.setJobType(context.getJobType().getCode());
        updateBatchJobStatus.setTotal(context.getCurrentShardingDataNum());
        updateBatchJobStatus.setSuccTotal(context.getSuccessDataNum());
        updateBatchJobStatus.setFailedTotal(context.getFailedDataNum());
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
            BatchJobStatus childUpdateBatchJobStatus = this.assembleChildUpdateBatchJobStatus(context, childJobType);
            this.updateJobByBatchNoAndJobType(childUpdateBatchJobStatus);
            // 查询已完成的子级Job
            List<BatchJobStatus> childBatchJobStatusList = batchJobStatusDAO.selectListByParam(context.getBatchNo(),
                    childJobTypeLike, JobStatus.DONE.getCode());
            // 判断是否均完成
            if (shardingTotal != null && shardingTotal <= childBatchJobStatusList.size()) {
                // 父级Job
                int total = childBatchJobStatusList.stream().mapToInt(BatchJobStatus::getTotal).sum();
                int succTotal = childBatchJobStatusList.stream().mapToInt(BatchJobStatus::getSuccTotal).sum();
                int failedTotal = childBatchJobStatusList.stream().mapToInt(BatchJobStatus::getFailedTotal).sum();
                BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
                updateBatchJobStatus.setBatchNo(context.getBatchNo());
                updateBatchJobStatus.setJobType(parentJobType);
                updateBatchJobStatus.setTotal(total);
                updateBatchJobStatus.setSuccTotal(succTotal);
                updateBatchJobStatus.setFailedTotal(failedTotal);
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
     *
     * @param batchNo the batch no
     * @param jobType the job type
     * @return the batch job status
     */
    protected BatchJobStatus initRunningJob(String batchNo, String jobType) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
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
        JobConfig jobConfig = configs.getJobConfig();
        if (jobConfig.getInterruptJobType().contains(context.getJobType().getCode())) {
            throw new CjjClientException(ResponseCode.JOB_INTERRUPT_ERROR.getCode(), ResponseCode.JOB_INTERRUPT_ERROR.getMsg());
        }
    }

    /**
     * 组装子级Job
     *
     * @param context      上下文
     * @param childJobType 子JobType
     * @return BatchJobStatus
     */
    private BatchJobStatus assembleChildUpdateBatchJobStatus(T context, String childJobType) {
        BatchJobStatus childUpdateBatchJobStatus = new BatchJobStatus();
        childUpdateBatchJobStatus.setBatchNo(context.getBatchNo());
        childUpdateBatchJobStatus.setJobType(childJobType);
        childUpdateBatchJobStatus.setTotal(context.getCurrentShardingDataNum());
        childUpdateBatchJobStatus.setSuccTotal(context.getSuccessDataNum());
        childUpdateBatchJobStatus.setFailedTotal(context.getFailedDataNum());
        childUpdateBatchJobStatus.setCompleteTime(new Date());
        childUpdateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
        return childUpdateBatchJobStatus;
    }

}
