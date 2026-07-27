package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.AifDpV2Service;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * The type Aif oss sync job.
 */
@JobInfo
public class AifOssSyncV2Job extends JobExecutor {
    @Autowired
    private AifDpV2Service aifDpV2Service;
    @Override
    public JobResult execute(String externalData) {

        aifDpV2Service.aifOssSend(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
