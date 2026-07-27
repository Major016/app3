package cn.caijiajia.collection.job.alert;

import cn.caijiajia.collection.service.alet.ColAlertService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class ColAlertJob extends JobExecutor {

    @Autowired
    private ColAlertService colAlertService;

    @Override
    public JobResult execute(String externalData) {
        colAlertService.collectionAlert();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
