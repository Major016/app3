package cn.caijiajia.collectioncore.job.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BrainBatchJobStatusBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.BrainBatchJobStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.aidecision.BrainBatchJobTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import cn.caijiajia.collectioncore.repository.aidecision.CaseScheduleRepository;
import cn.caijiajia.collectioncore.service.aidecision.BrainBatchJobStatusService;
import cn.caijiajia.collectioncore.service.aidecision.BrainProxy;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 大脑 Schedule 初始化 Job
 *
 * @author claude
 * @date 2026/05/25
 */
@JobInfo
@Slf4j
public class BrainScheduleInitJob extends JobExecutor {

    private static final int DEFAULT_SHARDING_TOTAL = 10;
    private static final int DEFAULT_POLL_INTERVAL_SECONDS = 60;
    private static final int DEFAULT_CASE_BATCH_LIMIT = 200;
    private static final String DEFAULT_READY_DEADLINE_TIME = "04:30";
    private static final String DEFAULT_BATCH_NO_SUFFIX = "001";

    @Autowired
    private BrainProxy brainProxy;

    @Autowired
    private BizCaseRepository bizCaseRepository;

    @Autowired
    private CaseScheduleRepository caseScheduleRepository;

    @Autowired
    private BrainBatchJobStatusService brainBatchJobStatusService;

    @Autowired
    private Configs configs;

    /**
     * 执行
     *
     * @param shardingContext 分片上下文
     * @param externalData 外部数据
     * @return JobResult
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("大脑 Schedule 初始化 Job 开始执行, shardingContext={}, externalData={}", shardingContext, externalData);
        try {
            BrainScheduleInitResult result = executeInit(shardingContext);
            String message = String.format("执行完成，成功=%d，失败=%d，跳过=%d，降级=%s", result.successCount,
                    result.failCount, result.skipCount, result.fallbackMode);
            log.info("大脑 Schedule 初始化 Job 执行完成: {}", message);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("大脑 Schedule 初始化 Job 被中断", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行中断：" + e.getMessage());
        } catch (Exception e) {
            log.error("大脑 Schedule 初始化 Job 执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行失败：" + e.getMessage());
        }
    }

    /**
     * 执行初始化
     *
     * @param shardingContext 分片上下文
     * @return 初始化结果
     * @throws InterruptedException 线程中断异常
     */
    private BrainScheduleInitResult executeInit(ShardingContext shardingContext) throws InterruptedException {
        Date scheduleDate = DateUtils.truncate(new Date(), Calendar.DATE);
        String batchNo = buildBatchNo(scheduleDate);
        int shardingTotal = getShardingTotal(shardingContext);
        int shardingItem = getShardingItem(shardingContext);
        log.info("大脑 Schedule 初始化 Job 上下文构建完成: batchNo={}, scheduleDate={}, shard={}/{}", batchNo,
                scheduleDate, shardingItem, shardingTotal);

        BrainBatchJobStatusBo caseJobStatus = brainBatchJobStatusService.findParent(
                BrainBatchJobTypeEnum.BRAIN_CASE_INIT.getCode(), batchNo, scheduleDate);
        if (caseJobStatus == null) {
            log.warn("大脑案件初始化父 Job 不存在，跳过 Schedule 初始化: batchNo={}, shard={}/{}", batchNo,
                    shardingItem, shardingTotal);
            BrainScheduleInitResult result = new BrainScheduleInitResult();
            result.paused = true;
            return result;
        }
        log.info("大脑 Schedule 初始化依赖案件父任务状态: batchNo={}, status={}, id={}, shardTotal={}", batchNo,
                caseJobStatus.getStatus(), caseJobStatus.getId(), caseJobStatus.getShardingTotal());
        if (!BrainBatchJobStatusEnum.DONE.getCode().equals(caseJobStatus.getStatus())) {
            log.warn("大脑案件初始化父 Job 未完成，跳过 Schedule 初始化: batchNo={}, status={}, shard={}/{}", batchNo,
                    caseJobStatus.getStatus(), shardingItem, shardingTotal);
            BrainScheduleInitResult result = new BrainScheduleInitResult();
            result.paused = true;
            return result;
        }

        BrainBatchJobStatusBo parentStatus = brainBatchJobStatusService.getOrCreateParent(
                BrainBatchJobTypeEnum.BRAIN_SCHEDULE_INIT.getCode(), batchNo, scheduleDate, shardingTotal);
        log.info("大脑 Schedule 初始化父任务状态获取完成: batchNo={}, status={}, id={}, shardTotal={}", batchNo,
                parentStatus == null ? null : parentStatus.getStatus(), parentStatus == null ? null : parentStatus.getId(),
                parentStatus == null ? shardingTotal : parentStatus.getShardingTotal());
        parentStatus = brainBatchJobStatusService.startRunning(parentStatus);
        shardingTotal = getEffectiveShardingTotal(parentStatus, shardingTotal);
        log.info("大脑 Schedule 初始化父任务进入执行态: batchNo={}, status={}, id={}, effectiveShardTotal={}", batchNo,
                parentStatus == null ? null : parentStatus.getStatus(), parentStatus == null ? null : parentStatus.getId(),
                shardingTotal);

        BrainBatchJobStatusBo childStatus = brainBatchJobStatusService.getOrCreateChild(
                BrainBatchJobTypeEnum.BRAIN_SCHEDULE_INIT.getCode(), batchNo, scheduleDate, shardingTotal,
                shardingItem);
        log.info("大脑 Schedule 初始化子任务状态获取完成: batchNo={}, status={}, id={}, shard={}/{}", batchNo,
                childStatus == null ? null : childStatus.getStatus(), childStatus == null ? null : childStatus.getId(),
                shardingItem, shardingTotal);
        if (BrainBatchJobStatusEnum.DONE.getCode().equals(childStatus.getStatus())) {
            log.info("大脑 Schedule 初始化 Job 当前分片已完成，跳过重复执行: batchNo={}, shard={}/{}, succTotal={}, failedTotal={}",
                    batchNo, shardingItem, shardingTotal, childStatus.getSuccTotal(), childStatus.getFailedTotal());
            return buildResult(childStatus.getSuccTotal(), childStatus.getFailedTotal(), 0, false, false);
        }
        if (BrainBatchJobStatusEnum.RUNNING.getCode().equals(childStatus.getStatus())) {
            log.warn("大脑 Schedule 初始化 Job 当前分片正在执行，跳过重复执行，若长时间保持 RUNNING 需告警处理: batchNo={}, shard={}/{}, succTotal={}, failedTotal={}",
                    batchNo, shardingItem, shardingTotal, childStatus.getSuccTotal(), childStatus.getFailedTotal());
            return buildResult(childStatus.getSuccTotal(), childStatus.getFailedTotal(), 0, false, false);
        }
        childStatus = brainBatchJobStatusService.startRunning(childStatus);
        log.info("大脑 Schedule 初始化子任务进入执行态: batchNo={}, status={}, id={}, shard={}/{}", batchNo,
                childStatus == null ? null : childStatus.getStatus(), childStatus == null ? null : childStatus.getId(),
                shardingItem, shardingTotal);

        ReadyStatus readyStatus = waitForReady(scheduleDate);
        log.info("大脑 Schedule 初始化 ready 检查完成: batchNo={}, brainReady={}, fallbackMode={}", batchNo,
                readyStatus.brainReady, !readyStatus.brainReady);
        ProcessResult processResult = processPendingCases(scheduleDate, shardingTotal, shardingItem,
                !readyStatus.brainReady);
        int total = processResult.successCount + processResult.failCount + processResult.skipCount;
        log.info("大脑 Schedule 初始化分片处理完成: batchNo={}, shard={}/{}, total={}, success={}, fail={}, skip={}",
                batchNo, shardingItem, shardingTotal, total, processResult.successCount, processResult.failCount,
                processResult.skipCount);
        brainBatchJobStatusService.doneChildAndTryCompleteParent(childStatus, parentStatus, total,
                processResult.successCount + processResult.skipCount, processResult.failCount);
        log.info("大脑 Schedule 初始化分片状态已完成并触发父任务聚合: batchNo={}, shard={}/{}, total={}", batchNo,
                shardingItem, shardingTotal, total);
        return buildResult(processResult.successCount, processResult.failCount, processResult.skipCount,
                !readyStatus.brainReady, false);
    }

    /**
     * 执行初始化
     *
     * @param scheduleDate 参数
     * @return 状态
     * @throws InterruptedException 线程中断异常
     */
    private ReadyStatus waitForReady(Date scheduleDate) throws InterruptedException {
        int pollIntervalSeconds = positiveOrDefault(configs.getBrainScheduleInitJobPollIntervalSeconds(), DEFAULT_POLL_INTERVAL_SECONDS);
        log.info("大脑 Schedule 初始化开始等待大脑 ready: scheduleDate={}, pollIntervalSeconds={}", scheduleDate,
                pollIntervalSeconds);
        while (true) {
            BrainProxy.BrainReadyResponse brainReadyResponse = brainProxy.checkReady();
            boolean brainReady = brainReadyResponse != null && Boolean.TRUE.equals(brainReadyResponse.getReady());
            log.info("大脑 Schedule 初始化前置检查: scheduleDate={}, brainReady={}", scheduleDate, brainReady);
            if (brainReady) {
                ReadyStatus status = new ReadyStatus();
                status.brainReady = true;
                log.info("大脑已 ready，继续 Schedule 初始化: scheduleDate={}", scheduleDate);
                return status;
            }
            if (isReadyDeadlineReached()) {
                ReadyStatus status = new ReadyStatus();
                status.brainReady = false;
                log.warn("案件初始化已完成，但大脑超过配置截止时间仍未 ready，进入 Schedule 降级: scheduleDate={}", scheduleDate);
                return status;
            }
            log.warn("大脑未 ready，继续等待: scheduleDate={}, nextPollSeconds={}", scheduleDate, pollIntervalSeconds);
            Thread.sleep(pollIntervalSeconds * 1000L);
        }
    }

    /**
     * 处理待初始化的案件
     *
     * @param scheduleDate 批次
     * @param shardingTotal 分片总数
     * @param shardingItem 分片序号
     * @param fallbackMode 降级模式
     * @return 处理结果
     */
    private ProcessResult processPendingCases(Date scheduleDate, int shardingTotal, int shardingItem,
                                             boolean fallbackMode) {
        ProcessResult result = new ProcessResult();
        int limit = positiveOrDefault(configs.getBrainScheduleInitJobCaseScheduleQps(), DEFAULT_CASE_BATCH_LIMIT);
        boolean fallbackEnabled = configs.getBrainScheduleInitJobEnableFallback() == null
                || Boolean.TRUE.equals(configs.getBrainScheduleInitJobEnableFallback());
        log.info("大脑 Schedule 初始化开始处理待初始化案件: scheduleDate={}, shard={}/{}, limit={}, fallbackMode={}, fallbackEnabled={}",
                scheduleDate, shardingItem, shardingTotal, limit, fallbackMode, fallbackEnabled);

        while (true) {
            List<BizCaseBo> pendingCases = bizCaseRepository.findPendingByShard(
                    InitStatus.PENDING_INIT.getCode(), scheduleDate, shardingItem, shardingTotal, limit);
            if (CollectionUtils.isEmpty(pendingCases)) {
                log.info("大脑 Schedule 初始化无待处理案件，结束当前分片: scheduleDate={}, shard={}/{}", scheduleDate,
                        shardingItem, shardingTotal);
                break;
            }
            log.info("大脑 Schedule 初始化查询到待处理案件: scheduleDate={}, shard={}/{}, count={}, limit={}",
                    scheduleDate, shardingItem, shardingTotal, pendingCases.size(), limit);

            int progressCount = 0;
            for (BizCaseBo bizCase : pendingCases) {
                boolean processed = processSingleCase(bizCase, scheduleDate, fallbackMode, fallbackEnabled, result);
                if (processed) {
                    progressCount++;
                }
            }
            log.info("大脑 Schedule 初始化当前批次处理完成: scheduleDate={}, shard={}/{}, batchCount={}, progressCount={}, success={}, fail={}, skip={}",
                    scheduleDate, shardingItem, shardingTotal, pendingCases.size(), progressCount, result.successCount,
                    result.failCount, result.skipCount);

            if (pendingCases.size() < limit) {
                log.info("大脑 Schedule 初始化当前查询数量小于限制，结束当前分片: scheduleDate={}, shard={}/{}, count={}, limit={}",
                        scheduleDate, shardingItem, shardingTotal, pendingCases.size(), limit);
                break;
            }
            if (progressCount == 0) {
                log.warn("大脑 Schedule 初始化 Job 当前批次无状态推进，停止本分片处理, shard={}/{}, limit={}",
                        shardingItem, shardingTotal, limit);
                break;
            }
        }
        return result;
    }

    /**
     * 处理单个案件
     *
     * @param bizCase 案件
     * @param scheduleDate 批次
     * @param fallbackMode 降级模式
     * @param fallbackEnabled 降级开关
     * @param result 处理结果
     * @return 是否处理成功
     */
    private boolean processSingleCase(BizCaseBo bizCase, Date scheduleDate, boolean fallbackMode,
                                      boolean fallbackEnabled, ProcessResult result) {
        if (bizCase == null || StringUtils.isBlank(bizCase.getCaseId())) {
            result.failCount++;
            log.warn("案件 Schedule 初始化入参无效，跳过处理: bizCaseNull={}, scheduleDate={}", bizCase == null,
                    scheduleDate);
            return false;
        }

        String caseId = bizCase.getCaseId();
        try {
            if (caseScheduleRepository.findByCaseIdAndDate(caseId, scheduleDate) != null) {
                bizCaseRepository.updateInitStatus(caseId, InitStatus.INITIALIZED.getCode());
                result.skipCount++;
                log.info("案件当日 Schedule 已存在，跳过拉取: caseId={}, scheduleDate={}", caseId, scheduleDate);
                return true;
            }

            boolean success;
            if (fallbackMode) {
                if (!fallbackEnabled) {
                    log.warn("案件需要降级但降级开关关闭，Schedule 初始化失败: caseId={}, scheduleDate={}", caseId,
                            scheduleDate);
                    success = false;
                } else {
                    log.warn("大脑未 ready，案件进入上日 Schedule 降级: caseId={}, scheduleDate={}", caseId,
                            scheduleDate);
                    success = brainProxy.fallbackToLastSchedule(caseId, bizCase.getUid(), scheduleDate);
                }
            } else {
                log.info("开始拉取案件 Schedule: caseId={}, scheduleDate={}", caseId, scheduleDate);
                BrainProxy.BrainScheduleResponse response = brainProxy.fetchSchedule(caseId, bizCase.getUid());
                success = response != null && brainProxy.persistSchedule(response);
                if (success) {
                    log.info("案件 Schedule 拉取并持久化成功: caseId={}, scheduleDate={}", caseId, scheduleDate);
                }
                if (!success && fallbackEnabled) {
                    log.warn("案件 Schedule 拉取或持久化失败，尝试降级: caseId={}, scheduleDate={}", caseId,
                            scheduleDate);
                    success = brainProxy.fallbackToLastSchedule(caseId, bizCase.getUid(), scheduleDate);
                } else if (!success) {
                    log.warn("案件 Schedule 拉取或持久化失败且降级关闭: caseId={}, scheduleDate={}", caseId,
                            scheduleDate);
                }
            }

            if (success) {
                result.successCount++;
                log.info("案件 Schedule 初始化成功: caseId={}, scheduleDate={}, fallbackMode={}", caseId,
                        scheduleDate, fallbackMode);
                return true;
            }
            result.failCount++;
            log.warn("案件 Schedule 初始化失败: caseId={}, scheduleDate={}, fallbackMode={}, fallbackEnabled={}", caseId,
                    scheduleDate, fallbackMode, fallbackEnabled);
            return false;
        } catch (Exception e) {
            result.failCount++;
            log.error("案件 Schedule 初始化异常: caseId={}, scheduleDate={}, fallbackMode={}, fallbackEnabled={}", caseId,
                    scheduleDate, fallbackMode, fallbackEnabled, e);
            return false;
        }
    }

    /**
     * 构建批次号
     *
     * @param scheduleDate 批次
     * @return 批次号
     */
    private String buildBatchNo(Date scheduleDate) {
        return new SimpleDateFormat("yyyyMMdd").format(scheduleDate) + DEFAULT_BATCH_NO_SUFFIX;
    }

    /**
     * 解析数据
     *
     * @return 返回值
     */
    private boolean isReadyDeadlineReached() {
        String deadlineTime = StringUtils.defaultIfBlank(configs.getBrainScheduleInitJobReadyDeadlineTime(),
                DEFAULT_READY_DEADLINE_TIME);
        String[] timeParts = deadlineTime.split(":");
        if (timeParts.length < 2) {
            log.warn("大脑 ready 截止时间配置格式错误: {}", deadlineTime);
            return false;
        }

        try {
            Calendar deadline = Calendar.getInstance();
            deadline.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
            deadline.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
            deadline.set(Calendar.SECOND, 0);
            deadline.set(Calendar.MILLISECOND, 0);
            return !new Date().before(deadline.getTime());
        } catch (NumberFormatException e) {
            log.warn("大脑 ready 截止时间配置解析失败: {}", deadlineTime, e);
            return false;
        }
    }

    /**
     * 构建结果
     *
     * @param successCount 成功数量
     * @param failCount 失败数量
     * @param skipCount 跳过数量
     * @param fallbackMode 降级模式
     * @param paused 暂停
     * @return 结果
     */
    private BrainScheduleInitResult buildResult(Integer successCount, Integer failCount, Integer skipCount,
                                                boolean fallbackMode, boolean paused) {
        BrainScheduleInitResult result = new BrainScheduleInitResult();
        result.successCount = successCount == null ? 0 : successCount;
        result.failCount = failCount == null ? 0 : failCount;
        result.skipCount = skipCount == null ? 0 : skipCount;
        result.fallbackMode = fallbackMode;
        result.paused = paused;
        return result;
    }

    /**
     * 获取分片总数
     *
     * @param shardingContext 分片上下文
     * @return 分片总数
     */
    private int getShardingTotal(ShardingContext shardingContext) {
        if (shardingContext != null && shardingContext.getShardingTotal() > 0) {
            log.info("大脑 Schedule 初始化使用调度入参分片总数: shardingTotal={}", shardingContext.getShardingTotal());
            return shardingContext.getShardingTotal();
        }
        int shardingTotal = positiveOrDefault(configs.getBrainScheduleInitJobShardingTotal(), DEFAULT_SHARDING_TOTAL);
        log.warn("大脑 Schedule 初始化未获取到有效调度分片总数，使用配置或默认值: shardingTotal={}", shardingTotal);
        return shardingTotal;
    }

    /**
     * 获取分片总数
     *
     * @param shardingContext 分片上下文
     * @return 分片总数
     */
    private int getShardingItem(ShardingContext shardingContext) {
        if (shardingContext != null && shardingContext.getShardingItem() >= 0) {
            log.info("大脑 Schedule 初始化使用调度入参分片序号: shardingItem={}", shardingContext.getShardingItem());
            return shardingContext.getShardingItem();
        }
        log.warn("大脑 Schedule 初始化未获取到有效调度分片序号，默认使用 0 分片");
        return 0;
    }

    /**
     * 获取有效值
     *
     * @param value 值
     * @param defaultValue 默认值
     * @return 有效值
     */
    private int positiveOrDefault(Integer value, int defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    /**
     * 获取有效分片总数
     *
     * @param parentStatus 批次状态
     * @param defaultShardingTotal 默认分片总数
     * @return 有效分片总数
     */
    private int getEffectiveShardingTotal(BrainBatchJobStatusBo parentStatus, int defaultShardingTotal) {
        return parentStatus != null && parentStatus.getShardingTotal() != null && parentStatus.getShardingTotal() > 0
                ? parentStatus.getShardingTotal() : defaultShardingTotal;
    }

    /**
     * 状态
     *
     * @return 批次状态
     */
    private static class ReadyStatus {
        private boolean brainReady;
    }

    /**
     * 处理结果
     */
    private static class ProcessResult {
        private int successCount;
        private int failCount;
        private int skipCount;
    }

    /**
     * 批次状态
     */
    private static class BrainScheduleInitResult {
        private int successCount;
        private int failCount;
        private int skipCount;
        private boolean fallbackMode;
        private boolean paused;
    }
}
