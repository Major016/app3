package cn.caijiajia.collection.job.avaya;

import cn.caijiajia.collection.service.avaya.RecordService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by xuhualong on 2017/2/6.
 */
@JobInfo(jobName = "avayaRecordProcessJob")
public class AvayaRecordProcessJob extends JobExecutor {
    @Autowired
    private RecordService recordService;


    @Override
    public JobResult execute(String s) {
        recordService.downLoadRecordV2();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
