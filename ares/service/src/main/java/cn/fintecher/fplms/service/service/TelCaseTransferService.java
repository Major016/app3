package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.CaseSimpleModel;
import cn.fintecher.fplms.service.model.EntityModel;
import cn.fintecher.fplms.service.model.OrgOutModel;
import cn.fintecher.fplms.service.model.request.TransferCaseRequest;
import cn.fintecher.fplms.service.model.response.CaseTransferModel;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program: fplms-server
 * @description: 电催案件转派service
 * @author: chengyaunbo
 * @create: 2020/12/23 17:27
 */
@Service("telCaseTransferService")
public class TelCaseTransferService {

    private static final Logger logger = LoggerFactory.getLogger(TelCaseTransferService.class);


    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;
    @Autowired
    private RuleCodeRepository ruleCodeRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private QueueDistributeService queueDistributeService;
    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Autowired
    private AllotCaseService allotCaseService;
    @Autowired
    private UserResource managementClient;
    @Autowired
    private SyncOuterQueueDataService syncOuterQueueDataService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    @Lazy
    private TelCaseTransferService interiorTelCaseTransferService;

    /**
     * 电催团队案件池转派
     *
     * @param request
     * @param userModel
     * @param flag      是否是转派预览
     * @param optFlag   电催团队案件池转派true|案件管理待分配分案false
     */
    public List<CaseTransferModel> distribute(TransferCaseRequest request, UserModel userModel, Boolean flag, Boolean optFlag) {
        if (!flag) {
            if (optFlag) {
                logger.info("案件转派开始:{}", LocalDateUtils.getDateStr());
            } else {
                logger.info("待分配手动分案开始:{}", LocalDateUtils.getDateStr());
            }
        }
        Optional<RuleCode> queue = ruleCodeRepository.findById(request.getQueueId());
        if (queue.isPresent()) {
            /*
             * 查找需要转派的案件信息
             **/
            List<CaseSimpleModel> caseSimpleModelList = getCaseSimpleModel(request.getCaseIds(), optFlag);
            /*
             * 过滤分案开关 如果用户的分案开关为关闭状态，则不分配
             * 过滤用户状态，如果用户状态为停用，则不分配
             **/
            List<Handle> handlers = new ArrayList<>();
            if (handlers.isEmpty()) {
                if (optFlag) {
                    logger.info("经办信息为空，无法转派");
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "经办信息为空，无法转派");
                } else {
                    logger.info("经办信息为空，无法待分配手动分案");
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "经办信息为空，无法待分配手动分案");
                }
            }
            /*
             * 根据实体ID分组，以实体分配 保证同一个实体分配给同一个催收员
             **/
            Map<String, List<CaseSimpleModel>> caseMap = caseSimpleModelList.stream().filter(model -> Objects.nonNull(model.getEntityId()))
                    .collect(Collectors.groupingBy(CaseSimpleModel::getEntityId));
            /*
             * 为方便后续分配操作，将Map转为Model,并处理配平方式
             **/
            List<EntityModel> entityModelList = queueDistributeService.mapToEntity(caseMap, request.getBalanceDimension());
            int distributeSize = entityModelList.size();
            BigDecimal distributeMoney = entityModelList.stream().map(EntityModel::getEntityOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            /*
             * 非延滞账户不参与配平,则在实体分配金额中去除非延滞账户金额
             **/
            if (Objects.equals(request.getState(), State.NO)) {
                queueDistributeService.dealBalanceDimension(entityModelList, request.getBalanceDimension());
            }
            /*
             * 分配数据模型
             **/
            LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
            Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
            for (Handle handle : handlers) {
                AllotRunningModel preExecution = new AllotRunningModel();
                distributeModels.add(preExecution);
            }
            /*
             * 查找经办月度已分案记录，为方便后续计算操作 放到Map容器中。把已分配数值放到分配模型中，便于后期计算分配
             */
            List<String> collectorCodes = new ArrayList<>();
            BooleanBuilder allotBuilder = new BooleanBuilder();
            QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
            allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear())).and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
                    .and(qQueueAllocatedRec.handleCode.in(collectorCodes));
            List<MonthAllocatedRecord> monthAllocatedRecords = IterableUtils.toList(monthAllocatedRecRepository.findAll(allotBuilder));
            if (monthAllocatedRecords.size() > 0) {
                monthAllocatedRecords.forEach(record -> {
                    queueAllocatedRecMap.put(record.getHandleCode(), record);
                    AllotRunningModel preExecution = distributeModels.stream().filter(allotRunningModel -> Objects.equals(record.getHandleCode(), allotRunningModel.getCollectorCode())).findFirst().get();
                    preExecution.setMonthAllocateCount(record.getAllocatedNumber());
                    preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
                });
            }
            //查询经办下已分配的账户到的实体ID 如果当前分配的实体与当前所设置经办名下的账户实体ID一致 则分配给同一个经办
            Map<String, String> debtMap = queueDistributeService.getDebtSimpleModelExcludeCaseId(collectorCodes, request.getCaseIds());
            List<EntityModel> debtEntityList = Lists.newArrayList(entityModelList);
            for (EntityModel entityModel : debtEntityList) {
                String agentCode = debtMap.get(entityModel.getEntityId());
                if (Objects.isNull(agentCode)) {
                    continue;
                }
                AllotRunningModel allotRunningModel = distributeModels.stream().filter(x -> Objects.equals(x.getCollectorCode(), agentCode)).findFirst().get();
                List<EntityModel> modelList = allotRunningModel.getEntityModelList();
                modelList.add(entityModel);
                allotRunningModel.setEntityModelList(modelList);
                allotRunningModel.setAllocatedAmount(allotRunningModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                allotRunningModel.setAllocatedCount(allotRunningModel.getAllocatedCount() + 1);
                logger.info("共债处理经办code:{},实体ID:{}", agentCode, entityModel.getEntityId());
                entityModelList.remove(entityModel);
                allotCaseService.addAllotMonthRecord(queueAllocatedRecMap, entityModel, allotRunningModel.getCollectorCode());
            }
            if (request.getDistributionMode().equals(DistributionMode.NEW_AVERAGE)) {
                switch (request.getBalanceWay()) {
                    case NUMBER:
                        allotCaseService.allotByAverageNumber(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, distributeSize);
                        break;
                    case AMOUNT:
                        allotCaseService.allotByAverageAmount(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, distributeMoney);
                        break;
                    default:
                        break;
                }
            } else if (request.getDistributionMode().equals(DistributionMode.FIXED_RATIO)) {
                switch (request.getBalanceWay()) {
                    case NUMBER:
                        allotCaseService.allotByFixedNumber(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap);
                        break;
                    case AMOUNT:
                        allotCaseService.allotByFixedAmount(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap);
                        break;
                    default:
                        break;
                }
            } else {
                int allocatedSum = 0;
                BigDecimal allocatedAmount = BigDecimal.ZERO;
                if (monthAllocatedRecords.size() > 0) {
                    allocatedSum = monthAllocatedRecords.stream().mapToInt(MonthAllocatedRecord::getAllocatedNumber).sum();
                    allocatedAmount = monthAllocatedRecords.stream().map(MonthAllocatedRecord::getAllocatedAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                }
                int total = entityModelList.size() + allocatedSum;
                //平均数量
                int monthAllocateCount = total / handlers.size() == 0 ? 1 : total / handlers.size();
                //平均金额
                BigDecimal divide = entityModelList.stream().map(EntityModel::getEntityOverdueAmount).reduce(allocatedAmount, BigDecimal::add).divide(BigDecimal.valueOf(entityModelList.size()), BigDecimal.ROUND_FLOOR);
                switch (request.getBalanceWay()) {
                    case NUMBER:
                        allotCaseService.allotByMonthAverageNumber(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, monthAllocateCount, divide);
                        break;
                    case AMOUNT:
                        allotCaseService.allotByMonthAverageAmount(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, divide);
                        break;
                    default:
                        break;
                }
            }
            List<CaseTransferModel> caseTransferModels = this.interiorTelCaseTransferService.dealDistributeResult(distributeModels, queue.get(), queueAllocatedRecMap, flag, userModel);
            if (!flag) {
                if (optFlag) {
                    logger.info("案件转派结束:{}", LocalDateUtils.getDateStr());
                } else {
                    logger.info("待分配手动分案结束:{}", LocalDateUtils.getDateStr());
                }
            }
            return caseTransferModels;
        }
        return null;
    }

    /**
     * 处理分配结果 key为分配到ID value为实体信息
     *
     * @param distributedMode      分配模型
     * @param ruleCode                队列信息
     * @param queueAllocatedRecMap
     * @param flag                 是否预览
     * @return
     */
    @Transactional
    public List<CaseTransferModel> dealDistributeResult(List<AllotRunningModel> distributedMode, RuleCode ruleCode, Map<String, MonthAllocatedRecord> queueAllocatedRecMap, Boolean flag, UserModel userModel) {
        if (distributedMode.isEmpty()) {
            logger.info("本次未分配任何实体");
            return null;
        }
        List<CaseTransferModel> showTransferList = new ArrayList<>();
        String batchNumber = queueDistributeService.getBatchNumberSequence();
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getEntityModelList().isEmpty()).collect(Collectors.toList());
        if (flag) {//预览
            //所有经办
            List<UserModel> allUser = managementClient.getAllUser();
            Map<String, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getHandCode, Function.identity(), (key1, key2) -> key2));
            //所有外包机构
            List<OrgOutModel> allOrgOut = managementClient.getAllOrgOut();
            Map<String, OrgOutModel> orgOutMap = allOrgOut.stream().collect(Collectors.toMap(OrgOutModel::getDivisionCode, Function.identity(), (key1, key2) -> key2));
            Map<String, List<AllotRunningModel>> collect = hasDistributedMode.stream().collect(Collectors.groupingBy(model -> model.getCollectorCode()));
            collect.forEach((k, v) -> {
                CaseTransferModel caseTransferModel = new CaseTransferModel();
                final BigDecimal[] totalMoney = {BigDecimal.ZERO};
                final Integer[] entityNo = {0};
                final Integer[] caseNo = {0};
                v.forEach(allotRunningModel -> {
                    totalMoney[0] = totalMoney[0].add(allotRunningModel.getEntityModelList().stream().map(EntityModel::getEntityOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
                    entityNo[0] = entityNo[0] + allotRunningModel.getEntityModelList().size();
                    allotRunningModel.getEntityModelList().forEach(entityModel -> {
                        caseNo[0] = caseNo[0] + entityModel.getCaseInfoList().size();
                    });
                });
                caseTransferModel.setCaseMony(totalMoney[0]);
                caseTransferModel.setEntityNo(entityNo[0]);
                caseTransferModel.setCaseNo(caseNo[0]);
                if (Objects.nonNull(userModelMap.get(k))) {
                    caseTransferModel.setCurrentCollectorCode(userModelMap.get(k).getHandCode());
                    caseTransferModel.setCurrentCollectorRealName(userModelMap.get(k).getRealName());
                } else if (Objects.nonNull(orgOutMap.get(k))) {
                    caseTransferModel.setCurrentCollectorCode(orgOutMap.get(k).getDivisionCode());
                    caseTransferModel.setCurrentCollectorRealName(orgOutMap.get(k).getOutOrgName());
                }
                showTransferList.add(caseTransferModel);
            });
        } else {//分案
            dealWithDistributeData(hasDistributedMode, ruleCode, batchNumber, queueAllocatedRecMap, userModel);
        }
        return showTransferList;
    }

    /**
     * 案件转派预览/分案
     *
     * @param hasDistributedMode
     * @param ruleCode
     * @param batchNumber
     * @param queueAllocatedRecMap
     */
    public void dealWithDistributeData(List<AllotRunningModel> hasDistributedMode, RuleCode ruleCode, String batchNumber, Map<String, MonthAllocatedRecord> queueAllocatedRecMap, UserModel curentUserModel) {
        //所有经办
        List<UserModel> allUser = managementClient.getAllUser();
        Map<String, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getHandCode, Function.identity(), (key1, key2) -> key2));
        //所有外包机构
        List<OrgOutModel> allOrgOut = managementClient.getAllOrgOut();
        Map<String, OrgOutModel> orgOutMap = allOrgOut.stream().collect(Collectors.toMap(OrgOutModel::getDivisionCode, Function.identity(), (key1, key2) -> key2));
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        List<CaseInfo> outerCaseInfoList = new ArrayList<>();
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
                    CaseInfoRecord caseInfoRecord;
                    if (Objects.nonNull(caseInfo.getCaseInfoRecords()) && !caseInfo.getCaseInfoRecords().isEmpty()) {
                        caseInfoRecord = caseInfo.getCaseInfoRecords().get(0);
//                        caseInfoRecord.setTimeModified(new Date());
//                        caseInfoRecord.setNoteBook(null);
//                        caseTurnRecord.setLastDeptId(caseInfoRecord.getDeptId());
//                        caseTurnRecord.setLastDeptName(caseInfoRecord.getDeptName());
//                        caseTurnRecord.setLastCollectorId(caseInfoRecord.getCurrentCollectorId());
//                        caseTurnRecord.setLastCollectorName(caseInfoRecord.getCurrentCollectorRealName());
//                        caseTurnRecord.setLastCollectorCode(caseInfoRecord.getCurrentCollectorCode());
                        //分案完成后，当前经办就是前经办
//                        caseInfo.setPriorGroupCode(userModel.getDeptCode());
//                        caseInfo.setPriorHandlerCode(userModel.getHandCode());
                    } else {
                        caseInfoRecord = new CaseInfoRecord();
//                        caseInfoRecord.setTimeCreated(new Date());
                        //待分配案件池分案，所选队列为非外包队列则将分配后的经办设置进前手
                        if(!isOuter){
//                            caseInfo.setPriorGroupCode(userModel.getDeptCode());
//                            caseInfo.setPriorHandlerCode(userModel.getHandCode());
                        }
                    }
                    if (isOuter) {
                        caseInfoRecord.setCurrentCollectorId(orgOutModel.getId());
                        //caseInfoRecord.setCurrentCollectorCode(orgOutModel.getDivisionCode());
                        caseInfoRecord.setCurrentCollectorRealName(orgOutModel.getOutOrgName());
//                        caseInfo.setOutsourceId(orgOutModel.getId());
//                        caseInfo.setDivisionCode(orgOutModel.getDivisionCode());
//                        caseInfo.setOutsourceName(orgOutModel.getOutOrgName());
                        caseInfo.setEntrustDate(new Date());
                        outerCaseInfoList.add(caseInfo);
                        caseTurnRecord = initOuterCaseTurnRecord(caseTurnRecord, caseInfo, orgOutModel, TurnType.MANUAL);
                    } else {
                        caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
                       // caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
                        caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
                        caseInfoRecord.setDeptId(userModel.getDeptId());
                        //caseInfoRecord.setDeptCode(userModel.getDeptCode());
                        //caseInfoRecord.setDeptNo(userModel.getDeptNo());
                       // caseInfoRecord.setDeptName(userModel.getDeptName());
                        caseTurnRecord = initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, TurnType.MANUAL);
                    }
                    //公共信息设置
                    setPublicMessage(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode, batchNumber, userModelMap, orgOutMap);
                    caseTurnRecord = initCaseTurnRecord(caseTurnRecord, caseInfo, curentUserModel, caseInfoRecord, TurnType.MANUAL);
                    caseInfoRecord.setCaseInfo(caseInfo);
                    caseTurnRecords.add(caseTurnRecord);
                    caseInfoRecords.add(caseInfoRecord);
                    caseInfos.add(caseInfo);
                }
            }
        }
        ArrayList<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
        monthAllocatedRecRepository.saveAll(monthAllocatedRecords);
        caseTurnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
        caseTurnRecordRepository.saveAll(caseTurnRecords);
        caseInfoRepository.saveAll(caseInfos);
        caseInfoRecordRepository.saveAll(caseInfoRecords);
        if(!outerCaseInfoList.isEmpty()){
            syncOuterQueueDataService.syncOuterQueueData(outerCaseInfoList);
        }
    }

    /**
     * @param optFlag 转派true|待分配分案false
     * @Description 查询需要分案的账户信息
     **/
    public List<CaseSimpleModel> getCaseSimpleModel(List<Long> caseIds, Boolean optFlag) {
        List<CaseSimpleModel> caseSimpleModelList = new ArrayList<>();
        Iterable<CaseInfo> all = caseInfoRepository.findAll(QCaseInfo.caseInfo.id.in(caseIds));
        all.forEach(e -> {
            CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
            caseSimpleModel.setId(e.getId());
            caseSimpleModel.setCaseNumber(e.getCaseNumber());
//            caseSimpleModel.setEntityId(e.getEntityId());
//            caseSimpleModel.setCaseMoney(e.getCaseMoney());
//            caseSimpleModel.setOverdueAmount(e.getOverdueAmount());
//            caseSimpleModel.setReasonCode(e.getReasonCode());
//            caseSimpleModel.setPriorHandlerCode(e.getPriorHandlerCode());
//            caseSimpleModel.setRecombinationState(e.getRecombinationState());
            caseSimpleModelList.add(caseSimpleModel);
        });
        return caseSimpleModelList;
    }

    /**
     * 电催案件转派流转记录
     *
     * @param caseTurnRecord
     * @param caseInfo
     * @param userModel
     * @param caseInfoRecord
     * @param turnType
     * @return
     */
    public CaseTurnRecord initCaseTurnRecord(CaseTurnRecord caseTurnRecord, CaseInfo caseInfo, UserModel userModel, CaseInfoRecord caseInfoRecord, TurnType turnType) {
        Date now = new Date();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        //流转动作
        caseTurnRecord.setTurnType(turnType);
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO);
        //流转属性
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        caseTurnRecord.setOperatorId(Constants.SYSTEM_ID);
        caseTurnRecord.setDeptId(userModel.getDeptId());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        return caseTurnRecord;
    }

    /**
     * @Description 外包流转记录处理(手动分案)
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
        //caseTurnRecord.setTurnSource(TurnSource.OUTER);
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_OUT);
        caseTurnRecord.setCaseTurnTime(new Date());
//        caseTurnRecord.setTimeCreated(new Date());
//        caseTurnRecord.setCompanyCode(caseInfo.getCompanyCode());
        //caseTurnRecord.setBatchNumber(caseInfo.getBatchNumber());
//        caseTurnRecord.setPersonalNo(caseInfo.getPersonal().getPersonalNo());
//        caseTurnRecord.setEntityId(caseInfo.getEntityId());
//        caseTurnRecord.setIdType(caseInfo.getPersonal().getIdType());
        if (org.apache.commons.lang3.StringUtils.isNotBlank(caseInfo.getBatchNumber())) {
            //caseTurnRecord.setMonth(caseInfo.getBatchNumber().substring(4, 6));
        }
        caseTurnRecord.setDeptId(orgOutModel.getId());
//        caseTurnRecord.setDeptNo(orgOutModel.getDivisionCode());
        caseTurnRecord.setDeptName(orgOutModel.getOutOrgName());
        caseTurnRecord.setCurrentCollectorId(orgOutModel.getId());
        caseTurnRecord.setCurrentCollectorName(orgOutModel.getOutOrgName());
//        caseTurnRecord.setCurrentCollectorCode(orgOutModel.getDivisionCode());
        caseTurnRecord.setTurnType(turnType);
        return caseTurnRecord;
    }

    private void setPublicMessage(CaseInfo caseInfo, CaseTurnRecord caseTurnRecord, CaseInfoRecord caseInfoRecord, RuleCode ruleCode, String batchNumber, Map<String, UserModel> allUser, Map<String, OrgOutModel> allOrgOut) {
//        caseTurnRecord.setDistributeReason("手动分案");
//        caseTurnRecord.setQueueCode(ruleCode.getRuleCode());
//        caseTurnRecord.setQueueName(ruleCode.getRuleName());
//        caseTurnRecord.setRuleCategory(ruleCode.getRuleCategory());
       // caseTurnRecord.setCaseMoney(caseInfo.getCaseMoney());
//        caseInfoRecord.setTimeCreated(new Date());
        //caseTurnRecord.setAfterQueueCode(ruleCode.getRuleCode());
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
        //处理时间误差一秒的问题
//        Date date = queueDistributeService.dealWithLockDate(caseInfo.getPayDate(), ruleCode);
//        if(Objects.nonNull(date)){
//            String fomratterDate = ZwDateUtil.fomratterDate(date, "yyyy-MM-dd HH:mm:ss");
//            try {
//                caseInfo.setLockTime(ZwDateUtil.getFormatDateTime(fomratterDate));
//            } catch (ParseException e) {
//                logger.error(e.getMessage(), e);
//            }
//        }
        caseInfo.setRuleCode(ruleCode.getRuleCode());
//        caseInfo.setQueueName(ruleCode.getRuleName());
//        caseInfo.setChannelCode(ruleCode.getRuleCategory());
//        switch (ruleCode.getRuleCategory()) {
//            case SELF:
////                caseInfoRecord.setCollectionType(DepartmentType.TEL);
//                break;
//            case LAWSUIT:
////                caseInfoRecord.setCollectionType(DepartmentType.LEGAL);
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
        //caseInfoRecord.setIsRepairShare(CommonState.DISABLED);
        //重置抢案共享状态
        //caseInfoRecord.setIsRobShare(CommonState.DISABLED);
    }


    /**
     * 电催团队案件池转派
     *
     * @param request
     * @param userModel
     * @param flag      是否是转派预览
     * @param optFlag   电催团队案件池转派true|案件管理待分配分案false
     */
    public List<CaseTransferModel> allotCase(TransferCaseRequest request, UserModel userModel, Boolean flag, Boolean optFlag) {
        if (!flag) {
            if (optFlag) {
                logger.info("案件转派开始:{}", LocalDateUtils.getDateStr());
            } else {
                logger.info("待分配手动分案开始:{}", LocalDateUtils.getDateStr());
            }
        }
        Optional<RuleCode> queue = ruleCodeRepository.findById(request.getQueueId());
        if (queue.isPresent()) {
            /*
             * 查找需要转派的案件信息
             **/
            List<CaseSimpleModel> caseSimpleModelList = getCaseSimpleModel(request.getCaseIds(), optFlag);
            /*
             * 过滤分案开关 如果用户的分案开关为关闭状态，则不分配
             * 过滤用户状态，如果用户状态为停用，则不分配
             **/
//            RuleCategory ruleCategory = queue.get().getRuleCategory();
//            List<Handle> handleList = new ArrayList<>();
            //if(Objects.equals(RuleCategory.OUTER, ruleCategory)){
               // List<OrgOutModel> orgOutByIds = managementClient.getOrgOutByIds(request.getHandleSet().stream().map(HandleAddRequest::getAgentId).collect(Collectors.toList()));
                //Map<Long,OrgOutModel> collectMap = orgOutByIds.stream().filter(x -> Objects.equals(x.getStatus(), 0)).collect(Collectors.toMap(OrgOutModel::getId,model->model));
//                if (!request.getHandleSet().isEmpty()) {
//                    request.getHandleSet().forEach(model -> {
//                        if(collectMap.containsKey(model.getAgentId())){
//                            Handle handle = new Handle();
//                            BeanUtils.copyProperties(model, handle);
//                            handleList.add(handle);
//                        }
//                    });
//                }
//            }else{
//                List<UserModel> userModelList = managementClient.getUserById(request.getHandleSet().stream().map(HandleAddRequest::getAgentId).collect(Collectors.toList()));
//                Map<Long, UserModel> collect = userModelList.stream().filter(user -> user.getUserStatus().equals(CommonState.ENABLED)).collect(Collectors.toMap(UserModel::getUserId, user -> user));
//                if (!CollectionUtils.isEmpty(request.getHandleSet())) {
//                    request.getHandleSet().forEach(model -> {
//                        if (Objects.nonNull(collect.get(model.getAgentId()))) {
//                            Handle handle = new Handle();
//                            BeanUtils.copyProperties(model, handle);
//                            handle.setTimeModified(new Date());
//                            handle.setUpdateName(userModel.getRealName());
//                            handleList.add(handle);
//                        }
//                    });
//                }
//            }
//            List<Handle> handlers = handleList.stream().filter(handler -> Objects.equals(handler, SwitchState.OPEN)).collect(Collectors.toList());
            List<Handle> handlers = new ArrayList<>();
            if (handlers.isEmpty()) {
                if (optFlag) {
                    logger.info("经办信息为空，无法转派");
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "经办信息为空，无法转派");
                } else {
                    logger.info("经办信息为空，无法待分配手动分案");
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "经办信息为空，无法待分配手动分案");
                }
            }
            /*
             * 根据实体ID分组，以实体分配 保证同一个实体分配给同一个催收员
             **/
            Map<String, List<CaseSimpleModel>> caseMap = caseSimpleModelList.stream().filter(model -> Objects.nonNull(model.getEntityId()))
                    .collect(Collectors.groupingBy(CaseSimpleModel::getEntityId));
            /*
             * 为方便后续分配操作，将Map转为Model,并处理配平方式
             **/
            List<EntityModel> entityModelList = queueDistributeService.mapToEntity(caseMap, request.getBalanceDimension());
            int distributeSize = entityModelList.size();
            BigDecimal distributeMoney = entityModelList.stream().map(EntityModel::getEntityOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            /*
             * 非延滞账户不参与配平,则在实体分配金额中去除非延滞账户金额
             **/
            if (Objects.equals(request.getState(), State.NO)) {
                queueDistributeService.dealBalanceDimension(entityModelList, request.getBalanceDimension());
            }
            /*
             * 分配数据模型
             **/
            LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
            Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
            for (Handle handle : handlers) {
                AllotRunningModel preExecution = new AllotRunningModel();
               // preExecution.setCollectorCode(handle.getHandCode());
//                preExecution.setFixedCount(handle.getFixedCount());
//                preExecution.setProportion(handle.getProportion());
                distributeModels.add(preExecution);
            }
            /*
             * 查找经办月度已分案记录，为方便后续计算操作 放到Map容器中。把已分配数值放到分配模型中，便于后期计算分配
             */
            //List<String> collectorCodes = handlers.stream().map(Handle::getHandCode).collect(Collectors.toList());
            List<String> collectorCodes = new ArrayList<>();
            BooleanBuilder allotBuilder = new BooleanBuilder();
            QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
            allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear())).and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
                    .and(qQueueAllocatedRec.handleCode.in(collectorCodes));
            List<MonthAllocatedRecord> monthAllocatedRecords = IterableUtils.toList(monthAllocatedRecRepository.findAll(allotBuilder));
            if (monthAllocatedRecords.size() > 0) {
                monthAllocatedRecords.forEach(record -> {
                    queueAllocatedRecMap.put(record.getHandleCode(), record);
                    AllotRunningModel preExecution = distributeModels.stream().filter(allotRunningModel -> Objects.equals(record.getHandleCode(), allotRunningModel.getCollectorCode())).findFirst().get();
                    preExecution.setMonthAllocateCount(record.getAllocatedNumber());
                    preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
                });
            }
            //查询经办下已分配的账户到的实体ID 如果当前分配的实体与当前所设置经办名下的账户实体ID一致 则分配给同一个经办
            Map<String, String> debtMap = queueDistributeService.getDebtSimpleModelExcludeCaseId(collectorCodes, request.getCaseIds());
            List<EntityModel> debtEntityList = Lists.newArrayList(entityModelList);
            for (EntityModel entityModel : debtEntityList) {
                String agentCode = debtMap.get(entityModel.getEntityId());
                if (Objects.isNull(agentCode)) {
                    continue;
                }
                AllotRunningModel allotRunningModel = distributeModels.stream().filter(x -> Objects.equals(x.getCollectorCode(), agentCode)).findFirst().get();
                List<EntityModel> modelList = allotRunningModel.getEntityModelList();
                modelList.add(entityModel);
                allotRunningModel.setEntityModelList(modelList);
                allotRunningModel.setAllocatedAmount(allotRunningModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                allotRunningModel.setAllocatedCount(allotRunningModel.getAllocatedCount() + 1);
                logger.info("共债处理经办code:{},实体ID:{}", agentCode, entityModel.getEntityId());
                entityModelList.remove(entityModel);
                allotCaseService.addAllotMonthRecord(queueAllocatedRecMap, entityModel, allotRunningModel.getCollectorCode());
            }
            if (request.getDistributionMode().equals(DistributionMode.NEW_AVERAGE)) {
                switch (request.getBalanceWay()) {
                    case NUMBER:
                        allotCaseService.allotByAverageNumber(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, distributeSize);
                        break;
                    case AMOUNT:
                        allotCaseService.allotByAverageAmount(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, distributeMoney);
                        break;
                    default:
                        break;
                }
            } else if (request.getDistributionMode().equals(DistributionMode.FIXED_RATIO)) {
                switch (request.getBalanceWay()) {
                    case NUMBER:
                        allotCaseService.allotByFixedNumber(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap);
                        break;
                    case AMOUNT:
                        allotCaseService.allotByFixedAmount(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap);
                        break;
                    default:
                        break;
                }
            } else {
                int allocatedSum = 0;
                BigDecimal allocatedAmount = BigDecimal.ZERO;
                if (monthAllocatedRecords.size() > 0) {
                    allocatedSum = monthAllocatedRecords.stream().mapToInt(MonthAllocatedRecord::getAllocatedNumber).sum();
                    allocatedAmount = monthAllocatedRecords.stream().map(MonthAllocatedRecord::getAllocatedAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                }
                int total = entityModelList.size() + allocatedSum;
                //平均数量
                int monthAllocateCount = total / handlers.size() == 0 ? 1 : total / handlers.size();
                //平均金额
                BigDecimal divide = entityModelList.stream().map(EntityModel::getEntityOverdueAmount).reduce(allocatedAmount, BigDecimal::add).divide(BigDecimal.valueOf(entityModelList.size()), BigDecimal.ROUND_FLOOR);
                switch (request.getBalanceWay()) {
                    case NUMBER:
                        allotCaseService.allotByMonthAverageNumber(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, monthAllocateCount, divide);
                        break;
                    case AMOUNT:
                        allotCaseService.allotByMonthAverageAmount(distributeModels, entityModelList, handlers, request.getChangeHandType(), queueAllocatedRecMap, divide);
                        break;
                    default:
                        break;
                }
            }
            List<CaseTransferModel> caseTransferModels = this.interiorTelCaseTransferService.dealDistributeResult(distributeModels, queue.get(), queueAllocatedRecMap, flag, userModel);
            if (!flag) {
                if (optFlag) {
                    logger.info("案件转派结束:{}", LocalDateUtils.getDateStr());
                } else {
                    logger.info("待分配手动分案结束:{}", LocalDateUtils.getDateStr());
                }
            }
            return caseTransferModels;
        }
        return null;
    }
}
