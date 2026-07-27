package cn.caijiajia.themis.job.mediate;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.impl.MedStrategyResolvedService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * 调解策略结案Job
 *
 * @author shijianpeng
 */
@Slf4j
@JobInfo
public class MedStrategyResolvedJob extends JobExecutor {
    @Resource
    private MedStrategyResolvedService medStrategyResolvedService;

    @Override
    public JobResult execute(String externalData) {
        // 获取分片信息
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        // 执行任务
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // 任务上下文
        MedContext context = new MedContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        // 解析配置信息
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 渠道
        String channel = jsonObject.getString(Constants.CHANNEL);
        context.setChannel(channel);
        // 是否空跑策略
        String isEmptyRun = jsonObject.getString(Constants.IS_EMPTY_RUN);
        context.setIsEmptyRun(StringUtils.isBlank(isEmptyRun) ? Boolean.FALSE : Boolean.valueOf(isEmptyRun));
        context.setMedJobTypeEnum(MedJobTypeEnum.MED_STRATEGY_RESOLVED_JOB);
        log.debug("med strategy resolved job执行开始,JobContext:{}", JsonUtil.writeValueAsString(context));
        // 执行任务
        medStrategyResolvedService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}