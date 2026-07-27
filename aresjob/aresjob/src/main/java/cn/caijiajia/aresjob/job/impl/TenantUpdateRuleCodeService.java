package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;


import cn.caijiajia.redis.client.RedisClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 更新规则码
 * @author liuyafei
 */
@Service
@Slf4j
public class TenantUpdateRuleCodeService extends CollectionAbstractService<CollectionContext,Long> {
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;
    @Autowired
    PlcCaseResultInfoMapper plcCaseResultInfoMapper;
    @Autowired
    PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    PlcStrategyCodeInfoMapper plcStrategyCodeInfoMapper;
    @Autowired
    PlcRuleCodeMapper plcRuleCodeMapper;
    @Autowired
    PlcRuleCodeInfoMapper plcRuleCodeInfoMapper;
    @Resource(name = "aresjob")
    private RedisClient redisClient;
    @Autowired
    PlcCaseInfoExtMapper plcCaseInfoExtMapper;


    @Override
    public boolean isExecute(CollectionContext collectionContext) {
        //加锁
        String key = getRedisKey(collectionContext);
        distributedLock.lock(key);
        try {
            //判断分案是否完成
            String caseDistributeStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(), CollectionJobEnum.TENANT_CASE_DISTRIBUTE_JOB.toString(),collectionContext.getTenantCode());
            if(StringUtils.isEmpty(caseDistributeStatus)){
                log.info("还未执行分案JOB");
                return false;
            }
            if(Objects.equals(caseDistributeStatus, CollectionJobStatusEnum.RUN_ING.toString())){
                log.info("正在执行分案JOB");
                return false;
            }
            String ruleCodeStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode());
            if(CollectionJobStatusEnum.DONE.toString().equals(ruleCodeStatus)){
                log.info("更新规则码JOB已完成");
                return false;
            }
            if(StringUtils.isEmpty(ruleCodeStatus)){
                initParentJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode());
            }
            //分片判断子job是否存在
            String ruleCodeChildStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode(),String.valueOf(collectionContext.getShardingItem()));
            if(CollectionJobStatusEnum.DONE.toString().equals(ruleCodeChildStatus)){
                log.info("更新规则码子JOB已完成，当前分片号：{}",collectionContext.getShardingItem());
                return false;
            }

            if(CollectionJobStatusEnum.RUN_ING.toString().equals(ruleCodeChildStatus)){
                log.info("更新规则码子JOB正在执行中，当前分片号：{}",collectionContext.getShardingItem());
                return false;
            }

            if(StringUtils.isEmpty(ruleCodeChildStatus)){
                initChildJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getShardingItem(),collectionContext.getTenantCode());
            }

        } finally {
            distributedLock.unlock(key);
        }
        return true;
    }


    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        if(context.getShardingTotal()==1&&context.getShardingItem()==0){
            return plcCaseResultInfoExtMapper.selectIdsByBatchNo(batchNo,context.getTenantCode());
        }
        return plcCaseResultInfoExtMapper.selectIdsByBatchNoItem(batchNo,context.getTenantCode(),context.getShardingTotal(),context.getShardingItem());
    }

    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        String key = getRedisKey(context)+"_"+context.getShardingItem();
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


        //更新决策码
        updateStrategyCode(plcCaseInfoList,caseResultInfoList);
        //更新规则码
        updateRuleCode(plcCaseInfoList,caseResultInfoList,key);






    }

    private void updateRuleCode(List<PlcCaseInfo> plcCaseInfoList,List<PlcCaseResultInfo> caseResultInfoList,String key){
        List<PlcCaseResultInfo> newCaseResult = caseResultInfoList.stream().filter(plcCaseResultInfo ->!StringUtils.isEmpty(plcCaseResultInfo.getRuleCode())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(newCaseResult)) {
            log.info("key:{},ruleCode is blank skip", key);
            return;
        }
        List<String> ruleCodes = newCaseResult.stream().map(PlcCaseResultInfo::getRuleCode).collect(Collectors.toList());
        Map<String, PlcCaseInfo> beforeRuleCodeMap = new HashMap<>(16);
        Map<String, PlcCaseResultInfo> currentRuleCodeMap = new HashMap<>(16);

        if (!CollectionUtils.isEmpty(plcCaseInfoList)) {
            for (PlcCaseInfo plcCaseInfo : plcCaseInfoList) {
                beforeRuleCodeMap.put(plcCaseInfo.getCaseNumber(), plcCaseInfo);
            }
        }

        if (!CollectionUtils.isEmpty(newCaseResult)) {
            for (PlcCaseResultInfo plcCaseResultInfo : newCaseResult) {
                currentRuleCodeMap.put(plcCaseResultInfo.getCustomerNo(), plcCaseResultInfo);
            }
        }
        Map<String,PlcRuleCode> ruleCodeMap = getPlcRuleCodesByCode(ruleCodes);

        for (Map.Entry<String, PlcCaseInfo> beforeCode : beforeRuleCodeMap.entrySet()) {
            PlcCaseInfo beforeCaseInfo = beforeCode.getValue();
            PlcCaseResultInfo currentCaseInfo = currentRuleCodeMap.get(beforeCode.getKey());
            if (currentCaseInfo == null) {
                continue;
            }
            PlcRuleCode plcRuleCode = ruleCodeMap.get(currentCaseInfo.getRuleCode());
            if(plcRuleCode==null){
                continue;
            }


            log.info("客户号caseNumber:{}前一规则码 caseInfoBefore:{}，当前规则码 caseInfoCurrent:{}",beforeCaseInfo.getCaseNumber(),beforeCaseInfo.getRuleCode(),currentCaseInfo.getRuleCode());
            if(!StringUtils.isEmpty(beforeCaseInfo.getRuleCode())&&!StringUtils.isEmpty(currentCaseInfo.getRuleCode()) && !beforeCaseInfo.getRuleCode().equals(currentCaseInfo.getRuleCode())){
                try{
                    PlcRuleCodeInfoExample plcRuleCodeInfoExample = new PlcRuleCodeInfoExample();
                    plcRuleCodeInfoExample.createCriteria().andBeforeRuleCodeEqualTo(beforeCaseInfo.getRuleCode())
                            .andCurrentRuleCodeEqualTo(currentCaseInfo.getRuleCode())
                            .andUidEqualTo(beforeCaseInfo.getUid())
                            .andCaseNumberEqualTo(beforeCaseInfo.getCaseNumber());
                    int num = plcRuleCodeInfoMapper.countByExample(plcRuleCodeInfoExample);
                    if(num==0){
                        PlcRuleCodeInfo plcRuleCodeInfo = new PlcRuleCodeInfo();
                        plcRuleCodeInfo.setUid(beforeCaseInfo.getUid());
                        plcRuleCodeInfo.setCaseNumber(beforeCaseInfo.getCaseNumber());
                        plcRuleCodeInfo.setBeforeRuleCode(beforeCaseInfo.getRuleCode());
                        plcRuleCodeInfo.setCurrentRuleCode(currentCaseInfo.getRuleCode());
                        plcRuleCodeInfoMapper.insertSelective(plcRuleCodeInfo);
                    }
                }catch (Exception e){
                    log.info("规则码变更日志添加失败 e:{}",e.getMessage());
                }
            }
            //更新规则码
            PlcCaseInfo newPlcCaseInfo = new PlcCaseInfo();
            newPlcCaseInfo.setId(beforeCaseInfo.getId());
            newPlcCaseInfo.setRuleCode(plcRuleCode.getRuleCode());
            newPlcCaseInfo.setNewFlag(currentCaseInfo.getNewFlag());
            newPlcCaseInfo.setRuleCategory(plcRuleCode.getRuleCategory());
            newPlcCaseInfo.setRuleName(plcRuleCode.getRuleName());
            plcCaseInfoExtMapper.updateCaseInfoRuleCodeJob(currentCaseInfo.getNewFlag(),plcRuleCode.getRuleCode(),beforeCaseInfo.getId(),plcRuleCode.getRuleCategory(),plcRuleCode.getRuleName());
            redisClient.getRedisOps().opsForValue().increment(key,1L);

        }



    }

    public Map<String,PlcRuleCode>  getPlcRuleCodesByCode(List<String> ruleCode){
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        plcRuleCodeExample.createCriteria().andRuleCodeIn(ruleCode);
        List<PlcRuleCode> plcRuleCodeList = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
        Map<String,PlcRuleCode> ruleCopdeMap =  new HashMap<>();

        if (!CollectionUtils.isEmpty(plcRuleCodeList)) {
            for (PlcRuleCode plcRuleCode : plcRuleCodeList) {
                ruleCopdeMap.put(plcRuleCode.getRuleCode(), plcRuleCode);
            }
        }
        return ruleCopdeMap;
    }

    private void updateStrategyCode(List<PlcCaseInfo> plcCaseInfoList,List<PlcCaseResultInfo> caseResultInfoList){
        Map<String, PlcCaseInfo> beforeStrategyCodeMap = new HashMap<>(16);
        Map<String, PlcCaseResultInfo> currentStrategyCodeMap = new HashMap<>(16);

        if (!CollectionUtils.isEmpty(plcCaseInfoList)) {
            for (PlcCaseInfo plcCaseInfo : plcCaseInfoList) {
                beforeStrategyCodeMap.put(plcCaseInfo.getCaseNumber(), plcCaseInfo);
            }
        }

        if (!CollectionUtils.isEmpty(caseResultInfoList)) {
            for (PlcCaseResultInfo plcCaseResultInfo : caseResultInfoList) {
                currentStrategyCodeMap.put(plcCaseResultInfo.getCustomerNo(), plcCaseResultInfo);
            }
        }

        for (Map.Entry<String, PlcCaseInfo> beforeCode : beforeStrategyCodeMap.entrySet()) {
            PlcCaseInfo beforeCaseInfo =  beforeCode.getValue();
            PlcCaseResultInfo currentCaseInfo =  currentStrategyCodeMap.get(beforeCode.getKey());
            if(currentCaseInfo==null){
                continue;
            }
            log.info("客户号caseNumber:{}前一决策码 beforeCaseInfo:{}，当前决策码 currentCaseInfo:{}",beforeCaseInfo.getCaseNumber(), beforeCaseInfo.getStrategyCode(), currentCaseInfo.getStrategyCode());
            if (!StringUtils.isEmpty(beforeCaseInfo.getStrategyCode())&& !StringUtils.isEmpty(currentCaseInfo.getStrategyCode())&&!beforeCaseInfo.getStrategyCode().equals(currentCaseInfo.getStrategyCode()) ) {
                try {
                    PlcStrategyCodeInfoExample plcStrategyCodeInfoExample = new PlcStrategyCodeInfoExample();
                    plcStrategyCodeInfoExample.createCriteria().andCaseNumberEqualTo(beforeCaseInfo.getCaseNumber())
                            .andBeforeStrategyCodeEqualTo(beforeCaseInfo.getStrategyCode())
                            .andCurrentStrategyCodeEqualTo(currentCaseInfo.getStrategyCode())
                            .andUidEqualTo(beforeCaseInfo.getUid());
                    List<PlcStrategyCodeInfo> plcStrategyCodeInfoList = plcStrategyCodeInfoMapper.selectByExample(plcStrategyCodeInfoExample);
                    if(CollectionUtils.isEmpty(plcStrategyCodeInfoList)){
                        PlcStrategyCodeInfo plcStrategyCodeInfo = new PlcStrategyCodeInfo();
                        plcStrategyCodeInfo.setUid(beforeCaseInfo.getUid());
                        plcStrategyCodeInfo.setCaseNumber(beforeCaseInfo.getCaseNumber());
                        plcStrategyCodeInfo.setBeforeStrategyCode(beforeCaseInfo.getStrategyCode());
                        plcStrategyCodeInfo.setCurrentStrategyCode(currentCaseInfo.getStrategyCode());
                        plcStrategyCodeInfoMapper.insertSelective(plcStrategyCodeInfo);
                    }

                } catch (Exception e) {
                    log.info("决策码变更日志添加失败 e:{}", e.getMessage());
                }
            }
            //更新决策码
            PlcCaseInfo newPlcCaseInfo = new PlcCaseInfo();
            newPlcCaseInfo.setId(beforeCaseInfo.getId());
            newPlcCaseInfo.setStrategyCode(currentCaseInfo.getStrategyCode());
            newPlcCaseInfo.setNewFlag(currentCaseInfo.getNewFlag());
            plcCaseInfoExtMapper.updateCaseInfoStrategyCode(currentCaseInfo.getNewFlag(),currentCaseInfo.getStrategyCode(),beforeCaseInfo.getId());
        }
    }

    @Override
    public void postExecute(CollectionContext collectionContext) {
        String key = getRedisKey(collectionContext)+"_"+collectionContext.getShardingItem();
        String numStr = redisClient.get(key);
        long num = 0L;
        if(!StringUtils.isEmpty(numStr)){
            num=Long.parseLong(numStr);
        }
        //更新子job
        plcBatchJobService.updateChildStatusByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),
                collectionContext.getTenantCode(),CollectionJobStatusEnum.DONE.toString(),num,collectionContext.getShardingItem().toString());
        redisClient.delete(key);
        //加锁
        String jobKey = getRedisKey(collectionContext)+"_"+"updateJob";
        distributedLock.lock(jobKey);
        try{
            int jobNum =plcBatchJobService.getDoneStatusNumByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode());
            //判断子job是否全部跑完
            if(collectionContext.getShardingTotal().intValue()==jobNum){
                //获取子job所有成功的数量
                long sum = plcBatchJobService.getSuccessNumBatchNoChildJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode());
                plcBatchJobService.updateStatusByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode(),CollectionJobStatusEnum.DONE.toString(),sum);
            }
        }finally {
            distributedLock.unlock(jobKey);
        }


    }

    @Override
    public int dataSplitQuantity() {
        return 200;
    }

    public String getRedisKey(CollectionContext collectionContext){

        return RedisConstant.REDIS_KEY_PREFIX + collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getTenantCode();
    }
}
