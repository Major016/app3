package cn.caijiajia.collection.job;


import cn.caijiajia.collection.service.ReverseEntrustService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo(jobName = "reverseEntrustJob")
public class ReverseEntrustJob extends JobExecutor {

    @Autowired
    private ReverseEntrustService reverseEntrustService;


    @Override
    public JobResult execute(String externalData) {
        log.info("反委托执行批次：{}", externalData);
        if (reverseEntrustService.preHandle(externalData)) {
            reverseEntrustService.execute(externalData);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
