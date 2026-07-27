package cn.caijiajia.collectionmeasure.job.fees;

import cn.caijiajia.collectionmeasure.application.job.context.impl.StatementAccountJobContext;
import cn.caijiajia.collectionmeasure.application.job.fees.CalculateStatementAccountService;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 对账单计算Job
 *
 * @author shijianpeng
 */
@JobInfo
public class CalculateStatementAccountJob extends JobExecutor {
    @Resource
    private CalculateStatementAccountService calculateStatementAccountService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        StatementAccountJobContext context = new StatementAccountJobContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSONObject.parseObject(externalData);
        if (jsonObject != null) {
            context.setTemporaryField(jsonObject.getString(Constants.BIZ_SCENE));
            context.setBatchNo(jsonObject.getString(Constants.BATCH_NO));
        }
        calculateStatementAccountService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
