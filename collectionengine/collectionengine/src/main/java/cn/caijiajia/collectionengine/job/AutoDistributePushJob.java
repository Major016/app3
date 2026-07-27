package cn.caijiajia.collectionengine.job;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.AutoDistributePushContext;
import cn.caijiajia.collectionengine.bo.RecommendJobConfigBo;
import cn.caijiajia.collectionengine.common.constant.CaseStatusEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.PlcRecommendRuleFlag;
import cn.caijiajia.collectionengine.domain.ares.PlcRecommendRuleFlagExample;
import cn.caijiajia.collectionengine.domain.ares.PlcRuleCode;
import cn.caijiajia.collectionengine.domain.ares.PlcRuleCodeExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfoExample;
import cn.caijiajia.collectionengine.enums.AllocatedStatus;
import cn.caijiajia.collectionengine.enums.AutoDistributePushStatusEnum;
import cn.caijiajia.collectionengine.enums.CommonState;
import cn.caijiajia.collectionengine.mapper.ares.PlcRecommendCaseMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcRecommendRuleFlagMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcRuleCodeMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.executor.AutoDistributePushExecutor;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/19
 */
@Slf4j
@JobInfo(jobName = "autoDistributePushJob")
public class AutoDistributePushJob extends JobExecutor {
    @Autowired
    private Configs configs;
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private PlcRuleCodeMapper plcRuleCodeMapper;
    @Resource
    private PlcRecommendCaseMapper plcRecommendCaseMapper;
    @Resource
    private PlcRecommendRuleFlagMapper plcRecommendRuleFlagMapper;
    @Autowired
    private BatchExecutorService batchExecutorService;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private AutoDistributePushExecutor autoDistributePushExecutor;

    @Override
    public JobResult execute(String externalData) {
        //构建批次号
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = StringUtils.isBlank(externalData) ? DataHubService.generateBatchNo(currentDate) : externalData;

        RecommendJobConfigBo recommendJobConfigBo = configs.getRecommendJobConfigBo();
        LocalTime autoDistributeStartTime = LocalTime.parse(recommendJobConfigBo.getAutoDistributeStartTime());
        LocalTime autoDistributeEndTime = LocalTime.parse(recommendJobConfigBo.getAutoDistributeEndTime());
        LocalTime autoDistributeLastTime = LocalTime.parse(recommendJobConfigBo.getAutoDistributeLastTime());
        if ((LocalTime.now().isAfter(autoDistributeStartTime) && LocalTime.now().isBefore(autoDistributeEndTime)) || LocalTime.now().isAfter(autoDistributeLastTime)) {
            log.info("【AutoDistributePushJob】 开始处理 自动分案推送时间窗口 {}~{} 强制分配时间 {}", autoDistributeStartTime, autoDistributeEndTime, autoDistributeLastTime);
        } else {
            log.info("【AutoDistributePushJob】 未到达自动分案推送时间窗口 {}~{} 也未满足强制分配时间 {}", autoDistributeStartTime, autoDistributeEndTime, autoDistributeLastTime);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        //获取智能推荐规则码配置
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        if (CommonState.ENABLED.name().equals(recommendJobConfigBo.getManualRuleCodeFlag())) {
            plcRuleCodeExample.createCriteria()
                    .andRuleCodeIn(recommendJobConfigBo.getManualRuleCode());
            log.info("【AutoDistributePushJob】使用手动指定规则码处理 rule_code:{}", recommendJobConfigBo.getManualRuleCode());
        } else {
            plcRuleCodeExample.createCriteria()
                    .andCodeDistributeTypeEqualTo("SMART_RECOMMEND")
                    .andStatusEqualTo("ENABLED");
            log.info("【AutoDistributePushJob】根据规则码类型处理 ");
        }
        List<PlcRuleCode> plcRuleCodes = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
        if (CollectionUtils.isEmpty(plcRuleCodes)) {
            log.info("【AutoDistributePushJob】未配置实时推荐规则码 ");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        List<String> ruleCodeList = plcRuleCodes.stream()
                .filter(t -> {
                    PlcRecommendRuleFlagExample plcRecommendRuleFlagExample = new PlcRecommendRuleFlagExample();
                    plcRecommendRuleFlagExample.createCriteria()
                            .andBatchNoEqualTo(batchNo)
                            .andRuleCodeEqualTo(t.getRuleCode());
                    List<PlcRecommendRuleFlag> plcRecommendRuleFlags = plcRecommendRuleFlagMapper.selectByExample(plcRecommendRuleFlagExample);
                    return CollectionUtils.isEmpty(plcRecommendRuleFlags);
                })
                .map(t -> t.getRuleCode())
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            log.info("【AutoDistributePushJob】规则码均已处理 ");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        log.info("【AutoDistributePushJob】开始处理规则码：{}",ruleCodeList);

        if (LocalTime.now().isAfter(autoDistributeLastTime)) {
            log.info("【AutoDistributePushJob】 强制推送开始 ，强制分配时间 {}，ruleCodeList：{}", autoDistributeLastTime, ruleCodeList);
            autoDistributeLastPush(ruleCodeList, batchNo,currentDate);
        } else {
            log.info("【AutoDistributePushJob】 自动分案开始，自动分案推送时间窗口 {}~{},ruleCodeList:{}", autoDistributeStartTime, autoDistributeEndTime, ruleCodeList);
            autoDistributePush(ruleCodeList, batchNo,currentDate);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void autoDistributePush(List<String> ruleCodeList, String batchNo,Date currentDate) {
        CountDownLatch countDownLatch = new CountDownLatch(ruleCodeList.size());
        for (String ruleCode : ruleCodeList) {
            RecommendCaseInfoExample recommendCaseInfoProcessingExample = new RecommendCaseInfoExample();
            recommendCaseInfoProcessingExample.createCriteria()
                    .andCreatedAtGreaterThan(currentDate)
                    .andRuleCodeEqualTo(ruleCode)
                    .andCaseStatusEqualTo(CaseStatusEnum.PROCESSING.name());
            int recommendCaseInfoProcessingCount = recommendCaseInfoMapper.countByExample(recommendCaseInfoProcessingExample);
            if (recommendCaseInfoProcessingCount > 0) {
                countDownLatch.countDown();
                log.info("【AutoDistributePushJob】该规则码下有处理中案件{} ", ruleCode);
                continue;
            }
            RecommendCaseInfoExample recommendCaseInfoPendingExample = new RecommendCaseInfoExample();
            recommendCaseInfoPendingExample.createCriteria()
                    .andCreatedAtGreaterThan(currentDate)
                    .andRuleCodeEqualTo(ruleCode)
                    .andCaseStatusEqualTo(CaseStatusEnum.PENDING.name())
                    .andRecommendCountLeftGreaterThan(0L);
            int recommendCaseInfoPendingCount = recommendCaseInfoMapper.countByExample(recommendCaseInfoPendingExample);
            if (recommendCaseInfoPendingCount > 0) {
                countDownLatch.countDown();
                log.info("【AutoDistributePushJob】该规则码下待处理有推荐次数>0案件{} ", ruleCode);
                continue;
            }
            RecommendCaseInfoExample recommendCaseInfoPendingExample2 = new RecommendCaseInfoExample();
            recommendCaseInfoPendingExample2.createCriteria()
                    .andCreatedAtGreaterThan(currentDate)
                    .andRuleCodeEqualTo(ruleCode)
                    .andAllocatedStatusEqualTo(AllocatedStatus.TO_BE_DISTRIBUTED.name());
            int recommendCaseInfoPendingCount2 = recommendCaseInfoMapper.countByExample(recommendCaseInfoPendingExample2);
            if (recommendCaseInfoPendingCount2 < 1) {
                countDownLatch.countDown();
                log.info("【AutoDistributePushJob】该规则码无可自动推送案件 {} ", ruleCode);
                continue;
            }
            //满足条件开始推送
            AutoDistributePushContext autoDistributePushContext = AutoDistributePushContext.builder()
                    .batchNo(batchNo)
                    .pageSize(configs.getRecommendJobConfigBo().getAutoDistributeBatchNum())
                    .currentDate(currentDate)
                    .ruleCode(ruleCode)
                    .build();
            log.info("【AutoDistributePushJob】开始推送{} 下的案件 ", ruleCode);
            threadPoolTaskExecutor.execute(() -> {
                try {
                    //自动分案案件批量插入
                    batchExecutorService.execute(autoDistributePushExecutor, autoDistributePushContext);
                    //规则码标识插入
                    PlcRecommendRuleFlag plcRecommendRuleFlag = new PlcRecommendRuleFlag();
                    plcRecommendRuleFlag.setRuleCode(ruleCode);
                    plcRecommendRuleFlag.setBatchNo(batchNo);
                    plcRecommendRuleFlag.setStatus(AutoDistributePushStatusEnum.READY.name());
                    plcRecommendRuleFlagMapper.insertSelective(plcRecommendRuleFlag);
                    log.info("【AutoDistributePushJob】推送完成{} 下的案件 ", ruleCode);
                } catch (Exception e) {
                    log.error("【AutoDistributePushJob】rule_code{} 自动分案案件批量插入异常: {} ", ruleCode, e.getMessage());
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

        log.info("【AutoDistributePushJob】自动推送完成 ruleCodeList： {}  ", ruleCodeList);
    }

    private void autoDistributeLastPush(List<String> ruleCodeList, String batchNo,Date currentDate) {
        CountDownLatch countDownLatch = new CountDownLatch(ruleCodeList.size());
        for (String ruleCode : ruleCodeList) {
            RecommendCaseInfoExample recommendCaseInfoPendingExample2 = new RecommendCaseInfoExample();
            recommendCaseInfoPendingExample2.createCriteria()
                    .andCreatedAtGreaterThan(currentDate)
                    .andRuleCodeEqualTo(ruleCode)
                    .andAllocatedStatusEqualTo(AllocatedStatus.TO_BE_DISTRIBUTED.name());
            int recommendCaseInfoPendingCount2 = recommendCaseInfoMapper.countByExample(recommendCaseInfoPendingExample2);
            if (recommendCaseInfoPendingCount2 < 1) {
                countDownLatch.countDown();
                log.info("【AutoDistributePushJob】该规则码无可自动推送案件 {} ", ruleCode);
                continue;
            }
            //满足条件开始推送
            AutoDistributePushContext autoDistributePushContext = AutoDistributePushContext.builder()
                    .batchNo(batchNo)
                    .pageSize(configs.getRecommendJobConfigBo().getAutoDistributeBatchNum())
                    .currentDate(currentDate)
                    .ruleCode(ruleCode)
                    .build();
            log.info("【AutoDistributePushJob】开始强制推送{} 下的案件 ", ruleCode);
            threadPoolTaskExecutor.execute(() -> {
                try {
                    //强制分案案件批量插入
                    batchExecutorService.execute(autoDistributePushExecutor, autoDistributePushContext);
                    //规则码标识插入
                    PlcRecommendRuleFlag plcRecommendRuleFlag = new PlcRecommendRuleFlag();
                    plcRecommendRuleFlag.setRuleCode(ruleCode);
                    plcRecommendRuleFlag.setBatchNo(batchNo);
                    plcRecommendRuleFlag.setStatus(AutoDistributePushStatusEnum.READY.name());
                    plcRecommendRuleFlagMapper.insertSelective(plcRecommendRuleFlag);
                    log.info("【AutoDistributePushJob】强制推送完成{} 下的案件 ", ruleCode);
                } catch (Exception e) {
                    log.error("【AutoDistributePushJob】rule_code {}强制分案案件批量插入异常: {} ", ruleCode, e.getMessage());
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
        log.info("【AutoDistributePushJob】强制推送完成 ruleCodeList： {}  ", ruleCodeList);
    }

}
