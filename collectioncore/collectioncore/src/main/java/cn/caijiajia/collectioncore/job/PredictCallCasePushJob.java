package cn.caijiajia.collectioncore.job;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectioncore.domain.bo.PredictCallPushCaseContext;
import cn.caijiajia.collectioncore.domain.bo.PredictCallPushCaseResultMsg;
import cn.caijiajia.collectioncore.producer.PredictCallProducer;
import cn.caijiajia.collectioncore.repository.PredictCallPushCaseInfoBoRepository;
import cn.caijiajia.collectioncore.service.executor.PredictCallCasePushExecutor;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.BatchJobStatusAddReq;
import cn.caijiajia.collectionengine.resp.BatchJobStatusResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import static cn.caijiajia.collectioncore.domain.constants.CollectioncoreConstants.PREDICT_CALL_CASE_PUSH_JOB;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.*;
import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.*;

@JobInfo
@Slf4j
public class PredictCallCasePushJob extends JobExecutor implements ApplicationListener<ContextClosedEvent> {


    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;

    @Autowired
    private BatchExecutorService batchExecutorService;

    @Autowired
    private PredictCallCasePushExecutor predictCallCasePushExecutor;

    @Autowired
    private PredictCallProducer predictCallProducer;

    @Autowired
    private PredictCallPushCaseInfoBoRepository predictCallPushCaseInfoBoRepository;


    @Override
    public JobResult execute(String externalData) {
        try {
            PredictCallPushCaseContext context = preExecute();
            // 判断job是否可执行
            if (context.isExecute()) {
                // 批量案件循环执行
                batchExecutorService.execute(predictCallCasePushExecutor, context);
                // 后置处理
                postExecute(context);
            }
        } catch (Exception e) {
            log.error("predictCallCasePushJob execute error,e:{}", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     * job执行前的前置逻辑
     *
     * @return
     */
    private PredictCallPushCaseContext preExecute() {
        PredictCallPushCaseContext context = PredictCallPushCaseContext
                .builder()
                .pushQueue(new ConcurrentLinkedQueue<>())
                .pushCaseIds(Lists.newArrayList())
                .isExecute(false)
                .build();
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String nowStr = DateUtils.convert2Str(currentDate, DateUtils.YMDHMS2);
        // 查询当天执行策略job是否完成
        BatchJobStatusResp strategyJob = collectionengineFeignClient.getBatchJobStatus(nowStr, JobTypeEnum.PREDICT_CALL_STRATEGY_JOB.name());
        if (strategyJob == null || !StringUtils.equals(strategyJob.getStatus(), DONE.name())) {
            return context;
        }
        // 判断案件推送job是否在运行中或已完成
        BatchJobStatusResp pushJob = collectionengineFeignClient.getBatchJobStatus(nowStr, PREDICT_CALL_CASE_PUSH_JOB);
        if (pushJob == null || (StringUtils.equalsAny(pushJob.getStatus(), RUNNING.name(), DONE.name()) && strategyJob.getBatchNo().equals(pushJob.getBatchNo()))) {
            return context;
        }
        BatchJobStatusAddReq req = BatchJobStatusAddReq.builder().jobType(PREDICT_CALL_CASE_PUSH_JOB).targetStatus(RUNNING.name()).build();
        // 判断案件推送job是否暂停
        if (StringUtils.equals(pushJob.getStatus(), PAUSED.name())) {
            // 更新job状态为running
            req.setBatchNo(pushJob.getBatchNo());
            context.setBatchNo(pushJob.getBatchNo());
            collectionengineFeignClient.updateBatchJobStatus(req);
        } else {
            // 插入一条job状态为running
            req.setBatchNo(strategyJob.getBatchNo());
            context.setBatchNo(strategyJob.getBatchNo());
            collectionengineFeignClient.saveBatchJobStatus(req);
        }
        context.setExecute(true);
        return context;
    }


    /**
     * job逻辑执行完的后置处理
     *
     * @param predictCallPushCaseContext
     */
    private void postExecute(PredictCallPushCaseContext predictCallPushCaseContext) {
        String batchNo = predictCallPushCaseContext.getBatchNo();
        Date maxPushTime = predictCallPushCaseInfoBoRepository.selectCurrentDateMaxPushTime(batchNo,WAIT_PUSH.name());
        // 如果当天时间小于最大推送时间，job状态改为paused，否则改为done
        BatchJobStatusAddReq req = BatchJobStatusAddReq.builder()
                .jobType(PREDICT_CALL_CASE_PUSH_JOB)
                .targetStatus(maxPushTime!=null&&new Date().before(maxPushTime) ? PAUSED.name() : DONE.name())
                .batchNo(batchNo)
                .build();
        collectionengineFeignClient.updateBatchJobStatus(req);
        // 发送推送成功消息
        PredictCallPushCaseResultMsg msg = PredictCallPushCaseResultMsg
                .builder()
                .batchNo(batchNo)
                .totalCase(predictCallPushCaseInfoBoRepository.countCase(batchNo))
                .totalPushSuccess(predictCallPushCaseInfoBoRepository.count(batchNo, PUSH_SUCCESS.name()))
                .totalPushFail(predictCallPushCaseInfoBoRepository.count(batchNo, PUSH_FAIL.name()))
                .status(PAUSED.name().equals(req.getTargetStatus()) ? PUSHING.name() : PUSH_SUCCESS.name())
                .build();
        predictCallProducer.sendPushCaseResultMsg(msg);
    }


    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        BatchJobStatusAddReq req = BatchJobStatusAddReq.builder()
                .jobType(PREDICT_CALL_CASE_PUSH_JOB)
                .currentDate(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()))
                .targetStatus(PAUSED.name())
                .sourceStatus(RUNNING.name())
                .build();
        collectionengineFeignClient.updateBatchJobStatus(req);
    }
}
