package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.service.FaceRecognizeCompensateService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 人脸识别记录补偿Job
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class FaceRecognizeCompensateJob extends JobExecutor {
    @Resource
    private FaceRecognizeCompensateService faceRecognizeCompensateService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        JobContext context = new JobContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        // 执行
        faceRecognizeCompensateService.compensateData(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}