package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.avaya.RecordService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author changyong
 * @date 2018/11/9 | 上午10:06
 *
 * @Description:
 * avaya_record数据同步清洗job
 *
 */
@JobInfo(jobName = "recordSyncJob")
public class RecordSyncJob extends JobExecutor {
    @Autowired
    private RecordService recordService;

    @Override
    public JobResult execute(String s) {
        recordService.avayaRecordSync(s);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }

}
