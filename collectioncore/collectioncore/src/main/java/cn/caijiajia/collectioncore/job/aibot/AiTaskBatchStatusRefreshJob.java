package cn.caijiajia.collectioncore.job.aibot;

import cn.caijiajia.collectioncore.service.aibot.AiTaskManagerService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * AI任务批次状态刷新定时任务
 *
 * 功能说明：
 * 1. 待开始批次处理（状态1 -> 2）：
 *    - 条件：当前时间 >= start_time
 *    - 操作：将状态从"待开始"更新为"运行中"
 *
 * 2. 运行中批次处理（状态2 -> 4或5）：
 *    - 查询所有运行中的批次（不限制时间）
 *    - 统计该批次下ai_task_record表的完成情况
 *    - 未到期（当前时间 <= end_time）：
 *      · 所有明细都已完成（status=2）：批次状态改为4已完成
 *      · 存在未完成明细：保持状态2运行中，不做处理
 *    - 已到期（当前时间 > end_time）：
 *      · 所有明细都已完成（status=2）：批次状态改为4已完成
 *      · 存在未完成明细（status=1或3）：批次状态改为5未完成
 *
 * 3. 暂停中批次处理（状态3 -> 4或5）：
 *    - 条件：当前时间 >= end_time
 *    - 统计该批次下ai_task_record表的完成情况
 *    - 所有明细都已完成（status=2）：批次状态改为4已完成
 *    - 存在未完成明细（status=1或3）：批次状态改为5未完成
 *
 * 执行频率建议：每分钟执行一次
 *
 * @author sukailiang
 * @date 2025/10/31
 */
@Slf4j
@JobInfo(jobName = "aiTaskBatchStatusRefreshJob")
public class AiTaskBatchStatusRefreshJob extends JobExecutor {

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行AI任务批次状态刷新定时任务");

        try {
            // 1. 更新待开始批次为运行中（状态1->2）
            int pendingToRunningCount = aiTaskManagerService.updatePendingBatchesToRunning();
            log.info("更新待开始批次为运行中，共{}条", pendingToRunningCount);

            // 2. 更新运行中批次为已完成或未完成（状态2->4或5）
            int runningToFinishedCount = aiTaskManagerService.updateRunningBatchesToFinished();
            log.info("更新运行中批次，共{}条", runningToFinishedCount);

            // 3. 更新暂停中批次为已完成或未完成（状态3->4或5）
            int suspendedToFinishedCount = aiTaskManagerService.updateSuspendedBatchesToFinished();
            log.info("更新暂停中批次，共{}条", suspendedToFinishedCount);

            String message = String.format("批次状态刷新完成：待开始->运行中(%d条)，运行中->完成/未完成(%d条)，暂停中->完成/未完成(%d条)",
                    pendingToRunningCount, runningToFinishedCount, suspendedToFinishedCount);
            log.info(message);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (Exception e) {
            log.error("AI任务批次状态刷新定时任务执行失败", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败：" + e.getMessage());
        }
    }
}
