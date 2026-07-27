package cn.caijiajia.collectionmeasure.job.fees;

import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.fees.CheckInfoImportService;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * @author wangdayong
 */
@JobInfo
@RestController
public class CheckInfoImportJob extends JobExecutor{

    @Resource
    private CheckInfoImportService checkInfoImportService;

    @Override
    @GetMapping("/execute")
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        DpOssContext context = new DpOssContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        JSONObject jsonObject = JSONObject.parseObject(externalData);
        if (jsonObject != null) {
            context.setTemporaryField(jsonObject.getString(Constants.BIZ_SCENE));
            context.setBatchNo(jsonObject.getString(Constants.BATCH_NO));
        }
        checkInfoImportService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
