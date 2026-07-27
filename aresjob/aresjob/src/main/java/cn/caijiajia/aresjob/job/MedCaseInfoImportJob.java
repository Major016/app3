package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.impl.MedCaseInfoImportService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * The type Med case info import job.
 */
@JobInfo
@Slf4j
public class MedCaseInfoImportJob extends JobExecutor {

    @Autowired
    private MedCaseInfoImportService medCaseInfoImportService;


    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        medCaseInfoImportService.runJob(externalData,shardingContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
