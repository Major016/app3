package cn.fintecher.fplms.service.service.casedistribute.impl;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.service.casedistribute.CaseAllotAlgorithm;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 户数均分（切片算法不考虑存量）算法
 *
 * @author xiongzixuan
 */
@Service
@Slf4j
public class NumberAverageSliceNoStockAlgorithmImpl implements CaseAllotAlgorithm {


    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;


    @Override
    public LinkedList<AllotRunningModel> execute(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers) {
        // 过滤分案系数为0的经办且转换用户数据 user -> !BigDecimal.ZERO.equals(user.getProportion())
        LinkedList<User> users = needAllotUsers.stream()
                .filter(user -> BigDecimal.ZERO.compareTo(user.getProportion()) != 0)
                .collect(Collectors.toCollection(LinkedList::new));
        if (CollectionUtils.isEmpty(users)) {
            return Lists.newLinkedList();
        }
        // 待分配案件过滤没有主催经办的案件
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
        List<String> filterCaseNumbers = caseInfoRecordRepository.findCaseNumbers(caseNumbers);
        caseInfoList = caseInfoList.stream().filter(e -> !filterCaseNumbers.contains(e.getCaseNumber())).collect(Collectors.toList());
        // 初始化分案数据模型
        LinkedList<AllotRunningModel> allUser = initDistributeModel(caseInfoList, users, ruleCode);
        // 分案
        allot(caseInfoList, allUser);
        return allUser;
    }

    /**
     * 手工分配
     * @param ruleCode
     * @param caseInfoList
     * @param needAllotUsers 过滤后的经办
     * @return
     */
    public LinkedList<AllotRunningModel> executeForManual(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers) {
        // 过滤分案系数为0的经办且转换用户数据 user -> !BigDecimal.ZERO.equals(user.getProportion())
        LinkedList<User> users = needAllotUsers.stream()
                .filter(user -> BigDecimal.ZERO.compareTo(user.getProportion()) != 0)
                .collect(Collectors.toCollection(LinkedList::new));
        if (CollectionUtils.isEmpty(users)) {
            return Lists.newLinkedList();
        }
        // 初始化分案数据模型
        LinkedList<AllotRunningModel> allUser = initDistributeModel(caseInfoList, users, ruleCode);
        // 分案
        allot(caseInfoList, allUser);
        return allUser;
    }


    /**
     * 初始化分案数据
     *
     * @param caseInfoList
     * @param users
     * @param ruleCode
     * @return
     */
    private LinkedList<AllotRunningModel> initDistributeModel(List<CaseInfo> caseInfoList, LinkedList<User> users, RuleCode ruleCode) {
        //参与分案的经办分案系数之和
        BigDecimal totalProportion = users.stream()
                .map(User::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        // 初次分案前对所有经办进行乱序排列
        Collections.shuffle(users);
        return users.stream()
                .map(user -> buildAllotRunningModel(user, totalProportion, caseInfoList.size(), ruleCode))
                .collect(Collectors.toCollection(LinkedList::new));
    }


    /**
     * 构建分案模型
     *
     * @param user
     * @param totalProportion
     * @param totalCaseNumber
     * @param ruleCode
     * @return
     */
    private AllotRunningModel buildAllotRunningModel(User user, BigDecimal totalProportion, Integer totalCaseNumber, RuleCode ruleCode) {
        // 应分配案件数=(待分配案件数 / 所有经办的分案系数和) * 经办分案系数
        BigDecimal multiply = new BigDecimal(totalCaseNumber).divide(totalProportion, 0, RoundingMode.DOWN).multiply(user.getProportion()).setScale(0, RoundingMode.DOWN);
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setThisCaseCount(multiply.intValue());
        allotRunningModel.setRuleCode(ruleCode.getRuleCode());
        allotRunningModel.setHandleId(user.getId());
        allotRunningModel.setCollectorCode(user.getEmployeeNumber());
        allotRunningModel.setProportion(user.getProportion());
        return allotRunningModel;
    }


    /**
     * 对经办进行分案
     *
     * @param waitAllotCaseInfos
     * @param allUser
     * @return
     */
    public LinkedList<AllotRunningModel> allot(List<CaseInfo> waitAllotCaseInfos, LinkedList<AllotRunningModel> allUser) {
        // 根据逾期天数对所有的案件进行归并，把逾期天数相同的案件当作一个切片
        Map<Integer, LinkedList<CaseInfo>> caseInfoMap = waitAllotCaseInfos.stream()
                .sorted(Comparator.comparing(CaseInfo::getTotalOverdueAmount))
                .collect(Collectors.groupingBy(CaseInfo::getOverdueDays, Collectors.toCollection(LinkedList::new)));
        // 切片集合排序,排序方向一小一大，最终结果例如：1,9,2,8,3,7,4,6,5
        LinkedList<Integer> slices = caseInfoMap.keySet().stream().sorted().collect(Collectors.toCollection(LinkedList::new));
        LinkedList<Integer> sliceList = Lists.newLinkedList();
        int size = slices.size();
        for (int i = 0; i < size; i++) {
            sliceList.add(i % 2 == 0 ? slices.pollFirst() : slices.pollLast());
        }
        // other切片里案件
        LinkedList<CaseInfo> otherList = Lists.newLinkedList();
        // 按切片分案
        boolean caseDesc = true;
        for (Integer slice : sliceList) {
            LinkedList<CaseInfo> sliceCaseInfos = caseInfoMap.get(slice);
            caseDesc = allot(sliceCaseInfos, allUser, otherList, caseDesc, true);
        }
        // 切片other分案
        allot(otherList, allUser, null, caseDesc, false);
        // 最后将还未分案完成的案件按分案系数分配给用户
        allotLast(otherList, allUser);
        Map<Long, List<String>> allUserMap = allUser.stream()
                .collect(Collectors.toMap(AllotRunningModel::getHandleId,
                        e -> e.getCaseInfo().stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList()),
                        (oldValue, newValue) -> oldValue));
        log.info("分案后经办数据:{}", JSON.toJSONString(allUserMap));
        return allUser.stream().filter(e -> !org.springframework.util.CollectionUtils.isEmpty(e.getCaseInfo())).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * 判断当前轮次是否可以分案
     *
     * @param caseInfos
     * @param waitAllotUsers
     * @param sliceAllot 正常切片还是切片other的标识
     * @return
     */
    private boolean canAllot(LinkedList<CaseInfo> caseInfos, LinkedList<AllotRunningModel> waitAllotUsers, boolean sliceAllot) {
        if (sliceAllot) {
            // 正常切片分案
            long handCount = waitAllotUsers.stream().filter(AllotRunningModel::getAllocatedFlag).count();
            return handCount!=0&&caseInfos.size() >= handCount;
        } else {
            // 切片other分案
            return CollectionUtils.isNotEmpty(waitAllotUsers);
        }
    }

    /**
     * 对当前轮次的案件和经办进行排序
     *
     * @param caseInfos
     * @param waitAllotUsers
     * @param caseDesc
     * @param sliceAllot 正常切片还是切片other的标识
     */
    private void caseAndUserSort(LinkedList<CaseInfo> caseInfos, LinkedList<AllotRunningModel> waitAllotUsers, boolean caseDesc, boolean sliceAllot) {
        if (sliceAllot) {
            // 正常切片分案
            if (caseDesc) {
                caseInfos.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
                waitAllotUsers.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
            } else {
                caseInfos.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount));
                waitAllotUsers.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount).reversed());
            }
        } else {
            // 切片other分案
            if (caseDesc) {
                caseInfos.sort(Comparator.comparing(CaseInfo::getOverdueDays).reversed().thenComparing(CaseInfo::getTotalOverdueAmount).reversed());
                waitAllotUsers.sort(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage));
            } else {
                caseInfos.sort(Comparator.comparing(CaseInfo::getOverdueDays).thenComparing(CaseInfo::getTotalOverdueAmount));
                waitAllotUsers.sort(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).reversed().thenComparing(AllotRunningModel::getAmountAverage).reversed());
            }
        }
    }


    /**
     * 按轮次进行分案
     *
     * @param caseInfos
     * @param allUser
     * @param otherList
     * @param caseDesc
     */
    private boolean allot(LinkedList<CaseInfo> caseInfos, LinkedList<AllotRunningModel> allUser, LinkedList<CaseInfo> otherList, boolean caseDesc, boolean sliceAllot) {
        if (CollectionUtils.isEmpty(caseInfos)) {
            return caseDesc;
        }
        // 获取待分配经办
        LinkedList<AllotRunningModel> waitAllotUsers = allUser.stream().filter(AllotRunningModel::getAllocatedFlag).collect(Collectors.toCollection(LinkedList::new));
        // 获取已分配经办
        allUser.removeAll(waitAllotUsers);
        boolean allotFlag = true;
        while (allotFlag) {
            // 判断是否可以分案
            if (!canAllot(caseInfos, waitAllotUsers, sliceAllot)) {
                break;
            }
            // 对当前轮次的案件和经办进行排序
            caseAndUserSort(caseInfos, waitAllotUsers, caseDesc, sliceAllot);
            // 当前轮次经办分配
            for (AllotRunningModel currentUser : waitAllotUsers) {
                CaseInfo caseInfo = caseInfos.pollFirst();
                allot(currentUser, caseInfo);
                // 如果经办达到案件上限，将该经办放入已分配经办中
                if (!currentUser.getAllocatedFlag()) {
                    allUser.add(currentUser);
                }
                if (CollectionUtils.isEmpty(caseInfos)) {
                    allotFlag = false;
                    break;
                }
            }
            // 一轮分配完后，过滤掉达到案件上限的经办并将排序标识置反
            waitAllotUsers = waitAllotUsers.stream().filter(AllotRunningModel::getAllocatedFlag).collect(Collectors.toCollection(LinkedList::new));
            caseDesc = !caseDesc;
        }
        // 将待分配经办加入已分配经办中
        allUser.addAll(waitAllotUsers);
        // 正常切片分案有案件不为空时，将案件放入other
        if (sliceAllot && CollectionUtils.isNotEmpty(caseInfos)) {
            otherList.addAll(caseInfos);
        }
        return caseDesc;
    }


    /**
     * 对最后剩余的分配给经办
     *
     * @param otherCaseInfos
     * @param allUser
     */
    private void allotLast(LinkedList<CaseInfo> otherCaseInfos, LinkedList<AllotRunningModel> allUser) {
        if (CollectionUtils.isEmpty(otherCaseInfos)) {
            return;
        }
        // 将所有本次参与分配的用户按【分案系数】降序排序
        allUser.sort(Comparator.comparing(AllotRunningModel::getProportion).reversed());
        // 分配剩余案件
        boolean allotFlag = true;
        while (allotFlag) {
            for (AllotRunningModel currentUser : allUser) {
                CaseInfo caseInfo = otherCaseInfos.pollFirst();
                allot(currentUser, caseInfo);
                if (CollectionUtils.isEmpty(otherCaseInfos)) {
                    allotFlag = false;
                    break;
                }
            }
        }
    }


    /**
     * 单个案件分配给经办
     *
     * @param currentUser
     * @param caseInfo
     */
    private void allot(AllotRunningModel currentUser, CaseInfo caseInfo) {
        //设置已分配的案件数量
        currentUser.getCaseInfo().add(caseInfo);
        currentUser.setAllocatedCount(currentUser.getAllocatedCount() + 1);
        // 设置已分配的逾期金额
        currentUser.setAllocatedAmount(currentUser.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
        // 设置已分配的逾期天数
        currentUser.setAllocatedOverdueDays(currentUser.getAllocatedOverdueDays() + caseInfo.getOverdueDays());
        // 设置已分配的逾期天数平均值
        Integer overdueDayAverage = new BigDecimal(currentUser.getAllocatedOverdueDays())
                .divide(new BigDecimal(currentUser.getAllocatedCount()), 0, RoundingMode.HALF_UP)
                .intValue();
        currentUser.setOverdueDayAverage(overdueDayAverage);
        // 设置已分配的逾期金额平均值
        BigDecimal amountAverage = currentUser.getAllocatedAmount()
                .divide(new BigDecimal(currentUser.getAllocatedCount()), 0, RoundingMode.HALF_UP);
        currentUser.setAmountAverage(amountAverage);
        // 当前经办已分配数量 >= 本轮应分配数据，则将当前经办剔除
        if (currentUser.getAllocatedCount() >= (currentUser.getThisCaseCount())) {
            currentUser.setAllocatedFlag(false);
        }
        log.info("当前经办:{},已分配案件:{},已分配金额:{},已分配逾期天数:{}", currentUser.getHandleId(), currentUser.getAllocatedCount(), currentUser.getAllocatedAmount(), currentUser.getAllocatedOverdueDays());

    }

}
