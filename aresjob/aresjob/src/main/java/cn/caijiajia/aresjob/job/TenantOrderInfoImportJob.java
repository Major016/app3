package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.impl.TenantCaseInfoImportJobService;
import cn.caijiajia.aresjob.job.impl.TenantOrderInfoImportJobService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "tenantOrderInfoImportJob")
@Slf4j
public class TenantOrderInfoImportJob extends JobExecutor {

    @Autowired
    private TenantOrderInfoImportJobService tenantOrderInfoImportJobService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("tenantCaseInfoImportJob success");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        CollectionContext jobContext = new CollectionContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        jobContext.setTenantCode(jsonObject.getString("tenantCode"));
        jobContext.setCollectionJobEnum(CollectionJobEnum.TENANT_LONE_INFO_JOB);//订单信息导入job
        tenantOrderInfoImportJobService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
