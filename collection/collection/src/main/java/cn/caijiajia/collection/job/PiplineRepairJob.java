package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author changyong
 * @date 2020/6/2 | 3:32 下午
 *
 * @Description:
 * 修复卡死的pipline的job，需要手动执行参数为pipline的serial
 */
@JobInfo
public class PiplineRepairJob extends JobExecutor {

    @Autowired
    PipelineTaskService pipelineTaskService;

    @Override
    public JobResult execute(String serial) {
        pipelineTaskService.repairPipelineTask(serial);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
