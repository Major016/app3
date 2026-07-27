package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.service.CaseNeedSendSmsGenerateService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 短信文件生成
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class CaseNeedSendSmsGenerateJob extends JobExecutor {
    @Resource
    private CaseNeedSendSmsGenerateService caseNeedSendSmsGenerateService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        JobContext context = new JobContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        context.setBatchNo(BatchNoUtil.getBatchNo());
        caseNeedSendSmsGenerateService.tryGenerateCaseSmsFile(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
