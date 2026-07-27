package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.TenantDeductResultContext;
import cn.caijiajia.aresjob.job.impl.TenantDeductResultService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 扣款申请记录补偿Job
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class TenantDeductResultJob extends JobExecutor {
    @Resource
    private TenantDeductResultService tenantDeductResultService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        TenantDeductResultContext context = new TenantDeductResultContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        context.setCollectionJobEnum(CollectionJobEnum.TENANT_DEDUCT_RESULT_JOB);
        Optional.ofNullable(JSON.parseObject(externalData))
                .ifPresent(jsonObject -> context.setDeductNoList(jsonObject.getJSONArray("deductNos").toJavaList(String.class)));
        tenantDeductResultService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
