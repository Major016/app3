package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.impl.UpdateCaseInfoRuleCodeService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 更新规则码job
 */
@Slf4j
@JobInfo(jobName = "updateCaseInfoRuleCodeJob")
public class UpdateCaseInfoRuleCodeJob extends JobExecutor {


    @Autowired
    private UpdateCaseInfoRuleCodeService updateCaseInfoRuleCodeService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("UpdateCaseInfoRuleCodeJob...");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        CollectionContext collectionContext = new CollectionContext();
        collectionContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        collectionContext.setShardingTotal(shardingContext.getShardingTotal());
        collectionContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        collectionContext.setTenantCode(jsonObject.getString("tenantCode"));
        collectionContext.setCollectionJobEnum(CollectionJobEnum.UPDATE_RULE_CODE);
        updateCaseInfoRuleCodeService.runJob(collectionContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
