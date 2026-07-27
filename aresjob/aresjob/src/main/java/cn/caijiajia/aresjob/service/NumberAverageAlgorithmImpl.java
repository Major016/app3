package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcMonthAllocatedRecMapper;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class NumberAverageAlgorithmImpl implements CaseAllotAlgorithm {


    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcTaskLogService plcTaskLogService;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private RuleCodeAlgorithmService ruleCodeAlgorithmService;

    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;


    @Override
    public LinkedList<AllotRunningModel> execute(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers) {
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), DateUtil.date());
        // 案件数量
        int distributeSize = caseInfoList.size();
        PlcRuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeAlgorithmService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> allotCaseService.getAmountByRuleCode(ruleCodeAlgorithm.getAmountType(), (PlcCaseInfo) caseInfo)).reversed()).collect(Collectors.toList());
        LinkedList<PlcCaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //参与分案的经办分案系数之和
        needAllotUsers = needAllotUsers.stream().filter(v -> v.getProportion().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
        BigDecimal allHandleProportion = needAllotUsers.stream().map(PlcUser::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, BigDecimal.ROUND_HALF_UP);
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        List<Long> collectorCodes = needAllotUsers.stream().map(PlcUser::getId).collect(Collectors.toList());
        List<PlcMonthAllocatedRec> monthAllocatedRecords = plcTaskLogService.findMonthAllocatedRecords(ruleCode.getRuleCode(), collectorCodes);
        Map<Long, PlcMonthAllocatedRec> collect = monthAllocatedRecords.stream().collect(Collectors.toMap(k -> k.getUserId(), v -> v, (v1, v2) -> v1));

        for (PlcUser user : needAllotUsers) {
            AllotRunningModel preExecution = new AllotRunningModel();
            //经办本次分案数量, 个人系数 * 案件数量 / 总系数
            BigDecimal multiply = user.getProportion().multiply(new BigDecimal(distributeSize)).divide(allHandleProportion, 4, BigDecimal.ROUND_HALF_UP).setScale(4, BigDecimal.ROUND_HALF_UP);
            int thisLoanInfoCount = multiply.intValue();
            preExecution.setThisCaseCount(thisLoanInfoCount);
            if (thisLoanInfoCount == 0) {
                preExecution.setFlag(true);
            }
            preExecution.setHandleId(user.getId());
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            preExecution.setAmountType(ruleCodeAlgorithm.getAmountType());
            PlcMonthAllocatedRec record = collect.get(user.getId());
            preExecution.setMonthAllocatedRecord(record);
            if (Objects.nonNull(record)) {
                preExecution.setMonthAllocateCount(record.getAllocatedNumber());
                preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
            }
            preExecution.setRandomValue(Math.random());
            distributeModels.add(preExecution);
        }
        // 根据催收员当月此规则码下累计分案金额将催收员按金额由小到大排序。
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount).thenComparing(AllotRunningModel::getRandomValue));
        log.info("规则码:{}新逻辑,第一次排序:{}", distributeModels);
        log.info("户数均分新逻辑，规则码：{}", ruleCode.getRuleCode());
        //新逻辑 蛇形分配
        log.info("当前执行户数均分,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
        allocatedCaseForNumberAvg(caseInfoLinkedList, distributeModels);
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        return distributeModels;
    }

    public void allocatedCaseForNumberAvg(LinkedList<PlcCaseInfo> caseInfoLinkedList, LinkedList<AllotRunningModel> distributeModels) {
        while(!caseInfoLinkedList.isEmpty()){
            List<AllotRunningModel> allotRunningModels = distributeModels.stream().filter(v -> !v.getFlag()).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(allotRunningModels)) {
                break;
            }
            for (AllotRunningModel runDistributeModel : allotRunningModels) {
                PlcCaseInfo caseInfo = caseInfoLinkedList.pollFirst();
                if (Objects.isNull(caseInfo)) {
                    break;
                }
                allotCase(caseInfo, runDistributeModel);
            }
            Collections.reverse(distributeModels);
        }
        //处理剩余案件
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        // 2.最后剩余的案件均撒，排除系数为0的不分
        while (!caseInfoLinkedList.isEmpty()) {
            for (AllotRunningModel runDistributeModel : distributeModels) {
                //分案系数为0的不分
                if (runDistributeModel.getProportion().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                PlcCaseInfo caseInfo = caseInfoLinkedList.pollFirst();
                if (Objects.isNull(caseInfo)) {
                    break ;
                }
                allotCase(caseInfo, runDistributeModel);
            }
            Collections.reverse(distributeModels);
        }
    }


    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    @Override
    public void saveAllotCaseInfo(PlcRuleCode ruleCode, Long taskLogId, UserModel operator, List<PlcUser> allUsers, List<AllotRunningModel> allocatedUsers) {
        //所有经办
        Map<Long, UserModel> userModelMap = allotCaseService.getAllUserModel(allocatedUsers);
        List<PlcCaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<PlcCaseInfo> caseInfos = new ArrayList<>();
        allocatedUsers = allocatedUsers.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        for (AllotRunningModel runDistributeModel : allocatedUsers) {
            List<PlcCaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(userModel)) {
                continue;
            }
            List<String> caseNumberList = caseInfoList.stream().map(PlcCaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
            Map<String, PlcCaseInfoRecord> caseInfoRecordMap = allotCaseService.optionalCaseNumberPresent(caseNumberList);
            log.info("分案规则码：{},催收员：{},分配到案件数量：{}", ruleCode.getRuleCode(), userModel.getRealName(), caseInfoList.size());
            caseInfoList.stream().forEach(caseInfo -> {
                PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
                PlcCaseInfoRecord caseInfoRecord = new PlcCaseInfoRecord();
                caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
                caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
                caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
                caseInfoRecord.setCurrentDeptId(userModel.getDeptId());
                caseInfoRecord.setDeptCode(userModel.getDeptCode());
                caseInfoRecord.setDeptName(userModel.getDeptName());
                caseInfoRecord.setOperatorId(0L);
                caseInfoRecord.setOperatorRealName("system");
                caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
                caseTurnRecord = allotCaseService.initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, TurnType.AUTOMATIC);

                //公共信息设置
                allotCaseService.setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);
                caseInfos.add(caseInfo);
                caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
                caseTurnRecords.add(caseTurnRecord);
                // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
                if (caseInfoRecordMap.get(caseInfo.getCaseNumber()) != null) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    //有主催信息 记录转出流水
                    PlcCaseInfoRecord caseInfoRecordDb = caseInfoRecordMap.get(caseInfo.getCaseNumber());
                    if (caseInfoRecordDb.getCurrentCollectorId() != null) {
                        caseTurnRecords.add(allotCaseService.shiftOutCaseTurnRecord(caseInfoRecordDb));
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
            });
            PlcMonthAllocatedRec monthAllocatedRecord = runDistributeModel.getMonthAllocatedRecord();
            if (Objects.nonNull(monthAllocatedRecord)) {
                monthAllocatedRecord.setUpdatedAt(new Date());
                if (Objects.nonNull(monthAllocatedRecord.getId())) {
                    plcMonthAllocatedRecMapper.updateByPrimaryKeySelective(monthAllocatedRecord);
                }else {
                    plcMonthAllocatedRecMapper.insert(monthAllocatedRecord);
                }
            }

        }
        //案件流转流水
        caseTurnRecords.stream().forEach(caseTurnRecord->{
            caseTurnRecord.setCaseTurnTime(new Date());
            caseTurnRecord.setCreatedAt(new Date());
            caseTurnRecord.setUpdatedAt(new Date());
            caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
            plcCaseTurnRecordMapper.insertSelective(caseTurnRecord);
        });
        log.info("规则码{},案件流转流水入库完成", ruleCode.getRuleCode());
        //修改案件信息
        caseInfos.stream().forEach(caseInfo->{
            plcCaseInfoExtMapper.updateCaseInfoRuleCode(caseInfo.getRuleCode(),caseInfo.getRuleCategory(),caseInfo.getRuleName(),caseInfo.getAllocatedStatus(),caseInfo.getCaseNumber());
        });
        log.info("规则码{},客户信息更新完成", ruleCode.getRuleCode());
        //分案信息
        insertCaseInfoRecords.stream().forEach(plcCaseInfoRecord->{
            plcCaseInfoRecord.setDistributeTime(new Date());
            plcCaseInfoRecord.setCreatedAt(new Date());
            plcCaseInfoRecord.setUpdatedAt(new Date());
            plcCaseInfoRecordMapper.insertSelective(plcCaseInfoRecord);
        });
        log.info("规则码{},分案信息入库完成", ruleCode.getRuleCode());
        if (!updatedCaseInfoRecords.isEmpty()) {
            updatedCaseInfoRecords.stream().forEach(plcCaseInfoRecord->{
                PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
                plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(plcCaseInfoRecord.getCaseNumber());
                plcCaseInfoRecord.setDistributeTime(new Date());
                plcCaseInfoRecord.setCreatedAt(new Date());
                plcCaseInfoRecord.setUpdatedAt(new Date());
                plcCaseInfoRecordMapper.updateByExampleSelective(plcCaseInfoRecord,plcCaseInfoRecordExample);
            });
            log.info("规则码{},分案信息更新完成", ruleCode.getRuleCode());
        }
        // 分案结果信息
        List<PlcCaseInfoRecord> allCaseInfoRecord = insertCaseInfoRecords.stream().sequential().collect(Collectors.toCollection(() -> updatedCaseInfoRecords));
        allotCaseService.saveAllotResultDetails(allCaseInfoRecord);
        log.info("规则码{},分案结果信息入库完成", ruleCode.getRuleCode());
        allotCaseService.saveCollectionDetail(allUsers, taskLogId, ruleCode);
        log.info("规则码{},催收资源明细入库完成", ruleCode.getRuleCode());
    }



    private void allotCase(PlcCaseInfo caseInfo, AllotRunningModel runDistributeModel){
        //此次已分配的案件数量和案件金额
        runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
        runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(allotCaseService.getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo)));
        List<PlcCaseInfo> alloted = runDistributeModel.getCaseInfo();
        alloted.add(caseInfo);
        runDistributeModel.setAmountType(runDistributeModel.getAmountType());
        // 月度记录
        PlcMonthAllocatedRec monthAllocatedRecord = runDistributeModel.getMonthAllocatedRecord();
        if (Objects.nonNull(monthAllocatedRecord)) {
            monthAllocatedRecord.setAllocatedNumber(monthAllocatedRecord.getAllocatedNumber() + 1);
            monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount().add(allotCaseService.getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo)));
        }else {
            PlcMonthAllocatedRec newMonthAllocatedRecord = new PlcMonthAllocatedRec();
            newMonthAllocatedRecord.setRuleCode(runDistributeModel.getRuleCode());
            newMonthAllocatedRecord.setUserId(runDistributeModel.getHandleId());
            newMonthAllocatedRecord.setHandleCode(runDistributeModel.getCollectorCode());
            newMonthAllocatedRecord.setAllocatedYear(LocalDateUtils.getCurrentYear());
            newMonthAllocatedRecord.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
            newMonthAllocatedRecord.setAllocatedAmount(allotCaseService.getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo));
            newMonthAllocatedRecord.setAllocatedNumber(1);
            newMonthAllocatedRecord.setTurnProperty(TurnProperty.MAJOR.name());
            newMonthAllocatedRecord.setCreatedAt(new Date());
            runDistributeModel.setMonthAllocatedRecord(newMonthAllocatedRecord);
        }
        // 当前经办已分配数量 == 本次应分配数量 将分配标识置为true
        if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
            runDistributeModel.setFlag(true);
        }
    }

}
