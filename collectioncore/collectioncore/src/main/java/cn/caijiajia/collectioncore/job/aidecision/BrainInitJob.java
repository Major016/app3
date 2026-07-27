package cn.caijiajia.collectioncore.job.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseInfo;
import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssTableConfigFactory;
import cn.caijiajia.collectioncore.domain.context.aidecision.DpOssContext;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import cn.caijiajia.collectioncore.repository.aidecision.CaseScheduleRepository;
import cn.caijiajia.collectioncore.service.aidecision.BrainProxy;
import cn.caijiajia.collectioncore.service.aidecision.DpOssHandler;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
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
 * 大脑初始化 Job
 *
 * @author claude
 * @date 2026/05/20
 */
@Deprecated
@Slf4j
public class BrainInitJob extends JobExecutor {

    private static final int DEFAULT_SHARDING_TOTAL = 10;
    private static final int DEFAULT_POLL_INTERVAL_SECONDS = 60;
    private static final int DEFAULT_CASE_BATCH_LIMIT = 200;
    private static final String DEFAULT_READY_DEADLINE_TIME = "04:30";
    private static final String DEFAULT_BATCH_NO_SUFFIX = "001";

    @Autowired
    private DpOssHandler dpOssHandler;

    @Autowired
    private BrainProxy brainProxy;

    @Autowired
    private BizCaseRepository bizCaseRepository;

    @Autowired
    private CaseScheduleRepository caseScheduleRepository;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("大脑初始化 Job 开始执行, shardingContext={}, externalData={}", shardingContext, externalData);
        try {
            BrainInitResult result = executeInit(shardingContext);
            String message = String.format("执行完成，导入=%d，成功=%d，失败=%d，跳过=%d，降级=%s",
                    result.importCount, result.successCount, result.failCount, result.skipCount, result.fallbackMode);
            log.info("大脑初始化 Job 执行完成: {}", message);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("大脑初始化 Job 被中断", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行中断：" + e.getMessage());
        } catch (Exception e) {
            log.error("大脑初始化 Job 执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行失败：" + e.getMessage());
        }
    }

    private BrainInitResult executeInit(ShardingContext shardingContext) throws InterruptedException {
        Date scheduleDate = DateUtils.truncate(new Date(), Calendar.DATE);
        int shardingTotal = getShardingTotal(shardingContext);
        int shardingItem = getShardingItem(shardingContext);
        DpOssContext context = buildDpOssContext(scheduleDate, shardingTotal, shardingItem);
        resetInitStatus(scheduleDate);

        ReadyStatus readyStatus = waitForReady(context);
        int importCount = importCases(context);
        ProcessResult processResult = processPendingCases(scheduleDate, shardingTotal, shardingItem, !readyStatus.brainReady);

        BrainInitResult result = new BrainInitResult();
        result.importCount = importCount;
        result.successCount = processResult.successCount;
        result.failCount = processResult.failCount;
        result.skipCount = processResult.skipCount;
        result.fallbackMode = !readyStatus.brainReady;
        return result;
    }

    private ReadyStatus waitForReady(DpOssContext context) throws InterruptedException {
        int pollIntervalSeconds = positiveOrDefault(configs.getBrainInitJobPollIntervalSeconds(), DEFAULT_POLL_INTERVAL_SECONDS);
        while (true) {
            boolean dpFinished = dpOssHandler.isDpTaskFinish(context);
            boolean batchDone = brainProxy.isBatchJobDone();
            BrainProxy.BrainReadyResponse brainReadyResponse = brainProxy.checkReady();
            boolean brainReady = brainReadyResponse != null && Boolean.FALSE.equals(brainReadyResponse.getReady());

            log.info("大脑初始化前置检查: dpFinished={}, batchDone={}, brainReady={}",
                    dpFinished, batchDone, brainReady);

            if (dpFinished && batchDone && brainReady) {
                ReadyStatus status = new ReadyStatus();
                status.dpFinished = true;
                status.batchDone = true;
                status.brainReady = true;
                return status;
            }

            if (dpFinished && batchDone && isReadyDeadlineReached()) {
                ReadyStatus status = new ReadyStatus();
                status.dpFinished = true;
                status.batchDone = true;
                status.brainReady = false;
                log.warn("DataPhin 和分案已完成，但大脑超过配置截止时间仍未 ready，进入全量降级");
                return status;
            }

            Thread.sleep(pollIntervalSeconds * 1000L);
        }
    }

    private void resetInitStatus(Date scheduleDate) {
        int count = bizCaseRepository.batchResetInitStatus(
                InitStatus.INITIALIZED.getCode(), InitStatus.PENDING_INIT.getCode(), scheduleDate);
        log.info("大脑初始化 Job 重置当日初始化状态完成: scheduleDate={}, count={}", scheduleDate, count);
    }

    private int importCases(DpOssContext context) {
        List<BizCaseInfo> caseInfoList = dpOssHandler.readCaseListFromOss(context);
        if (CollectionUtils.isEmpty(caseInfoList)) {
            log.info("大脑初始化 Job 未读取到 OSS 案件, ds={}, shard={}/{}",
                    context.getDs(), context.getShardingItem(), context.getShardingTotal());
            return 0;
        }
        return dpOssHandler.writeCasesToDb(caseInfoList, context);
    }

    private ProcessResult processPendingCases(Date scheduleDate, int shardingTotal,
                                             int shardingItem, boolean fallbackMode) {
        ProcessResult result = new ProcessResult();
        int limit = positiveOrDefault(configs.getBrainInitJobCaseBatchLimit(), DEFAULT_CASE_BATCH_LIMIT);
        boolean fallbackEnabled = configs.getBrainInitJobEnableFallback() == null
                || Boolean.TRUE.equals(configs.getBrainInitJobEnableFallback());

        while (true) {
            List<BizCaseBo> pendingCases = bizCaseRepository.findPendingByShard(
                    InitStatus.PENDING_INIT.getCode(), scheduleDate, shardingItem, shardingTotal, limit);
            if (CollectionUtils.isEmpty(pendingCases)) {
                break;
            }

            int progressCount = 0;
            for (BizCaseBo bizCase : pendingCases) {
                boolean processed = processSingleCase(bizCase, scheduleDate, fallbackMode, fallbackEnabled, result);
                if (processed) {
                    progressCount++;
                }
            }

            if (pendingCases.size() < limit) {
                break;
            }
            if (progressCount == 0) {
                log.warn("大脑初始化 Job 当前批次无状态推进，停止本分片处理, shard={}/{}, limit={}",
                        shardingItem, shardingTotal, limit);
                break;
            }
        }
        return result;
    }

    private boolean processSingleCase(BizCaseBo bizCase, Date scheduleDate, boolean fallbackMode,
                                      boolean fallbackEnabled, ProcessResult result) {
        if (bizCase == null || StringUtils.isBlank(bizCase.getCaseId())) {
            result.failCount++;
            return false;
        }

        String caseId = bizCase.getCaseId();
        try {
            if (caseScheduleRepository.findByCaseIdAndDate(caseId, scheduleDate) != null) {
                bizCaseRepository.updateInitStatus(caseId, InitStatus.INITIALIZED.getCode());
                result.skipCount++;
                log.info("案件当日 Schedule 已存在，跳过拉取: caseId={}", caseId);
                return true;
            }

            boolean success;
            if (fallbackMode) {
                success = fallbackEnabled && brainProxy.fallbackToLastSchedule(caseId, bizCase.getUid(), scheduleDate);
            } else {
                BrainProxy.BrainScheduleResponse response = brainProxy.fetchSchedule(caseId, bizCase.getUid());
                success = response != null && brainProxy.persistSchedule(response);
                if (!success && fallbackEnabled) {
                    success = brainProxy.fallbackToLastSchedule(caseId, bizCase.getUid(), scheduleDate);
                }
            }

            if (success) {
                result.successCount++;
                return true;
            }
            result.failCount++;
            log.warn("案件初始化失败: caseId={}, fallbackMode={}", caseId, fallbackMode);
            return false;
        } catch (Exception e) {
            result.failCount++;
            log.error("案件初始化异常: caseId={}", caseId, e);
            return false;
        }
    }

    private DpOssContext buildDpOssContext(Date scheduleDate, int shardingTotal, int shardingItem) {
        Date ossPartitionDate = DateUtils.addDays(scheduleDate, -1);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String ds = dateFormat.format(ossPartitionDate);
        String batchNo = dateFormat.format(scheduleDate) + DEFAULT_BATCH_NO_SUFFIX;
        DpOssContext context = new DpOssContext();
        context.setDs(ds);
        context.setBatchNo(batchNo);
        context.setFlagTable(DpOssTableConfigFactory.buildPushResultTable());
        context.setDataTable(DpOssTableConfigFactory.buildCaseInfoTable());
        context.setShardingTotal(shardingTotal);
        context.setShardingItem(shardingItem);
        return context;
    }

    private int getShardingTotal(ShardingContext shardingContext) {
        if (shardingContext != null && shardingContext.getShardingTotal() > 0) {
            return shardingContext.getShardingTotal();
        }
        return positiveOrDefault(configs.getBrainInitJobShardingTotal(), DEFAULT_SHARDING_TOTAL);
    }

    private int getShardingItem(ShardingContext shardingContext) {
        if (shardingContext != null && shardingContext.getShardingItem() >= 0) {
            return shardingContext.getShardingItem();
        }
        return 0;
    }

    private boolean isReadyDeadlineReached() {
        String deadlineTime = StringUtils.defaultIfBlank(configs.getBrainInitJobReadyDeadlineTime(),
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

    private int positiveOrDefault(Integer value, int defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    private static class ReadyStatus {
        private boolean dpFinished;
        private boolean batchDone;
        private boolean brainReady;
    }

    private static class ProcessResult {
        private int successCount;
        private int failCount;
        private int skipCount;
    }

    private static class BrainInitResult {
        private int importCount;
        private int successCount;
        private int failCount;
        private int skipCount;
        private boolean fallbackMode;
    }
}
