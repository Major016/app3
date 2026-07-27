package cn.caijiajia.collectionchannel.job;


import cn.caijiajia.collectionchannel.application.service.followup.FollowUpJobContext;
import cn.caijiajia.collectionchannel.application.service.followup.FollowupPushService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * The type Tenant followup push job.
 */
@JobInfo(jobName = "tenantFollowupPushJob")
@Slf4j
public class TenantFollowupPushJob extends JobExecutor {

    @Autowired
    private FollowupPushService followupPushService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("FollowupPushJob success");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        FollowUpJobContext jobContext = new FollowUpJobContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        jobContext.setTenantCode(jsonObject.getString("tenantCode"));
        if(jsonObject.get("executeData") != null){
            jobContext.setExecuteDate(jsonObject.getDate("executeData"));
        }else{
            jobContext.setExecuteDate(new Date());
        }
        followupPushService.runJob(jobContext);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
