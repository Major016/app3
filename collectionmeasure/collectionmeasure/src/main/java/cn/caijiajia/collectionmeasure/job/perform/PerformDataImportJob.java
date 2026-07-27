package cn.caijiajia.collectionmeasure.job.perform;

import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.perform.impl.PerformDataImportService;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 绩效指标中心数据导入Job
 *
 * @author shijianpeng
 */
@JobInfo
public class PerformDataImportJob extends JobExecutor {
    @Resource
    private PerformDataImportService performDataImportService;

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
        performDataImportService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
