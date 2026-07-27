package cn.caijiajia.collectionengine.service.jobtask.impl;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.PredictCallStrategyContext;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.service.*;
import cn.caijiajia.collectionengine.service.executor.PredictCallStrategyExecutor;
import cn.caijiajia.collectionengine.service.jobtask.JobTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.*;

@Service
@Slf4j
public class PredictCallStrategyJobTaskImpl implements JobTask<PredictCallStrategyContext>, ApplicationListener<ContextClosedEvent> {


    @Autowired
    private PredictCallStrategyExecutor predictCallStrategyExecutor;

    @Autowired
    private BatchJobStatusService batchJobStatusService;

    @Autowired
    private PlcBatchJobStatusService plcBatchJobStatusService;

    @Autowired
    private BatchExecutorService batchExecutorService;

    @Autowired
    private PredictCallService predictCallService;


    @Override
    public void run(PredictCallStrategyContext predictCallStrategyContext) {
        // 判断job是否可以执行
        if (!isExecute(predictCallStrategyContext)) {
            return;
        }
        // 加载策略元数据至缓存
        predictCallService.loadStrategyMetaData(predictCallStrategyContext.getStrategyCode());
        // 初始化预测外呼案件
        batchExecutorService.execute(predictCallStrategyExecutor, predictCallStrategyContext);
        // 后置处理更新job为done
        postExecute(predictCallStrategyContext);
    }


    @Override
    public boolean isExecute(PredictCallStrategyContext predictCallStrategyContext) {
        // 查询当日规则码更新job是否完成
        Date currentDate = predictCallStrategyContext.getCurrentDate();
        String batchNo = predictCallStrategyContext.getBatchNo();
        boolean done = plcBatchJobStatusService.isJobDone(currentDate, "UPDATE_RULE_CODE");
        if (!done) {
            log.info("更新规则码job未完成");
            return false;
        }
        // 查询该批次的预测外呼案件初始化job是否完成或正在运行中
        boolean jobCanStart = batchJobStatusService.jobCanStart(batchNo, getJobType().name());
        if (!jobCanStart) {
            log.info("批次:{},jobType:{}已执行完或正在执行中，不可重复执行", batchNo, getJobType().name());
            return false;
        }
        BatchJobManager.jobs.add(getJobType().name());
        // 可执行更新job状态为运行中
        batchJobStatusService.updateBatchJobStatus(batchNo, getJobType().name(), RUNNING, 0, 0, 0);
        return true;
    }


    @Override
    public void postExecute(PredictCallStrategyContext predictCallStrategyContext) {
        // 更新数据库job状态
        int batchTotal = predictCallStrategyContext.getBatchTotal().intValue();
        int successTotal = predictCallStrategyContext.getTotalSuccess().intValue();
        batchJobStatusService.updateBatchJobStatus(predictCallStrategyContext.getBatchNo(), getJobType().name(), DONE, batchTotal, successTotal, batchTotal - successTotal);
        BatchJobManager.jobs.remove(getJobType().name());
        // 清除策略缓存
        predictCallService.removeStrategyCache();

    }


    @Override
    public JobTypeEnum getJobType() {
        return JobTypeEnum.PREDICT_CALL_STRATEGY_JOB;
    }


    @Override
    public void onApplicationEvent(ContextClosedEvent contextClosedEvent) {
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        Optional<String> jobOptional = BatchJobManager.jobs.stream().filter(job -> job.equals(getJobType().name())).findAny();
        if (jobOptional.isPresent()) {
            batchJobStatusService.updateBatchJobStatus(currentDate, jobOptional.get(), RUNNING.name(), PAUSED.name());
        }
    }
}
