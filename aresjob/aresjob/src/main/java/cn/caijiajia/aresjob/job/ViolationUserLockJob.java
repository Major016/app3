package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.job.impl.ViolationUserLockService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 违规用户锁止账号Job
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class ViolationUserLockJob extends JobExecutor {
    @Resource
    private ViolationUserLockService violationUserLockService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        JobContext context = new JobContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        context.setCollectionJobEnum(CollectionJobEnum.VIOLATION_USER_LOCK_JOB);
        violationUserLockService.lockUser(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
