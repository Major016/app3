package cn.caijiajia.collection.job.outsource;


import cn.caijiajia.collection.service.outsource.OutSourceCollectionService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class OutSourceCollectionJob extends JobExecutor {

    @Autowired
    private OutSourceCollectionService outSourceCollectionService;

    @Override
    public JobResult execute(String externalData) {
        outSourceCollectionService.executeJob(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
