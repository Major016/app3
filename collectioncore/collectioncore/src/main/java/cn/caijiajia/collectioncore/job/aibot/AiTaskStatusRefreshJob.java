package cn.caijiajia.collectioncore.job.aibot;

import cn.caijiajia.collectioncore.service.aibot.AiTaskManagerService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * AI任务状态刷新定时任务
 *
 * 功能说明：
 * 1. 如果当前状态是1待开始，当前时间到达start_time则刷新status为2运行中
 * 2. 如果当前状态是2运行中，当前时间>=end_time则刷新status为4已结束
 * 3. 如果当前状态是3暂停中，当前时间>=end_time则刷新status为4已结束
 *
 * @author sukailiang
 * @date 2025/10/31
 */
@Slf4j
@JobInfo(jobName = "aiTaskStatusRefreshJob")
public class AiTaskStatusRefreshJob extends JobExecutor {

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行AI任务状态刷新定时任务");

        try {
            // 1. 更新待开始任务为运行中（状态1->2）
            int pendingToRunningCount = aiTaskManagerService.updatePendingTasksToRunning();
            log.info("更新待开始任务为运行中，共{}条", pendingToRunningCount);

            // 2. 更新运行中任务为已结束（状态2->4）
            int runningToFinishedCount = aiTaskManagerService.updateRunningTasksToFinished();
            log.info("更新运行中任务为已结束，共{}条", runningToFinishedCount);

            // 3. 更新暂停中任务为已结束（状态3->4）
            int suspendedToFinishedCount = aiTaskManagerService.updateSuspendedTasksToFinished();
            log.info("更新暂停中任务为已结束，共{}条", suspendedToFinishedCount);

            String message = String.format("任务状态刷新完成：待开始->运行中(%d条)，运行中->已结束(%d条)，暂停中->已结束(%d条)",
                    pendingToRunningCount, runningToFinishedCount, suspendedToFinishedCount);
            log.info(message);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (Exception e) {
            log.error("AI任务状态刷新定时任务执行失败", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "任务执行失败：" + e.getMessage());
        }
    }
}
