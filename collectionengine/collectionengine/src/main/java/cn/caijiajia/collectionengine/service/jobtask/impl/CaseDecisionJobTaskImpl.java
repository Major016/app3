package cn.caijiajia.collectionengine.service.jobtask.impl;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.common.constant.DistributeLockConstant;
import cn.caijiajia.collectionengine.common.constant.ErrorResponseConstant;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.BatchJobStatus;
import cn.caijiajia.collectionengine.enums.ModelScoreTypeEnum;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
import cn.caijiajia.collectionengine.service.*;
import cn.caijiajia.collectionengine.service.executor.CaseDecisionExecutor;
import cn.caijiajia.collectionengine.service.jobtask.JobTask;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static cn.caijiajia.collectionengine.common.constant.DistributeLockConstant.CASE_DECISION_JOB_LOCK;
import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.DONE;
import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.RUNNING;

/**
 * @author xiongzixuan.
 * @date 2021/4/26.
 */
@Service
@Slf4j
public class CaseDecisionJobTaskImpl implements JobTask<CaseDecisionContext> {
    @Resource
    private DataHubService dataHubService;
    @Resource
    private BatchJobStatusService batchJobStatusService;
    @Resource
    private BatchExecutorService batchExecutorService;
    @Resource
    private CaseDecisionExecutor caseDecisionExecutor;
    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private PlcBatchJobStatusService plcBatchJobStatusService;
    @Resource
    private ModelScoreService modelScoreService;
    @Resource
    private RuleCodeUpperLimitService ruleCodeUpperLimitService;
    @Resource
    private FeatureStoreService featureStoreService;

    @Override
    public void run(CaseDecisionContext caseDecisionContext) {
        String batchNo = caseDecisionContext.getBatchNo();
        // 设置job类型
        String jobType = getJobType().name() + "_" + caseDecisionContext.getShardingItem() + "_" + caseDecisionContext.getShardingTotal();
        caseDecisionContext.setJobType(jobType);
        // 加锁
        String lockKey = DistributeLockConstant.CASE_DECISION_JOB_LOCK + jobType + batchNo;
        boolean result = distributedLock.tryLockV1(lockKey, -1, -1);
        if (!result) {
            log.info("lock fail,batchNo:{},jobType:{}", batchNo, jobType);
            return;
        }
        try {
            // 判断job是否可以执行
            if (!this.isExecute(caseDecisionContext)) {
                return;
            }
            // 批处理执行分案
            batchExecutorService.execute(caseDecisionExecutor, caseDecisionContext);
            // 后置处理
            this.postExecute(caseDecisionContext);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public JobTypeEnum getJobType() {
        return JobTypeEnum.CASE_DECISION_JOB;
    }

    /**
     * 判断job是否可以执行
     *
     * @param caseDecisionContext caseDecisionContext
     * @return boolean
     */
    @Override
    public boolean isExecute(CaseDecisionContext caseDecisionContext) {
        String batchNo = caseDecisionContext.getBatchNo();
        String jobType = caseDecisionContext.getJobType();
        // 判断总任务是否完成
        if (batchJobStatusService.isJobDone(batchNo, getJobType().name())) {
            log.info("jobType:{}已运行完成", getJobType().name());
            return false;
        }
        // 分案job执行状态校验,判断是否在处理中或已完成,处理中或已完成则直接返回
        if (!batchJobStatusService.jobCanStartOrContinue(batchNo, jobType)) {
            log.info("jobType:{}不可以运行", jobType);
            return false;
        }
        // 标签模型数据至完成
        boolean modelAndLabelDataReady = dataHubService.modelAndLabelDataReady(batchNo);
        if (!modelAndLabelDataReady) {
            log.info("model and label not ready,batchNo:{}", batchNo);
            return false;
        }
        // 出催是否完成
        boolean outReady = plcBatchJobStatusService.isJobDone(batchNo, JobTypeEnum.OUT_COLLECTION_JOB.name());
        if (!outReady) {
            log.info("OUT_COLLECTION_JOB is not done,batchNo:{}", batchNo);
            return false;
        }
        // 切换时间前需等待主模型分完成
        if (!modelScoreService.modelScoreToggle(caseDecisionContext.getModelScoreToggleTimeThreshold())
                && !modelScoreService.primaryModelScoreReady(batchNo)) {
            log.info("切换时间前主模型分还未完成，切换时间{}", caseDecisionContext.getModelScoreToggleTimeThreshold());
            return false;
        }
        // 切换时间后主模型未完成则采用备用分
        if (modelScoreService.modelScoreToggle(caseDecisionContext.getModelScoreToggleTimeThreshold())
                && !modelScoreService.primaryModelScoreReady(batchNo)) {
            log.info("使用备用模型分");
            caseDecisionContext.setModelScoreType(ModelScoreTypeEnum.BACK_UP);
        }
        // 切换时间前需等待离线特征完成
        boolean isOfflineFeatureTagScoreToggle = DateUtils.isAfterEndTime(caseDecisionContext.getOfflineFeatureTagToggleTimeThreshold());
        // 获取未完成的离线特征
        List<String> offlineFeatureTagNotReadyKey = featureStoreService.getOfflineFeatureTagNotReadyKey(caseDecisionContext.getCaseDecisionOfflineTagConfigBoList());
        // 离线特征是否完成
        boolean offlineFeatureTagReady = CollectionUtils.isEmpty(offlineFeatureTagNotReadyKey);
        // 切换时间后离线特征未完成则放弃等待
        if (!offlineFeatureTagReady && !isOfflineFeatureTagScoreToggle) {
            log.info("offline feature tag not ready,batchNo:{}", batchNo);
            return false;
        }
        // 离线特征切换时间后，跳过
        if (!offlineFeatureTagReady) {
            log.info("offline feature not ready but after toggle time,skip it,batchNo:{}", batchNo);
            caseDecisionContext.setOfflineFeatureTagSkipFlg(CommonFlag.YES);
            // 跳过的离线特征
            caseDecisionContext.setOfflineFeatureTagSkipKey(offlineFeatureTagNotReadyKey);
        }

        // 查询需要处理的总数
        int batchSum = adsAppCollectPushCustomerInfoDfMapper.countCaseShardingNum(batchNo, caseDecisionContext.getShardingTotal(), caseDecisionContext.getShardingItem());
        caseDecisionContext.setBatchSum(batchSum);
        caseDecisionContext.setSuccessTotal(new AtomicLong(0));
        // 更新job状态为running
        BatchJobManager.jobs.add(jobType);
        batchJobStatusService.updateBatchJobStatus(batchNo, jobType, RUNNING, batchSum, 0, 0);
        // 加载：当日规则码上限缓存
        ruleCodeUpperLimitService.getRuleCodeUpperLimitCache(batchNo);
        // 重跑所有案件时，重置当日规则码计次统计缓存
        if (caseDecisionContext.isCaseDecisionRerun()) {
            ruleCodeUpperLimitService.clearTodayRuleCodeStrategyCount();
        }

        // 日志监控埋点
        this.logMonitor(caseDecisionContext);
        return true;
    }

    /**
     * 执行的后置操作
     *
     * @param caseDecisionContext caseDecisionContext
     */
    @Override
    public void postExecute(CaseDecisionContext caseDecisionContext) {
        String batchNo = caseDecisionContext.getBatchNo();
        String jobType = caseDecisionContext.getJobType();
        Integer batchSum = caseDecisionContext.getBatchSum();
        // 处理子job状态
        int successNum = caseDecisionContext.getSuccessTotal().intValue();
        batchJobStatusService.updateBatchJobStatus(batchNo, jobType, DONE, batchSum, successNum, batchSum - successNum);
        BatchJobManager.jobs.remove(jobType);
        // 处理父job状态
        finishParentJob(caseDecisionContext);
    }

    /**
     * 结束父job
     *
     * @param caseDecisionContext caseDecisionContext
     */
    private void finishParentJob(CaseDecisionContext caseDecisionContext) {
        String batchNo = caseDecisionContext.getBatchNo();
        Integer shardingTotal = caseDecisionContext.getShardingTotal();
        Integer threshold = caseDecisionContext.getCaseDecisionFailThreshold();
        String lockKey = CASE_DECISION_JOB_LOCK + getJobType().name() + batchNo;
        distributedLock.lock(lockKey);
        try {
            // 判断父job是否已完成
            if (batchJobStatusService.isJobDone(batchNo, getJobType().name())) {
                return;
            }
            // 查询所有子job
            List<BatchJobStatus> jobs = batchJobStatusService.likeBatchJobStatus(batchNo, getJobType().name() + "_%");
            if (CollectionUtils.isEmpty(jobs) || jobs.size() != shardingTotal) {
                return;
            }
            // 子job成功数
            long doneCount = jobs.stream().filter(job -> DONE.name().equals(job.getStatus())).count();
            // 所有子job总量
            AtomicLong total = new AtomicLong();
            AtomicLong succTotal = new AtomicLong();
            AtomicLong failTotal = new AtomicLong();
            jobs.stream().filter(job -> DONE.name().equals(job.getStatus()))
                    .forEach(job -> {
                        total.addAndGet(job.getTotal());
                        succTotal.addAndGet(job.getSuccTotal());
                        failTotal.addAndGet(job.getFailedTotal());
                    });
            // 全部子job成功且错误率小于阀值
            if (doneCount == shardingTotal && failTotal.intValue() < threshold) {
                // 判断是否有pause状态的父job，有则更新状态
                batchJobStatusService.insertOrUpdateJobDone(batchNo, getJobType().name(), total.intValue(), succTotal.intValue(), failTotal.intValue());
                return;
            }
            // 全部子job成功且错误率大于阀值
            if (doneCount == shardingTotal && failTotal.intValue() >= threshold) {
                batchJobStatusService.updateJobPaused(batchNo, getJobType().name());
                log.error("分案失败数量超过阀值，failTotal:{}", failTotal);
                throw new CjjServerException(ErrorResponseConstant.CASE_DECISION_FAIL_TOTAL_BEYOND_THRESHOLD_CODE, String.format(ErrorResponseConstant.CASE_DECISION_FAIL_TOTAL_BEYOND_THRESHOLD_MSG, batchNo));
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 日志监控埋点
     *
     * @param caseDecisionContext caseDecisionContext
     */
    private void logMonitor(CaseDecisionContext caseDecisionContext) {
        try {
            // 日志告警
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("tenantCode", Tenant.SHUHE.getCode());
            jsonMap.put("batchNo", caseDecisionContext.getBatchNo());
            jsonMap.put("shardingItem", caseDecisionContext.getShardingItem());
            jsonMap.put("modelScoreToggleTimeThreshold", caseDecisionContext.getModelScoreToggleTimeThreshold());
            jsonMap.put("offlineFeatureTagToggleTimeThreshold", caseDecisionContext.getOfflineFeatureTagToggleTimeThreshold());
            jsonMap.put("modelScoreType", caseDecisionContext.getModelScoreType());
            jsonMap.put("offlineFeatureTagSkipFlg", caseDecisionContext.getOfflineFeatureTagSkipFlg());
            jsonMap.put("offlineFeatureTagSkipKey", caseDecisionContext.getOfflineFeatureTagSkipKey());
            MetricsLogger.logJson("case_decision_job", jsonMap);
        } catch (Exception e) {
            log.error("logMonitor error,context:{}", caseDecisionContext, e);
        }
    }

}
