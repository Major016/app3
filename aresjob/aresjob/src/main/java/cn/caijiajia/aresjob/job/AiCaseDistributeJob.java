package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.AiCaseDistributeService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "aiCaseDistributeJob")
@Slf4j
public class AiCaseDistributeJob extends JobExecutor {

    @Autowired
    private AiCaseDistributeService aiCaseDistributeService;

    @Override
    public JobResult execute(String externalData) {

        CollectionContext jobContext = new CollectionContext();
        jobContext.setTenantCode("shuhe");
        jobContext.setCollectionJobEnum(CollectionJobEnum.AI_CASE_DISTRIBUTE);
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        log.info("aiCaseDistributeJob开始执行 jobContext：{}", jobContext);
        aiCaseDistributeService.distribute(jobContext);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
