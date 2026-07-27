package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.bo.PredictCallStrategyContext;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.jobtask.impl.PredictCallStrategyJobTaskImpl;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 预测外呼策略job
 */

@Slf4j
@JobInfo
public class PredictCallStrategyJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private PredictCallStrategyJobTaskImpl predictCallStrategyJobTaskImpl;



    @Override
    public JobResult execute(String externalData) {
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = DataHubService.generateBatchNo(currentDate);
        try{
            //构建案件初始化上下文
            PredictCallStrategyContext predictCallStrategyContext = PredictCallStrategyContext.builder()
                    .batchNo(batchNo)
                    .strategyCode("")
                    .currentDate(currentDate)
                    .batchTotal(new AtomicLong(0))
                    .totalSuccess(new AtomicLong(0))
                    .pageSize(configs.getPredictCallStrategyExecuteConfigBo().getCaseNum())
                    .build();
            // 执行任务
            predictCallStrategyJobTaskImpl.run(predictCallStrategyContext);
        }catch (Exception e){
            log.error("predictCallCaseInitJob execute error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
