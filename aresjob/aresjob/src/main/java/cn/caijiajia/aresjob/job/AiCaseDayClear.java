package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.AiCaseDayClearService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "aiCaseDayClear")
@Slf4j
public class AiCaseDayClear extends JobExecutor {


    @Autowired
    private AiCaseDayClearService aiCaseDayClearService;

    @Override
    public JobResult execute(String externalData) {
        CollectionContext jobContext = new CollectionContext();
        jobContext.setCollectionJobEnum(CollectionJobEnum.AI_CASE_DAY_CLEAR);
        jobContext.setBatchNo(BatchNoUtil.getBatchNo());
        log.info("aiCaseDayClear开始执行 jobContext：{}", jobContext);
        aiCaseDayClearService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
