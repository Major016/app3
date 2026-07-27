package cn.caijiajia.collectionengine.service.jobtask.impl;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.BaseTest;
import cn.caijiajia.collectionengine.bo.PredictCallStrategyContext;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.mapper.collectionengine.BatchJobStatusMapper;
import cn.caijiajia.collectionengine.service.BatchJobManager;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.PlcBatchJobStatusService;
import cn.caijiajia.collectionengine.service.PredictCallService;
import cn.caijiajia.collectionengine.service.executor.PredictCallStrategyExecutor;
import cn.caijiajia.collectionengine.util.DateUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class PredictCallStrategyJobTaskImplTest extends BaseTest {

    @InjectMocks
    private PredictCallStrategyJobTaskImpl predictCallStrategyJobTask;


    private PredictCallStrategyContext predictCallStrategyContext;

    @Mock
    private PlcBatchJobStatusService plcBatchJobStatusService;

    @Mock
    private BatchJobStatusService batchJobStatusService;


    @Mock
    private PredictCallService predictCallService;

    @Mock
    private BatchExecutorService batchExecutorService;

    @Mock
    private PredictCallStrategyExecutor predictCallStrategyExecutor;



    @Before
    public void buildPredictCallStrategyContext(){
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        this.predictCallStrategyContext= PredictCallStrategyContext.builder()
                .strategyCode("")
                .currentDate(currentDate)
                .batchTotal(new AtomicLong(0))
                .totalSuccess(new AtomicLong(0))
                .pageSize(1000)
                .batchNo(DateUtils.convert2Str(new Date(),DateUtils.YMD)+"001")
                .build();
    }


    @Test
    public void testCanRun() {
        testCanExecute();
        doNothing().when(predictCallService).loadStrategyMetaData(anyString());
        predictCallStrategyJobTask.run(predictCallStrategyContext);
    }

    @Test
    public void testCanNotRun() {
        testCanNotExecuteAndUpdateRuleCodeJobNotDone();
    }

    @Test
    public void testCanExecute() {
        when(plcBatchJobStatusService.isJobDone(any(Date.class),any())).thenReturn(true);
        when(batchJobStatusService.jobCanStart(any(),any())).thenReturn(true);
        doNothing().when(batchJobStatusService).updateBatchJobStatus(any(),any(),any(),anyInt(),anyInt(),anyInt());
        boolean execute = predictCallStrategyJobTask.isExecute(predictCallStrategyContext);
        Assert.assertEquals(true,execute);
    }

    @Test
    public void testCanNotExecuteAndUpdateRuleCodeJobNotDone() {
        when(plcBatchJobStatusService.isJobDone(any(Date.class),any())).thenReturn(false);
        boolean execute = predictCallStrategyJobTask.isExecute(predictCallStrategyContext);
        Assert.assertEquals(false,execute);
    }

    @Test
    public void testCanNotExecuteAndStrategyJobNotDone() {
        when(plcBatchJobStatusService.isJobDone(any(Date.class),any())).thenReturn(true);
        when(batchJobStatusService.jobCanStart(any(),any())).thenReturn(false);
        boolean execute = predictCallStrategyJobTask.isExecute(predictCallStrategyContext);
        Assert.assertEquals(false,execute);
    }

    @Test
    public void testPostExecuteJobPaused() {
        BatchJobManager.jobs.add(predictCallStrategyJobTask.getJobType().name());
        predictCallStrategyContext.getBatchTotal().incrementAndGet();
        doNothing().when(batchJobStatusService).updateBatchJobStatus(any(),any(),any(),anyInt(),anyInt(),anyInt());
        predictCallStrategyJobTask.postExecute(predictCallStrategyContext);
//        verify(batchJobStatusService,times(1)).updateBatchJobStatus(any(),any(),eq(PAUSED),anyInt(),anyInt(),anyInt());

    }

    @Test
    public void testPostExecuteJobDone() {
        BatchJobManager.jobs.add(predictCallStrategyJobTask.getJobType().name());
        predictCallStrategyContext.getBatchTotal().incrementAndGet();
        predictCallStrategyContext.getTotalSuccess().incrementAndGet();
        doNothing().when(batchJobStatusService).updateBatchJobStatus(any(),any(),any(),anyInt(),anyInt(),anyInt());
        predictCallStrategyJobTask.postExecute(predictCallStrategyContext);
//        verify(batchJobStatusService,times(1)).updateBatchJobStatus(any(),any(),eq(DONE),anyInt(),anyInt(),anyInt());
    }

    @Test
    public void testGetJobType() {
        JobTypeEnum jobType = predictCallStrategyJobTask.getJobType();
        Assert.assertEquals(JobTypeEnum.PREDICT_CALL_STRATEGY_JOB.name(),jobType.name());
    }

    @Test
    public void testOnApplicationEventPausedJob() {
        BatchJobManager.jobs.add(predictCallStrategyJobTask.getJobType().name());
        doNothing().when(batchJobStatusService).updateBatchJobStatus(any(),any(),eq(RUNNING.name()),eq(PAUSED.name()));
        predictCallStrategyJobTask.onApplicationEvent(null);
        verify(batchJobStatusService,times(1)).updateBatchJobStatus(any(),any(),eq(RUNNING.name()), eq(PAUSED.name()));
    }

    @Test
    public void testOnApplicationEventNotPausedJob() {
        predictCallStrategyJobTask.onApplicationEvent(null);
    }
}