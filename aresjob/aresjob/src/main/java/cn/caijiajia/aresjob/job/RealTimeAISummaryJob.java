package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.service.RealTimeAISummaryService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 实时AI小结Job
 *
 * @ClassName RealTimeAISummaryJob
 * @Author liuyafei
 * @Date 2025 /9/15 14:25
 * @Version 1.0
 */
@JobInfo(jobName = "realTimeAISummaryJob")
@Slf4j
public class RealTimeAISummaryJob extends JobExecutor {
    @Autowired
    private RealTimeAISummaryService realTimeAISummaryService;
    @Override
    public JobResult execute(String externalData){
        realTimeAISummaryService.executeJob(externalData);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
