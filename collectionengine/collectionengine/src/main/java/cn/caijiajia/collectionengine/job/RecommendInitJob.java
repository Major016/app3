package cn.caijiajia.collectionengine.job;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.CommonDecisionContext;
import cn.caijiajia.collectionengine.bo.RecommendInitJobContext;
import cn.caijiajia.collectionengine.bo.RecommendJobConfigBo;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.PlcRuleCode;
import cn.caijiajia.collectionengine.domain.ares.PlcRuleCodeExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfoExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfoExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfoExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushM1S1RecommendScoreResultDfExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelDecisionResultDfExample;
import cn.caijiajia.collectionengine.enums.CommonState;
import cn.caijiajia.collectionengine.mapper.ares.PlcRuleCodeMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendScoreInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushM1S1RecommendScoreResultDfMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushM1S1RecommendScoreTableDfMapper;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.executor.RecommendInitExecutor;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import static cn.caijiajia.collectionengine.common.constant.JobTypeEnum.*;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/14
 */
@Slf4j
@JobInfo(jobName = "recommendInitJob")
public class RecommendInitJob extends JobExecutor {
    @Autowired
    private Configs configs;
    @Autowired
    private BatchJobStatusService batchJobStatusService;
    @Resource
    private AdsAppCollectPushM1S1RecommendScoreResultDfMapper adsAppCollectPushM1S1RecommendScoreResultDfMapper;
    @Resource
    private AdsAppCollectPushM1S1RecommendScoreTableDfMapper adsAppCollectPushM1S1RecommendScoreTableDfMapper;
    @Resource
    private PlcRuleCodeMapper plcRuleCodeMapper;
    @Autowired
    private BatchExecutorService batchExecutorService;
    @Autowired
    private RecommendInitExecutor recommendInitExecutor;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private RecommendScoreInfoMapper recommendScoreInfoMapper;

    @Override
    public JobResult execute(String externalData) {
        //externalData不为空时为批次号
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = StringUtils.isBlank(externalData) ? DataHubService.generateBatchNo(currentDate) : externalData;

        // 判断是否在处理中或已完成,处理中或已完成则直接返回
        if (!batchJobStatusService.jobCanStart(batchNo, RECOMMEND_INIT_JOB.name())) {
            log.info("【RECOMMEND_INIT_JOB】jobType:{} batchNo: {} job状态已完成 不可以运行", RECOMMEND_INIT_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 判断清理job是否完成
        if (!batchJobStatusService.isJobDone(batchNo, RECOMMEND_DAILY_CLEAR_JOB.name())) {
            log.info("【RECOMMEND_INIT_JOB】jobType:{}未完成", RECOMMEND_DAILY_CLEAR_JOB.name());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        try{
            deleteRecommendSource(currentDate);
        }catch (Exception e){
            log.error("【RECOMMEND_INIT_JOB】deleteRecommendSource异常{}",e.getMessage());
        }
        // 判断分案job是否完成
        if (!batchJobStatusService.isJobDone(batchNo, CASE_DECISION_JOB.name())) {
            log.info("【RECOMMEND_INIT_JOB】jobType:{}未分案完成", CASE_DECISION_JOB.name());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 判断datahub数据是否准备ok
        AdsAppCollectPushM1S1RecommendScoreResultDfExample adsAppCollectPushM1S1RecommendScoreResultDfExample = new AdsAppCollectPushM1S1RecommendScoreResultDfExample();
        adsAppCollectPushM1S1RecommendScoreResultDfExample.createCriteria()
                .andBatchNoEqualTo(batchNo).andBatchStatusEqualTo("1");
        int modelDecisionFlagCount = adsAppCollectPushM1S1RecommendScoreResultDfMapper.countByExample(adsAppCollectPushM1S1RecommendScoreResultDfExample);
        if (modelDecisionFlagCount < 1) {
            log.info("【RECOMMEND_INIT_JOB】jobType:{} batchNo: {} 不可以运行,datahub数据未产出", RECOMMEND_INIT_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        log.info("【RECOMMEND_INIT_JOB】 开始在执行jobType:{}", RECOMMEND_INIT_JOB.name());

        int batchSum = 0;
        // 更新job状态为running
        batchJobStatusService.updateBatchJobStatus(batchNo, RECOMMEND_INIT_JOB.name(), JobStatusEnum.RUNNING, batchSum, 0, 0);

        //获取智能推荐规则码配置
        RecommendJobConfigBo recommendJobConfigBo = configs.getRecommendJobConfigBo();
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        if (CommonState.ENABLED.name().equals(recommendJobConfigBo.getManualRuleCodeFlag())) {
            plcRuleCodeExample.createCriteria()
                    .andRuleCodeIn(recommendJobConfigBo.getManualRuleCode());
            log.info("【RECOMMEND_INIT_JOB】使用手动指定规则码处理 rule_code:{}", recommendJobConfigBo.getManualRuleCode());
        } else {
            plcRuleCodeExample.createCriteria()
                    .andCodeDistributeTypeEqualTo("SMART_RECOMMEND")
                    .andStatusEqualTo("ENABLED");
            log.info("【RECOMMEND_INIT_JOB】根据规则码类型处理 ");
        }
        List<PlcRuleCode> plcRuleCodes = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);

        if (CollectionUtils.isNotEmpty(plcRuleCodes)) {
            //by 规则码多线程执行
            CountDownLatch countDownLatch = new CountDownLatch(plcRuleCodes.size());
            for (PlcRuleCode plcRuleCode : plcRuleCodes) {
                String ruleCode = plcRuleCode.getRuleCode();
                //剩余推荐次数从规则码配置中取，为空则初始化为配置项
                Long recommendCountLeft = recommendJobConfigBo.getRecommendCountLeft();
                String codeDistributeParam = plcRuleCode.getCodeDistributeParam();
                JSONObject jsonObject = JSON.parseObject(codeDistributeParam);
                if (Objects.nonNull(jsonObject) && StringUtils.isNumeric(jsonObject.getString("recommendNum"))) {
                    recommendCountLeft = Long.valueOf(jsonObject.getString("recommendNum"));
                }
                log.info("【RECOMMEND_INIT_JOB】 处理 rule_code:{} recommendCountLeft:{} ", ruleCode, recommendCountLeft);
                //规则码下经办
                List<Long> collectorIds = plcRuleCodeMapper.selectCollectorIdByRuleCode(ruleCode, currentDate);
                //规则码案件量
                CollectionCaseInfoExample collectionCaseInfoExample = new CollectionCaseInfoExample();
                collectionCaseInfoExample.createCriteria()
                        .andRuleCodeEqualTo(ruleCode)
                        .andCreatedAtGreaterThan(currentDate);
                int countCase = collectionCaseInfoMapper.countByExample(collectionCaseInfoExample);
                if (CollectionUtils.isNotEmpty(collectorIds) && countCase > 0) {
                    //处理量累加
                    batchSum = batchSum + countCase;
                } else {
                    countDownLatch.countDown();
                    log.info("【RECOMMEND_INIT_JOB】 经办或者案件为空 rule_code:{} collectorIds:{} countCase:{} ", ruleCode, collectorIds, countCase);
                    continue;
                }

                RecommendInitJobContext recommendInitJobContext = RecommendInitJobContext.builder()
                        .batchNo(batchNo)
                        .pageSize(recommendJobConfigBo.getRecommendCaseBatchNum())
                        .currentDate(currentDate)
                        .ruleCode(ruleCode)
                        .recommendCountLeft(recommendCountLeft)
                        .collectorIdList(collectorIds)
                        .build();
                log.info("【RECOMMEND_INIT_JOB】 处理 rule_code:{} countCase:{} collectorIds:{}", ruleCode, countCase, collectorIds);
                threadPoolTaskExecutor.execute(() -> {
                    try {
                        batchExecutorService.execute(recommendInitExecutor, recommendInitJobContext);
                        log.info("【RECOMMEND_INIT_JOB】 处理完成 rule_code:{} countCase:{} ", ruleCode, countCase);
                    } catch (Exception e) {
                        log.error("【RECOMMEND_INIT_JOB】rule_code 初始化数据源异常: {} ", ruleCode, e.getMessage());
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            //等待所有规则码处理完成
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                log.error(e.getMessage());
            }

        }
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCreatedAtGreaterThan(currentDate);
        int successCount = recommendCaseInfoMapper.countByExample(recommendCaseInfoExample);
        // 将job状态改为完成
        batchJobStatusService.updateBatchJobStatus(batchNo, RECOMMEND_INIT_JOB.name(), JobStatusEnum.DONE, batchSum, successCount, batchSum - successCount);
        log.info("【RECOMMEND_INIT_JOB】 执行完成 jobType:{} batchSum:{} count:{} ", RECOMMEND_INIT_JOB.name(), batchSum, successCount);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

     private void deleteRecommendSource(Date currentDate){
         RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
         recommendCaseInfoExample.createCriteria()
                 .andCreatedAtLessThan(currentDate);
         int countRecommendCaseInfoNeedClear = recommendCaseInfoMapper.countByExample(recommendCaseInfoExample);
         if(countRecommendCaseInfoNeedClear>0){
             log.info("【RECOMMEND_INIT_JOB】删除recommend_case_info开始 时间:{} 数量：{}",currentDate,countRecommendCaseInfoNeedClear);
             try {
                 recommendCaseInfoMapper.deleteByExample(recommendCaseInfoExample);
             }catch (Exception e){
                 log.error("【RECOMMEND_INIT_JOB】删除recommend_case_info: {} ",  e.getMessage());
             }
             log.info("【RECOMMEND_INIT_JOB】删除recommend_case_info结束");
         }

         RecommendScoreInfoExample recommendScoreInfoExample = new RecommendScoreInfoExample();
         recommendScoreInfoExample.createCriteria()
                 .andCreatedAtLessThan(currentDate);
         int countRecommendScoreInfoNeedClear = recommendScoreInfoMapper.countByExample(recommendScoreInfoExample);
         if(countRecommendScoreInfoNeedClear>0){
             log.info("【RECOMMEND_INIT_JOB】删除recommend_score_info开始时间:{} 数量：{}",currentDate,countRecommendScoreInfoNeedClear);
             try{
                 recommendScoreInfoMapper.deleteByExample(recommendScoreInfoExample);
             }catch (Exception e){
                 log.error("【RECOMMEND_INIT_JOB】删除recommend_score_info异常: {} ", e.getMessage());
             }

             log.info("【RECOMMEND_INIT_JOB】删除recommend_score_info结束");
         }
     }

}

