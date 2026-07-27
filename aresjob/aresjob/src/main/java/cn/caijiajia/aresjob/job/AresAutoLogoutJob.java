package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.AresAutoLogoutContext;
import cn.caijiajia.aresjob.job.impl.AresAutoLogoutService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * Ares自动登出Job
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class AresAutoLogoutJob extends JobExecutor {
    @Resource
    private AresAutoLogoutService aresAutoLogoutService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        AresAutoLogoutContext context = new AresAutoLogoutContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        context.setCollectionJobEnum(CollectionJobEnum.ARES_AUTO_LOGOUT_JOB);
        Optional.ofNullable(JSON.parseObject(externalData))
                .ifPresent(jsonObject -> context.setUserIdList(jsonObject.getJSONArray("userIds").toJavaList(String.class)));
        aresAutoLogoutService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
