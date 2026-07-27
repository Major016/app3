package cn.caijiajia.collectioncore.job.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BrainBatchJobStatusBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseInfo;
import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssTableConfigFactory;
import cn.caijiajia.collectioncore.domain.context.aidecision.DpOssContext;
import cn.caijiajia.collectioncore.domain.enums.aidecision.BrainBatchJobStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.aidecision.BrainBatchJobTypeEnum;
import cn.caijiajia.collectioncore.service.aidecision.BrainBatchJobStatusService;
import cn.caijiajia.collectioncore.service.aidecision.BrainProxy;
import cn.caijiajia.collectioncore.service.aidecision.DpOssHandler;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 大脑案件初始化 Job
 *
 * @author claude
 * @date 2026/05/25
 */
@JobInfo
@Slf4j
public class BrainCaseInitJob extends JobExecutor {

    private static final int DEFAULT_SHARDING_TOTAL = 10;
    private static final int DEFAULT_POLL_INTERVAL_SECONDS = 60;
    private static final String DEFAULT_BATCH_NO_SUFFIX = "001";

    @Autowired
    private DpOssHandler dpOssHandler;

    @Autowired
    private BrainProxy brainProxy;

    @Autowired
    private BrainBatchJobStatusService brainBatchJobStatusService;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("大脑案件初始化 Job 开始执行, shardingContext={}, externalData={}", shardingContext, externalData);
        try {
            BrainCaseInitResult result = executeInit(shardingContext);
            String message = String.format("执行完成，导入=%d，成功=%d，失败=%d", result.total, result.successCount,
                    result.failCount);
            log.info("大脑案件初始化 Job 执行完成: {}", message);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("大脑案件初始化 Job 被中断", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行中断：" + e.getMessage());
        } catch (Exception e) {
            log.error("大脑案件初始化 Job 执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行失败：" + e.getMessage());
        }
    }

    private BrainCaseInitResult executeInit(ShardingContext shardingContext) throws InterruptedException {
        Date scheduleDate = DateUtils.truncate(new Date(), Calendar.DATE);
        int shardingTotal = getShardingTotal(shardingContext);
        int shardingItem = getShardingItem(shardingContext);
        DpOssContext context = buildDpOssContext(scheduleDate, shardingTotal, shardingItem);
        log.info("大脑案件初始化 Job 上下文构建完成: batchNo={}, ds={}, scheduleDate={}, shard={}/{}",
                context.getBatchNo(), context.getDs(), scheduleDate, shardingItem, shardingTotal);

        BrainBatchJobStatusBo parentStatus = brainBatchJobStatusService.getOrCreateParent(
                BrainBatchJobTypeEnum.BRAIN_CASE_INIT.getCode(), context.getBatchNo(), scheduleDate, shardingTotal);
        log.info("大脑案件初始化父任务状态获取完成: batchNo={}, status={}, id={}, shardTotal={}",
                context.getBatchNo(), parentStatus == null ? null : parentStatus.getStatus(),
                parentStatus == null ? null : parentStatus.getId(),
                parentStatus == null ? shardingTotal : parentStatus.getShardingTotal());
        parentStatus = brainBatchJobStatusService.startRunning(parentStatus);
        shardingTotal = getEffectiveShardingTotal(parentStatus, shardingTotal);
        context.setShardingTotal(shardingTotal);
        log.info("大脑案件初始化父任务进入执行态: batchNo={}, status={}, id={}, effectiveShardTotal={}", context.getBatchNo(),
                parentStatus == null ? null : parentStatus.getStatus(), parentStatus == null ? null : parentStatus.getId(),
                shardingTotal);

        BrainBatchJobStatusBo childStatus = brainBatchJobStatusService.getOrCreateChild(
                BrainBatchJobTypeEnum.BRAIN_CASE_INIT.getCode(), context.getBatchNo(), scheduleDate, shardingTotal,
                shardingItem);
        log.info("大脑案件初始化子任务状态获取完成: batchNo={}, status={}, id={}, shard={}/{}",
                context.getBatchNo(), childStatus == null ? null : childStatus.getStatus(),
                childStatus == null ? null : childStatus.getId(), shardingItem, shardingTotal);
        if (BrainBatchJobStatusEnum.DONE.getCode().equals(childStatus.getStatus())) {
            log.info("大脑案件初始化 Job 当前分片已完成，跳过重复执行: batchNo={}, shard={}/{}, total={}, succTotal={}, failedTotal={}",
                    context.getBatchNo(), shardingItem, shardingTotal, childStatus.getTotal(), childStatus.getSuccTotal(),
                    childStatus.getFailedTotal());
            return buildResult(childStatus.getTotal(), childStatus.getSuccTotal(), childStatus.getFailedTotal());
        }
        if (BrainBatchJobStatusEnum.RUNNING.getCode().equals(childStatus.getStatus())) {
            log.warn("大脑案件初始化 Job 当前分片正在执行，跳过重复执行，若长时间保持 RUNNING 需告警处理: batchNo={}, shard={}/{}, total={}, succTotal={}, failedTotal={}",
                    context.getBatchNo(), shardingItem, shardingTotal, childStatus.getTotal(), childStatus.getSuccTotal(),
                    childStatus.getFailedTotal());
            return buildResult(childStatus.getTotal(), childStatus.getSuccTotal(), childStatus.getFailedTotal());
        }
        childStatus = brainBatchJobStatusService.startRunning(childStatus);
        log.info("大脑案件初始化子任务进入执行态: batchNo={}, status={}, id={}, shard={}/{}", context.getBatchNo(),
                childStatus == null ? null : childStatus.getStatus(), childStatus == null ? null : childStatus.getId(),
                shardingItem, shardingTotal);

        waitForDependencies(context, scheduleDate);
        log.info("大脑案件初始化依赖检查通过，开始读取 OSS 案件: batchNo={}, ds={}, shard={}/{}", context.getBatchNo(),
                context.getDs(), shardingItem, shardingTotal);
        List<BizCaseInfo> caseInfoList = dpOssHandler.readCaseListFromOss(context);
        int total = CollectionUtils.isEmpty(caseInfoList) ? 0 : caseInfoList.size();
        log.info("大脑案件初始化 OSS 案件读取完成: batchNo={}, ds={}, shard={}/{}, total={}", context.getBatchNo(),
                context.getDs(), shardingItem, shardingTotal, total);
        int successCount = CollectionUtils.isEmpty(caseInfoList) ? 0 : dpOssHandler.writeCasesToDb(caseInfoList, context);
        int failCount = Math.max(total - successCount, 0);
        log.info("大脑案件初始化分片写库完成: batchNo={}, shard={}/{}, total={}, successCount={}, failCount={}",
                context.getBatchNo(), shardingItem, shardingTotal, total, successCount, failCount);
        brainBatchJobStatusService.doneChildAndTryCompleteParent(childStatus, parentStatus, total, successCount,
                failCount);
        log.info("大脑案件初始化分片状态已完成并触发父任务聚合: batchNo={}, shard={}/{}, total={}, successCount={}, failCount={}",
                context.getBatchNo(), shardingItem, shardingTotal, total, successCount, failCount);
        return buildResult(total, successCount, failCount);
    }

    private void waitForDependencies(DpOssContext context, Date scheduleDate) throws InterruptedException {
        int pollIntervalSeconds = positiveOrDefault(configs.getBrainCaseInitJobPollIntervalSeconds(), DEFAULT_POLL_INTERVAL_SECONDS);
        log.info("大脑案件初始化开始等待前置依赖: batchNo={}, ds={}, pollIntervalSeconds={}", context.getBatchNo(),
                context.getDs(), pollIntervalSeconds);
        while (true) {
            boolean dpFinished = dpOssHandler.isDpTaskFinish(context);
            boolean batchDone = brainProxy.isBatchJobDone(scheduleDate);
            log.info("大脑案件初始化前置检查: batchNo={}, ds={}, dpFinished={}, batchDone={}", context.getBatchNo(),
                    context.getDs(), dpFinished, batchDone);
            if (dpFinished && batchDone) {
                log.info("大脑案件初始化前置依赖已满足: batchNo={}, ds={}", context.getBatchNo(), context.getDs());
                return;
            }
            log.warn("大脑案件初始化前置依赖未满足，继续等待: batchNo={}, ds={}, dpFinished={}, batchDone={}, nextPollSeconds={}",
                    context.getBatchNo(), context.getDs(), dpFinished, batchDone, pollIntervalSeconds);
            Thread.sleep(pollIntervalSeconds * 1000L);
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
        log.info("大脑案件初始化 OSS 上下文创建完成: batchNo={}, ds={}, shard={}/{}", batchNo, ds, shardingItem,
                shardingTotal);
        return context;
    }

    private BrainCaseInitResult buildResult(Integer total, Integer successCount, Integer failCount) {
        BrainCaseInitResult result = new BrainCaseInitResult();
        result.total = total == null ? 0 : total;
        result.successCount = successCount == null ? 0 : successCount;
        result.failCount = failCount == null ? 0 : failCount;
        return result;
    }

    private int getShardingTotal(ShardingContext shardingContext) {
        if (shardingContext != null && shardingContext.getShardingTotal() > 0) {
            log.info("大脑案件初始化使用调度入参分片总数: shardingTotal={}", shardingContext.getShardingTotal());
            return shardingContext.getShardingTotal();
        }
        int shardingTotal = positiveOrDefault(configs.getBrainScheduleInitJobShardingTotal(), DEFAULT_SHARDING_TOTAL);
        log.warn("大脑案件初始化未获取到有效调度分片总数，使用配置或默认值: shardingTotal={}", shardingTotal);
        return shardingTotal;
    }

    private int getShardingItem(ShardingContext shardingContext) {
        if (shardingContext != null && shardingContext.getShardingItem() >= 0) {
            log.info("大脑案件初始化使用调度入参分片序号: shardingItem={}", shardingContext.getShardingItem());
            return shardingContext.getShardingItem();
        }
        log.warn("大脑案件初始化未获取到有效调度分片序号，默认使用 0 分片");
        return 0;
    }

    private int positiveOrDefault(Integer value, int defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    private int getEffectiveShardingTotal(BrainBatchJobStatusBo parentStatus, int defaultShardingTotal) {
        return parentStatus != null && parentStatus.getShardingTotal() != null && parentStatus.getShardingTotal() > 0
                ? parentStatus.getShardingTotal() : defaultShardingTotal;
    }

    private static class BrainCaseInitResult {
        private int total;
        private int successCount;
        private int failCount;
    }
}
