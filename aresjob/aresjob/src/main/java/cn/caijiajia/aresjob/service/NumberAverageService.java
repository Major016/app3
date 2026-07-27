package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.RuleCategory;
import cn.caijiajia.aresjob.enums.TurnGoal;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.enums.TurnType;
import cn.caijiajia.aresjob.feign.ares.AresFeignClient;
import cn.caijiajia.aresjob.job.context.DistributeContext;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.service.auth.CaseAuthService;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NumberAverageService extends ManualAllotCase{

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private NumberAverageAlgorithmImpl numberAverageAlgorithmImpl;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private PlcTaskLogService plcTaskLogService;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Autowired
    private PlcAiCaseTurnRecordMapper plcAiCaseTurnRecordMapper;

    @Autowired
    private CaseAuthService caseAuthService;

    @Override
    public LinkedList<AllotRunningModel> allotMajor(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType) {
        //待提需求
        //return numberAverageAlgorithmImpl.execute(ruleCode, caseInfoList, needAllotUsers);
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), DateUtil.date());
        // 案件数量
        int distributeSize = caseInfoList.size();
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> allotCaseService.getAmountByRuleCode(amountType, (PlcCaseInfo) caseInfo)).reversed()).collect(Collectors.toList());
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
            preExecution.setAmountType(amountType);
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
        numberAverageAlgorithmImpl.allocatedCaseForNumberAvg(caseInfoLinkedList, distributeModels);
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        return distributeModels;
    }

    @Override
    LinkedList<AllotRunningModel> allotMajor(DistributeContext context) {
        return null;
    }

    @Override
    public LinkedList<AllotRunningModel> allotAssist(List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType) {
        log.info("规则码开始分案,金额维度:{},案件数量：{},开始时间:{}", amountType, caseInfoList.size(), DateUtil.date());
        // 案件数量
        int distributeSize = caseInfoList.size();
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> allotCaseService.getAmountByRuleCode(amountType, (PlcCaseInfo) caseInfo)).reversed()).collect(Collectors.toList());
        LinkedList<PlcCaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //参与分案的经办分案系数之和
        needAllotUsers = needAllotUsers.stream().filter(v -> v.getProportion().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
        BigDecimal allHandleProportion = needAllotUsers.stream().map(PlcUser::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, BigDecimal.ROUND_HALF_UP);
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap = new HashMap<>();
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
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            preExecution.setAmountType(amountType);
            distributeModels.add(preExecution);
        }
        // 根据催收员当月此规则码下累计分案金额将催收员按金额由小到大排序。
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount));
        log.info("户数均分新逻辑，金额维度：{}", amountType);
        //新逻辑 蛇形分配
        numberAverageAlgorithmImpl.allocatedCaseForNumberAvg(caseInfoLinkedList, distributeModels);
        log.info("规则码案件分配结束,金额维度:{},结束时间:{}", amountType, LocalDateUtils.getDateStr());
        return distributeModels;
    }


    @Override
    public void saveAssist(UserModel operator, List<AllotRunningModel> allocatedUsers, Integer assistDays, String amountType){
        //所有经办
        Map<Long, UserModel> userModelMap = allotCaseService.getAllUserModel(allocatedUsers);
        List<PlcCaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        allocatedUsers = allocatedUsers.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        for (AllotRunningModel runDistributeModel : allocatedUsers) {
            List<PlcCaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(userModel)) {
                continue;
            }
            List<String> caseNumberList = caseInfoList.stream().map(PlcCaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
            Map<String, PlcCaseInfoRecord> caseInfoRecordMap = allotCaseService.optionalCaseNumberPresent(caseNumberList);
            log.info("金额维度：{},催收员：{},分配到案件数量：{}", amountType, userModel.getRealName(), caseInfoList.size());
            caseInfoList.stream().forEach(caseInfo -> {
                PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
                PlcCaseInfoRecord caseInfoRecord = caseInfoRecordMap.get(caseInfo.getCaseNumber());
                // 判断当前案件是否有协催信息，有协催信息再记入一条转出流水
                if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
                    caseTurnRecords.add(buildTurnRecord(caseInfo, operator, caseInfoRecord, TurnType.MANUAL, TurnGoal.SHIFT_OUT, TurnProperty.ASSIST));
                    sendMsgNotice(caseInfoRecord.getCaseNumber(), caseInfoRecord.getAssistCollectorId(), caseInfo.getCustomerName());
                }
                caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
                caseInfoRecord.setAssistCollectorId(userModel.getUserId());
                caseInfoRecord.setAssistCollectorRealName(userModel.getRealName());
                caseInfoRecord.setAssistDeptId(userModel.getDeptId());
                caseInfoRecord.setAssistDeptCode(userModel.getDeptCode());
                caseInfoRecord.setAssistDeptName(userModel.getDeptName());
                caseInfoRecord.setOperatorId(operator.getUserId());
                caseInfoRecord.setOperatorRealName(operator.getRealName());
                caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
                caseInfoRecord.setUpdatedAt(new Date());
                //委外取案件委外到期日,非委外取主催留案到期日
                Date caseExpireDate = RuleCategory.OUTER.name().equals(caseInfo.getRuleCategory()) ? caseInfo.getEntrustEndDate() : caseInfoRecord.getCaseExpireDate();
                caseInfoRecord.setAssistCaseExpireDate(assistCaseExpireDate(caseExpireDate, assistDays));
                //协催到期日期
                caseTurnRecord = buildTurnRecord(caseInfo, operator, caseInfoRecord, TurnType.MANUAL,TurnGoal.SHIFT_TO, TurnProperty.ASSIST);
                caseTurnRecords.add(caseTurnRecord);
                updatedCaseInfoRecords.add(caseInfoRecord);
            });
        }
        caseTurnRecords.forEach(plcCaseTurnRecordMapper::insert);
        updatedCaseInfoRecords.forEach(v -> {
            plcCaseInfoRecordMapper.updateByPrimaryKey(v);
        });
        //水平越权
        caseAuthService.tryInitCaseAuthByCaseInfoRecord(updatedCaseInfoRecords);
    }


}
