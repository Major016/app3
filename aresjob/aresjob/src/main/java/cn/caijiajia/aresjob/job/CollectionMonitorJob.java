package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.impl.CollectionMonitorService;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * 数禾链路监控Job
 *
 * @author shijianpeng
 */
@Slf4j
@JobInfo(jobName = "collectionMonitorJob")
public class CollectionMonitorJob extends JobExecutor {
    @Resource
    private CollectionMonitorService collectionMonitorService;

    @Override
    public JobResult execute(String externalData) {
        // 准备JobContext
        CollectionContext jobContext = new CollectionContext();
        jobContext.setTenantCode(Tenant.SHUHE.getCode());
        jobContext.setCollectionJobEnum(CollectionJobEnum.COLLECTION_MONITOR_JOB);
        jobContext.setDependenceCollectionJobs(Collections.singletonList(CollectionJobEnum.UPDATE_RULE_CODE.name()));
        // 执行Job
        collectionMonitorService.runSingleJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
