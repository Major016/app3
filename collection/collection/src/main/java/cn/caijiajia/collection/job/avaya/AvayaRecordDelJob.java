package cn.caijiajia.collection.job.avaya;

import cn.caijiajia.collection.service.avaya.RecordService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author changyong
 * @date 2019/5/10 | 7:22 PM
 *
 * @Description: 
 */
@JobInfo(jobName = "avayaRecordDelJob")
public class AvayaRecordDelJob extends JobExecutor {
    @Autowired
    private RecordService recordService;

    @Override
    public JobResult execute(String s) {

        recordService.delAvayaRecord();

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
