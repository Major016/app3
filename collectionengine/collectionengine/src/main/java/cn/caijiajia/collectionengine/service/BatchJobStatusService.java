package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.BatchJobStatus;
import cn.caijiajia.collectionengine.domain.collectionengine.BatchJobStatusExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.BatchJobStatusMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.DONE;

/**
 * @author xiongzixuan.
 * @date 2021/4/25.
 */
@Service
@Slf4j
public class BatchJobStatusService {

    @Resource
    private BatchJobStatusMapper batchJobStatusMapper;

    /**
     * 插入job执行状态
     *
     * @param batchNo
     * @param jobType
     * @return
     */
    public BatchJobStatus insertBatchJobStatus(String batchNo, String jobType, JobStatusEnum jobStatus) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setStatus(jobStatus.name());
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        batchJobStatusMapper.insertSelective(batchJobStatus);
        return batchJobStatus;
    }

    /**
     * 新增
     *
     * @param batchNo   批次号
     * @param jobType   jobType
     * @param jobStatus job状态
     * @param total     总数
     * @param succTotal 成功总数
     * @param failTotal 失败总数
     * @return BatchJobStatus
     */
    public BatchJobStatus insertBatchJobStatus(String batchNo, String jobType, JobStatusEnum jobStatus, int total, int succTotal, int failTotal) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setStatus(jobStatus.name());
        batchJobStatus.setDay(new Date());
        batchJobStatus.setTotal(total);
        batchJobStatus.setSuccTotal(succTotal);
        batchJobStatus.setFailedTotal(failTotal);
        batchJobStatusMapper.insertSelective(batchJobStatus);
        return batchJobStatus;
    }

    /**
     * 新增或更新
     *
     * @param batchNo   批次号
     * @param jobType   jobType
     * @param total     总数
     * @param succTotal 成功总数
     * @param failTotal 失败总数
     */
    public void insertOrUpdateJobDone(String batchNo, String jobType, int total, int succTotal, int failTotal) {
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria().andBatchNoEqualTo(batchNo).andStatusEqualTo(JobStatusEnum.PAUSED.name()).andJobTypeEqualTo(jobType);
        List<BatchJobStatus> batchJobStatuses = batchJobStatusMapper.selectByExample(batchJobStatusExample);
        if (CollectionUtils.isEmpty(batchJobStatuses)) {
            // 插入
            this.insertBatchJobStatus(batchNo, jobType, DONE, total, succTotal, failTotal);
            return;
        }
        // 更新
        BatchJobStatus batchJobStatus = batchJobStatuses.get(0);
        BatchJobStatus updateJob = new BatchJobStatus();
        updateJob.setId(batchJobStatus.getId());
        updateJob.setTotal(total);
        updateJob.setSuccTotal(succTotal);
        updateJob.setFailedTotal(failTotal);
        updateJob.setStatus(DONE.name());
        batchJobStatusMapper.updateByPrimaryKeySelective(updateJob);
    }

    /**
     * 插入已暂停job，存在不插入
     * @param batchNo
     * @param jobType
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateJobPaused(String batchNo, String jobType) {
        // 将有失败数的job改为暂停状态，以便下一次轮训时能重跑
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeLike(jobType + '%')
                .andFailedTotalGreaterThan(0);
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(JobStatusEnum.PAUSED.name());
        batchJobStatus.setUpdatedAt(new Date());
        batchJobStatusMapper.updateByExampleSelective(batchJobStatus, example);
    }


    /**
     * 初始化job
     *
     * @param batchNo
     * @param jobType
     * @return
     */
    public BatchJobStatus initBatchJobStatus(String batchNo, String jobType) {
        // 查询job是否存在
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType);
        List<BatchJobStatus> batchJobStatuses = batchJobStatusMapper.selectByExample(example);
        return CollectionUtils.isEmpty(batchJobStatuses) ? insertBatchJobStatus(batchNo, jobType, JobStatusEnum.CREATED) : batchJobStatuses.get(0);
    }


    /**
     * 分案的分片job启动标志
     *
     * @param batchNo
     * @param jobType
     * @return
     */
    public boolean jobCanStart(String batchNo, String jobType) {
        BatchJobStatus batchJobStatus = initBatchJobStatus(batchNo, jobType);
        //非runing和非done才能启动
        return !(JobStatusEnum.RUNNING.name().equals(batchJobStatus.getStatus()) ||
                JobStatusEnum.DONE.name().equals(batchJobStatus.getStatus()));
    }

    /**
     * 分案的分片job启动标志
     *
     * @param batchNo
     * @param jobType
     * @return
     */
    public boolean jobCanStartOrContinue(String batchNo, String jobType) {
        BatchJobStatus batchJobStatus = initBatchJobStatus(batchNo, jobType);
        // 运行中恢复
        if (JobStatusEnum.RUNNING.name().equals(batchJobStatus.getStatus())) {
            log.info("job is Running and then recovery,batchNo:{},jobType:{}", batchNo, jobType);
        }
        // 非done才能启动
        return !(JobStatusEnum.DONE.name().equals(batchJobStatus.getStatus()));
    }

    /**
     * 更新job状态
     *
     * @param batchNo
     * @param jobType
     * @param status
     */
    public void updateBatchJobStatus(String batchNo, String jobType, JobStatusEnum status) {
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType);
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(status.name());
        batchJobStatus.setUpdatedAt(new Date());
        batchJobStatusMapper.updateByExampleSelective(batchJobStatus, example);
    }

    /**
     * 分案job从Running改为PAUSED
     * @param batchNo 批次号
     */
    public int updateCaseDecisionJobForRunningRestart(String batchNo) {
        List<String> jobs = BatchJobManager.jobs.stream().filter(e -> e.startsWith(JobTypeEnum.CASE_DECISION_JOB.name())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(jobs)){
            return 0;
        }
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeIn(jobs)
                .andStatusEqualTo(JobStatusEnum.RUNNING.name());
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(JobStatusEnum.PAUSED.name());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatusMapper.updateByExampleSelective(batchJobStatus, example);
    }

    /**
     * 更新job状态及数量
     *
     * @param batchNo
     * @param jobType
     * @param status
     */
    public void updateBatchJobStatus(String batchNo, String jobType, JobStatusEnum status, int total, int succTotal, int failTotal) {
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType);
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(status.name());
        batchJobStatus.setTotal(total);
        batchJobStatus.setSuccTotal(succTotal);
        batchJobStatus.setFailedTotal(failTotal);
        batchJobStatus.setUpdatedAt(new Date());
        batchJobStatusMapper.updateByExampleSelective(batchJobStatus, example);
    }


    /**
     * 判断job是否完成
     *
     * @param batchNo
     * @param jobType
     * @return
     */
    public boolean isJobDone(String batchNo, String jobType) {
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andStatusEqualTo(JobStatusEnum.DONE.name())
                .andJobTypeEqualTo(jobType);
        return batchJobStatusMapper.countByExample(example) > 0;
    }


    /**
     * 模糊查询
     * @param batchNo
     * @param jobType
     * @return
     */
    public List<BatchJobStatus> likeBatchJobStatus(String batchNo,String jobType){
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeLike(jobType);
        return batchJobStatusMapper.selectByExample(example);
    }


    /**
     * 根据时间和jobType查询job
     */
    public BatchJobStatus select(String currentDate,String jobType){
        Date date = DateUtils.getExecuteDate(currentDate, DateUtils.YMDHMSS_FORMATTER2);
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria().andCreatedAtGreaterThanOrEqualTo(date).andJobTypeEqualTo(jobType);
        example.setOrderByClause("created_at desc limit 1");
        List<BatchJobStatus> result = batchJobStatusMapper.selectByExample(example);
        return CollectionUtils.isEmpty(result) ? null : result.get(0);
    }


    /**
     * 根据时间和jobType，状态更新job状态
     */
    public void updateBatchJobStatus(Date currentDate,String jobType,String sourceStatus,String targetStatus){
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria().andCreatedAtGreaterThanOrEqualTo(currentDate)
                .andJobTypeEqualTo(jobType)
                .andStatusEqualTo(sourceStatus);
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(targetStatus);
        batchJobStatusMapper.updateByExampleSelective(batchJobStatus,example);
    }


}
