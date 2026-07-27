package cn.caijiajia.themis.job.law;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.JobContext;
import cn.caijiajia.themis.application.job.law.impl.TagCompensateService;
import cn.caijiajia.themis.application.utils.JobUtil;

import javax.annotation.Resource;

/**
 * 打标异常补偿Job
 *
 * @author shijianpeng
 */
@JobInfo
public class TagCompensateJob extends JobExecutor {
    @Resource
    private TagCompensateService tagCompensateService;

    @Override
    public JobResult execute(String externalData) {
        return this.execute(JobUtil.assembleSingleSharding(), externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        JobContext context = JobUtil.assembleJobContext(shardingContext, externalData);
        tagCompensateService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
