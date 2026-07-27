package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.AifDpService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * The type Aif oss sync job.
 */
@JobInfo
public class AifOssSyncJob extends JobExecutor {
    @Autowired
    private AifDpService aifDpService;
    @Override
    public JobResult execute(String externalData) {

        aifDpService.aifOssSend(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
