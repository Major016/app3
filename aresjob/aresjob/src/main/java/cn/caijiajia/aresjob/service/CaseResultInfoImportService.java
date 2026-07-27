package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.collectionengine.dao.CollectionCaseInfoDAO;
import cn.caijiajia.aresjob.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.aresjob.collectionengine.domain.CollectionCaseInfoExample;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.converter.CaseResultInfoConverter;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CaseResultInfoImportService extends CollectionAbstractService<CollectionContext, Long> {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    @Autowired
    private MtBatchJobStatusMapper mtBatchJobStatusMapper;

    @Autowired
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;

    @Autowired
    private CaseResultInfoConverter caseResultInfoConverter;

    @Autowired
    private Configs configs;

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private ClearCaseHandle clearCaseHandle;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private PlcAiCaseTurnRecordMapper plcAiCaseTurnRecordMapper;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private CollectionCaseInfoDAO collectionCaseInfoDAO;

    /**
     * 是否能执行
     * @param context context
     */
    @Override
    public boolean isExecute(CollectionContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);
            String caseInfoStatus = plcBatchJobStatusMapper.findStatus(batchNo, CollectionJobEnum.CASE_INFO_JOB.name());
            if(!CollectionJobStatusEnum.DONE.name().equals(caseInfoStatus)){
                log.info("案件导入job未完成");
                return false;
            }

            PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobStatusChildMapper.selectByBatchNoAndJobTypeAndItem(batchNo, jobType, context.getShardingItem());
            if(plcBatchJobStatusChild != null){
                log.info("分案结果导入子任务已存在");
                return false;
            }

            String caseResultInfoStatus = plcBatchJobStatusMapper.findStatus(batchNo, CollectionJobEnum.CASE_RESULT_INFO_JOB.name());
            if(CollectionJobStatusEnum.DONE.name().equals(caseResultInfoStatus)){
                log.info("caseResultInfoImportJob已完成，不能重复执行");
                return false;
            }
            //初始化父job
            if (StringUtils.isBlank(caseResultInfoStatus)) {
                initParentJob(context.getBatchNo(), jobType,context.getTenantCode());
            }
            //初始化子job
            initChildJob(context.getBatchNo(), jobType,context.getShardingItem(),context.getTenantCode());
            return true;
        }catch (Exception e){
            log.info("分案结果导入job异常", e);
            return false;
        }finally {
            distributedLock.unlock(lock);
        }
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        return BatchNoUtil.getSimpleBatchNo();
    }

    /**
     * 获取数据
     * @param batchNo 批次号
     * @param context 上下文
     * @return List<Long>
     */
    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        return collectionCaseInfoDAO.selectByBatchNoAndSharding(batchNo, shardingTotal, shardingItem);
    }

    /**
     * 处理数据
     * @param context 上下文
     * @param list 数据
     */
    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        CollectionCaseInfoExample collectionCaseInfoExample = new CollectionCaseInfoExample();
        collectionCaseInfoExample.createCriteria().andIdIn(list);
        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoDAO.selectByExampleWithBLOBs(collectionCaseInfoExample);
        List<PlcCaseResultInfo> plcCaseResultInfoList = caseResultInfoConverter.collectionCaseInfoToPlcCaseResultInfo(collectionCaseInfos);
        List<List<PlcCaseResultInfo>> partition = Lists.partition(plcCaseResultInfoList, dataSplitQuantity());
        partition.forEach( infoList -> {
            try {
                plcCaseResultInfoMapper.batchInsert(infoList);
            }catch (Exception e){
                log.error("批量保存失败，开始单个保存:", e);
                infoList.forEach( info -> {
                    try {
                        plcCaseResultInfoMapper.insertSelective(info);
                    }catch (Exception ex){
                        log.error("CaseResultInfoImportService.dealData, one data save fail:{},", info, ex);
                        context.getErrorCount().addAndGet(1);
                    }
                });
            }
        });
        context.getCompleteCount().addAndGet(collectionCaseInfos.size());
    }

    /**
     * 执行
     * @param context 上下文
     */
    @Override
    public void postExecute(CollectionContext context) {
        //执行规则码变化操作
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        //规则码变更操作
        ruleCodeChangeTurnRecord(context);
        long completeCount = context.getCompleteCount().longValue();
        long errorCount = context.getErrorCount().longValue();
        //更新子job
        updateChildJobStatus(batchNo, jobType, shardingItem,
                context.getTenantCode(), CollectionJobStatusEnum.DONE.name(), completeCount - errorCount);
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);
            String parentStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo,
                    jobType,context.getTenantCode());
            if (StringUtils.equals(parentStatus, CollectionJobStatusEnum.DONE.name())) {
                return;
            }
            //父job未完成
            int childDoneCount = plcBatchJobService.getDoneStatusNumByBatchNoJobTenant(batchNo,
                    jobType,context.getTenantCode());
            if (shardingTotal == childDoneCount) {
                log.info("案件导入job所有分片执行完毕,最后一个分片号为{},成功更新的总数为:{}", shardingItem, completeCount - errorCount);
                Long succCompleteCount = plcBatchJobService.getSuccessNumBatchNoChildJob(batchNo,
                        jobType, context.getTenantCode());
                plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo,
                        jobType, context.getTenantCode(),
                        CollectionJobStatusEnum.DONE.name(), succCompleteCount);
                Long sum = collectionCaseInfoDAO.countByBatchNo(batchNo);
                String runJobLog ="新增成功分案结果数量："+ succCompleteCount +",失败数量："+ (sum - succCompleteCount);
                saveJobLog(batchNo, jobType, runJobLog);
            }
        } finally {
            distributedLock.unlock(lock);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return configs.getDayClearBatchMaxCount();
    }


    void ruleCodeChangeTurnRecord(CollectionContext context){
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        String batchNo = context.getBatchNo();
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        List<String> caseNumberList = plcCaseResultInfoMapper.findListByBatchShardingWithTenantCode(context.getBatchNo(),
                context.getShardingTotal(), context.getShardingItem(), context.getTenantCode());
        if (CollectionUtils.isEmpty(caseNumberList)) {
            return;
        }
        // 分批操作
        List<List<String>> lists = Lists.partition(caseNumberList, dataSplitQuantity());
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(list ->
                AsyncProcessQueue.execute(() -> {
                    try {
                        clearCaseHandle.updateCaseHandleByCaseNumber(list, TurnGoal.SHIFT_OUT, TurnType.RULE_CODE_CHANGES);
                    } catch (Exception e) {
                        log.error("分案结果导入，规则码变化操作异常", e);
                    } finally {
                        countDownLatch.countDown();
                    }
                }));
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("分案结果导入异常", e);
        }
        List<String> needExcludeRuleCodes = configs.getNeedExcludeRuleCodes();
        List<String> outerCaseNumberList = plcCaseResultInfoMapper.findListByBatchShardingWithTenentCodeAndNotIn(batchNo,
                shardingTotal, shardingItem, needExcludeRuleCodes,context.getTenantCode());
        outSourceCustomerService.customerRecycleForRuleCodeChange(outerCaseNumberList);
        stopWatch.stop();
        log.info("已完成规则码变化相关操作,耗时:{}", stopWatch.getTotalTimeSeconds());
        //AI案件变更规则码
        List<List<String>> partition = Lists.partition(caseNumberList, dataSplitQuantity());
        CountDownLatch downLatch = new CountDownLatch(partition.size());
        partition.forEach(v -> AsyncProcessQueue.execute(() -> aiCase(v, downLatch)));
        try {
            downLatch.await();
        }catch (Exception e){
            log.error("AI规则码变更，downLatch异常", e);
        }
        log.info("分案结果导入，AI案件流转流水新增完成");
    }

    private void aiCase(List<String> caseNumberList, CountDownLatch downLatch) {
        //分组
        try {
            //caseInfo 先过滤
            caseNumberList = plcCaseInfoMapper.findByCaseNumberListAndRuleCategory(caseNumberList, RuleCategory.AI.name());
            if (CollectionUtils.isEmpty(caseNumberList)) {
                return;
            }
            List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = Lists.newArrayList();
            for (String caseNumber : caseNumberList) {
                PlcAiCaseTurnRecord aiToRecord = plcAiCaseTurnRecordMapper.findFirstByCaseNumberOrderByCreatedAtDesc(caseNumber);
                if (aiToRecord == null) {
                    continue;
                }
                if (TurnGoal.SHIFT_TO.name().equals(aiToRecord.getTurnGoal())) {
                    //增加转出
                    PlcAiCaseTurnRecord aiCaseTurnRecord = plcAiCaseTurnRecordService.buildAiCaseRecord(caseNumber,
                            aiToRecord.getRuleCode(), TurnType.AUTOMATIC, TurnGoal.SHIFT_OUT,
                            Constants.SYSTEM_ID, Constants.SYSTEM_STR, aiToRecord.getCaseTurnInTime());
                    aiCaseTurnRecordList.add(aiCaseTurnRecord);
                }
            }
            if (CollectionUtils.isNotEmpty(aiCaseTurnRecordList)) {
                plcAiCaseTurnRecordMapper.batchSave(aiCaseTurnRecordList);
            }
        }catch (Exception e){
            log.error("AI规则码变更，downLatch异常", e);
        }finally {
            downLatch.countDown();
        }
    }


}
