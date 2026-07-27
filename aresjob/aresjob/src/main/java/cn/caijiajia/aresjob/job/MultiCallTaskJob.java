package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.mapper.PlcMultiCallTaskMapper;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 多次呼叫任务执行器
 *
 */
@JobInfo(jobName = "multiCallTaskJob")
@Slf4j
public class MultiCallTaskJob extends JobExecutor {

    @Autowired
    private PlcMultiCallTaskMapper plcMultiCallTaskMapper;
    /**
     * Execute job result.
     *
     * @param externalData the external data
     * @return the job result
     */
    @Override
    public JobResult execute(String externalData) {

        plcMultiCallTaskMapper.updateTaskStatus();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
