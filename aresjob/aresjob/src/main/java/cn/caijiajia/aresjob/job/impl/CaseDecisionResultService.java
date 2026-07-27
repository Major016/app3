package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfExtMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CaseDecisionStatusEnum;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CaseDecisionResultContext;
import cn.caijiajia.aresjob.service.PlcResultInfoService;
import cn.caijiajia.aresjob.service.RuleCodeChangeService;
import cn.caijiajia.aresjob.service.RunCaseDecisionService;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CountDownLatch;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseDecisionResultJob
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 5:18 PM
 * @description: 分案策略结果导入job
 */
@Service(value = "CASE_DECISION_RESULT_JOB")
@Slf4j
public class CaseDecisionResultService extends CollectionAbstractService<CaseDecisionResultContext, Long> {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    @Autowired
    private AdsAppCollectPushTobCustomerInfoDfExtMapper adsAppCollectPushTobCustomerInfoDfExtMapper;

    @Autowired
    private AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;

    @Autowired
    private PlcResultInfoService plcResultInfoService;

    @Autowired
    private RuleCodeChangeService ruleCodeChangeService;

    @Autowired
    private RunCaseDecisionService runCaseDecisionService;

    @Autowired
    private Configs configs;

    @Override
    public void runJob(CaseDecisionResultContext context) {

        //获取批次号
        String batchNo = this.getBatchNo(context);

        // job是否可以运行
        if (!this.isExecute(context)) {
            return;
        }
        // 加载数据
        List<Long> dataList = this.getData(batchNo, context);
        if (CollectionUtils.isEmpty(dataList)) {
            this.postExecute(context);
            return;
        }
        // 拆分数据
        List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(dataList, this.dataSplitQuantity());
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(list -> {
            AsyncProcessQueue.execute(() -> {
                try {
                    log.info("当前线程:{}", Thread.currentThread().getName());
                    this.dealData(context, list);
                } catch (Exception e) {
                    log.error("导入数据源异常{},具体id为：{}", e, list);
                } finally {
                    countDownLatch.countDown();
                }
            });
        });

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("线程同步异常,", e);
            Thread.currentThread().interrupt();
        }

        // job后置处理
        this.postExecute(context);

    }

    @Override
    public boolean isExecute(CaseDecisionResultContext context) {
        // 分布式lock
        String key = RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode();

        distributedLock.lock(key);
        try {
            // 判断前置依赖job是否完成
            PlcBatchJobStatusExample dependencyExample = new PlcBatchJobStatusExample();
            dependencyExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> mtCaseDecisionStatus = plcBatchJobStatusMapper.selectByExample(dependencyExample);
            if (CollectionUtils.isEmpty(mtCaseDecisionStatus)) {
                return false;
            }
            PlcBatchJobStatus plcBatchJobStatus = mtCaseDecisionStatus.get(0);
            if (!Objects.equals(plcBatchJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                return false;
            }
            // 判断当前主job是否为空,空则初始化主job
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
            if (CollectionUtils.isEmpty(parentStatusList)) {
                // 初始化主job
                this.initParentJob(context.getBatchNo(), CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name(), context.getTenantCode());
            } else {
                if (Objects.equals(parentStatusList.get(0).getStatus(), CollectionJobStatusEnum.DONE.name())) {
                    return false;
                }
            }
            // 判断当前子job是否正在运行中
            PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name())
                    .andShardingItemEqualTo(context.getShardingItem() + "")
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
            if (CollectionUtils.isEmpty(childList)) {
                // 初始化子job
                this.initChildJob(context.getBatchNo(), CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name(), context.getShardingItem(), context.getTenantCode());
            } else {
                return false;
            }
        } catch (Exception e) {
            throw e;
        } finally {
            // 分布式unlock
            distributedLock.unlock(key);
        }
        return true;
    }


    @Override
    public String getBatchNo(CaseDecisionResultContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;

    }

    @Override
    public List<Long> getData(String batchNo, CaseDecisionResultContext context) {
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList = adsAppCollectPushTobCustomerInfoDfExtMapper.queryAllId(context.getBatchNo(), context.getTenantCode());
        } else {
            idList = adsAppCollectPushTobCustomerInfoDfExtMapper.queryAllIdBySharding(context.getBatchNo(),
                    context.getTenantCode(),
                    context.getShardingTotal(),
                    context.getShardingItem());
        }
        return idList;
    }

    @Override
    public void dealData(CaseDecisionResultContext context, List<Long> list) {
        for (int i = 0; i < list.size(); i++) {
            AdsAppCollectPushTobCustomerInfoDf customerInfoDf = adsAppCollectPushTobCustomerInfoDfMapper.selectByPrimaryKey(list.get(i));
            boolean decisionSuccess = false;
            try {
                Map<String, Object> factsMap = null;
                try {
                    factsMap = runCaseDecisionService.runCaseDecisionPollFacts(context.getTenantCode(), customerInfoDf);
                    if (CollectionUtils.isEmpty(factsMap)) {
                        // 落库plc_case_result_info表
                        plcResultInfoService.persistentCEResult(customerInfoDf, factsMap, CaseDecisionStatusEnum.CASE_DECISION_FAIL);
                    } else {
                        // 落库plc_case_result_info表
                        plcResultInfoService.persistentCEResult(customerInfoDf, factsMap, CaseDecisionStatusEnum.CASE_DECISION_SUCC);
                        decisionSuccess = true;
                    }
                } catch (Exception e) {
                    // 落库plc_case_result_info表
                    plcResultInfoService.persistentCEResult(customerInfoDf, new HashMap<>(), CaseDecisionStatusEnum.CASE_DECISION_FAIL);
                }
            } catch (Exception e) {
                log.error("案件={}获取分案结果异常", customerInfoDf.getCaseNo(), e);
            }

            if (decisionSuccess) {
                context.getDecisionSuccessNum().incrementAndGet();
            } else {
                context.getDecisionFailedNum().incrementAndGet();
            }

            // 每循环500次,给gc一个checkPoint
            if (i % 500 == 0) {
                try {
                    Thread.sleep(0L);
                } catch (InterruptedException e) {
                    log.error("分案导入job线程睡眠异常", e);
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    log.error("线程中断异常", e);
                }
            }
        }

        if (context.getDecisionFailedNum().intValue() > 0) {
            log.error("获取分案策略结果job有异常案件，分片号={}，失败数量={}", context.getShardingItem(), context.getDecisionFailedNum().intValue());
        }

    }

    @Override
    public void postExecute(CaseDecisionResultContext context) {
        // 更新子job状态
        PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                .andJobTypeEqualTo(CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name())
                .andTenantCodeEqualTo(context.getTenantCode())
                .andShardingItemEqualTo(context.getShardingItem() + "");
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(childExample);
        PlcBatchJobStatusChild childJob = plcBatchJobStatusChildrens.get(0);
        if (context.getDecisionFailedNum().intValue() < configs.getCaseDecisionFailedLimit()) {//10可配置
            childJob.setStatus(CollectionJobStatusEnum.DONE.name());
        }
        Date now = new Date();
        childJob.setDay(now);
        childJob.setCompleteCount(context.getDecisionSuccessNum().longValue());
        childJob.setUpdatedAt(now);
        plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);

        // 更新父job状态
        // 分布式lock
        String key = RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode();

        distributedLock.lock(key);
        try {
            // 查询子job状态为DONE的数量是否和shardingTotal相等
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andStatusEqualTo(CollectionJobStatusEnum.DONE.name());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);

            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.name());
            List<PlcBatchJobStatus> parentJobs = plcBatchJobStatusMapper.selectByExample(parentExample);
            PlcBatchJobStatus parentJobStatus = CollectionUtils.isEmpty(parentJobs) ? null : parentJobs.get(0);
            if (childList.size() == context.getShardingTotal() && Objects.nonNull(parentJobStatus)
                    && !Objects.equals(parentJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                // 规则码变化操作
                this.dealRuleCodeChange(context);

                long sum = childList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
                // 更新父job
                parentJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
                parentJobStatus.setCompleteCount(sum);
                parentJobStatus.setUpdatedAt(new Date());
                plcBatchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return 3000;
    }

    /**
     * 规则码变化操作
     */
    private void dealRuleCodeChange(CaseDecisionResultContext context) {
        // 规则码变化
        List<String> caseNumberList = plcResultInfoService.queryCaseNumberList(context.getBatchNo(), context.getTenantCode());
        if (!CollectionUtils.isEmpty(caseNumberList)) {
            List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumberList, configs.getCaseDecisionDealRuleCodeChangeSplitQuantity());
            CountDownLatch countDownLatch = new CountDownLatch(lists.size());
            lists.forEach(list -> {
                AsyncProcessQueue.execute(() -> {
                    try {
                        for (String caseNumber : list) {
                            ruleCodeChangeService.ruleCodeChangeTurnRecord(context, caseNumber);
                        }
                    } catch (Exception e) {
                        log.error("执行规则码变化操作异常,caseNumber={},", list, e);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            });
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                log.error("线程同步异常", e);
                Thread.currentThread().interrupt();
            }
        }
    }
}
