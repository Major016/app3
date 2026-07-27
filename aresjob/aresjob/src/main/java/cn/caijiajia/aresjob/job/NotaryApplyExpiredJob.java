package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.service.NotaryApplyExpiredService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 公证申请阶段撤销
 */
@JobInfo(jobName = "notaryApplyExpiredJob")
public class NotaryApplyExpiredJob extends JobExecutor {

    @Autowired
    private NotaryApplyExpiredService notaryApplyExpiredService;

    @Override
    public JobResult execute(String externalData) {
        notaryApplyExpiredService.execute();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
