package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.AiCaseTurnRecordService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "aiCaseTurnRecordJob")
@Slf4j
public class AiCaseTurnRecordJob extends JobExecutor {

    @Autowired
    private AiCaseTurnRecordService aiCaseTurnRecordService;


    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        CollectionContext jobContext = new CollectionContext();
        jobContext.setTenantCode("shuhe");
        jobContext.setCollectionJobEnum(CollectionJobEnum.AI_CASE_TURN_RECORD);
        jobContext.setBatchNo(BatchNoUtil.getSimpleBatchNo());
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        log.info("aiCaseTurnRecordJob开始执行 jobContext：{}", jobContext);
        aiCaseTurnRecordService.runJob(jobContext);
        log.info("aiCaseTurnRecordJob结束执行");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
