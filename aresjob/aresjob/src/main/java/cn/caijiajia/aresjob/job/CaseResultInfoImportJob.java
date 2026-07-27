package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.CaseResultInfoImportService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.*;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "caseResultInfoImportJob")
public class CaseResultInfoImportJob extends JobExecutor {

    @Autowired
    private CaseResultInfoImportService caseResultInfoImportService;


    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        CollectionContext jobContext = new CollectionContext();
        jobContext.setTenantCode("shuhe");
        jobContext.setCollectionJobEnum(CollectionJobEnum.CASE_RESULT_INFO_JOB);
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        caseResultInfoImportService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
