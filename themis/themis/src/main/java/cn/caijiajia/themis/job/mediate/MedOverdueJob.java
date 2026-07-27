package cn.caijiajia.themis.job.mediate;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.impl.MedOverdueService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 调解案件过期
 */
@JobInfo
@Slf4j
public class MedOverdueJob extends JobExecutor {

    @Autowired
    private MedOverdueService medOverdueService;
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
        String channel = jsonObject.getString(Constants.CHANNEL);
        context.setChannel(channel);
        // 是否空跑策略
        String isEmptyRun = jsonObject.getString(Constants.IS_EMPTY_RUN);
        context.setIsEmptyRun(StringUtils.isBlank(isEmptyRun) ? Boolean.FALSE : Boolean.valueOf(isEmptyRun));
        context.setMedJobTypeEnum(MedJobTypeEnum.MED_OVERDUE_JOB);
        //依赖job
        log.info("调解案件过期job执行开始,JobContext:{}",JSON.toJSONString(context));
        // 执行任务
        medOverdueService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
