package cn.caijiajia.collection.job.avaya;

import cn.caijiajia.collection.service.avaya.AvayaFileProcessService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by xuhualong on 2017/2/6.
 * 解析文件job
 */
@JobInfo(jobName = "avayaDataProcessJob")
public class AvayaDataProcessJob extends JobExecutor {

    @Autowired
    private AvayaFileProcessService avayaFileProcessService;

    @Override
    public JobResult execute(String s) {
        avayaFileProcessService.processAvayaFileV2(s);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
