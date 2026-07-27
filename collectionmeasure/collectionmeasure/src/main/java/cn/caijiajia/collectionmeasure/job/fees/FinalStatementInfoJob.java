package cn.caijiajia.collectionmeasure.job.fees;

import cn.caijiajia.collectionmeasure.application.job.context.impl.CountNumContext;
import cn.caijiajia.collectionmeasure.application.job.context.impl.StatementAccountJobContext;
import cn.caijiajia.collectionmeasure.application.job.fees.AutoFinalStatementInfoService;
import cn.caijiajia.collectionmeasure.application.job.fees.CalculateStatementAccountService;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;

/**
 * 结算单生成Job
 *
 * @author qiumingli3368
 */
@JobInfo
public class FinalStatementInfoJob extends JobExecutor {
    @Resource
    private AutoFinalStatementInfoService autoFinalStatementInfoService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        CountNumContext context = new CountNumContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        autoFinalStatementInfoService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
