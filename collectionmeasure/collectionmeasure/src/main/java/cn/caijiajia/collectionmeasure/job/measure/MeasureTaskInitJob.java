package cn.caijiajia.collectionmeasure.job.measure;

import cn.caijiajia.collectionmeasure.application.job.measure.impl.MeasureTaskInitService;
import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 方案实跑任务初始化
 *
 * @author shijianpeng
 */
@JobInfo
public class MeasureTaskInitJob extends JobExecutor {
    @Resource
    private MeasureTaskInitService measureTaskInitService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        DpOssContext context = new DpOssContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        Optional.ofNullable(JSONObject.parseObject(externalData))
                .ifPresent(jsonObject -> context.setBatchNo(jsonObject.getString(Constants.BATCH_NO)));
        measureTaskInitService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
