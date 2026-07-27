package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.service.UserMonitoringService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 预测外呼
 */

@Slf4j
@JobInfo(jobName = "userMonitorJob")
public class UserMonitorJob extends JobExecutor {

    @Autowired
    private UserMonitoringService userMonitoringService;

    @Override
    public JobResult execute(String externalData) {
        try {
            userMonitoringService.queryMonitorDataToCash();
        } catch (Exception e) {
            log.error("userMonitorJob错误", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
