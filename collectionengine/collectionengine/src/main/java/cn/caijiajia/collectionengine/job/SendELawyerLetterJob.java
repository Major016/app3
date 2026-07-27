package cn.caijiajia.collectionengine.job;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.SendLawyerLetterBo;
import cn.caijiajia.collectionengine.common.constant.DistributeLockConstant;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.BatchJobStatus;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfoExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.executor.SendLawyerLetterExecutor;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import static cn.caijiajia.collectionengine.common.constant.JobTypeEnum.*;

/**
 * @Author dengyuanshuai
 * @Description 发送电子律师函job
 * @Date 2021/11/15
 */
@Slf4j
@JobInfo(jobName = "sendELawyerLetterJob")
public class SendELawyerLetterJob extends JobExecutor {
    @Autowired
    private BatchExecutorService batchExecutorService;
    @Autowired
    private Configs configs;
    @Autowired
    private SendLawyerLetterExecutor sendLawyerLetterExecutor;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Autowired
    private BatchJobStatusService batchJobStatusService;
    @Resource
    private DistributedLock distributedLock;

    @Override
    public JobResult execute(String externalData) {
        // 加锁
        String lockKey = DistributeLockConstant.SEND_ELAWYER_LETTER_JOB_LOCK;
        boolean result = distributedLock.tryLockV1(lockKey, -1, -1);
        if (!result) {
            // 锁失败
            log.info("lock fail,send electronic lawyer letter job,lockKey:{}", lockKey);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        try {
            // 执行
            return this.run(externalData);
        } finally {
            // 释放锁
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 发送电子律师函
     *
     * @param externalData 传入参数，格式：yyyyMMdd，例如：20250801
     * @return JobResult
     */
    private JobResult run(String externalData) {
        // 计算批次
        Date date = this.getDate(externalData);
        String batchNo = DataHubService.generateBatchNo(date);
        // 初始化Job
        BatchJobStatus batchJobStatus = batchJobStatusService.initBatchJobStatus(batchNo, SEND_LAWYER_LETTER_JOB.name());
        // 判断分案job是否完成
        if (!batchJobStatusService.isJobDone(batchNo, CASE_DECISION_JOB.name())) {
            log.info("【sendELawyerLetterJob】jobType:{}未分案完成", CASE_DECISION_JOB.name());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 判断是否在处理中或已完成,处理中或已完成则直接返回
        if (!batchJobStatusService.jobCanStartOrContinue(batchNo, SEND_LAWYER_LETTER_JOB.name())) {
            log.info("【sendELawyerLetterJob】jobType:{}不可以运行", SEND_LAWYER_LETTER_JOB.name());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 更新Job状态为运行中
        batchJobStatusService.updateBatchJobStatus(batchNo, SEND_LAWYER_LETTER_JOB.name(), JobStatusEnum.RUNNING);

        // 获取总数
        CollectionCaseInfoExample collectionCaseInfoExample = new CollectionCaseInfoExample();
        collectionCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andUidIsNotNull()
                .andUidNotEqualTo("")
                .andLawyerLetterCodeIsNotNull()
                .andLawyerLetterCodeNotEqualTo("");
        int totalCount = collectionCaseInfoMapper.countByExample(collectionCaseInfoExample);
        // 创建执行器
        SendLawyerLetterBo sendLawyerLetterBo = SendLawyerLetterBo.builder()
                .batchNo(batchNo)
                .pageSize(configs.getCaseDecisionConfigBo().getCaseNum())
                .totalCount(totalCount)
                .successCount(0)
                .needSendCount(0)
                .build();
        if (totalCount > 0) {
            batchExecutorService.execute(sendLawyerLetterExecutor, sendLawyerLetterBo);
        }

        // 本次执行需要发送的数
        int needSendCount = sendLawyerLetterBo.getNeedSendCount();
        // 本次执行成功数
        int successCount = sendLawyerLetterBo.getSuccessCount();
        // 本次执行失败数
        int failCount = needSendCount - successCount;
        // 总执行成功数
        int successTotal = successCount + Optional.ofNullable(batchJobStatus.getSuccTotal()).orElse(0);
        // 判断Job状态：本次执行存在失败的情况，则置为暂停，等待下一次调度补偿
        JobStatusEnum jobStatus = failCount > 0 ? JobStatusEnum.PAUSED : JobStatusEnum.DONE;
        // 更新并累加计数
        batchJobStatusService.updateBatchJobStatus(batchNo, SEND_LAWYER_LETTER_JOB.name(), jobStatus,
                totalCount,
                successTotal,
                totalCount - successTotal);
        log.info("【sendELawyerLetterJob】批次号:{}, 总数据量{}条，本次执行需发送{}条，发送成功{}条", batchNo, totalCount, needSendCount, successCount);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 计算日期
     *
     * @param externalData 传入参数
     * @return Date
     */
    private Date getDate(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            // 解析传入参数
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
            try {
                date = simpleDateFormat.parse(externalData);
            } catch (ParseException e) {
                log.error("传参错误", e);
                throw new CjjServerException(e);
            }
        } else {
            // 默认当日
            date = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        }
        return date;
    }

}
