package cn.fintecher.fplms.service.service.casedistribute.allotv2.handler;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.utils.AlgorithmUtils;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AverageSlicingHanlder
 *
 * @author: feiyang.duan
 * @date: 2022年10月25日16:40:23
 * @description: 电催户数均分切片算法执行器
 */
@Component
@Slf4j
public class TelAverageSlicingHandler extends AlgorithmAbstractHandler {

    @SuppressWarnings("unchecked")
    @Override
    public List<AllotRunningModel> dealAllot(AllotInputDTO allotInputDTO) {
        RuleCodeAlgorithm ruleCodeAlgorithm;
        if (StringUtils.isNotBlank(allotInputDTO.getAmountType())) {
            ruleCodeAlgorithm = new RuleCodeAlgorithm();
            ruleCodeAlgorithm.setRuleCode(allotInputDTO.getRuleCode());
            ruleCodeAlgorithm.setAmountType(allotInputDTO.getAmountType());
        } else {
            ruleCodeAlgorithm = super.getAlgorithm(allotInputDTO.getRuleCode());
        }
        return this.distributeCase(allotInputDTO.getCaseInfoList(), allotInputDTO.getDistributeModels(), ruleCodeAlgorithm);
    }

    private LinkedList<AllotRunningModel> distributeCase(List<CaseInfo> caseInfoList, LinkedList<AllotRunningModel> distributeModelList, RuleCodeAlgorithm ruleCodeAlgorithm) {
        // 根据逾期天数对所有的案件进行归并，把逾期天数相同的案件当作一个切片
        Map<Integer, List<CaseInfo>> caseInfoMap = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> this.getAmountByAlgorithm((CaseInfo) caseInfo, ruleCodeAlgorithm)).reversed()).collect(Collectors.toMap(CaseInfo::getOverdueDays, caseInfo -> {
            List<CaseInfo> caseInfos = new ArrayList<>();
            caseInfos.add(caseInfo);
            return caseInfos;
        }, (List<CaseInfo> value1, List<CaseInfo> value2) -> {
            value1.addAll(value2);
            return value1;
        }));


        // 切片集合
        Set<Integer> daySet = caseInfoMap.keySet();
        List<Integer> dayList = daySet.stream().sorted().collect(Collectors.toList());
        LinkedList<Integer> dayLinkedList = new LinkedList<>(dayList);
        log.info("逾期天数排序：{}", dayLinkedList);
        // 分片数量
        int totalSlicingNum = caseInfoMap.keySet().size();

        log.info("-----------------------按轮次分配切片开始分案--------------------------------------");
        // other切片里案件
        LinkedList<CaseInfo> otherList = new LinkedList<>();
        Map<Integer, LinkedList<CaseInfo>> surplusCaseMap = new HashMap<>(dayLinkedList.size());
        // 分配次数
        int count = 0;
        for (int i = 0; i < totalSlicingNum; i++) {

            /*
             * 1.对切片进行排序,排序方向一大一小，最终结果例如：1,9,2,8,3,7,4,6,5
             * 2.切片排序完成后，对切片内根据分配金额进行排序
             * 3.每轮起始，将每个经办当前轮次的分配案件数上限进行重置
             * 4.对于切片内排完顺序的案件，进行切片分案
             */

            Integer day = (i % 2 == 0) ? dayLinkedList.pollFirst() : dayLinkedList.pollLast();
            log.info("当前循环：{}, day:{}", i, day);

            if (null != day) {
                //log.info("切片算法,规则码:{},切片:{},待分配案件数:{},待分配人数:{}", ruleCodeAlgorithm.getRuleCode(), day, caseInfoMap.get(day).size(), distributeModelList.size());
                // 按照分案次数进行排序
                LinkedList<CaseInfo> caseInfoLinkedList = new LinkedList<>(caseInfoMap.get(day));

                // 将每个经办当前轮次的分配案件数上限进行重置
                this.resetModels(distributeModelList, caseInfoLinkedList);

                // 当前分片进行分案
                count = this.allocatedCaseForSlicingAlgorithm(caseInfoLinkedList, distributeModelList, ruleCodeAlgorithm, day, otherList, surplusCaseMap, count);
            }
        }


        if (!otherList.isEmpty()) {
            //案件降序
            otherList.sort(Comparator.comparing(CaseInfo::getOverdueDays).thenComparing(caseInfo -> this.getAmountByAlgorithm(caseInfo, ruleCodeAlgorithm)).reversed());
            log.info("-----------------------ruleCode={},other切片开始分案--------------------------------------", ruleCodeAlgorithm.getRuleCode());

            // other切片，对案件进行再次分配
            this.allocatedCaseForOther(otherList, distributeModelList, ruleCodeAlgorithm, count);
            log.info("-----------------------ruleCode={},other切片结束分案--------------------------------------", ruleCodeAlgorithm.getRuleCode());
        }

        if (!otherList.isEmpty()) {

            log.info("-----------------------ruleCode={},最后剩余案件开始分案--------------------------------------", ruleCodeAlgorithm.getRuleCode());

            // 还有剩余的未分配案件
            // 将所有本次参与分配的用户按【分案系数】降序排序
            distributeModelList.sort(Comparator.comparing(AllotRunningModel::getProportion).reversed().thenComparing(AllotRunningModel::getAllocatedAmount));

            // 将剩余未分配案件（排序不变）依次分配用户
            outer:
            if (!otherList.isEmpty()) {
                otherList.sort(Comparator.comparing(caseInfo -> this.getAmountByAlgorithm((CaseInfo) caseInfo, ruleCodeAlgorithm)).reversed());
                int lastListSize = otherList.size();
                for (int i = 0; i < lastListSize; i++) {
                    for (AllotRunningModel runDistributeModel : distributeModelList) {
                        CaseInfo caseInfo = otherList.pollFirst();
                        if (null == caseInfo) {
                            break outer;
                        }
                        distribute(runDistributeModel, caseInfo, ruleCodeAlgorithm);
                    }
                }
            }
        }
        log.info("-----------------------ruleCode={},最后剩余案件结束分案--------------------------------------", ruleCodeAlgorithm.getRuleCode());

        distributeModelList.forEach(distribute -> {

            BigDecimal allocatedAmountAvg = BigDecimal.ZERO;
            if (!distribute.getCaseInfo().isEmpty()) {
                allocatedAmountAvg = distribute.getAllocatedAmount().divide(new BigDecimal(distribute.getCaseInfo().size()), 2, RoundingMode.HALF_UP);
            }
            log.info("切片算法结束,规则码:{},案件分配结束,分配催收员:{},分案系数:{},案件累计金额:{},案件数:{},新分配件均:{}", ruleCodeAlgorithm.getRuleCode(), distribute.getHandleId(), distribute.getProportion(), distribute.getAllocatedAmount(), distribute.getCaseInfo().size(), allocatedAmountAvg);
        });

        return distributeModelList;
    }

    /**
     * 普通切片内部分案
     *
     * @param caseInfoLinkedList  可分配案件
     * @param distributeModelList 分配模型
     * @return
     */
    private int allocatedCaseForSlicingAlgorithm(LinkedList<CaseInfo> caseInfoLinkedList, LinkedList<AllotRunningModel> distributeModelList, RuleCodeAlgorithm algorithm, Integer day, LinkedList<CaseInfo> otherList, Map<Integer, LinkedList<CaseInfo>> surplusCaseMap, int count) {
        out:
        while (!CollectionUtils.isEmpty(caseInfoLinkedList)) {
            // 分配一开始，首先判断可分配经办数是否为0(代表经过前n次循环，所有经办都分配到足额案件),则跳出循环
            List<AllotRunningModel> canDistributeList = distributeModelList.stream().filter(model -> model.getAllocatedFlag() && model.getCurrentSlicingNum() < model.getCurrentSlicingLimitNum()).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(canDistributeList)) {
                break out;
            }
            // 判断：“待分配案件数”小于“可分配经办数”，若为true跳出循环,把剩下案件放入other分片
            if (caseInfoLinkedList.size() < canDistributeList.size()) {
                break out;
            }
            // 分配完一轮后，进行新一轮分配后，对于经办已分配的案件金额进行重新排序
            if (count % 2 == 0) {
                distributeModelList.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
            } else {
                distributeModelList.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount).reversed());
            }
            for (AllotRunningModel model : distributeModelList) {
                if (model.getAllocatedFlag() && model.getCurrentSlicingNum() < model.getCurrentSlicingLimitNum()) {
                    CaseInfo caseInfo = (count % 2 == 0) ? caseInfoLinkedList.pollFirst() : caseInfoLinkedList.pollLast();
                    // caseInfo=null代表案件分配完了，需要结束循环
                    if (caseInfo == null) {
                        break out;
                    }
                    distribute(model, caseInfo, algorithm);
                    if (caseInfoLinkedList.isEmpty()) {
                        break out;
                    }
                }
            }
            count++;
        }
        // 处理剩余案件
        if (!caseInfoLinkedList.isEmpty()) {
            surplusCaseMap.put(day, caseInfoLinkedList);
        }

        if (!caseInfoLinkedList.isEmpty()) {
            otherList.addAll(caseInfoLinkedList);
        }
        return count;
    }

    /**
     * other切片内部分配
     *
     * @param caseInfoLinkedList 可分配案件
     * @param distributeModels   分配模型
     * @return
     */
    private int allocatedCaseForOther(LinkedList<CaseInfo> caseInfoLinkedList, LinkedList<AllotRunningModel> distributeModels, RuleCodeAlgorithm algorithm, int count) {

        List<AllotRunningModel> waitAllotModelList;
        waitAllotModelList = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(waitAllotModelList)) {
            return count;
        }
        while(CollectionUtils.isNotEmpty(caseInfoLinkedList)) {
            if (count % 2 == 0) {//偶数轮升序
                waitAllotModelList = waitAllotModelList.stream().filter(AllotRunningModel::getAllocatedFlag).sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage)).collect(Collectors.toList());
            } else {//奇数轮降序
                waitAllotModelList = waitAllotModelList.stream().filter(AllotRunningModel::getAllocatedFlag).sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage).reversed()).collect(Collectors.toList());
            }
            if (CollectionUtils.isEmpty(waitAllotModelList)) {
                return count;
            }
            for (AllotRunningModel model : waitAllotModelList) {
                CaseInfo caseInfo = (count % 2 == 0) ? caseInfoLinkedList.pollFirst() : caseInfoLinkedList.pollLast();
                distribute(model, caseInfo, algorithm);
            }
            count++;
        }
        return count;
    }


    /**
     * 把选中的案件分配到经办头上
     */
    private void distribute(AllotRunningModel model, CaseInfo caseInfo, RuleCodeAlgorithm algorithm) {
        String ruleCode = algorithm.getRuleCode();
        log.info("切片算法,规则码:{},案件分配,客户号:{},逾期天数:{}, 分配金额:{},分配催收员:{},个人已分配累计金额:{}", ruleCode, caseInfo.getCaseNumber(), caseInfo.getOverdueDays(), this.getAmountByAlgorithm(caseInfo, algorithm), model.getHandleId(), model.getAllocatedAmount().add(this.getAmountByAlgorithm(caseInfo,algorithm)));

        // 此次已分配的案件数量和案件金额
        model.setAllocatedCount(model.getAllocatedCount() + 1);
        model.setAllocatedAmount(model.getAllocatedAmount().add(this.getAmountByAlgorithm(caseInfo, algorithm)));
        // 把此案件放入经办案件池子
        model.getCaseInfo().add(caseInfo);

        model.setAllocatedOverdueDays(model.getAllocatedOverdueDays() + caseInfo.getOverdueDays());
        Integer overdueDayAverage = new BigDecimal(model.getAllocatedOverdueDays()).divide(new BigDecimal(model.getAllocatedCount()), 0, RoundingMode.HALF_UP).intValue();
        model.setOverdueDayAverage(overdueDayAverage);

        BigDecimal amountAverage = model.getAllocatedAmount().divide(new BigDecimal(model.getAllocatedCount()), 4, RoundingMode.HALF_UP);
        model.setAmountAverage(amountAverage);

        // 更新经办当前轮次分配数量
        model.setCurrentSlicingNum(model.getCurrentSlicingNum() + 1);
        // 当前经办已分配数量 >= 本轮应分配数据，则将当前经办剔除
        if (model.getAllocatedCount() >= (model.getThisCaseCount())) {
            log.info("切片算法,规则码：{},经办：{},已经达到应分配案件数:{}", model.getRuleCode(), model.getHandleId(), model.getThisCaseCount());
            model.setAllocatedFlag(false);
        }
    }

    private void resetModels(LinkedList<AllotRunningModel> distributeModelList, LinkedList<CaseInfo> caseInfoLinkedList) {
        // 计算总分案系数
        BigDecimal totalProportion = distributeModelList.stream().map(AllotRunningModel::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add);

        // 设置当前分片分案数0,分案上限=分片案件总数*(个人系数/总系数)
        distributeModelList.forEach(model -> {
            model.setCurrentSlicingNum(0);
            int limit = model.getProportion().compareTo(BigDecimal.ZERO) > 0 ? model.getProportion().multiply(new BigDecimal(caseInfoLinkedList.size())).divide(totalProportion, 0, RoundingMode.DOWN).intValue() : 0;
            model.setCurrentSlicingLimitNum(limit);
        });
    }

    private BigDecimal getAmountByAlgorithm(CaseInfo caseInfo, RuleCodeAlgorithm ruleCodeAlgorithm) {
        return AlgorithmUtils.getAmountByAmountType(caseInfo, ruleCodeAlgorithm.getAmountType());
    }


}
