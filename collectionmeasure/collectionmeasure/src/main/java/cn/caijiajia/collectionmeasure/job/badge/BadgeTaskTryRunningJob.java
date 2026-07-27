package cn.caijiajia.collectionmeasure.job.badge;

import cn.caijiajia.collectionmeasure.application.job.badge.BadgeRunService;
import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import cn.caijiajia.schedulerplus.client.*;
import org.springframework.web.bind.annotation.GetMapping;

import javax.annotation.Resource;

/**
 * BadgeTaskTryRunningJob
 * @author wangdayong
 */
@JobInfo
public class BadgeTaskTryRunningJob extends JobExecutor{

    @Resource
    private BadgeRunService badgeRunService;

    /**
     * 尝试运行任务
     * @param externalData  externalData
     * @return JobResult
     */
    @Override
    @GetMapping("/execute")
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    /**
     * 尝试运行任务
     * @param shardingContext   shardingContext
     * @param externalData      externalData
     * @return JobResult
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        JobContext context = new JobContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        badgeRunService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
