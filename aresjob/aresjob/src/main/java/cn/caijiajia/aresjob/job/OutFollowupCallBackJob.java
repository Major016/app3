package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.impl.OutFollowupCallBackService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "outFollowupCallBackJob")
@Slf4j
public class OutFollowupCallBackJob extends JobExecutor {


    @Autowired
    private OutFollowupCallBackService outFollowupCallBackService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        outFollowupCallBackService.execute(shardingContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
