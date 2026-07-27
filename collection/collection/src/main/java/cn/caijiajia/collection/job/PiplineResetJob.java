package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class PiplineResetJob extends JobExecutor {

    @Autowired
    PipelineTaskService pipelineTaskService;

    @Override
    public JobResult execute(String serial) {
        pipelineTaskService.resetPipelineTask(serial);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
