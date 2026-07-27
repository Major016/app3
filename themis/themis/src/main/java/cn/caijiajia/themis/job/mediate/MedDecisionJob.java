package cn.caijiajia.themis.job.mediate;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.impl.MedDecisionService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * 调解规策略分案job
 */
@JobInfo
@Slf4j
public class MedDecisionJob extends JobExecutor {

    @Autowired
    private MedDecisionService medDecisionService;
    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        MedContext context = new MedContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        String channel = jsonObject.getString(Constants.CHANNEL);
        context.setChannel(channel);
        context.setMedJobTypeEnum(MedJobTypeEnum.MED_DECISION_JOB);
        // 依赖job
        List<String> dependenceJobs = new ArrayList<>();
        dependenceJobs.add(MedJobTypeEnum.MED_STRATEGY_RESOLVED_JOB.name());
        context.setDependenceJobs(dependenceJobs);
        log.info("调解策略分案job执行开始,MedContext:{}",JSON.toJSONString(context));
        medDecisionService.runJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
