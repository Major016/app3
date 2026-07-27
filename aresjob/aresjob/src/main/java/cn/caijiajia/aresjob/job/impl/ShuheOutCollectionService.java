package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushBatchResultDfExample;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushOutInfoDf;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushOutInfoDfExample;
import cn.caijiajia.aresjob.datahub.mapper.AdsAppCollectPushBatchResultDfMapper;
import cn.caijiajia.aresjob.datahub.mapper.AdsAppCollectPushOutInfoDfMapper;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.service.CaseTurnRecordService;
import cn.caijiajia.aresjob.service.PlcAiCaseTurnRecordService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.ZwDateUtil;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/11/11 15:12
 */

@Service
@Slf4j
public class ShuheOutCollectionService extends CollectionAbstractService<CollectionContext,String> {

    private final Logger logger = LoggerFactory.getLogger(ShuheOutCollectionService.class);

    private static final String DISTRIBUTE_LOCK_CONSTANT="OUT_COLLECTION_JOB";

    private static final String DISTRIBUTE_LOCK_CONSTANT_POST_EXECUTE="OUT_COLLECTION_JOB_POST_EXECUTE";

    private static final String OUT_COLLECTION_JOB_EXECUTE_COUNT="OUT_COLLECTION_JOB_EXECUTE_COUNT";

    private static final String OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT="OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT";

    private static final String OUT_COLLECTION_JOB_EXECUTE_COUNT_SHARDING_ITEM="OUT_COLLECTION_JOB_EXECUTE_COUNT_SHARDING_ITEM";

    private static final String OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT_SHARDING_ITEM="OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT_SHARDING_ITEM";

    private static final String OUT_COLLECTION_JOB_EXECUTE_UPDATE_COUNT="OUT_COLLECTION_JOB_EXECUTE_UPDATE_COUNT";


    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Resource(name = "aresjob")
    private RedisClient redisClient;

    @Autowired
    private PlcLoanInfoMapper plcLoanInfoMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private PlcOutSourceCustomerMapper plcOutSourceCustomerMapper;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Resource
    private AdsAppCollectPushOutInfoDfMapper adsAppCollectPushOutInfoDfMapper;

    @Autowired
    private PlcDayJobLogMapper plcDayJobLogMapper;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Autowired
    private PlcAiCaseTurnRecordMapper plcAiCaseTurnRecordMapper;
    @Resource
    private AdsAppCollectPushBatchResultDfMapper adsAppCollectPushBatchResultDfMapper;

    @Override
    public boolean isExecute(CollectionContext collectionContext) {
        String batchNo = collectionContext.getBatchNo();
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + collectionContext.getTenantCode() + batchNo;
        distributedLock.lock(lockKey);
        try {
            // DP数据是否推送完成
            AdsAppCollectPushBatchResultDfExample example = new AdsAppCollectPushBatchResultDfExample();
            example.createCriteria().andBatchNoEqualTo(batchNo).andBatchStatusEqualTo(CommonFlag.YES.getCode());
            long count = adsAppCollectPushBatchResultDfMapper.countByExample(example);
            if (count == 0) {
                log.debug("dp data is not ready,batchNo:{}", batchNo);
                return false;
            }

            //0.查询日清job是否已经完成
            PlcBatchJobStatusExample plcBatchJobStatusExample1=new PlcBatchJobStatusExample();
            plcBatchJobStatusExample1.createCriteria().andBatchNoEqualTo(ZwDateUtil.getDate())
                    .andJobTypeEqualTo(CollectionJobEnum.DAY_CLEAR_JOB.name());
            List<PlcBatchJobStatus> plcBatchJobStatusList1=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample1);
            if(CollectionUtils.isEmpty(plcBatchJobStatusList1) && plcBatchJobStatusList1.size()==0 ){
                return false;
            }
            if(!plcBatchJobStatusList1.get(0).getStatus().equals(CollectionJobStatusEnum.DONE.name())){
                return false;
            }

            //查询父job是否执行完成
            PlcBatchJobStatusExample plcBatchJobStatusExample=new PlcBatchJobStatusExample();
            plcBatchJobStatusExample.createCriteria().andBatchNoEqualTo(collectionContext.getBatchNo()).andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name())
                    .andTenantCodeEqualTo(collectionContext.getTenantCode());
            List<PlcBatchJobStatus> plcBatchJobStatusList=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample);
            if(!CollectionUtils.isEmpty(plcBatchJobStatusList) && Objects.equals(CollectionJobStatusEnum.DONE.name(),plcBatchJobStatusList.get(0).getStatus())){
                logger.info("出催父job执行成功，子job分片无需执行，分片号:{}",collectionContext.getShardingItem());
                return false;
            }
            if(CollectionUtils.isEmpty(plcBatchJobStatusList)){
                //初始化父job
                initParentJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().name(),collectionContext.getTenantCode());
            }
            //查询当前分片的子任务是否存在
            PlcBatchJobStatusChildExample plcBatchJobStatusChildExample=new PlcBatchJobStatusChildExample();
            plcBatchJobStatusChildExample.createCriteria().andBatchNoEqualTo(collectionContext.getBatchNo())
                    .andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name())
                    .andTenantCodeEqualTo(collectionContext.getTenantCode())
                    .andShardingItemEqualTo(collectionContext.getShardingItem().toString());
            List<PlcBatchJobStatusChild> plcBatchJobStatusChildList=plcBatchJobStatusChildMapper.selectByExample(plcBatchJobStatusChildExample);
            if(!CollectionUtils.isEmpty(plcBatchJobStatusChildList)){
                logger.info("出催子job已经执行，无需重复执行，分片号:{}",collectionContext.getShardingItem());
                return false;
            }
            //添加子任务记录
            initChildJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().name(),collectionContext.getShardingItem(),collectionContext.getTenantCode());
            return true;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<String> getData(String batchNo, CollectionContext context) {
        List<String> caseNumbers = adsAppCollectPushOutInfoDfMapper.selectCaseNumberByBatchNo(batchNo);
        //根据查询出来的caseNumber进行分片
        List<String> caseNumberSpilitByShardingItem=caseNumbers.stream().filter(caseNumber-> context.getShardingItem()==(Math.abs(caseNumber.hashCode()) % context.getShardingTotal())).collect(Collectors.toList());
        context.setCurrentShardingDataNum((long) caseNumberSpilitByShardingItem.size());
        context.setFailedDataNum(0L);
        if(CollectionUtils.isEmpty(caseNumberSpilitByShardingItem)){
            //更新子job状态为DONE
            PlcBatchJobStatusChildExample plcBatchJobStatusChildExample=new PlcBatchJobStatusChildExample();
            plcBatchJobStatusChildExample.createCriteria().andShardingItemEqualTo(context.getShardingItem().toString())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andBatchNoEqualTo(batchNo)
                    .andJobTypeEqualTo(context.getCollectionJobEnum().name());
            List<PlcBatchJobStatusChild> plcBatchJobStatusChildList=plcBatchJobStatusChildMapper.selectByExample(plcBatchJobStatusChildExample);
            PlcBatchJobStatusChild plcBatchJobStatusChild=plcBatchJobStatusChildList.get(0);
            plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.name());
            plcBatchJobStatusChildMapper.updateByPrimaryKey(plcBatchJobStatusChild);
        }
        return caseNumberSpilitByShardingItem;
    }

    @Override
    public void dealData(CollectionContext context, List<String> caseNumbers) {

        if (CollectionUtils.isEmpty(caseNumbers)) {
            return;
        }
        //出催<案件号>
        ArrayList<String> caseNos = new ArrayList<>();
        //出催案件id  <案件号，<LIST<订单号>>>  MT表
        HashMap<String, List<String>> outCollectionOrders = getCaseOrderByOutCollection(caseNumbers, caseNos,context);
        //订单信息  <案件号，List<订单号，是否出催>>  loan_info表
        HashMap<String, Map<String, Boolean>> caseOrderByOrder = getCaseOrderByOrder(caseNos);
        if (CollectionUtils.isEmpty(caseOrderByOrder)) {
            return;
        }
        //需要更新出催状态的订单id的集合
        ArrayList<String> loanInfos = new ArrayList<>();
        //需要更新案件表的案件id集合
        ArrayList<String> mtCustInfos = new ArrayList<>();
        for (Map.Entry<String, List<String>> keyEntry : outCollectionOrders.entrySet()) {
            //所有出催订单
            List<String> outCollectionOrderNos = keyEntry.getValue();
            //所有订单
            Map<String, Boolean> orderInfoNos = caseOrderByOrder.get(keyEntry.getKey());
            if (CollectionUtils.isEmpty(orderInfoNos) || CollectionUtils.isEmpty(outCollectionOrderNos)) {
                continue;
            }

            loanInfos.addAll(outCollectionOrderNos);
            //非出催且不在出催表中
            AdsAppCollectPushOutInfoDfExample adsAppCollectPushOutInfoDfExample = new AdsAppCollectPushOutInfoDfExample();
            adsAppCollectPushOutInfoDfExample.createCriteria().andCustomerNoEqualTo(keyEntry.getKey()).andBatchNoEqualTo(context.getBatchNo());
            List<AdsAppCollectPushOutInfoDf> adsAppCollectPushOutInfoDfs = adsAppCollectPushOutInfoDfMapper.selectByExample(adsAppCollectPushOutInfoDfExample);

            HashMap<String, Boolean> map = new HashMap<>();
            if (!CollectionUtils.isEmpty(adsAppCollectPushOutInfoDfs)) {
                adsAppCollectPushOutInfoDfs.forEach(o -> map.put(o.getOrderNo(), true));
            }

            if (!map.isEmpty()) {
                // mt表和订单表合并
                orderInfoNos.putAll(map);
            }

            boolean flag = true;
            for (Map.Entry<String, Boolean> mapEntry : orderInfoNos.entrySet()) {
                if (!mapEntry.getValue()) {
                    flag = false;
                    break;
                }
            }
            if (flag) {
                mtCustInfos.add(keyEntry.getKey());
            }
        }
        if (CollectionUtils.isEmpty(mtCustInfos)) {
            logger.info("{}:批次没有要出催的数据,租户:{}", context.getBatchNo(),context.getTenantCode());
        }
        AdsAppCollectPushOutInfoDfExample adsAppCollectPushOutInfoDfExample = new AdsAppCollectPushOutInfoDfExample();
        adsAppCollectPushOutInfoDfExample.createCriteria().andOrderNoIn(loanInfos);
        List<AdsAppCollectPushOutInfoDf> outAll = adsAppCollectPushOutInfoDfMapper.selectByExample(adsAppCollectPushOutInfoDfExample);

        //更新出催的订单出催状态
        outAll.stream().forEach(x->{
            PlcLoanInfoExample plcLoanInfoExample=new PlcLoanInfoExample();
            plcLoanInfoExample.createCriteria().andLoanNoEqualTo(x.getOrderNo())
                    .andTenantCodeEqualTo(context.getTenantCode());
            PlcLoanInfo plcLoanInfo=new PlcLoanInfo();
            plcLoanInfo.setOverDate(DateUtil.parseDateTime(x.getOutDate(),DateUtil.YMDHMS2));
            plcLoanInfo.setCollectionStatus("出催");
            plcLoanInfo.setUpdatedAt(new Date());
            plcLoanInfoMapper.updateByExampleSelective(plcLoanInfo,plcLoanInfoExample);
        });
        //出催订单数量
        redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_UPDATE_COUNT+context.getTenantCode()+context.getBatchNo(), outAll.size());
        updateCaseInfoOutStatus(mtCustInfos,context);

    }

    /**
     * 更新案件出催状态，即更新outDate
     *
     * @param caseNumbers
     */
    private void updateCaseInfoOutStatus(ArrayList<String> caseNumbers,CollectionContext context) {
        //需出催案件数量
        redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_COUNT+context.getTenantCode()+context.getBatchNo(), caseNumbers.size());
        //出催失败数量
        redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT+context.getTenantCode()+context.getBatchNo(), 0);
        //切片出催案件数量
        redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_COUNT_SHARDING_ITEM+context.getTenantCode()+context.getBatchNo()+context.getShardingItem(), caseNumbers.size());
        //切片出催失败数量
        redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT_SHARDING_ITEM+context.getTenantCode()+context.getBatchNo()+context.getShardingItem(), 0);
        UserModel operator = new UserModel();
        operator.setUserId(Constants.SYSTEM_ID);
        operator.setUserName(Constants.SYSTEM_STR);
        operator.setRealName(Constants.SYSTEM_STR);
        //1.更新案件的相关信息，如分配状态
        caseNumbers.forEach(caseNumber -> {
            ArrayList<PlcCaseTurnRecord> turnRecords = new ArrayList<>();
            try {
                //记录转出流水
                PlcCaseInfoRecordExample plcCaseInfoRecordExample=new PlcCaseInfoRecordExample();
                plcCaseInfoRecordExample.createCriteria().andCaseNumberIn(Collections.singletonList(caseNumber));
                List<PlcCaseInfoRecord> plcCaseInfoRecordList=plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
                if(!CollectionUtils.isEmpty(plcCaseInfoRecordList)){
                    plcCaseInfoRecordList.forEach(caseInfoRecord -> {
                        if (caseInfoRecord.getCurrentCollectorId()!=null){
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord,TurnGoal.SHIFT_OUT ,TurnType.OUT_OVERDUE, TurnProperty.MAJOR));
                        }
                        if(caseInfoRecord.getCurrentDeptId() != null && Objects.equals(caseInfoRecord.getRuleCategory(),RuleCategory.OUTER.name())){
                            caseInfoRecord.setCurrentCollectorId(null);
                            caseInfoRecord.setCurrentCollectorRealName(null);
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord,TurnGoal.SHIFT_OUT ,TurnType.OUT_OVERDUE,TurnProperty.MAJOR));
                        }
                        if(caseInfoRecord.getAssistCollectorId()!=null){
                            turnRecords.add(getCaseFlowRecord(caseInfoRecord,TurnGoal.SHIFT_OUT ,TurnType.OUT_OVERDUE,TurnProperty.ASSIST));
                        }

                    });
                }
                PlcCaseInfoExample plcCaseInfoExample=new PlcCaseInfoExample();
                plcCaseInfoExample.createCriteria().andCaseNumberEqualTo(caseNumber);
                PlcCaseInfo plcCaseInfo=plcCaseInfoMapper.selectByExample(plcCaseInfoExample).get(0);
                //增加AI案件转出流水
                PlcAiCaseTurnRecord aiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(plcCaseInfo, operator, TurnType.OUT_OVERDUE);
                if (aiCaseTurnRecord != null){
                    plcAiCaseTurnRecordMapper.insertSelective(aiCaseTurnRecord);
                }
                turnRecords.forEach(caseTurnRecord -> {
                    caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
                    plcCaseTurnRecordMapper.insertSelective(caseTurnRecord);
                });                //置空案件信息
                AdsAppCollectPushOutInfoDfExample adsAppCollectPushOutInfoDfExample = new AdsAppCollectPushOutInfoDfExample();
                adsAppCollectPushOutInfoDfExample.createCriteria().andBatchNoEqualTo(context.getBatchNo()).andCustomerNoEqualTo(caseNumber);
                adsAppCollectPushOutInfoDfExample.setOrderByClause("out_date desc");
                String outDate = adsAppCollectPushOutInfoDfMapper.selectByExample(adsAppCollectPushOutInfoDfExample).get(0).getOutDate();
                plcCaseInfo.setOverDate(DateUtil.parseDateTime(outDate,DateUtil.YMDHMS2));
                plcCaseInfo.setRuleCode(null);
                plcCaseInfo.setRuleName(null);
                plcCaseInfo.setRuleCategory(null);
                plcCaseInfo.setCollectionStatus("出催");
                plcCaseInfo.setUpdatedAt(new Date());
                plcCaseInfo.setEntrustEndDate(null);
                plcCaseInfo.setEntrustDate(null);
                plcCaseInfo.setPreOutSourceId(plcCaseInfo.getOutsourceId());
                plcCaseInfo.setPreOutSourceName(plcCaseInfo.getOutsourceName());
                plcCaseInfo.setOutsourceId(null);
                plcCaseInfo.setOutsourceName(null);
                plcCaseInfo.setOutSourceCode(null);
                plcCaseInfo.setOuterSign((byte) 0);
                plcCaseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name());
                plcCaseInfoMapper.updateByPrimaryKey(plcCaseInfo);
                //将委外中的客户状态置为已回收
                PlcOutSourceCustomerExample plcOutSourceCustomerExample=new PlcOutSourceCustomerExample();
                plcOutSourceCustomerExample.createCriteria().andCaseNumberEqualTo(caseNumber)
                        .andCustomerStatusIn(Arrays.asList(OutCustomerStatus.IN_THE_OUTSOURCING.toString(),OutCustomerStatus.LEAVE_A_CASE.toString()));
                PlcOutSourceCustomer plcOutSourceCustomer=new PlcOutSourceCustomer();
                plcOutSourceCustomer.setCustomerStatus(OutCustomerStatus.RECOVERED.toString());
                plcOutSourceCustomer.setRealityRecycleDate(new Date());
                plcOutSourceCustomer.setUpdatedAt(new Date());
                plcOutSourceCustomerMapper.updateByExampleSelective(plcOutSourceCustomer,plcOutSourceCustomerExample);
                //删除分案
                plcCaseInfoRecordMapper.batchDeleteCaseInfoRecord(Collections.singletonList(caseNumber));
            }catch (Exception e){
                logger.error("案件出催异常caseNumber:{}",caseNumber,e);
                //出催失败
                redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT+context.getBatchNo(), 1);
                //切片出催失败
                redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT_SHARDING_ITEM+context.getBatchNo()+context.getShardingItem(), 1);
            }

        });
    }


    /**
     * 记录操作流水
     */
    public PlcCaseTurnRecord getCaseFlowRecord(PlcCaseInfoRecord caseInfoRecord,TurnGoal turnGoal ,TurnType turnType,TurnProperty property){
        PlcCaseTurnRecord turnRecord = new PlcCaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal.name());
        turnRecord.setTurnType(turnType.name());
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        turnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
        turnRecord.setDeptName(caseInfoRecord.getDeptName());
        turnRecord.setTurnProperty(property.name());
        switch (property){
            case MAJOR:
                turnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                break;
            case ASSIST:
                turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
                break;
            default:
                break;
        }
        PlcCaseInfoExample plcCaseInfoExample=new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberEqualTo(caseInfoRecord.getCaseNumber());
        PlcCaseInfo plcCaseInfo=plcCaseInfoMapper.selectByExample(plcCaseInfoExample).get(0);
        if(caseInfoRecord.getCurrentCollectorId()==null){
            turnRecord.setLeaveDueDate(plcCaseInfo.getEntrustEndDate());
        }else{
            turnRecord.setLeaveDueDate(Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER.name()) ? plcCaseInfo.getEntrustEndDate(): caseInfoRecord.getCaseExpireDate());
        }
        turnRecord.setCaseTurnTime(new Date());
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCreatedAt(new Date());
        turnRecord.setUpdatedAt(new Date());
        turnRecord.setCaseTurnInTime(caseInfoRecord.getCreatedAt());
        return turnRecord;
    }

    @Override
    public void postExecute(CollectionContext collectionContext) {
        //所有子job处理完成，更新父job状态为成功
        //切片出催案件数量
        Long childExecCount= redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_COUNT_SHARDING_ITEM+collectionContext.getTenantCode()+collectionContext.getBatchNo()+collectionContext.getShardingItem(), 0);
        //切片出催失败案件数量
        Long childFailCount= redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT_SHARDING_ITEM+collectionContext.getTenantCode()+collectionContext.getBatchNo()+collectionContext.getShardingItem(), 0);
        //将当前分片的状态置为DONE
        PlcBatchJobStatusChildExample plcBatchJobStatusChildExample1=new PlcBatchJobStatusChildExample();
        plcBatchJobStatusChildExample1.createCriteria().andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name())
                .andBatchNoEqualTo(collectionContext.getBatchNo()).andTenantCodeEqualTo(collectionContext.getTenantCode())
                .andShardingItemEqualTo(collectionContext.getShardingItem().toString());
        PlcBatchJobStatusChild plcBatchJobStatusChild=plcBatchJobStatusChildMapper.selectByExample(plcBatchJobStatusChildExample1).get(0);
        plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.name());
        if(Objects.nonNull(childExecCount) && Objects.nonNull(childFailCount)){
            plcBatchJobStatusChild.setCompleteCount(childExecCount-childFailCount);
        }else{
            plcBatchJobStatusChild.setCompleteCount(0L);
        }
        plcBatchJobStatusChild.setUpdatedAt(new Date());
        plcBatchJobStatusChildMapper.updateByPrimaryKey(plcBatchJobStatusChild);
        redisClient.delete(OUT_COLLECTION_JOB_EXECUTE_COUNT_SHARDING_ITEM+collectionContext.getTenantCode()+collectionContext.getBatchNo()+collectionContext.getShardingItem());
        redisClient.delete(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT_SHARDING_ITEM+collectionContext.getTenantCode()+collectionContext.getBatchNo()+collectionContext.getShardingItem());

        String lockKey = DISTRIBUTE_LOCK_CONSTANT_POST_EXECUTE + collectionContext.getTenantCode() + collectionContext.getBatchNo();
        distributedLock.lock(lockKey);
        try {
            //查询父job状态是否为DONE
            PlcBatchJobStatusExample plcBatchJobStatusExample=new PlcBatchJobStatusExample();
            plcBatchJobStatusExample.createCriteria()
                    .andTenantCodeEqualTo(collectionContext.getTenantCode())
                    .andBatchNoEqualTo(collectionContext.getBatchNo())
                    .andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name());

            PlcBatchJobStatus plcBatchJobStatus=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample).get(0);
            if(CollectionJobStatusEnum.DONE.name().equals(plcBatchJobStatus.getStatus())){
                return;
            }
            PlcBatchJobStatusChildExample plcBatchJobStatusChildExample=new PlcBatchJobStatusChildExample();
            plcBatchJobStatusChildExample.createCriteria()
                    .andTenantCodeEqualTo(collectionContext.getTenantCode())
                    .andBatchNoEqualTo(collectionContext.getBatchNo())
                    .andJobTypeEqualTo(collectionContext.getCollectionJobEnum().name())
                    .andStatusEqualTo(CollectionJobStatusEnum.DONE.name());
            Integer childJobDoneCount=plcBatchJobStatusChildMapper.countByExample(plcBatchJobStatusChildExample);
            if(childJobDoneCount.equals(collectionContext.getShardingTotal())){
                //所有子job处理完成，更新父job状态为成功
                //需出催案件数量
                Long execCount= redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_COUNT+collectionContext.getTenantCode()+collectionContext.getBatchNo(), 0);
                //出催失败案件数量
                Long failCount= redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT+collectionContext.getTenantCode()+collectionContext.getBatchNo(), 0);
                if(Objects.nonNull(execCount) && Objects.nonNull(failCount)){
                    plcBatchJobStatus.setCompleteCount(execCount-failCount);
                }else{
                    plcBatchJobStatus.setCompleteCount(0L);
                }
                log.info("更新父job状态执行总数:{},失败总数:{},分片号:{},批次号:{}",execCount,failCount,collectionContext.getShardingItem(),collectionContext.getBatchNo());
                plcBatchJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
                plcBatchJobStatus.setUpdatedAt(new Date());
                plcBatchJobStatusMapper.updateByExampleSelective(plcBatchJobStatus,plcBatchJobStatusExample);
                saveJobLog(collectionContext, execCount, failCount);

                redisClient.delete(OUT_COLLECTION_JOB_EXECUTE_COUNT+collectionContext.getTenantCode()+collectionContext.getBatchNo());
                redisClient.delete(OUT_COLLECTION_JOB_EXECUTE_FAIL_COUNT+collectionContext.getTenantCode()+collectionContext.getBatchNo());
                redisClient.delete(OUT_COLLECTION_JOB_EXECUTE_UPDATE_COUNT+collectionContext.getTenantCode()+collectionContext.getBatchNo());
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return 300;
    }

    /**
     * 根据出催表获得案件集合与订单集合
     *
     * @param caseNumbers
     * @return
     */
    private HashMap<String, List<String>> getCaseOrderByOutCollection(List<String> caseNumbers, List<String> caseNos,CollectionContext context) {
        //获取用户的出催订单
        AdsAppCollectPushOutInfoDfExample adsAppCollectPushOutInfoDfExample = new AdsAppCollectPushOutInfoDfExample();
        adsAppCollectPushOutInfoDfExample.createCriteria().andCustomerNoIn(caseNumbers).andBatchNoEqualTo(context.getBatchNo());
        List<AdsAppCollectPushOutInfoDf> adsAppCollectPushOutInfoDfs = adsAppCollectPushOutInfoDfMapper.selectByExample(adsAppCollectPushOutInfoDfExample);
        //key:案件号，value：订单号集合
        HashMap<String, List<String>> stringListHashMap = new HashMap<>();
        adsAppCollectPushOutInfoDfs.forEach(adsAppCollectPushOutInfoDf -> {
            String customerNo = adsAppCollectPushOutInfoDf.getCustomerNo();
            if (stringListHashMap.get(customerNo) == null) {
                ArrayList<String> orders = new ArrayList<>();
                orders.add(adsAppCollectPushOutInfoDf.getOrderNo());
                stringListHashMap.put(customerNo, orders);
                caseNos.add(customerNo);
            } else {
                List<String> orders = stringListHashMap.get(customerNo);
                orders.add(adsAppCollectPushOutInfoDf.getOrderNo());
            }
        });
        return stringListHashMap;
    }


    /**
     * 根据案件号查询订单
     *
     * @param caseNos
     * @return
     */
    private HashMap<String, Map<String, Boolean>> getCaseOrderByOrder(List<String> caseNos) {
        if (CollectionUtils.isEmpty(caseNos)) {
            return null;
        }
        List<PlcLoanInfo> allOrder=plcLoanInfoMapper.selectByCaseNumbers(caseNos);
        //key:案件号，value：订单号集合
        HashMap<String, Map<String, Boolean>> stringListHashMap = new HashMap<>();
        allOrder.forEach(orderInfo -> {
            String customerNo = orderInfo.getCaseNumber();
            if (stringListHashMap.get(customerNo) == null) {
                HashMap<String, Boolean> map = new HashMap<>();
                map.put(orderInfo.getLoanNo(), "出催".equals(orderInfo.getCollectionStatus()));
                stringListHashMap.put(customerNo, map);
            } else {
                Map<String, Boolean> stringBooleanMap = stringListHashMap.get(customerNo);
                stringBooleanMap.put(orderInfo.getLoanNo(), "出催".equals(orderInfo.getCollectionStatus()));
            }
        });
        return stringListHashMap;
    }

    public void saveJobLog(CollectionContext collectionContext, Long execCount, Long failCount) {
        String batchNo = collectionContext.getBatchNo();
        AdsAppCollectPushOutInfoDfExample adsAppCollectPushOutInfoDfExample = new AdsAppCollectPushOutInfoDfExample();
        adsAppCollectPushOutInfoDfExample.createCriteria().andBatchNoEqualTo(batchNo);
        int insertCount = adsAppCollectPushOutInfoDfMapper.countByExample(adsAppCollectPushOutInfoDfExample);
        Date begin = plcDayJobLogMapper.findBeginDateByType(collectionContext.getBatchNo(), CollectionJobEnum.OUT_COLLECTION_JOB.name());
        Date date = new Date();
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(CollectionJobEnum.OUT_COLLECTION_JOB.name());
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        Long updateCount= redisClient.getRedisOps().opsForValue().increment(OUT_COLLECTION_JOB_EXECUTE_UPDATE_COUNT+collectionContext.getTenantCode()+collectionContext.getBatchNo(), 0);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000)));
        String log = "新增出催订单数：" + insertCount + ",更新出催订单数量：" + updateCount
                + ",客户出催数量：" + execCount + ",失败数量：" + failCount;
        dayJobLog.setRunJobLog(log);
        plcDayJobLogMapper.insert(dayJobLog);
    }
}
