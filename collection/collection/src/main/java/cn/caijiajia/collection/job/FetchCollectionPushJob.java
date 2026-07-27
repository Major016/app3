package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.FetchCollectionPushService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * bpm文件推送
 */
@JobInfo
public class FetchCollectionPushJob extends JobExecutor {


    @Autowired
    FetchCollectionPushService fetchCollectionPushService;

    @Override
    public JobResult execute(String externalData) {
        fetchCollectionPushService.execute(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
