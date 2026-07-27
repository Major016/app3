package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.context.AutoOutJobContext;
import cn.caijiajia.aresjob.job.impl.TenantAutoOutCaseService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.caijiajia.aresjob.enums.CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseDecisionResultJob
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 5:18 PM
 * @description: 分案策略结果导入job
 */
@JobInfo(jobName = "tenantAutoOutCaseJob")
@Slf4j
//@RestController
public class TenantAutoOutCaseJob extends JobExecutor {

    @Autowired
    private TenantAutoOutCaseService tenantAutoOutCaseService;

    //@PostMapping("testJob2")
    public void testJob2() {
        ShardingContext shardingContext = ShardingContext.builder().build();
        shardingContext.setShardingItem(0);
        shardingContext.setShardingTotal(2);
        String externalData = "{\"tenantCode\":\"zxxj\"}";
        this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        AutoOutJobContext jobContext = new AutoOutJobContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        jobContext.setTenantCode(jsonObject.getString("tenantCode"));
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        jobContext.setCollectionJobEnum(TENANT_AUTO_OUT_CASE_JOB);
        tenantAutoOutCaseService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
