package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.impl.ShuheOutCollectionService;
import cn.caijiajia.aresjob.job.impl.TenantOutCollectionService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/11/11 15:10
 */
@JobInfo(jobName = "tenantOutCollectionJob")
@Slf4j
public class TenantOutCollectionJob extends JobExecutor {

    @Autowired
    private TenantOutCollectionService tenantOutCollectionService;
    @Autowired
    private ShuheOutCollectionService shuheOutCollectionService;

    private static final String SHUHE = "shuhe";

    @Override
    public JobResult execute( String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("tenantOutCollectionJob success");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        /*externalData = "{\"tenantCode\":\"zxxj\"}";*/
        log.info("tenantOutCollectionJob divide start tenantCode：{}", externalData);
        CollectionContext jobContext = new CollectionContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSON.parseObject(externalData);
        jobContext.setTenantCode(jsonObject.getString("tenantCode"));
        if(SHUHE.equals(jsonObject.getString("tenantCode"))){
            jobContext.setCollectionJobEnum(CollectionJobEnum.OUT_COLLECTION_JOB);
            shuheOutCollectionService.runJob(jobContext);
        }else {
            jobContext.setCollectionJobEnum(CollectionJobEnum.TENANT_OUT_COLLECTION_JOB);
            tenantOutCollectionService.runJob(jobContext);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }


}
