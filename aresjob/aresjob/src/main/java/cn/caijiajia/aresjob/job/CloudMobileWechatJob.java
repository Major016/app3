package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.service.CloudMobileWechatService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 云微信好友分配job
 */
@JobInfo(jobName = "cloudMobileWechatJob")
@Slf4j
public class CloudMobileWechatJob extends JobExecutor {

    @Autowired
    private CloudMobileWechatService cloudMobileWechatService;
    @Override
    public JobResult execute(String externalData) {
        cloudMobileWechatService.execute(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
