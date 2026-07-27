package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CaseDecisionResultContext;
import cn.caijiajia.aresjob.job.impl.CaseDecisionResultService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseDecisionResultJob
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 5:18 PM
 * @description: 分案策略结果导入job
 */
@JobInfo
public class TenantCaseDecisionResultJob extends JobExecutor {

    @Autowired
    private CaseDecisionResultService caseDecisionResultService;

    public void testJob() {
        ShardingContext shardingContext = ShardingContext.builder().build();
        shardingContext.setShardingItem(0);
        shardingContext.setShardingTotal(4);
        String externalData = "{\"tenantCode\":\"zxxj\"}";
        this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        CaseDecisionResultContext jobContext = new CaseDecisionResultContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        jobContext.setTenantCode(jsonObject.getString("tenantCode"));
        jobContext.setCollectionJobEnum(CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB);
        caseDecisionResultService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
