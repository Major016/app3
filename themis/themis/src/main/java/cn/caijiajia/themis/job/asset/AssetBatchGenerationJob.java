package cn.caijiajia.themis.job.asset;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.asset.impl.AssetBatchGenerationService;
import cn.caijiajia.themis.application.job.context.BatchGenerationContext;
import cn.caijiajia.themis.application.utils.JobUtil;

import javax.annotation.Resource;

/**
 * 资处案件批次生成Job
 *
 * @author qiumingli3368
 */
@JobInfo
public class AssetBatchGenerationJob extends JobExecutor {
    @Resource
    private AssetBatchGenerationService assetBatchGenerationService;

    @Override
    public JobResult execute(String externalData) {
        return this.execute(JobUtil.assembleSingleSharding(), externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        BatchGenerationContext context = JobUtil.newAssembleBatchGenerationContext(shardingContext, externalData);
        assetBatchGenerationService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
