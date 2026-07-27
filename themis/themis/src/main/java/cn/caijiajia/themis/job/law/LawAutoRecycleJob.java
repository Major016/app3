package cn.caijiajia.themis.job.law;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.JobContext;
import cn.caijiajia.themis.application.job.law.impl.LawAutoRecycleService;
import cn.caijiajia.themis.application.utils.JobUtil;

import javax.annotation.Resource;

/**
 * 法诉自动回收Job
 *
 * @author shijianpeng
 */
@JobInfo
public class LawAutoRecycleJob extends JobExecutor {
    @Resource
    private LawAutoRecycleService lawAutoRecycleService;

    @Override
    public JobResult execute(String externalData) {
        return this.execute(JobUtil.assembleSingleSharding(), externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        JobContext context = JobUtil.assembleJobContext(shardingContext, externalData);
        lawAutoRecycleService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
