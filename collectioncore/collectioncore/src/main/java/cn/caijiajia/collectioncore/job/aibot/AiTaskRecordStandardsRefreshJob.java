package cn.caijiajia.collectioncore.job.aibot;

import cn.caijiajia.collectioncore.service.aibot.AiTaskManagerService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 任务明细达标情况刷新Job
 *
 * 功能说明：
 * 1. 查询所有运行中或已完成的任务明细（status=1或2）
 * 2. 对每条明细，查询其最高得分（不限时间范围）
 * 3. 判断是否达标：最高得分 >= totalScoreConfig
 * 4. 更新isStandards字段：1=已达标，2=未达标
 * 5. 即使任务状态已经是已完成，如果后续有新的更高分数评分，也可以更新达标情况
 *
 * 调度建议：每5分钟执行一次，及时更新任务明细达标情况
 *
 * @author sukailiang
 * @version 1.0
 * @date 2025/11/04
 */
@Slf4j
@JobInfo(jobName = "aiTaskRecordStandardsRefreshJob")
public class AiTaskRecordStandardsRefreshJob extends JobExecutor {

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    @Override
    public JobResult execute(String externalData) {
        log.info("AiTaskRecordStandardsRefreshJob 开始执行");

        try {
            // 刷新任务明细达标情况
            int updatedCount = aiTaskManagerService.refreshRecordStandards();

            String message = String.format("任务明细达标情况刷新完成，共更新 %d 条明细的达标情况", updatedCount);
            log.info(message);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        } catch (Exception e) {
            String errorMsg = "任务明细达标情况刷新失败：" + e.getMessage();
            log.error(errorMsg, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, errorMsg);
        }
    }
}
