package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.impl.TenantCaseAuthService;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

/**
 * 水平越权
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class TenantCaseAuthJob extends JobExecutor {
    @Autowired
    private TenantCaseAuthService tenantCaseAuthService;
    /**
     * TOB依赖Job
     */
    private final static List<String> TOB_DEPENDENCE_JOB_LIST = Collections.singletonList(CollectionJobEnum.TENANT_UPDATE_RULE_CODE_JOB.toString());
    /**
     * 数禾老链路依赖Job
     */
    private final static List<String> SHUHE_DEPENDENCE_JOB_LIST = Collections.singletonList(CollectionJobEnum.UPDATE_RULE_CODE.toString());

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        CollectionContext context = new CollectionContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        String tenantCode = jsonObject.getString("tenantCode");
        context.setTenantCode(tenantCode);
        // 兼容数禾链路
        if (Tenant.SHUHE.getCode().equals(tenantCode)) {
            context.setCollectionJobEnum(CollectionJobEnum.CASE_AUTH_JOB);
            context.setDependenceCollectionJobs(SHUHE_DEPENDENCE_JOB_LIST);
        } else {
            context.setCollectionJobEnum(CollectionJobEnum.TENANT_CASE_AUTH_JOB);
            context.setDependenceCollectionJobs(TOB_DEPENDENCE_JOB_LIST);
        }
        tenantCaseAuthService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
