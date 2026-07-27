package cn.caijiajia.themis.application.utils;

import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.themis.application.job.context.BatchGenerationContext;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.job.context.JobContext;
import cn.caijiajia.themis.domain.constant.Constants;
import com.alibaba.fastjson.JSONObject;

import java.util.Optional;

/**
 * JobUtil
 *
 * @author shijianpeng
 */
public class JobUtil {
    /**
     * 组装JobContext
     *
     * @param shardingContext 上下文
     * @param externalData    外部参数
     * @return JobContext
     */
    public static JobContext assembleJobContext(ShardingContext shardingContext, String externalData) {
        JobContext context = new JobContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        Optional.ofNullable(JSONObject.parseObject(externalData))
                .ifPresent(jsonObject -> context.setBatchNo(jsonObject.getString(Constants.BATCH_NO)));
        return context;
    }


    /**
     * 组装DpOssContext
     *
     * @param shardingContext 上下文
     * @param externalData    外部参数
     * @return DpOssContext
     */
    public static DpOssContext assembleDpOssContext(ShardingContext shardingContext, String externalData) {
        DpOssContext context = new DpOssContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        Optional.ofNullable(JSONObject.parseObject(externalData))
                .ifPresent(jsonObject -> context.setBatchNo(jsonObject.getString(Constants.BATCH_NO)));
        return context;
    }

    /**
     * 组装ShardingContext-单分片
     *
     * @return ShardingContext 上下文
     */
    public static ShardingContext assembleSingleSharding(){
        return ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
    }

    /**
     * 组装BatchGenerationContext
     * @param shardingContext 上下文
     * @param externalData    外部参数
     * @return BatchGenerationContext
     */
    public static BatchGenerationContext assembleBatchGenerationContext(ShardingContext shardingContext, String externalData) {
        BatchGenerationContext context = new BatchGenerationContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        Optional<JSONObject> jsonObject1 = Optional.ofNullable(JSONObject.parseObject(externalData));
        jsonObject1.ifPresent(jsonObject -> context.setBatchNo(jsonObject.getString(Constants.BATCH_NO)));
        jsonObject1.ifPresent(jsonObject -> context.setHistoryFlag(jsonObject.getBoolean(Constants.HISTORY_FLAG)));
        jsonObject1.ifPresent(jsonObject -> context.setBatchCustomInfo(jsonObject.getObject(Constants.BATCH_CUSTOM_INFO, BatchGenerationContext.BatchCustomInfo.class)));
        return context;
    }

    /**
     * 组装BatchGenerationContext
     * @param shardingContext 上下文
     * @param externalData    外部参数
     * @return BatchGenerationContext
     */
    public static BatchGenerationContext newAssembleBatchGenerationContext(ShardingContext shardingContext, String externalData) {
        BatchGenerationContext context = new BatchGenerationContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        Optional<JSONObject> jsonObject1 = Optional.ofNullable(JSONObject.parseObject(externalData));
        jsonObject1.ifPresent(jsonObject -> context.setBatchNo(jsonObject.getString(Constants.BATCH_NO)));
        return context;
    }
}
