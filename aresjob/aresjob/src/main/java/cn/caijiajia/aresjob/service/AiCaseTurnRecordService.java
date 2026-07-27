package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcAiCaseTurnRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoMapper;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class AiCaseTurnRecordService extends CollectionAbstractService<CollectionContext,Long> {

    @Autowired
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;
    @Autowired
    private PlcAiCaseTurnRecordMapper plcAiCaseTurnRecordMapper;

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    @Override
    public boolean isExecute(CollectionContext collectionContext) {
        /**
         * 分案结果导入是否完成
         */
        PlcBatchJobStatusExample jobStatusExample = new PlcBatchJobStatusExample();
        jobStatusExample.createCriteria().andBatchNoEqualTo(collectionContext.getBatchNo())
                .andJobTypeEqualTo(CollectionJobEnum.CASE_DISTRIBUTE_JOB.name())
                .andTenantCodeEqualTo(collectionContext.getTenantCode())
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.name());
        List<PlcBatchJobStatus> batchJobStatusList = plcBatchJobStatusMapper.selectByExample(jobStatusExample);
        if (CollectionUtils.isEmpty(batchJobStatusList)) {
            return false;
        }
        String lock = RedisConstant.REDIS_KEY_PREFIX + collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getBatchNo() + "_" + collectionContext.getTenantCode();
        try {
            distributedLock.lock(lock);
            //主任务
            PlcBatchJobStatusExample aiCaseTurnRecordExample = new PlcBatchJobStatusExample();
            aiCaseTurnRecordExample.createCriteria().andBatchNoEqualTo(collectionContext.getBatchNo())
                    .andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name())
                    .andTenantCodeEqualTo(collectionContext.getTenantCode());
            List<PlcBatchJobStatus> aiCaseTurnRecord = plcBatchJobStatusMapper.selectByExample(aiCaseTurnRecordExample);
            if(CollectionUtils.isNotEmpty(aiCaseTurnRecord) && Objects.equals(CollectionJobStatusEnum.DONE.name(),aiCaseTurnRecord.get(0).getStatus())){
                log.info("AI案件构建流转流水已完成");
                return false;
            }
            if(CollectionUtils.isEmpty(aiCaseTurnRecord)){
                //初始化父job
                initParentJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode());
            }
            //子任务
            PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
            childExample.createCriteria().andBatchNoEqualTo(collectionContext.getBatchNo())
                    .andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name())
                    .andShardingItemEqualTo(collectionContext.getShardingItem().toString())
                    .andTenantCodeEqualTo(collectionContext.getTenantCode());
            List<PlcBatchJobStatusChild> children = plcBatchJobStatusChildMapper.selectByExample(childExample);
            if(CollectionUtils.isNotEmpty(children)){
                log.info("AI案件构建流转流水已完成或已在执行中 ShardingItem:{}", collectionContext.getShardingItem());
                return false;
            }else {
                initChildJob(collectionContext.getBatchNo(), collectionContext.getCollectionJobEnum().name(),
                        collectionContext.getShardingItem(), collectionContext.getTenantCode());
                return true;
            }
        }catch (Exception e){
            log.error("AI案件构建流转流水异常：", e);
        }finally {
            distributedLock.unlock(lock);
        }
        return false;
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        return BatchNoUtil.getSimpleBatchNo();
    }

    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        Integer shardingItem = context.getShardingItem();
        Integer shardingTotal = context.getShardingTotal();
        return plcCaseResultInfoMapper.getAiCaseInfoIdList(batchNo, shardingItem, shardingTotal);
    }

    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        PlcCaseResultInfoExample resultInfoExample = new PlcCaseResultInfoExample();
        resultInfoExample.createCriteria().andIdIn(list);
        List<PlcCaseResultInfo> caseResultInfoList = plcCaseResultInfoMapper.selectByExample(resultInfoExample);
        if (CollectionUtils.isEmpty(caseResultInfoList)) {
            return;
        }
        //构建AI转入流水
        List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = new ArrayList<>(caseResultInfoList.size());
        caseResultInfoList.forEach(r -> {
            PlcAiCaseTurnRecord aiCaseTurnRecord = plcAiCaseTurnRecordMapper.findFirstByCaseNumberOrderByCreatedAtDesc(r.getCustomerNo());
            //不存在AI流转流水+最近一条为AI转出流水  新增AI转入流水
            if (aiCaseTurnRecord == null || StringUtils.equals(TurnGoal.SHIFT_OUT.name(), aiCaseTurnRecord.getTurnGoal())) {
                aiCaseTurnRecordList.add(plcAiCaseTurnRecordService.buildAiCaseRecord(r.getCustomerNo(),
                        r.getRuleCode(), TurnType.AUTOMATIC, TurnGoal.SHIFT_TO, Constants.SYSTEM_ID, Constants.SYSTEM_STR, new Date()));
            }else {
                //先转出在转入
                aiCaseTurnRecordList.add(plcAiCaseTurnRecordService.buildAiCaseRecord(r.getCustomerNo(),
                        aiCaseTurnRecord.getRuleCode(), TurnType.AUTOMATIC, TurnGoal.SHIFT_OUT, Constants.SYSTEM_ID, Constants.SYSTEM_STR, aiCaseTurnRecord.getCaseTurnInTime()));
                aiCaseTurnRecordList.add(plcAiCaseTurnRecordService.buildAiCaseRecord(r.getCustomerNo(),
                        r.getRuleCode(), TurnType.AUTOMATIC, TurnGoal.SHIFT_TO, Constants.SYSTEM_ID, Constants.SYSTEM_STR, new Date()));
            }
        });

        log.info("构建AI流转流水：TenantCode:{}, 数量{}", context.getTenantCode(), aiCaseTurnRecordList.size());
        if (CollectionUtils.isNotEmpty(aiCaseTurnRecordList)) {
            plcAiCaseTurnRecordMapper.batchSave(aiCaseTurnRecordList);
            context.getCompleteCount().getAndAdd(aiCaseTurnRecordList.size());
        }
    }

    @Override
    public void postExecute(CollectionContext collectionContext) {

        //更改子job
        plcBatchJobService.updateChildStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                collectionContext.getCollectionJobEnum().name(),
                collectionContext.getTenantCode(),
                CollectionJobStatusEnum.DONE.name(),
                collectionContext.getCompleteCount().longValue(),
                String.valueOf(collectionContext.getShardingItem()));

        String lock = RedisConstant.REDIS_KEY_PREFIX + collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getBatchNo() + "_" + collectionContext.getTenantCode();
        try {
            distributedLock.lock(lock);
            String parentStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                    collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode());
            if (StringUtils.equals(parentStatus, CollectionJobStatusEnum.DONE.name())) {
                return;
            }
            //父job未完成
            int childDoneCount = plcBatchJobService.getDoneStatusNumByBatchNoJobTenant(collectionContext.getBatchNo(),
                    collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode());
            //完成，更新父job
            if (childDoneCount == collectionContext.getShardingTotal()) {
                Long count = plcBatchJobService.getSuccessNumBatchNoChildJob(collectionContext.getBatchNo(),
                        collectionContext.getCollectionJobEnum().name(),
                        collectionContext.getTenantCode());
                plcBatchJobService.updateStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                        collectionContext.getCollectionJobEnum().name(),
                        collectionContext.getTenantCode(),
                        CollectionJobStatusEnum.DONE.name(),
                        count);
            }
        }catch (Exception e){
            log.error("AI案件构建流转流水异常：", e);
        }finally {
            distributedLock.unlock(lock);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return 500;
    }
}
