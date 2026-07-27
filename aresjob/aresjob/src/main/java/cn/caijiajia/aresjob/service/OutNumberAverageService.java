package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.*;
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
public class OutNumberAverageService extends ManualAllotCase{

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
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private NumberAverageAlgorithmImpl numberAverageAlgorithmImpl;
    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private PlcCaseInfoRecordExtendMapper plcCaseInfoRecordExtendMapper;

    @Autowired
    private NumberAverageService numberAverageService;

    @Autowired
    private CaseAuthService caseAuthService;

    @Override
    public LinkedList<AllotRunningModel> allotMajor(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType) {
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
            preExecution.setRandomValue(Math.random());
            distributeModels.add(preExecution);
        }
        // 根据催收员当月此规则码下累计分案金额将催收员按金额由小到大排序。
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount).thenComparing(AllotRunningModel::getRandomValue));
        log.info("户数均分新逻辑，金额维度：{}", amountType);
        //新逻辑 蛇形分配
        numberAverageAlgorithmImpl.allocatedCaseForNumberAvg(caseInfoLinkedList, distributeModels);
        log.info("规则码案件分配结束,金额维度:{},结束时间:{}", amountType, LocalDateUtils.getDateStr());
        return distributeModels;
    }

    @Override
    LinkedList<AllotRunningModel> allotMajor(DistributeContext context) {
        return null;
    }

    @Override
    public LinkedList<AllotRunningModel> allotAssist(List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType) {
        return numberAverageService.allotAssist(caseInfoList, needAllotUsers, amountType);
    }

    @Override
    public void saveMajor(PlcRuleCode ruleCode, UserModel operator, List<AllotRunningModel> allocatedUsers, TurnType turnType){
        //所有经办
        Map<Long, UserModel> userModelMap = allotCaseService.getAllUserModel(allocatedUsers);
        List<PlcCaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<PlcCaseInfo> caseInfos = new ArrayList<>();
        List<Long> caseInfoRecordId = new ArrayList<>();
        allocatedUsers = allocatedUsers.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        for (AllotRunningModel runDistributeModel : allocatedUsers) {
            List<PlcCaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(userModel)) {
                continue;
            }
            List<String> caseNumberList = caseInfoList.stream().map(PlcCaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
            Map<String, PlcCaseInfoRecord> caseInfoRecordMap = allotCaseService.optionalCaseNumberPresent(caseNumberList);
            log.info("催收员：{},分配到案件数量：{}", userModel.getRealName(), caseInfoList.size());
            caseInfoList.stream().forEach(caseInfo -> {
                PlcCaseInfoRecord caseInfoRecord = new PlcCaseInfoRecord();
                caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
                caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
                caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
                caseInfoRecord.setCurrentDeptId(userModel.getDeptId());
                caseInfoRecord.setDeptCode(userModel.getDeptCode());
                caseInfoRecord.setDeptName(userModel.getDeptName());
                caseInfoRecord.setOperatorId(operator.getUserId());
                caseInfoRecord.setOperatorRealName(operator.getRealName());
                caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
                PlcCaseTurnRecord caseTurnRecord = buildTurnRecord(caseInfo, operator, caseInfoRecord, turnType, TurnGoal.SHIFT_TO, TurnProperty.MAJOR);
                //公共信息设置
                setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord);
                caseInfos.add(caseInfo);
                caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
                // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
                PlcCaseInfoRecord caseInfoRecordDb = caseInfoRecordMap.get(caseInfo.getCaseNumber());
                if (caseInfoRecordDb != null) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    caseInfoRecordId.add(caseInfoRecordDb.getId());
                    //有主催信息 记录转出流水
                    if (caseInfoRecordDb.getCurrentCollectorId() != null) {
                        caseTurnRecords.add(buildTurnRecord(caseInfo, operator, caseInfoRecordDb, turnType, TurnGoal.SHIFT_OUT, TurnProperty.MAJOR));
                        sendMsgNotice(caseInfoRecordDb.getCaseNumber(), caseInfoRecordDb.getCurrentCollectorId(), caseInfo.getCustomerName());
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                //先转出再转入
                caseTurnRecords.add(caseTurnRecord);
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
        caseTurnRecords.forEach(plcCaseTurnRecordMapper::insertSelective);
        log.info("规则码{},案件流转流水入库完成");
        caseInfos.stream().forEach(caseInfo->{
            plcCaseInfoExtMapper.updateCaseInfoRuleCode(caseInfo.getRuleCode(),caseInfo.getRuleCategory(),caseInfo.getRuleName(),caseInfo.getAllocatedStatus(),caseInfo.getCaseNumber());
        });
        log.info("规则码{},客户信息更新完成");
        //分案信息
        insertCaseInfoRecords.stream().forEach(plcCaseInfoRecord->{
            plcCaseInfoRecord.setDistributeTime(new Date());
            plcCaseInfoRecord.setCreatedAt(new Date());
            plcCaseInfoRecord.setUpdatedAt(new Date());
            plcCaseInfoRecordMapper.insertSelective(plcCaseInfoRecord);
        });
        log.info("规则码{},分案信息入库完成");
        if (!updatedCaseInfoRecords.isEmpty()) {
            updatedCaseInfoRecords.stream().forEach(plcCaseInfoRecord->{
                PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
                plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(plcCaseInfoRecord.getCaseNumber());
                plcCaseInfoRecord.setDistributeTime(new Date());
                plcCaseInfoRecord.setCreatedAt(new Date());
                plcCaseInfoRecord.setUpdatedAt(new Date());
                plcCaseInfoRecordMapper.updateByExampleSelective(plcCaseInfoRecord,plcCaseInfoRecordExample);
            });
            plcCaseInfoRecordExtendMapper.deleteByRecordIdList(caseInfoRecordId);
            log.info("规则码{},分案信息更新完成");
        }
        //水平越权
        if(!updatedCaseInfoRecords.isEmpty()){
            insertCaseInfoRecords.addAll(updatedCaseInfoRecords);
        }
        caseAuthService.tryInitCaseAuthByCaseInfoRecord(insertCaseInfoRecords);
    }

    public void setPublicResource(PlcCaseInfo caseInfo, PlcCaseTurnRecord caseTurnRecord, PlcCaseInfoRecord caseInfoRecord) {
        //流转流水
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        caseTurnRecord.setLeaveDueDate(caseInfo.getEntrustEndDate());
        // 客户信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED.name());
        //分案信息
        caseInfoRecord.setRuleCategory(caseInfo.getRuleCategory());
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        caseInfoRecord.setCaseExpireDate(null);
    }

    @Override
    public void saveAssist(UserModel operator, List<AllotRunningModel> allocatedUsers, Integer assistDays, String amountType){
        numberAverageService.saveAssist(operator, allocatedUsers, assistDays, amountType);
    }


    public PlcCaseTurnRecord buildTurnRecord(PlcCaseInfo caseInfo,
                                                UserModel userModel,
                                                PlcCaseInfoRecord caseInfoRecord,
                                                TurnType turnType,
                                                TurnGoal turnGoal,
                                             TurnProperty turnProperty) {
        PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
        Date now = new Date();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        //流转动作
        caseTurnRecord.setTurnType(turnType.name());
        //流转类型
        caseTurnRecord.setTurnGoal(turnGoal.name());
        //流转属性
        caseTurnRecord.setTurnProperty(turnProperty.name());
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setLeaveDueDate(caseInfo.getEntrustEndDate());
        if (TurnProperty.MAJOR.name().equals(turnProperty.name())) {
            caseTurnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        }else {
            caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        }
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        return caseTurnRecord;
    }

    public Date assistCaseExpireDate(Date caseExpireDate, Integer assistDays) {
        Date now = new Date();
        Date assistDate = DateUtil.offsetDay(now, assistDays - 1);
        //如果留案到期日期为空，就是直接分配到协催，协催到期日期正常计算
        if (Objects.isNull(caseExpireDate)) {
            return assistDate;
        } else {
            // 若协催到期日大于当前案件留案到期日，则同留案到期日期
            if (assistDate.after(caseExpireDate)) {
                assistDate = caseExpireDate;
            }
        }
        return assistDate;
    }

}
