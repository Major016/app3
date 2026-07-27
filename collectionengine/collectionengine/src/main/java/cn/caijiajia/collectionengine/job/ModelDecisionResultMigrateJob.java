package cn.caijiajia.collectionengine.job;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.MtModelDecisionResultExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelDecisionDfExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelDecisionResultDfExample;
import cn.caijiajia.collectionengine.mapper.ares.MtModelDecisionResultMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushModelDecisionDfMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushModelDecisionResultDfMapper;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.MtBatchJobStatusService;
import cn.caijiajia.collectionengine.service.executor.ModelDecisionResultMigrateExecutor;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static cn.caijiajia.collectionengine.common.constant.JobTypeEnum.MODEL_DECISION_RESULT_JOB;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/11/24
 */
@Slf4j
@JobInfo(jobName = "modelDecisionResultJob")
public class ModelDecisionResultMigrateJob extends JobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private BatchJobStatusService batchJobStatusService;

    @Autowired
    private BatchExecutorService batchExecutorService;

    @Autowired
    private MtBatchJobStatusService mtBatchJobStatusService;

    @Autowired
    private ModelDecisionResultMigrateExecutor modelDecisionResultMigrateExecutor;

    @Resource
    private AdsAppCollectPushModelDecisionDfMapper adsAppCollectPushModelDecisionDfMapper;

    @Resource
    private AdsAppCollectPushModelDecisionResultDfMapper adsAppCollectPushModelDecisionResultDfMapper;

    @Resource
    private MtModelDecisionResultMapper mtModelDecisionResultMapper;

    @Override
    public JobResult execute(String externalData) {
        //externalData不为空时为批次号
        Date currentDate=Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo= StringUtils.isBlank(externalData)? DataHubService.generateBatchNo(currentDate):externalData;

        // 判断是否在处理中或已完成,处理中或已完成则直接返回
        if (!batchJobStatusService.jobCanStart(batchNo, MODEL_DECISION_RESULT_JOB.name())) {
            log.info("【MODEL_DECISION_RESULT_JOB】jobType:{} batchNo: {} job状态已完成 不可以运行", MODEL_DECISION_RESULT_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 判断datahub数据是否准备ok
        AdsAppCollectPushModelDecisionResultDfExample adsAppCollectPushModelDecisionResultDfExample = new AdsAppCollectPushModelDecisionResultDfExample();
        adsAppCollectPushModelDecisionResultDfExample.createCriteria()
                .andBatchNoEqualTo(batchNo).andBatchStatusEqualTo("1");
        int modelDecisionFlagCount = adsAppCollectPushModelDecisionResultDfMapper.countByExample(adsAppCollectPushModelDecisionResultDfExample);
        if (modelDecisionFlagCount < 1) {
            log.info("【MODEL_DECISION_RESULT_JOB】jobType:{} batchNo: {} 不可以运行,datahub数据未产出", MODEL_DECISION_RESULT_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        AdsAppCollectPushModelDecisionDfExample adsAppCollectPushModelDecisionDfExample = new AdsAppCollectPushModelDecisionDfExample();
        adsAppCollectPushModelDecisionDfExample.createCriteria()
                .andBatchNoEqualTo(batchNo);

        int batchSum = adsAppCollectPushModelDecisionDfMapper.countByExample(adsAppCollectPushModelDecisionDfExample);
        //构建上下文信息
        MigrateDateContext migrateDateContext = MigrateDateContext.builder()
                .batchNo(batchNo)
                .pageSize(configs.getCaseMigrateConfigBo().getCaseNum())
                .build();

        log.info("【MODEL_DECISION_RESULT_JOB】 开始在执行jobType:{} migrateDateContext:{}", MODEL_DECISION_RESULT_JOB.name(), migrateDateContext);

        // 更新job状态为running
        batchJobStatusService.updateBatchJobStatus(batchNo, MODEL_DECISION_RESULT_JOB.name(), JobStatusEnum.RUNNING, batchSum, 0, 0);

        // 批量执行
        try {
            batchExecutorService.execute(modelDecisionResultMigrateExecutor, migrateDateContext);
        } catch (Exception e) {
            log.error("MODEL_DECISION_RESULT_JOB执行异常,{}", e);
            batchJobStatusService.updateBatchJobStatus(batchNo, MODEL_DECISION_RESULT_JOB.name(), JobStatusEnum.PAUSED);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        //执行完的后置操作
        MtModelDecisionResultExample mtModelDecisionResultExample = new MtModelDecisionResultExample();
        mtModelDecisionResultExample.createCriteria().andBatchNoEqualTo(batchNo);
        int successCount = mtModelDecisionResultMapper.countByExample(mtModelDecisionResultExample);
        // 将job状态改为完成
        batchJobStatusService.updateBatchJobStatus(batchNo, MODEL_DECISION_RESULT_JOB.name(), JobStatusEnum.DONE, batchSum, successCount, batchSum - successCount);
        // 中间表插入完成标识
        mtBatchJobStatusService.insertMtBatchJobDone(batchNo, MODEL_DECISION_RESULT_JOB.name());
        log.info("【MODEL_DECISION_RESULT_JOB】 执行完成 jobType:{} batchSum:{} count:{} ", MODEL_DECISION_RESULT_JOB.name(), batchSum, successCount);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
