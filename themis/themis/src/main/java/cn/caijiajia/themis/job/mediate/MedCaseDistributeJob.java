package cn.caijiajia.themis.job.mediate;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.impl.CaseDistributeService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author Vinson
 * @version 1.0
 * @description 案件算法分配调度任务
 * @date 2024/8/7 21:15
 */
@JobInfo
@Slf4j
public class MedCaseDistributeJob extends JobExecutor {

    @Autowired
    private CaseDistributeService caseDistributeService;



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
        context.setMedJobTypeEnum(MedJobTypeEnum.MED_DISTRIBUTE_JOB);
        // 开始执行
        log.info("调解案件规则码分配job执行开始,JobContext:{}",JSON.toJSONString(context));
        caseDistributeService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
