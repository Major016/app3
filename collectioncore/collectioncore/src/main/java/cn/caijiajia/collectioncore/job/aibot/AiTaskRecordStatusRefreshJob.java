package cn.caijiajia.collectioncore.job.aibot;

import cn.caijiajia.collectioncore.service.aibot.AiTaskManagerService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 任务执行明细状态刷新Job
 *
 * 功能说明：
 * 1. 查询所有运行中的任务明细（status=1）
 * 2. 根据任务规则的频次类型判断完成情况：
 *    - 日批次（frequency=1）：检查今天规则时间范围内（HH:mm:ss）的执行情况
 *    - 周批次（frequency=2）：检查批次时间范围内的执行情况
 * 3. 完成条件：完成次数 >= finishTime 且 最高得分 >= totalScoreConfig
 * 4. 满足条件则将状态更新为已完成（status=2）
 *
 * 调度建议：每5分钟执行一次，及时更新任务明细状态
 *
 * @author sukailiang
 * @version 1.0
 * @date 2025/11/02
 */
@Slf4j
@JobInfo(jobName = "aiTaskRecordStatusRefreshJob")
public class AiTaskRecordStatusRefreshJob extends JobExecutor {

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    @Override
    public JobResult execute(String externalData) {
        log.info("AiTaskRecordStatusRefreshJob 开始执行");

        try {
            // 更新运行中任务明细状态
            int updatedCount = aiTaskManagerService.updateRunningRecordsToFinished();

            String message = String.format("任务执行明细状态刷新完成，共更新 %d 条明细为已完成状态", updatedCount);
            log.info(message);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (Exception e) {
            String errorMsg = "任务执行明细状态刷新失败：" + e.getMessage();
            log.error(errorMsg, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, errorMsg);
        }
    }
}
