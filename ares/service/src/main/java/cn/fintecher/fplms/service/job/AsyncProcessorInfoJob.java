package cn.fintecher.fplms.service.job;


import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessor;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessorHalf;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


/**
 * 获取线程池的队列长度和活跃线程数
 * @author admin
 */
@Slf4j
@JobInfo
@Component
public class AsyncProcessorInfoJob extends JobExecutor {




    @Override
    public JobResult execute(String externalData) {
        AsyncProcessor.getExecuteInfo();
        AsyncProcessorHalf.getExecuteInfo();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}