package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.service.NotaryExecuteExpiredService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 公证执行阶段撤销
 */
@JobInfo(jobName = "notaryExecuteCaseCloseJob")
public class NotaryExecuteCaseCloseJob extends JobExecutor {

    @Autowired
    private NotaryExecuteExpiredService notaryExecuteExpiredService;

    @Override
    public JobResult execute(String externalData) {
        notaryExecuteExpiredService.execute();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
