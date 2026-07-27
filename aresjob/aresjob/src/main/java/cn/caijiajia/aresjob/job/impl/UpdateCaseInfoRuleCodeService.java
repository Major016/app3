package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UpdateCaseInfoRuleCodeService extends CollectionAbstractService<CollectionContext,Long> {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;
    @Autowired
    private PlcStrategyCodeInfoMapper plcStrategyCodeInfoMapper;
    @Autowired
    private PlcRuleCodeInfoMapper plcRuleCodeInfoMapper;

    @Autowired
    private TenantUpdateRuleCodeService tenantUpdateRuleCodeService;
    @Autowired
    private Configs configs;

    @Resource(name = "aresjob")
    private RedisClient redisClient;

    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;

    @Override
    public boolean isExecute(CollectionContext collectionContext) {
        //加锁
        String batchNo = getBatchNo(collectionContext);
        String lockKey = collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getTenantCode() + "_" + batchNo;
        distributedLock.lock(lockKey);
        try {
            //判断分案是否完成
            String caseDistributeStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                    CollectionJobEnum.CASE_DISTRIBUTE_JOB.name(),collectionContext.getTenantCode());
            if(StringUtils.isEmpty(caseDistributeStatus)){
                log.info("还未执行分案JOB");
                return false;
            }
            if(Objects.equals(caseDistributeStatus, CollectionJobStatusEnum.RUN_ING.name())){
                log.info("正在执行分案JOB");
                return false;
            }
            String ruleCodeStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                    collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode());
            if(CollectionJobStatusEnum.DONE.name().equals(ruleCodeStatus)){
                log.info("更新规则码JOB已完成");
                return false;
            }
            if(StringUtils.isEmpty(ruleCodeStatus)){
                initParentJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().name(),
                        collectionContext.getTenantCode());
            }
            //分片判断子job是否存在
            String ruleCodeChildStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                    collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode(),String.valueOf(collectionContext.getShardingItem()));
            if(CollectionJobStatusEnum.DONE.name().equals(ruleCodeChildStatus)){
                log.info("更新规则码子JOB已完成，当前分片号：{}",collectionContext.getShardingItem());
                return false;
            }

            if(CollectionJobStatusEnum.RUN_ING.name().equals(ruleCodeChildStatus)){
                log.info("更新规则码子JOB正在执行中，当前分片号：{}",collectionContext.getShardingItem());
                return false;
            }

            if(StringUtils.isEmpty(ruleCodeChildStatus)){
                initChildJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().name(),
                        collectionContext.getShardingItem(),collectionContext.getTenantCode());
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
        log.info("更新规则码job开始执行。。。");
        return true;
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        return context.getBatchNo();
    }

    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        if(context.getShardingTotal() == 1 && context.getShardingItem() == 0){
            return plcCaseResultInfoExtMapper.selectIdsByBatchNo(batchNo,context.getTenantCode());
        }
        return plcCaseResultInfoExtMapper.selectIdsByBatchNoItem(batchNo,context.getTenantCode(),context.getShardingTotal(),context.getShardingItem());
    }

    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        //查出记录
        PlcCaseResultInfoExample example = new PlcCaseResultInfoExample();
        example.createCriteria().andIdIn(list);
        List<PlcCaseResultInfo> caseResultInfoList = plcCaseResultInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(caseResultInfoList)){
            return;
        }
        List<String> caseNumber = caseResultInfoList.stream().map(PlcCaseResultInfo::getCustomerNo).collect(Collectors.toList());
        PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberIn(caseNumber);
        List<PlcCaseInfo> plcCaseInfoList = plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
        if(CollectionUtils.isEmpty(plcCaseInfoList)){
            return;
        }
        //更新规则码+更新决策码
        updateRuleCodeAndStrategyCode(caseResultInfoList, plcCaseInfoList);
        redisClient.getRedisOps().opsForValue().increment(getRedisKey(context),Long.valueOf(plcCaseInfoList.size()));
    }

    @Override
    public void postExecute(CollectionContext collectionContext) {
        String redisKey = getRedisKey(collectionContext);
        String redisCount = redisClient.get(redisKey);
        Long itemCount = 0l;
        if (StringUtils.isNotBlank(redisCount)) {
            itemCount = Long.valueOf(redisCount);
        }
        //更新子job完成
        plcBatchJobService.updateChildStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                collectionContext.getCollectionJobEnum().name(),
                collectionContext.getTenantCode(),
                CollectionJobStatusEnum.DONE.name(),
                itemCount,
                String.valueOf(collectionContext.getShardingItem()));
        redisClient.delete(redisKey);
        //全部切片是否完成
        String lockKey = collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getTenantCode() + "_" + collectionContext.getBatchNo();
        distributedLock.lock(lockKey);
        try {
            String ruleCodeStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(),
                    collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode());
            if (StringUtils.equals(ruleCodeStatus, CollectionJobStatusEnum.DONE.name())) {
                return;
            }
            //父job未完成
            int childDoneCount =plcBatchJobService.getDoneStatusNumByBatchNoJobTenant(collectionContext.getBatchNo(),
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
            log.error("规则码更新job,更新父job异常：", e);
        }finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return configs.getBatchMaxCount();
    }

    public void updateRuleCodeAndStrategyCode(List<PlcCaseResultInfo> caseResultInfoList, List<PlcCaseInfo> plcCaseInfoList){
        List<PlcStrategyCodeInfo> strategyCodeInfoList = Lists.newArrayList();
        List<PlcRuleCodeInfo> ruleCodeInfoList = Lists.newArrayList();
        //查询规则码
        List<String> ruleCodeList = caseResultInfoList.stream().map(PlcCaseResultInfo::getRuleCode).collect(Collectors.toList());
        Map<String, PlcRuleCode> ruleCodeMap = tenantUpdateRuleCodeService.getPlcRuleCodesByCode(ruleCodeList);
        //caseResultInfoMap
        Map<String, PlcCaseResultInfo> caseResultInfoMap = caseResultInfoList.stream().collect(Collectors.toMap(k -> k.getCustomerNo(), v -> v, (v1, v2) -> v1));
        for (PlcCaseInfo caseInfo : plcCaseInfoList) {
            PlcCaseResultInfo plcCaseResultInfo = caseResultInfoMap.get(caseInfo.getCaseNumber());
            if (Objects.isNull(plcCaseResultInfo)) {
                continue;
            }
            PlcRuleCode ruleCode = ruleCodeMap.get(plcCaseResultInfo.getRuleCode());
            if (Objects.isNull(ruleCode)) {
                //规则码无变更
                caseInfo.setRuleCode(null);
                caseInfo.setRuleName(null);
                caseInfo.setRuleCategory(null);
            }else {
                //构建规则码变更日志 //之前规则码不为空   //之前规则码不等于现在规则码  //当前规则码不为空  //当前规则码不为null
                if(StringUtils.isNotBlank(caseInfo.getRuleCode())
                        && !StringUtils.equals(caseInfo.getRuleCode(), plcCaseResultInfo.getRuleCode())
                        && StringUtils.isNotBlank(plcCaseResultInfo.getRuleCode())){
                    PlcRuleCodeInfoExample plcRuleCodeInfoExample = new PlcRuleCodeInfoExample();
                    plcRuleCodeInfoExample.createCriteria().andBeforeRuleCodeEqualTo(caseInfo.getRuleCode())
                            .andCurrentRuleCodeEqualTo(plcCaseResultInfo.getRuleCode())
                            .andUidEqualTo(caseInfo.getUid())
                            .andCaseNumberEqualTo(caseInfo.getCaseNumber());
                    List<PlcRuleCodeInfo> plcRuleCodeInfos = plcRuleCodeInfoMapper.selectByExample(plcRuleCodeInfoExample);
                    if (CollectionUtils.isEmpty(plcRuleCodeInfos)) {
                        PlcRuleCodeInfo plcRuleCodeInfo = new PlcRuleCodeInfo();
                        plcRuleCodeInfo.setUid(caseInfo.getUid());
                        plcRuleCodeInfo.setCaseNumber(caseInfo.getCaseNumber());
                        plcRuleCodeInfo.setBeforeRuleCode(caseInfo.getRuleCode());
                        plcRuleCodeInfo.setCurrentRuleCode(plcCaseResultInfo.getRuleCode());
                        ruleCodeInfoList.add(plcRuleCodeInfo);
                    }
                }
                //更新规则码
                caseInfo.setRuleCode(ruleCode.getRuleCode());
                caseInfo.setRuleName(ruleCode.getRuleName());
                caseInfo.setRuleCategory(ruleCode.getRuleCategory());
            }
            //构建决策码变更日志  //之前不为空  //之前决策码不等于现在决策码  //之前不为空 不为null
            if(StringUtils.isNotBlank(caseInfo.getStrategyCode())
                    && !StringUtils.equals(caseInfo.getStrategyCode(), plcCaseResultInfo.getStrategyCode())
                    && StringUtils.isNotBlank(plcCaseResultInfo.getStrategyCode())){
                PlcStrategyCodeInfoExample plcStrategyCodeInfoExample = new PlcStrategyCodeInfoExample();
                plcStrategyCodeInfoExample.createCriteria().andCaseNumberEqualTo(caseInfo.getCaseNumber())
                        .andBeforeStrategyCodeEqualTo(caseInfo.getStrategyCode())
                        .andCurrentStrategyCodeEqualTo(plcCaseResultInfo.getStrategyCode())
                        .andUidEqualTo(caseInfo.getUid());
                List<PlcStrategyCodeInfo> plcStrategyCodeInfoList = plcStrategyCodeInfoMapper.selectByExample(plcStrategyCodeInfoExample);
                if (CollectionUtils.isEmpty(plcStrategyCodeInfoList)) {
                    PlcStrategyCodeInfo plcStrategyCodeInfo = new PlcStrategyCodeInfo();
                    plcStrategyCodeInfo.setUid(caseInfo.getUid());
                    plcStrategyCodeInfo.setCaseNumber(caseInfo.getCaseNumber());
                    plcStrategyCodeInfo.setBeforeStrategyCode(caseInfo.getStrategyCode());
                    plcStrategyCodeInfo.setCurrentStrategyCode(plcCaseResultInfo.getStrategyCode());
                    strategyCodeInfoList.add(plcStrategyCodeInfo);
                }
            }
            //更新决策码
            caseInfo.setStrategyCode(plcCaseResultInfo.getStrategyCode());
            caseInfo.setNewFlag(plcCaseResultInfo.getNewFlag());
        }
        if (!CollectionUtils.isEmpty(strategyCodeInfoList)) {
            plcStrategyCodeInfoMapper.batchSave(strategyCodeInfoList);
        }
        if (!CollectionUtils.isEmpty(ruleCodeInfoList)) {
            plcRuleCodeInfoMapper.batchSave(ruleCodeInfoList);
        }
        plcCaseInfoMapper.batchUpdateRuleCodeAndStrategyCode(plcCaseInfoList);
    }

    public String getRedisKey(CollectionContext collectionContext){
        return RedisConstant.REDIS_KEY_PREFIX +
                collectionContext.getCollectionJobEnum().name() + "_" +
                collectionContext.getBatchNo() + "_" +
                collectionContext.getShardingItem() + "_" +
                collectionContext.getTenantCode();
    }
}
