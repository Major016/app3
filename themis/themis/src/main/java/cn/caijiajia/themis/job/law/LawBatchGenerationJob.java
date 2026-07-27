package cn.caijiajia.themis.job.law;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.BatchGenerationContext;
import cn.caijiajia.themis.application.job.law.impl.LawBatchGenerationService;
import cn.caijiajia.themis.application.utils.JobUtil;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 法诉案件批次生成Job
 *
 * @author shijianpeng
 */
@Slf4j
@JobInfo
public class LawBatchGenerationJob extends JobExecutor {
    @Resource
    private LawBatchGenerationService lawBatchGenerationService;

    @Override
    public JobResult execute(String externalData) {
        // 执行
        return this.execute(JobUtil.assembleSingleSharding(), externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("LawBatchGenerationJob execute. externalData:" + externalData);
        // 执行
        BatchGenerationContext context = JobUtil.assembleBatchGenerationContext(shardingContext, externalData);
        lawBatchGenerationService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
