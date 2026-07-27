package cn.caijiajia.collectionmeasure.application.job.measure.impl;

import cn.caijiajia.collectionmeasure.application.job.AbstractJobHandler;
import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import cn.caijiajia.collectionmeasure.application.service.measure.MeasureCalculateService;
import cn.caijiajia.collectionmeasure.application.service.measure.MeasureTaskService;
import cn.caijiajia.collectionmeasure.application.service.measure.context.MeasureCalculateInput;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureCalculateOutput;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlan;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 方案实跑任务执行
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MeasureTaskRunService extends AbstractJobHandler<JobContext> {
    @Resource
    private MeasurePlanTaskDAO measurePlanTaskDAO;
    @Resource
    private MeasureTaskService measureTaskService;

    @Override
    protected void prepareContext(JobContext context) {
        context.setJobType(JobType.PLAN_PROCESS_TASK_RUN);
        context.setRedisLockKey(RedisLockKey.PLAN_PROCESS_TASK_RUN);
        super.prepareBatchNo(context);
    }

    @Override
    protected boolean isExecute(JobContext context) {
        // 依赖Job是否完成
        boolean isJobDone = this.isJobDone(context.getBatchNo(), JobType.PLAN_PROCESS_TASK_INIT.getCode());
        if (!isJobDone) {
            return false;
        }
        return super.isExecuteSharding(context);
    }

    @Override
    protected void dealData(JobContext context) {
        List<Long> idList = measurePlanTaskDAO.selectIdByStatus(MeasureTaskStatus.INIT.getCode());
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        List<Long> currentIdList = idList.stream()
                .filter(id -> id % shardingTotal == shardingItem)
                .collect(Collectors.toList());
        log.info("idList:{},shardingTotal:{},shardingItem:{},currentIdList:{}", idList, shardingTotal, shardingItem, currentIdList);
        currentIdList.forEach(id -> {
            super.throwExceptionWhenInterrupt(context);
            MeasurePlanTask measurePlanTask = measurePlanTaskDAO.selectByPrimaryKey(id);
            measureTaskService.taskRun(measurePlanTask, measurePlanTask.getMeasureDate());
        });
        context.setSuccessDataNum(currentIdList.size());
    }

    @Override
    protected void postExecute(JobContext context) {
        super.postExecuteSharding(context);
    }

}
