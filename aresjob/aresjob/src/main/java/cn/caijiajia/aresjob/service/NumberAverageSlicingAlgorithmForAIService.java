package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.job.context.DistributeContext;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NumberAverageSlicingAlgorithmForAIService extends ManualAllotCase{


    @Autowired
    private AiCaseDistributeService aiCaseDistributeService;

    @Override
    public LinkedList<AllotRunningModel> allotMajor(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType) {


        return null;
    }

    @Override
    public LinkedList<AllotRunningModel> allotMajor(DistributeContext context) {
        LinkedList<AllotRunningModel> needAllotUsers = context.getNeedAllotUsers();
        List<PlcCaseInfo> caseInfoList = context.getCaseInfoList();
        String ruleCode = context.getRuleCode().getRuleCode();
        //other
        LinkedList<PlcCaseInfo> otherList = new LinkedList<>();
        //轮次
        int count = 0;
        //案件根据逾期天数分类
        Map<Long, LinkedList<PlcCaseInfo>> caseInfoMap = caseInfoList.stream()
                .collect(Collectors.groupingBy(PlcCaseInfo::getOverdueDays, Collectors.toCollection(LinkedList::new)));
        //逾期天数切片
        Set<Long> overdueDays = caseInfoMap.keySet();

        overdueDays.stream().sorted(Long::compareTo);
        LinkedList<Long> overdueDaysLinkedList = new LinkedList<>(overdueDays);
        LinkedList<Long> dayList = new LinkedList<>();
        LinkedList<AllotRunningModel> needAllot = needAllotUsers.stream().filter(AllotRunningModel::getAllocatedFlag).collect(Collectors.toCollection(LinkedList::new));
        //切片循环list
        for (int i = 0; i < overdueDays.size(); i++) {
            dayList.add((i % 2 == 0) ? overdueDaysLinkedList.pollFirst() : overdueDaysLinkedList.pollLast());
        }
        //所有切片都不足一轮 || 所有经办都已达分配上限
        while (CollectionUtils.isNotEmpty(dayList)){
            //当前轮次分配的切片
            Long first = dayList.pollFirst();
            //当前轮次分配的案件
            LinkedList<PlcCaseInfo> caseInfoLinkedList = caseInfoMap.get(first);
            needAllot = needAllot.stream().filter(AllotRunningModel::getAllocatedFlag).collect(Collectors.toCollection(LinkedList::new));
            // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
            if (caseInfoLinkedList.size() < needAllot.size() || CollectionUtils.isEmpty(needAllot)) {
                // 当前切片案件不足一轮案件收进other切片
                otherList.addAll(caseInfoLinkedList);
            } else {
                // 进行轮询分案
                count = allocatedCaseForSlicingAlgorithm(caseInfoLinkedList, needAllot, count);
                //是否存在 已达规则码上限的经办
                long aiTransferManual = needAllot.stream().filter(AllotRunningModel::getAiTransferManualFlag).count();
                if(aiTransferManual > 0){
                    Long caseCount = getCaseCount(caseInfoMap);
                    needAllot = aiCaseDistributeService.checkDistributeModel(needAllot, caseCount.intValue());
                    //过滤之后没有经办,剩余案件全部放入other,下轮退出切片循环
                    if (CollectionUtils.isEmpty(needAllot)) {
                        otherListPutAll(otherList, caseInfoMap);
                    }
                }
                if (CollectionUtils.isNotEmpty(caseInfoLinkedList)) {
                    //切片继续循环
                    dayList.add(first);
                }
            }
        }

        //other切片
        if (CollectionUtils.isNotEmpty(otherList)) {
            log.info("-----------------------other切片开始分案--------------------------------------");
            allocatedCaseForOther(otherList, needAllot, count);
        }

        //兜底
        if (CollectionUtils.isNotEmpty(otherList)) {
            log.info("-----------------------剩余案件开始分案--------------------------------------");
            // 将剩余未分配案件（排序不变）依次分配用户
            int round = otherList.size();
            // 将所有本次参与分配的用户按【分案系数】降序排序
            needAllot = needAllotUsers.stream().sorted(Comparator.comparing(AllotRunningModel::getProportion).reversed())
                    .collect(Collectors.toCollection(LinkedList::new));
            outer:
            for (int i = 0; i < round; i++) {
                needAllot = needAllot.stream().filter(v -> !v.getAiTransferManualFlag())
                        .collect(Collectors.toCollection(LinkedList::new));
                if (CollectionUtils.isNotEmpty(needAllot)) {
                    for (AllotRunningModel runDistributeModel : needAllot) {
                        PlcCaseInfo caseInfo = otherList.pollFirst();
                        if (null == caseInfo) {
                            break outer;
                        }
                        distribute(runDistributeModel, caseInfo);
                    }
                }else {
                    break;
                }
            }
        }
        return needAllotUsers;
    }

    private void otherListPutAll(LinkedList<PlcCaseInfo> otherList, Map<Long, LinkedList<PlcCaseInfo>> caseInfoMap) {
        Collection<LinkedList<PlcCaseInfo>> values = caseInfoMap.values();
        values.forEach(v -> otherList.addAll(v));
    }

    private Long getCaseCount(Map<Long, LinkedList<PlcCaseInfo>> caseInfoMap) {
        Collection<LinkedList<PlcCaseInfo>> values = caseInfoMap.values();
        return values.stream().mapToLong(LinkedList::size).sum();
    }


    /**
     * 常规轮次
     * @param caseInfoLinkedList
     * @param count
     * @return
     */
    private int allocatedCaseForSlicingAlgorithm(LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                                 LinkedList<AllotRunningModel> waitAllotModelList,
                                                 int count) {
        if (count % 2 == 0) {
            //案件降序 经办升序
            caseInfoLinkedList.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount).reversed());
            waitAllotModelList.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        } else {
            //案件升序 经办降序
            caseInfoLinkedList.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount));
            waitAllotModelList.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount).reversed());
        }
        for (AllotRunningModel runDistributeModel : waitAllotModelList) {
            PlcCaseInfo caseInfo = caseInfoLinkedList.pollFirst();
            distribute(runDistributeModel, caseInfo);
        }
        count++;
        return count;
    }


    /**
     * other切片
     * @param caseInfoLinkedList
     * @param waitAllotModelList
     * @param count
     * @return
     */
    private int allocatedCaseForOther(LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                      LinkedList<AllotRunningModel> waitAllotModelList,
                                      int count) {
        //循环分配次数
        int round = caseInfoLinkedList.size();
        outer: for (int i = 0; i < round; i++) {
            // 存在other切片，对案件进行重新分配
            if (count % 2 == 0) {
                //案件根据逾期天数、逾期金额降序  经办已分配逾期天数均值、已分配逾期金额均值升序
                caseInfoLinkedList.sort(Comparator.comparing(PlcCaseInfo::getOverdueDays)
                        .thenComparing(PlcCaseInfo::getTotalOverdueAmount).reversed());

                waitAllotModelList = waitAllotModelList.stream().filter(AllotRunningModel::getAllocatedFlag)
                        .sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage)
                                .thenComparing(AllotRunningModel::getAmountAverage))
                        .collect(Collectors.toCollection(LinkedList::new));
            } else {
                //案件根据逾期天数、逾期金额升序  经办已分配逾期天数均值、已分配逾期金额均值降序
                caseInfoLinkedList.sort(Comparator.comparing(PlcCaseInfo::getOverdueDays)
                        .thenComparing(PlcCaseInfo::getTotalOverdueAmount));
                waitAllotModelList = waitAllotModelList.stream().filter(AllotRunningModel::getAllocatedFlag)
                        .sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage)
                                .thenComparing(AllotRunningModel::getAmountAverage).reversed())
                        .collect(Collectors.toCollection(LinkedList::new));
            }
            if (CollectionUtils.isNotEmpty(waitAllotModelList)) {
                for (AllotRunningModel allotRunningModel: waitAllotModelList) {
                    PlcCaseInfo caseInfo = caseInfoLinkedList.pollFirst();
                    if(caseInfo == null){
                        //案件分配完成 退出循环
                        break outer;
                    }
                    distribute(allotRunningModel, caseInfo);
                }
                count++;
            }else {
                //经办都已到分配上限，退出循环
                break;
            }
            long aiTransferManual = waitAllotModelList.stream().filter(AllotRunningModel::getAiTransferManualFlag).count();
            if(aiTransferManual > 0){
                waitAllotModelList = aiCaseDistributeService.checkDistributeModel(waitAllotModelList, caseInfoLinkedList.size());
            }
        }
        return count;
    }


    private void distribute(AllotRunningModel runDistributeModel, PlcCaseInfo caseInfo) {
        log.info("切片算法,规则码:{},案件分配,客户号:{},逾期天数:{}, 逾期金额:{},分配催收员:{},案件累计金额:{}",
                runDistributeModel.getRuleCode(),
                caseInfo.getCaseNumber(),
                caseInfo.getOverdueDays(),
                caseInfo.getTotalOverdueAmount(), runDistributeModel.getHandleId(), runDistributeModel.getAllocatedAmount());
        //此次已分配的案件数量和案件金额
        runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
        runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
        List<PlcCaseInfo> alloted = runDistributeModel.getCaseInfo();
        alloted.add(caseInfo);
        runDistributeModel.setCaseInfo(alloted);
        runDistributeModel.setAllocatedOverdueDays(runDistributeModel.getAllocatedOverdueDays() + caseInfo.getOverdueDays().intValue());
        Integer overdueDayAverage = new BigDecimal(runDistributeModel.getAllocatedOverdueDays())
                .divide(new BigDecimal(runDistributeModel.getAllocatedCount()), 0, RoundingMode.HALF_UP)
                .intValue();
        runDistributeModel.setOverdueDayAverage(overdueDayAverage);

        BigDecimal amountAverage = runDistributeModel.getAllocatedAmount()
                .divide(new BigDecimal(runDistributeModel.getAllocatedCount()), 2, RoundingMode.HALF_UP);
        runDistributeModel.setAmountAverage(amountAverage);
        runDistributeModel.setStockCount(runDistributeModel.getStockCount() + 1);
        runDistributeModel.setAiTransferManualFlag(runDistributeModel.getStockCount() >= runDistributeModel.getAiTransferManualLimit());
        // 当前经办已分配数量 >= 本轮应分配数据，则将当前经办剔除
        if (runDistributeModel.getAllocatedCount() >= (runDistributeModel.getThisCaseCount())) {
            log.info("切片算法,规则码：{},经办：{},已经达到应分配案件数:{}", runDistributeModel.getRuleCode(), runDistributeModel.getHandleId(), runDistributeModel.getThisCaseCount());
            runDistributeModel.setAllocatedFlag(false);
        }
    }



    @Override
    public LinkedList<AllotRunningModel> allotAssist(List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType) {


        return null;
    }


    @Override
    public void saveAssist(UserModel operator, List<AllotRunningModel> allocatedUsers, Integer assistDays, String amountType){



    };



}
