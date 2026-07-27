package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.CaseSimpleModel;
import cn.fintecher.fplms.service.model.EntityModel;
import cn.fintecher.fplms.service.model.OrgOutModel;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description 队列分配
 * @Date 2020/11/24 17:54
 **/
@Service
public class QueueDistributeService {
    private static final String BATCH_NUMBER_SEQ = "BATCH_NUMBER_SEQ";

    @Autowired
    private CaseTaskLogRepository caseTaskLogRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private UserResource managementClient;

    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

    @Autowired
    @Lazy
    private TelCaseTransferService telCaseTransferService;

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private SyncOuterQueueDataService syncOuterQueueDataService;

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    @Autowired
    private CaseResultInfoRepository caseResultInfoRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    @Lazy
    private QueueDistributeService interiorQueueDistributeService;


    public String getBatchNumberSequence() {
        if (Boolean.TRUE.equals(jacksonObjectRedisTemplate.hasKey(BATCH_NUMBER_SEQ))) {
            return DateTime.now().toString("yyyyMMdd").concat("-").concat(String.format("%04d", jacksonObjectRedisTemplate.opsForValue().increment(BATCH_NUMBER_SEQ, 1)));
        } else {
            jacksonObjectRedisTemplate.opsForValue().set(BATCH_NUMBER_SEQ, "1",LocalDateUtils.nowToTomorrowSeconds());
            return DateTime.now().toString("yyyyMMdd").concat("-").concat("0001");
        }
    }

    /**
     * @Description 查询队列下的分配案件
     * @Date 2020/12/4 9:48
     **/
    public List<CaseSimpleModel> getCaseSimpleModel(String queueCode) {
        List<Object[]> byQueueCases = caseInfoRepository.findByQueueCases(queueCode);
        List<CaseSimpleModel> caseSimpleModelList = new ArrayList<>();
        for (Object[] object : byQueueCases) {
            CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
            caseSimpleModel.setId((Long)object[0]);
            caseSimpleModel.setCaseNumber((String) object[1]);
            caseSimpleModel.setEntityId((String) object[2]);
            caseSimpleModel.setCaseMoney(object[3] == null ? BigDecimal.ZERO : (BigDecimal) object[3]);
            caseSimpleModel.setOverdueAmount(object[4] == null ? BigDecimal.ZERO : (BigDecimal) object[4]);
            String code = (String) object[5];
            if (StringUtils.isNotBlank(code)) {
                caseSimpleModel.setReasonCode(ReasonCode.valueOf(code));
            }
            caseSimpleModel.setPriorHandlerCode((String) object[6]);
            caseSimpleModel.setRecombinationState(RecombinationState.valueOf((String) object[7]));
            caseSimpleModelList.add(caseSimpleModel);
        }
        return caseSimpleModelList;
    }

    /**
     * @Description 查询经办下的实体ID
     * @Date 2020/12/4 9:48
     **/
    public Map<String, String> getDebtSimpleModel(List<String> collectorCodes) {
        List<Object[]> byAgentCodes = caseInfoRepository.findByAgentCodes(collectorCodes);
        Map<String, String> map = new HashMap<>();
        if (byAgentCodes.isEmpty()) {
            return map;
        }
        for (Object[] object : byAgentCodes) {
            map.put((String) object[1], object[0] == null ? null : (String) object[0]);
        }
        return map;
    }

    /**
     * @Description 查询经办下的实体ID-团队案件池转派专用(不包含本次分配的案件)
     * @Date 2020/12/4 9:48
     **/
    public Map<String, String> getDebtSimpleModelExcludeCaseId(List<String> collectorCodes, List<Long> caseIds) {
        List<Object[]> byAgentCodes = caseInfoRepository.findByAgentCodesExcludeCaseId(collectorCodes, caseIds);
        Map<String, String> map = new HashMap<>();
        if (byAgentCodes.isEmpty()) {
            return map;
        }
        for (Object[] object : byAgentCodes) {
            map.put((String) object[1], object[0] == null ? null : (String) object[0]);
        }
        return map;
    }

    /**
     * @param distributedMode 分配模型
     * @param taskLog        队列日志
     * @param ruleCode           队列信息
     * @param
     * @Description 处理分配结果 key为分配到ID value为实体信息
     * @Date 2020/11/24 15:02
     **/
    public void dealDistributeResult(List<AllotRunningModel> distributedMode, TaskLog taskLog, RuleCode ruleCode, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        if (distributedMode.isEmpty()) {
            return;
        }
        String batchNumber = getBatchNumberSequence();
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getEntityModelList().isEmpty()).collect(Collectors.toList());
        this.interiorQueueDistributeService.dealWithDistributeData(hasDistributedMode, ruleCode, batchNumber, queueAllocatedRecMap, taskLog);
    }

    /**
     * 当没有分配数据产生时，添加的分配Log
     */
    @Transactional
    public void addQueueLog(Long queueId) {
        TaskLog taskLog = new TaskLog();
        taskLog.setCaseCount(0);
        caseTaskLogRepository.save(taskLog);
    }

    /**
     * 当剔除后没有分配数据后，添加的分配Log
     */
    @Transactional
    public void addQueueLog(TaskLog taskLog) {
        caseTaskLogRepository.save(taskLog);
    }

    /**
     * @param hasDistributedMode   分配结果
     * @param ruleCode                队列信息
     * @param batchNumber          批次号
     * @param queueAllocatedRecMap 月度分配记录
     * @param taskLog             队列日志
     * @Description 队列分配结果处理
     * @Date 2020/11/24 15:02
     **/
    @Transactional
    public void dealWithDistributeData(List<AllotRunningModel> hasDistributedMode, RuleCode ruleCode, String batchNumber, Map<String, MonthAllocatedRecord> queueAllocatedRecMap, TaskLog taskLog) {
        //所有经办
        List<UserModel> allUser = managementClient.getAllUser();
        Map<String, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getHandCode, Function.identity(), (key1, key2) -> key2));
        //所有外包机构
        List<OrgOutModel> allOrgOut = managementClient.getAllOrgOut();
        Map<String, OrgOutModel> orgOutMap = allOrgOut.stream().collect(Collectors.toMap(OrgOutModel::getDivisionCode, Function.identity(), (key1, key2) -> key2));
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
        List<CaseInfo> outerCaseInfoList = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        for (AllotRunningModel runDistributeModel : hasDistributedMode) {
            List<EntityModel> entityList = runDistributeModel.getEntityModelList();
            for (EntityModel entityModel : entityList) {
                boolean isOuter;
                OrgOutModel orgOutModel = orgOutMap.get(runDistributeModel.getCollectorCode());
                UserModel userModel = userModelMap.get(runDistributeModel.getCollectorCode());
                if (Objects.isNull(orgOutModel) && Objects.isNull(userModel)) {
                    continue;
                }
                isOuter = Objects.isNull(userModel);
                List<CaseSimpleModel> caseSimpleModelList = entityModel.getCaseInfoList();
                List<CaseInfo> caseInfoList = caseInfoRepository.findAllById(caseSimpleModelList.stream().map(CaseSimpleModel::getId).collect(Collectors.toList()));
                for (CaseInfo caseInfo : caseInfoList) {
                    CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
                    CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
                    if (isOuter) {
                        caseInfoRecord.setCurrentCollectorId(orgOutModel.getId());
                        caseInfoRecord.setCurrentCollectorRealName(orgOutModel.getOutOrgName());
                        caseInfo.setEntrustDate(new Date());
                        outerCaseInfoList.add(caseInfo);
                        caseTurnRecord = initOuterCaseTurnRecord(caseTurnRecord, caseInfo, orgOutModel, TurnType.AUTOMATIC);
                    } else {
                        caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
                        caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
                        caseTurnRecord = telCaseTransferService.initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, TurnType.AUTOMATIC);
                    }
                    //公共信息设置
                    setPublicMessage(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode, batchNumber, userModelMap, orgOutMap);
                    caseInfos.add(caseInfo);
                    caseInfoRecord.setCaseInfo(caseInfo);
                    caseTurnRecords.add(caseTurnRecord);
                    caseInfoRecords.add(caseInfoRecord);
                }
            }
        }
        ArrayList<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
        monthAllocatedRecRepository.saveAll(monthAllocatedRecords);
        caseTurnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
        caseTurnRecordRepository.saveAll(caseTurnRecords);
        caseInfoRepository.saveAll(caseInfos);
        caseInfoRecordRepository.saveAll(caseInfoRecords);
        caseTaskLogRepository.save(taskLog);
        if (!outerCaseInfoList.isEmpty()) {
            syncOuterQueueDataService.syncOuterQueueData(outerCaseInfoList);
        }
    }


    private void setPublicMessage(CaseInfo caseInfo, CaseTurnRecord caseTurnRecord, CaseInfoRecord caseInfoRecord, RuleCode ruleCode, String batchNumber, Map<String, UserModel> allUser, Map<String, OrgOutModel> allOrgOut) {
//        caseTurnRecord.setDistributeReason("队列自动分案");
//        caseTurnRecord.setQueueCode(ruleCode.getRuleCode());
//        caseTurnRecord.setQueueName(ruleCode.getRuleName());
//        caseTurnRecord.setRuleCategory(ruleCode.getRuleCategory());
//        caseTurnRecord.setCaseMoney(caseInfo.getCaseMoney());
//        caseInfoRecord.setTimeCreated(new Date());
//        caseTurnRecord.setAfterQueueCode(ruleCode.getRuleCode());
//        caseTurnRecord.setBeforeQueueCode(caseInfo.getPriorQueueCode());
        /*
         * 判断是否有前手信息(前手相当于上一个催收员),有两种可能，一种是自催平台经办，第二种为外包公司
         **/
//        if (Objects.nonNull(caseInfo.getPriorHandlerCode())) {
//            UserModel userById = allUser.get(caseInfo.getPriorHandlerCode());
//            if (Objects.nonNull(userById)) {
//                caseTurnRecord.setLastDeptId(userById.getDeptId());
//                caseTurnRecord.setLastDeptName(userById.getDeptName());
//                caseTurnRecord.setLastDeptNo(userById.getDeptNo());
//                caseTurnRecord.setLastCollectorId(userById.getUserId());
//                caseTurnRecord.setLastCollectorName(userById.getRealName());
//                caseTurnRecord.setLastCollectorCode(userById.getHandCode());
//            }
//            OrgOutModel orgOutById = allOrgOut.get(caseInfo.getPriorHandlerCode());
//            if (Objects.nonNull(orgOutById)) {
//                caseTurnRecord.setLastCollectorId(orgOutById.getId());
//                caseTurnRecord.setLastCollectorName(orgOutById.getOutOrgName());
//                caseTurnRecord.setLastCollectorCode(orgOutById.getDivisionCode());
//            }
//        }
//        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED);
//        caseInfo.setPartDistributeDate(new Date());
        caseInfo.setBatchNumber(batchNumber);
//        caseInfo.setLockTime(dealWithLockDate(caseInfo.getPayDate(), ruleCode));
//        caseInfo.setQueueName(ruleCode.getRuleName());
//        caseInfo.setChannelCode(ruleCode.getRuleCategory());
//        switch (ruleCode.getRuleCategory()) {
//            case SELF:
////                caseInfoRecord.setCollectionType(DepartmentType.TEL);
//                break;
//            case LAWSUIT:
////                caseInfoRecord.setCollectionType(DepartmentType.LEGAL);
//                break;
//            case OUTER:
////                caseInfoRecord.setCollectionType(DepartmentType.OUTER);
//                break;
//            default:
//                break;
//        }
        //caseInfoRecord.setCollectionStatus(CollectionStatus.INNER_COLLECTING);
        caseInfoRecord.setRuleCategory(ruleCode.getRuleCategory());
//        caseInfoRecord.setCreateTime(new Date());
        caseInfoRecord.setDistributeTime(new Date());
        //重置案件标记
//        caseInfoRecord.setPauseTime(null);
//        caseInfoRecord.setCaseMark(CaseMark.NONE);
//        caseInfoRecord.setPauseDueTime(null);
//        caseInfoRecord.setHoldDays(0);
//        caseInfoRecord.setFollowInTime(new Date());
        //重置信修状态
       // caseInfoRecord.setIsRepairShare(CommonState.DISABLED);
        //重置抢案共享状态
       // caseInfoRecord.setIsRobShare(CommonState.DISABLED);
    }

    /**
     * @Description 外包流转记录处理
     * @Date 2021/1/22 14:12
     **/
    public CaseTurnRecord initOuterCaseTurnRecord(CaseTurnRecord caseTurnRecord, CaseInfo caseInfo, OrgOutModel orgOutModel, TurnType turnType) {
//        caseTurnRecord.setIdCard(caseInfo.getPersonal().getIdCard());
        //caseTurnRecord.setCaseId(caseInfo.getId());
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
//        caseTurnRecord.setEntityAccountNum(caseInfo.getEntityAccountNum());
//        caseTurnRecord.setCustomersCode(caseInfo.getCustomersCode());
//        caseTurnRecord.setPersonalName(caseInfo.getPersonal().getPersonalName());
//        caseTurnRecord.setOverduePeriod(caseInfo.getOverduePeriod());
       // caseTurnRecord.setTurnSource(TurnSource.TEL);
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCaseTurnTime(new Date());
//        caseTurnRecord.setTimeCreated(new Date());
//        caseTurnRecord.setCompanyCode(caseInfo.getCompanyCode());
        //caseTurnRecord.setBatchNumber(caseInfo.getBatchNumber());
//        caseTurnRecord.setPersonalNo(caseInfo.getPersonal().getPersonalNo());
//        caseTurnRecord.setEntityId(caseInfo.getEntityId());
//        caseTurnRecord.setIdType(caseInfo.getPersonal().getIdType());
        if (org.apache.commons.lang3.StringUtils.isNotBlank(caseInfo.getBatchNumber())) {
           // caseTurnRecord.setMonth(caseInfo.getBatchNumber().substring(4, 6));
        }
        caseTurnRecord.setCurrentCollectorId(orgOutModel.getId());
        caseTurnRecord.setCurrentCollectorName(orgOutModel.getOutOrgName());
//        caseTurnRecord.setCurrentCollectorCode(orgOutModel.getDivisionCode());
        caseTurnRecord.setDeptId(orgOutModel.getId());
//        caseTurnRecord.setDeptNo(orgOutModel.getDivisionCode());
        caseTurnRecord.setDeptName(orgOutModel.getOutOrgName());
        caseTurnRecord.setTurnType(turnType);
        return caseTurnRecord;
    }


    /**
     * @Description 将Map中的实体信息转换为Model, 根据配平维度确定分案金额类型
     * @Date 2020/11/23 17:05
     **/
    public List<EntityModel> mapToEntity(Map<String, List<CaseSimpleModel>> entityMap, BalanceDimension balanceDimension) {
        List<EntityModel> entityModelList = new ArrayList<>();
        for (Map.Entry<String, List<CaseSimpleModel>> entry : entityMap.entrySet()) {
            EntityModel entityModel = new EntityModel();
            entityModel.setEntityId(entry.getKey());
            entityModel.setCaseInfoList(entry.getValue());
            Set<String> handlerCodes = entry.getValue().stream().map(CaseSimpleModel::getPriorHandlerCode).collect(Collectors.toSet());
            handlerCodes.remove(null);
            entityModel.setCodes(handlerCodes);
            if (Objects.equals(balanceDimension, BalanceDimension.CURRENT)) {
                entityModel.setEntityOverdueAmount(entry.getValue().stream().map(CaseSimpleModel::getOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                entityModel.setEntityOverdueAmount(entry.getValue().stream().map(CaseSimpleModel::getCaseMoney).reduce(BigDecimal.ZERO, BigDecimal::add));
            }
            entityModelList.add(entityModel);
        }
        return entityModelList;
    }

    /**
     * @Description 如果非延滞账户不参与配平，则从分配总额中剔除
     * @Date 2020/11/23 17:05
     **/
    public void dealBalanceDimension(List<EntityModel> entityModels, BalanceDimension balanceDimension) {
        for (EntityModel entityModel : entityModels) {
            if (Objects.equals(balanceDimension, BalanceDimension.CURRENT)) {
                // 按账户逾期总金额配平
                BigDecimal reduceMoney = entityModel.getCaseInfoList().stream()
                        .filter(x -> x.getReasonCode() != ReasonCode.DELAY)
                        .map(CaseSimpleModel::getOverdueAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                entityModel.setEntityOverdueAmount((entityModel.getEntityOverdueAmount().subtract(reduceMoney)));
            } else {
                // 按账户总金额配平
                BigDecimal reduceMoney = entityModel.getCaseInfoList().stream()
                        .filter(x -> x.getReasonCode() != ReasonCode.DELAY)
                        .map(CaseSimpleModel::getCaseMoney)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                entityModel.setEntityOverdueAmount((entityModel.getEntityOverdueAmount().subtract(reduceMoney)));
            }
        }
    }

    /**
     * @Description 判断是否是月初  如果是月初 把留案案件的金额统计到月度分配记录中
     * @Date 2021/1/20 15:48
     **/
    public void dealWithLeaveCaseAmount() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        //booleanBuilder.and(QCaseInfoRecord.caseInfoRecord.leaveCaseFlag.eq(CommonFlag.YES));
        List<CaseInfoRecord> caseInfoRecordList = Lists.newArrayList(caseInfoRecordRepository.findAll(booleanBuilder));
        if (caseInfoRecordList.isEmpty()) {
            return;
        }
        List<MonthAllocatedRecord> monthAllocatedRecordList = new ArrayList<>();
        Map<Long, List<CaseInfoRecord>> listMap = caseInfoRecordList.stream().collect(Collectors.groupingBy(CaseInfoRecord::getCurrentCollectorId));
        for (Map.Entry<Long, List<CaseInfoRecord>> entry : listMap.entrySet()) {
            MonthAllocatedRecord newMonthAllocatedRecord = new MonthAllocatedRecord();
           // newMonthAllocatedRecord.setHandleId(entry.getKey());
            newMonthAllocatedRecord.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
            newMonthAllocatedRecord.setAllocatedYear(LocalDateUtils.getCurrentYear());
            List<CaseInfo> caseInfoList = entry.getValue().stream().map(CaseInfoRecord::getCaseInfo).collect(Collectors.toList());
            BigDecimal sum = BigDecimal.ZERO;
//            for (CaseInfo caseInfo : caseInfoList) {
//                if (Objects.equals(caseInfo.getBalanceDimension(), BalanceDimension.CURRENT)) {
//                    sum = sum.add(caseInfo.getOverdueAmount());
//                } else {
//                    sum = sum.add(caseInfo.getCaseMoney());
//                }
//            }
            newMonthAllocatedRecord.setAllocatedAmount(sum);
            newMonthAllocatedRecord.setAllocatedNumber(entry.getValue().size());
            monthAllocatedRecordList.add(newMonthAllocatedRecord);
        }
        monthAllocatedRecRepository.saveAll(monthAllocatedRecordList);
    }

    /**
     * 分案结果表plc_case_result_info
     * 根据对应的规则码查找案件信息
     * @param ruleCode
     * @return
     */
    public List<CaseResultInfo> caseResultInfoByRuleCode(String ruleCode){
        return  IterableUtils.toList(caseResultInfoRepository.findAll(QCaseResultInfo.caseResultInfo.ruleCode.eq(ruleCode)));
    }

    /**
     * 根据客户号查找名下订单信息
     * @param customerNos
     * @return
     */
    public List<CaseInfo> caseInfos(List<String> customerNos){
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QCaseInfo.caseInfo.caseNumber.in(customerNos));
        return IterableUtils.toList(caseInfoRepository.findAll(builder));
    }



}
