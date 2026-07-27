package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.job.context.DpOssContext;
import cn.caijiajia.aresjob.job.impl.ViolationImportService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 违章导入
 */
@JobInfo(jobName = "violationImportJob")
@Slf4j
public class ViolationImportJob extends JobExecutor {

    @Autowired
    private ViolationImportService violationImportService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("violationImportJob success");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        /*externalData = "{\"tenantCode\":\"zxxj\"}";*/
        log.info("violationImportJob divide start tenantCode：{}", externalData);
        DpOssContext jobContext = new DpOssContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        Optional.ofNullable(JSONObject.parseObject(externalData))
                .ifPresent(jsonObject -> jobContext.setBatchNo(jsonObject.getString(Constants.BATCH_NO)));
        violationImportService.runJob(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
