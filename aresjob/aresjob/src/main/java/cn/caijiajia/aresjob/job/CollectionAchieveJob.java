package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.job.context.CollectionAchieveContext;
import cn.caijiajia.aresjob.job.context.DpOssContext;
import cn.caijiajia.aresjob.job.impl.CollectionAchieveService;
import cn.caijiajia.aresjob.job.impl.ViolationImportService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;


/**
计算催收达成
 */
@JobInfo(jobName = "collectionAchieveJob")
@Slf4j
public class CollectionAchieveJob extends JobExecutor {

    @Autowired
    private CollectionAchieveService collectionAchieveService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("collectionAchieveJob success");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        /*externalData = "{\"tenantCode\":\"zxxj\"}";*/
        log.info("violationImportJob divide start tenantCode：{}", externalData);
        CollectionAchieveContext jobContext = new CollectionAchieveContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        Optional<JSONObject> optional = Optional.ofNullable(JSONObject.parseObject(externalData));
        if(optional.isPresent()){
            JSONObject jsonObject = optional.get();
            jobContext.setStartTimeStr(jsonObject.getString(Constants.START_TIME));
            jobContext.setEndTimeStr(jsonObject.getString(Constants.END_TIME));
            jobContext.setBatchNo(jsonObject.getString(Constants.BATCH_NO));
        }
        collectionAchieveService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
