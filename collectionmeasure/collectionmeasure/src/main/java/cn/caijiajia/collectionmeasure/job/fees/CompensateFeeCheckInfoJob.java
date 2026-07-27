package cn.caijiajia.collectionmeasure.job.fees;

import cn.caijiajia.collectionmeasure.application.job.context.impl.CountNumContext;
import cn.caijiajia.collectionmeasure.application.job.fees.FeeCheckInfoMiddleService;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 账单补偿Job
 *
 * @author shijianpeng
 */
@JobInfo
public class CompensateFeeCheckInfoJob extends JobExecutor {

    @Resource
    private FeeCheckInfoMiddleService middleService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        CountNumContext context = new CountNumContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        Optional.ofNullable(JSONObject.parseObject(externalData))
                .ifPresent(jsonObject -> context.setTemporaryField(jsonObject.getString(Constants.BIZ_SCENE)));
        middleService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
