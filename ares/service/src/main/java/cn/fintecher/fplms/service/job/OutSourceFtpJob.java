package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.service.service.OutSourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * The type Out source ftp job.
 */
@Slf4j
@JobInfo
@Component
public class OutSourceFtpJob extends JobExecutor {

    /**
     * The Out source service.
     */
    @Autowired
    OutSourceService outSourceService;
    @Override
    public JobResult execute(String externalData) {
        log.info("外调ftp定时任务开始执行......");
        outSourceService.outSourceFtp(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
