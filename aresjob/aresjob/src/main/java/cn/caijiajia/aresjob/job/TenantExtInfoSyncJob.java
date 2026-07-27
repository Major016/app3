package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.BatchUpdateUidContext;
import cn.caijiajia.aresjob.job.impl.TenantExtInfoSyncService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: TenantBatchUpdateUidJob
 *

 * @description: 扩展信息同步任务
 */
@JobInfo(jobName = "tenantExtInfoSyncJob")
@Slf4j
public class TenantExtInfoSyncJob extends JobExecutor {

    @Autowired
    private TenantExtInfoSyncService tenantExtInfoSyncService;
    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("TenantExtInfoSyncJob start");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        BatchUpdateUidContext jobContext = new BatchUpdateUidContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        jobContext.setTenantCode(jsonObject.getString("tenantCode"));
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        jobContext.setCollectionJobEnum(CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB);
        tenantExtInfoSyncService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
