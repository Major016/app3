package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.AsrService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * The type Asr push job.
 */
@JobInfo
public class AsrPushJob extends JobExecutor {

    @Autowired
    private AsrService asrService;
    @Override
    public JobResult execute(String externalData) {

        asrService.execute(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}