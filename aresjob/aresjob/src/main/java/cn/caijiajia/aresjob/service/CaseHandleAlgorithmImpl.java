package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.CaseInfoRecordCountDTO;
import cn.caijiajia.aresjob.model.PlcRecommendScoreInfoDTO;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CaseHandleAlgorithmImpl implements CaseAllotAlgorithm {

    @Autowired
    private Configs configs;

    //切片内平均案件数
    private static ThreadLocal<Integer> sliceAvgCount = new ThreadLocal<>();

    //切片内平均金额
    private static ThreadLocal<BigDecimal> sliceAvgAmount = new ThreadLocal<>();

    //切片逾期天数
    private static ThreadLocal<Long> LocalOverdueDays = new ThreadLocal<>();

    private static BigDecimal HUNDRED = new BigDecimal("100");

    private static Integer TWO = 2;

    private static Integer FOUR = 4;

    @Autowired
    PlcCaseInfoRecordService plcCaseInfoRecordService;

    @Autowired
    PlcRecommendScoreInfoService plcRecommendScoreInfoService;

    @Override
    public LinkedList<AllotRunningModel> execute(PlcRuleCode ruleCode, List<PlcCaseInfo> waitAllotCaseInfos, List<PlcUser> needAllotUsers) {
        //存量案件总金额、案件量
        CaseInfoRecordCountDTO countAndAmount = plcCaseInfoRecordService.findCountAndAmount(ruleCode.getRuleCode(), null, null);
        BigDecimal totalOverdueAmount = countAndAmount.getTotalOverdueAmount();
        BigDecimal count = countAndAmount.getCount();
        //待分配案件总金额、案件量
        BigDecimal reduce = waitAllotCaseInfos.stream().map(PlcCaseInfo::getTotalOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);//逾期天数切片合并
        BigDecimal size = new BigDecimal(waitAllotCaseInfos.size());
        //总量平均金额
        BigDecimal avgAmount = totalOverdueAmount.add(reduce).divide(new BigDecimal(needAllotUsers.size()), TWO, BigDecimal.ROUND_DOWN);
        //总量平均件数
        Integer avgCount = count.add(size).divide(new BigDecimal(needAllotUsers.size()), BigDecimal.ZERO.intValue(), BigDecimal.ROUND_DOWN).intValue();
        //逾期天数切片
        List<Long> overdueDays = waitAllotCaseInfos.stream().map(PlcCaseInfo::getOverdueDays).distinct().collect(Collectors.toList());
        //构建分案模型
        List<AllotRunningModel> allotRunningModels = buildAllotRunningModel(needAllotUsers, ruleCode, null);
        //过滤存量案件大于平均案件的经办
        List<AllotRunningModel> waitAllotUserUser = allotRunningModels.stream().filter(v -> v.getStockCount() < avgCount).collect(Collectors.toList());
        //切片循环分配
        overdueDays.forEach(overdueDay -> slice(waitAllotUserUser, waitAllotCaseInfos, ruleCode, overdueDay));
        //整体调整
        adjust(waitAllotUserUser, avgAmount, avgCount);
        return Lists.newLinkedList(waitAllotUserUser);

    }

    /**
     * 总体调整
     * @param waitAllotUserUser
     * @param avgAmount
     * @return
     */
    private List<AllotRunningModel> adjust(List<AllotRunningModel> waitAllotUserUser, BigDecimal avgAmount, Integer avgCount){
        //总体调整 使用总体差额、总体差额率
        updateDifference(waitAllotUserUser, avgAmount, avgCount);
        //件数调整
        countAdjust(waitAllotUserUser, avgAmount);
        //差额率调整
        log.info("考虑存量体调整前差额率：{}", waitAllotUserUser.stream().collect(Collectors.toMap(AllotRunningModel::getCollectorCode, AllotRunningModel::getDifferenceRate)));
        differenceRateAdjust(waitAllotUserUser, avgAmount);
        log.info("考虑存量整体调整后差额率：{}", waitAllotUserUser.stream().collect(Collectors.toMap(AllotRunningModel::getCollectorCode, AllotRunningModel::getDifferenceRate)));
        return waitAllotUserUser;
    }

    /**
     * 更新总体差额、总体差额率
     * @param allUser
     * @param avgAmount
     */
    private void updateDifference(List<AllotRunningModel> allUser, BigDecimal avgAmount, Integer avgCount) {
        allUser.forEach(v -> {
            CaseInfoRecordCountDTO countAndAmount = plcCaseInfoRecordService.findCountAndAmount(v.getRuleCode(), v.getHandleId(), null);
            BigDecimal stockAmount = countAndAmount.getTotalOverdueAmount();
            BigDecimal count = countAndAmount.getCount();
            v.setStockCount(count.intValue());
            v.setStockAmount(stockAmount);
            //平均件数 - 已分配件数
            v.setDifferenceCount(avgCount - v.getCaseInfo().size() - v.getStockCount());
            //总体差额  切片平均金额-切片已分配金额-存量金额
            v.setTotalDifferenceAmount(avgAmount.subtract(v.getStockAmount()).subtract(v.getAllocatedAmount()));
            //差额率 总体差额/平均金额
            v.setDifferenceRate(v.getTotalDifferenceAmount().divide(avgAmount, FOUR, RoundingMode.DOWN));
        });
    }

    /**
     * 构建分案模型
     * @param overdueDays
     * @return
     */
    private List<AllotRunningModel> buildAllotRunningModel(List<PlcUser> needAllotUsers,PlcRuleCode ruleCode, Long overdueDays){
        // 初始化经办及存量金额信息
        LinkedList<AllotRunningModel> allotRunningModels = needAllotUsers.stream()
                .map(user -> buildAllotRunningModel(ruleCode, user, overdueDays)).collect(Collectors.toCollection(LinkedList::new));
        return allotRunningModels;
    }

    /**
     * 构建分案模型
     * @param ruleCode
     * @param user
     * @param overdueDays
     * @return
     */
    private AllotRunningModel buildAllotRunningModel(PlcRuleCode ruleCode, PlcUser user, Long overdueDays) {
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setRuleCode(ruleCode.getRuleCode());
        allotRunningModel.setHandleId(user.getId());
        allotRunningModel.setCollectorCode(user.getEmployeeNumber());
        CaseInfoRecordCountDTO countAndAmount = plcCaseInfoRecordService.findCountAndAmount(ruleCode.getRuleCode(), user.getId(), overdueDays);
        BigDecimal stockAmount = countAndAmount.getTotalOverdueAmount();
        BigDecimal count = countAndAmount.getCount();
        //存量案件金额
        allotRunningModel.setStockAmount(stockAmount);
        //存量案件数
        allotRunningModel.setStockCount(count.intValue());
        return allotRunningModel;
    }


    /**
     * 更新切片存量案件数、存量案件金额 、件数差额、总体差额、件均金额差额
     * @param allotRunningModels
     * @param ruleCode
     * @param overdueDays
     * @return
     */
    private List<AllotRunningModel> buildSliceAllotRunningModel(List<AllotRunningModel> allotRunningModels,PlcRuleCode ruleCode ,Long overdueDays) {
        allotRunningModels.forEach(v -> {
            CaseInfoRecordCountDTO countAndAmount = plcCaseInfoRecordService.findCountAndAmount(ruleCode.getRuleCode(), v.getHandleId(), overdueDays);
            v.setStockCount(countAndAmount.getCount().intValue());
            v.setStockAmount(countAndAmount.getTotalOverdueAmount());
            //切片内件数差额
            v.setDifferenceCount(sliceAvgCount.get() - v.getStockCount());
            //切片总体差额
            v.setTotalDifferenceAmount(sliceAvgAmount.get().subtract(v.getStockAmount()));
            //切片件均金额差额
            if (v.getDifferenceCount() != 0) {
                v.setAvgDifferenceAmount(v.getTotalDifferenceAmount().divide(new BigDecimal(v.getDifferenceCount()), TWO, RoundingMode.DOWN));
            }
        });
        return allotRunningModels;
    }

    /**
     * 切片逻辑
     * @param waitAllotUser
     * @param waitAllotCaseInfos
     * @param ruleCode
     * @param overdueDays
     * @return
     */
    private List<AllotRunningModel> slice(List<AllotRunningModel> waitAllotUser, List<PlcCaseInfo> waitAllotCaseInfos, PlcRuleCode ruleCode ,Long overdueDays) {
        LocalOverdueDays.set(overdueDays);
        //过滤当前分片的案件，金额降序
        List<PlcCaseInfo> sliceWaitAllotCaseInfos = waitAllotCaseInfos.stream().filter(v -> Objects.equals(v.getOverdueDays(), overdueDays))//为空
                .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount).reversed()).collect(Collectors.toList());
        //切片内存量案件总金额、案件量
        CaseInfoRecordCountDTO countAndAmount = plcCaseInfoRecordService.findCountAndAmount(ruleCode.getRuleCode(), null, overdueDays);
        BigDecimal totalOverdueAmount = countAndAmount.getTotalOverdueAmount();
        BigDecimal sliceCount = countAndAmount.getCount();
        //切片内待分配案件总金额、案件量
        BigDecimal sliceReduce = sliceWaitAllotCaseInfos.stream().map(PlcCaseInfo::getTotalOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sliceSize = new BigDecimal(sliceWaitAllotCaseInfos.size());
        //切片平均金额
        sliceAvgAmount.set(totalOverdueAmount.add(sliceReduce).divide(new BigDecimal(waitAllotUser.size()), TWO, BigDecimal.ROUND_DOWN));
        //切片平均件数
        sliceAvgCount.set(sliceCount.add(sliceSize).divide(new BigDecimal(waitAllotUser.size()), BigDecimal.ZERO.intValue(), BigDecimal.ROUND_DOWN).intValue());
        //切片分案模型  更新切片存量案件数、存量案件金额 、件数差额、总体差额、件均金额差额
        List<AllotRunningModel> allotRunningModels = buildSliceAllotRunningModel(waitAllotUser, ruleCode, overdueDays);
        //过滤当前分片存量案件大于分片平均案件的经办
        List<AllotRunningModel> users = allotRunningModels.stream().filter(v -> v.getStockCount() < sliceAvgCount.get()).collect(Collectors.toList());
        //取top案件
        String top = configs.getAresCaseHandleTopCase();
        int topSize = sliceSize.multiply(new BigDecimal(top).divide(HUNDRED, TWO, BigDecimal.ROUND_DOWN)).intValue();
        //待分配案件
        LinkedList<PlcCaseInfo> topCaseInfo = Lists.newLinkedList(sliceWaitAllotCaseInfos.subList(0, topSize));
        sliceWaitAllotCaseInfos.removeAll(topCaseInfo);
        //分案
        allot(allotRunningModels, users, topCaseInfo, Lists.newLinkedList(sliceWaitAllotCaseInfos));
        return users;
    }



    /**
     * 经办排序-获取得分最高且出现次数最多的经办
     * @param allotRunningModels
     * @return
     */
    private AllotRunningModel getCountMaxUser(List<AllotRunningModel> allotRunningModels) {
        //新表
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        List<Long> handleIds = allotRunningModels.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        List<PlcRecommendScoreInfoDTO> maxCountUser = plcRecommendScoreInfoService.findMaxCountUser(batchNo, handleIds, LocalOverdueDays.get());
        if (CollectionUtils.isEmpty(maxCountUser)) {
            return null;
        }
        maxCountUser.sort(Comparator.comparing(PlcRecommendScoreInfoDTO::getCount).reversed());
        List<AllotRunningModel> collect = allotRunningModels.stream().
                filter(v -> Objects.equals(v.getHandleId(), maxCountUser.get(0).getCollectorId())).
                limit(1).
                collect(Collectors.toList());
        return CollectionUtils.isEmpty(collect) ? null : collect.get(0);
    }


    /**
     * 分配逻辑
     * @param currentUsers
     * @param allUser
     * @param topCaseInfo
     * @param waitAllotCaseInfos
     * @return
     */
    private List<AllotRunningModel> allot(List<AllotRunningModel> allUser, List<AllotRunningModel> currentUsers,
                                          LinkedList<PlcCaseInfo> topCaseInfo, LinkedList<PlcCaseInfo> waitAllotCaseInfos) {
        allUser.removeAll(currentUsers);
        //循环次数
        int count = currentUsers.size();
        List<AllotRunningModel> users = Lists.newArrayList();
        //一轮分配
        for (int i = 0; i < count; i++) {
            //经办排序，获取评分最高，且出现频次最多的经办
            AllotRunningModel currentUser = getCountMaxUser(currentUsers);
            if (Objects.nonNull(currentUser)) {
                if (!CollectionUtils.isEmpty(topCaseInfo)) {
                    //分配top案件 首尾案件
                    PlcCaseInfo first = topCaseInfo.pollFirst();
                    if (Objects.nonNull(first)) {
                        allot(currentUser, first, sliceAvgAmount.get());
                        plcRecommendScoreInfoService.updateStautsByCaseNumber(first.getCaseNumber());
                    }
                    PlcCaseInfo last = topCaseInfo.pollLast();
                    if (Objects.nonNull(last)) {
                        allot(currentUser, last, sliceAvgAmount.get());
                        plcRecommendScoreInfoService.updateStautsByCaseNumber(last.getCaseNumber());
                    }
                }
                //(件数差额>0 && 件均差额大于0) || 得分最高且金额绝对值最接近的案件分完 开始分下一个经办
                while (currentUser.getDifferenceCount() > 0 && currentUser.getAvgDifferenceAmount().compareTo(BigDecimal.ZERO) > 0){
                    PlcCaseInfo caseInfo = findMaxScoreCase(currentUser, waitAllotCaseInfos);
                    if(Objects.nonNull(caseInfo)){
                        allot(currentUser, caseInfo, sliceAvgAmount.get());
                        plcRecommendScoreInfoService.updateStautsByCaseNumber(caseInfo.getCaseNumber());
                    }else {
                        //得分最高的案件分完
                        break;
                    }
                }
                //已分配经办不参与排序
                plcRecommendScoreInfoService.updateStautsByCollectorId(currentUser.getHandleId(), LocalOverdueDays.get());
                currentUsers.remove(currentUser);
                users.add(currentUser);
            }
        }
        log.info("第一轮：{} ",  users.stream().collect(Collectors.toMap(AllotRunningModel::getCollectorCode, AllotRunningModel::getCaseInfo)));
        //最高次数经办未查到，金额补齐分配案件
        users.addAll(currentUsers);
        //分配剩余案件
        waitAllotCaseInfos.addAll(topCaseInfo);
        waitAllotCase(users, waitAllotCaseInfos);
        log.info("金额补齐：{} ",  users.stream().collect(Collectors.toMap(AllotRunningModel::getCollectorCode, AllotRunningModel::getCaseInfo)));
        //件均调整
        sliceCountAdjust(users);
        log.info("件均调整：{} ",  users.stream().collect(Collectors.toMap(AllotRunningModel::getCollectorCode, AllotRunningModel::getCaseInfo)));
        //差额率调整
        sliceDifferenceRateAdjust(users);
        log.info("差额率调整：{} ",  users.stream().collect(Collectors.toMap(AllotRunningModel::getCollectorCode, AllotRunningModel::getCaseInfo)));
        allUser.addAll(users);
        return allUser;
    }



    public PlcCaseInfo findTotalDifferenceAmountCase(List<PlcCaseInfo> caseInfos , BigDecimal target){
        int size = caseInfos.size();
        if (caseInfos.get(0).getTotalOverdueAmount().compareTo(target) >= 0){
            return caseInfos.get(0);
        }
        if (caseInfos.get(size - 1).getTotalOverdueAmount().compareTo(target) <= 0){
            return caseInfos.get(size - 1);
        }
        int min, max;
        min = 0;
        max = size - 1;
        while (min < max){
            int mid = min + (max - min) / TWO;
            if (caseInfos.get(mid).getTotalOverdueAmount().compareTo(target) == 0){
                return caseInfos.get(mid);
            }
            else if (caseInfos.get(mid).getTotalOverdueAmount().compareTo(target) < 0){
                min = mid+1;
            } else{
                max = mid;
            }
        }
        if (min > 0 && (Math.abs(target.subtract(caseInfos.get(min).getTotalOverdueAmount()).doubleValue())
                < Math.abs(target.subtract(caseInfos.get(min - 1).getTotalOverdueAmount()).doubleValue()))){
            return caseInfos.get(min);
        }else{
            return caseInfos.get(min-1);
        }
    }



    //查找分数最大且金额绝对值接近的案件
    private PlcCaseInfo findMaxScoreCase(AllotRunningModel currentUser, LinkedList<PlcCaseInfo> waitAllotCaseInfos) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        List<String> maxScoreCase = plcRecommendScoreInfoService.findMaxScoreCase(batchNo, currentUser.getHandleId(), LocalOverdueDays.get());
        List<PlcCaseInfo> collect = waitAllotCaseInfos.stream().filter(v -> maxScoreCase.contains(v.getCaseNumber()))
                .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount)).collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(collect)){
            //查找分数最大，件均差额绝对值最接近的案件
            PlcCaseInfo aCase = findTotalDifferenceAmountCase(collect, currentUser.getAvgDifferenceAmount().abs());
            if (Objects.nonNull(aCase)) {
                waitAllotCaseInfos.remove(aCase);
            }
            return aCase;
        }
        return null;
    }


    /**
     * 分配待分配池剩余案件
     * @param currentUsers
     * @param waitAllotCaseInfos
     * @return
     */
    private List<AllotRunningModel> waitAllotCase(List<AllotRunningModel> currentUsers, LinkedList<PlcCaseInfo> waitAllotCaseInfos) {
        waitAllotCaseInfos.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount).reversed());
        while (!CollectionUtils.isEmpty(waitAllotCaseInfos)){
            currentUsers.sort(Comparator.comparing(AllotRunningModel::getTotalDifferenceAmount).reversed());
            allot(currentUsers.get(0), waitAllotCaseInfos.pollFirst(), sliceAvgAmount.get());
        }
        return currentUsers;
    }

    /**
     * 切片件均调整 需过滤当前分片的案件进行调整
     * @param users
     * @return
     */
    private List<AllotRunningModel> sliceCountAdjust(List<AllotRunningModel> users) {
        while (true){
            users.sort(Comparator.comparing(AllotRunningModel::getDifferenceCount));
            //件均差额大于1 ，从案件多的经办库中抽出一个金额最小的案件
            if(users.get(users.size() - 1).getDifferenceCount() - users.get(0).getDifferenceCount() < TWO){
                break ;
            }
            List<PlcCaseInfo> collect = users.get(0).getCaseInfo().stream()
                    .filter(v -> Objects.equals(v.getOverdueDays(), LocalOverdueDays.get()))
                    .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount))
                    .limit(1)
                    .collect(Collectors.toList());
            subtract(users.get(0), collect.get(0), sliceAvgAmount.get());
            allot(users.get(users.size() - 1), collect.get(0), sliceAvgAmount.get());
        }
        return users;
    }

    /**
     * 整体件均调整
     * @param users
     * @return
     */
    private List<AllotRunningModel> countAdjust(List<AllotRunningModel> users, BigDecimal avgAmount) {
        while (true){
            users.sort(Comparator.comparing(AllotRunningModel::getDifferenceCount));
            //件均差额大于1 ，最多最少经办交换案件
            if(users.get(users.size() - 1).getDifferenceCount() - users.get(0).getDifferenceCount() < TWO){
                break ;
            }
            List<PlcCaseInfo> collect = users.get(0).getCaseInfo().stream()
                    .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount))
                    .limit(1)
                    .collect(Collectors.toList());
            subtract(users.get(0), collect.get(0), avgAmount);
            allot(users.get(users.size() - 1), collect.get(0), avgAmount);
        }
        return users;
    }


    /**
     * 切片差额率调整  当前切片 根据
     * @param users
     * @return
     */
    private List<AllotRunningModel> sliceDifferenceRateAdjust(List<AllotRunningModel> users) {
        BigDecimal differencRate = new BigDecimal(configs.getAresCaseHandleDifferenceRate()).divide(HUNDRED, TWO ,BigDecimal.ROUND_DOWN);
        int count = users.size() * 4 * 4;
        for (int i = 0; i < count; i++) {
            users.sort(Comparator.comparing(AllotRunningModel::getDifferenceRate));
            AllotRunningModel maxRunningModel = users.get(0);
            AllotRunningModel minRunningModel = users.get(users.size() - 1);
            log.info("{}差额率：{}， {}差额率：{}", maxRunningModel.getCollectorCode(), maxRunningModel.getDifferenceRate(),
                    minRunningModel.getCollectorCode(), minRunningModel.getDifferenceRate());
            if(maxRunningModel.getDifferenceRate().abs().compareTo(differencRate) < 0 && minRunningModel.getDifferenceRate().abs().compareTo(differencRate) < 0){
                log.info("循环结束，{}差额率：{}， {}差额率：{}", maxRunningModel.getCollectorCode(), maxRunningModel.getDifferenceRate(),
                        minRunningModel.getCollectorCode(), minRunningModel.getDifferenceRate());
                break ;
            }
            List<PlcCaseInfo> maxRunningModelCase = maxRunningModel.getCaseInfo().stream().filter(v -> Objects.equals(v.getOverdueDays(), LocalOverdueDays.get()))
                    .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount)).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(maxRunningModelCase)) {
                PlcCaseInfo maxCase = findTotalDifferenceAmountCase(maxRunningModelCase, minRunningModel.getTotalDifferenceAmount());
                subtract(maxRunningModel, maxCase, sliceAvgAmount.get());
                allot(minRunningModel, maxCase, sliceAvgAmount.get());
                log.info("{}经办减去,{}经办加上， 案件：{}", maxRunningModel.getCollectorCode(), minRunningModel.getCollectorCode(), maxCase.getCaseNumber());
            }
            List<PlcCaseInfo> minRunningModelCase = minRunningModel.getCaseInfo().stream().filter(v -> Objects.equals(v.getOverdueDays(), LocalOverdueDays.get()))
                    .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount)).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(minRunningModelCase)) {
                PlcCaseInfo minCase = findTotalDifferenceAmountCase(minRunningModelCase, maxRunningModel.getTotalDifferenceAmount());
                subtract(minRunningModel, minCase, sliceAvgAmount.get());
                allot(maxRunningModel, minCase, sliceAvgAmount.get());
                log.info("{}经办减去,{}经办加上， 案件：{}", minRunningModel.getCollectorCode(), maxRunningModel.getCollectorCode(), minCase.getCaseNumber());
            }
        }
        return users;
    }

    /**
     * 整体差额率调整
     * @param users
     * @return
     */
    private List<AllotRunningModel> differenceRateAdjust(List<AllotRunningModel> users, BigDecimal avgAmount) {
        BigDecimal differencRate = new BigDecimal(configs.getAresCaseHandleDifferenceRate()).divide(HUNDRED, TWO ,BigDecimal.ROUND_DOWN);
        int count = users.size() * 4 * 4;
        for (int i = 0; i < count; i++) {
            users.sort(Comparator.comparing(AllotRunningModel::getDifferenceRate));
            AllotRunningModel maxRunningModel = users.get(0);
            AllotRunningModel minRunningModel = users.get(users.size() - 1);
            log.info("{}差额率：{}， {}差额率：{}", maxRunningModel.getCollectorCode(), maxRunningModel.getDifferenceRate(),
                    minRunningModel.getCollectorCode(), minRunningModel.getDifferenceRate());
            if(maxRunningModel.getDifferenceRate().abs().compareTo(differencRate) < 0 && minRunningModel.getDifferenceRate().abs().compareTo(differencRate) < 0){
                log.info("循环结束，{}差额率：{}， {}差额率：{}", maxRunningModel.getCollectorCode(), maxRunningModel.getDifferenceRate(),
                        minRunningModel.getCollectorCode(), minRunningModel.getDifferenceRate());
                break ;
            }
            List<PlcCaseInfo> maxCaseInfos = maxRunningModel.getCaseInfo();
            if (!CollectionUtils.isEmpty(maxCaseInfos)) {
                maxCaseInfos.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount));
                PlcCaseInfo maxCase = findTotalDifferenceAmountCase(maxCaseInfos, minRunningModel.getTotalDifferenceAmount());
                subtract(maxRunningModel, maxCase, avgAmount);
                allot(minRunningModel, maxCase, avgAmount);
                log.info("{}经办减去,{}经办加上， 案件：{}", maxRunningModel.getCollectorCode(), minRunningModel.getCollectorCode(), maxCase.getCaseNumber());
            }
            List<PlcCaseInfo> minCaseInfos = minRunningModel.getCaseInfo();
            if (!CollectionUtils.isEmpty(minCaseInfos)) {
                minCaseInfos.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount));
                PlcCaseInfo minCase = findTotalDifferenceAmountCase(minCaseInfos, maxRunningModel.getTotalDifferenceAmount());
                subtract(minRunningModel, minCase, avgAmount);
                allot(maxRunningModel, minCase, avgAmount);
                log.info("{}经办减去,{}经办加上， 案件：{}", minRunningModel.getCollectorCode(), maxRunningModel.getCollectorCode(), minCase.getCaseNumber());
            }
        }
        return users;
    }


    /**
     * 分配案件
     * @param currentUser
     * @param caseInfo
     */
    private void allot(AllotRunningModel currentUser, PlcCaseInfo caseInfo, BigDecimal avgAmount) {
        //设置已分配的案件数量
        currentUser.getCaseInfo().add(caseInfo);
        //切片件数差额
        currentUser.setDifferenceCount(currentUser.getDifferenceCount() - 1);
        //总分配件数
        currentUser.setAllocatedCount(currentUser.getAllocatedCount() + 1);
        // 设置已分配的逾期金额
        currentUser.setAllocatedAmount(currentUser.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
        //切片总体差额  切片平均金额-切片已分配金额-存量金额
        currentUser.setTotalDifferenceAmount(avgAmount.subtract(currentUser.getAllocatedAmount()).subtract(currentUser.getStockAmount()));
        //切片件均金额差额  切片总体差额/切片件数差额
        currentUser.setAvgDifferenceAmount(currentUser.getDifferenceCount() == 0 ? BigDecimal.ZERO :
                currentUser.getTotalDifferenceAmount().divide(new BigDecimal(currentUser.getDifferenceCount()), TWO, RoundingMode.DOWN));
        //切片差额率
        currentUser.setDifferenceRate(currentUser.getTotalDifferenceAmount().divide(avgAmount, FOUR, RoundingMode.DOWN));
        log.info("当前经办:{},件数差额:{},件均金额差额:{},差额率:{}", currentUser.getHandleId(), currentUser.getDifferenceCount(), currentUser.getAvgDifferenceAmount(), currentUser.getDifferenceRate());
    }

    /**
     * 扣除案件
     * @param currentUser
     * @param caseInfo
     */
    private void subtract(AllotRunningModel currentUser, PlcCaseInfo caseInfo, BigDecimal avgAmount) {
        //设置已分配的案件数量
        currentUser.getCaseInfo().remove(caseInfo);
        //切片件数差额
        currentUser.setDifferenceCount(currentUser.getDifferenceCount() + 1);
        //总分配件数
        currentUser.setAllocatedCount(currentUser.getAllocatedCount() - 1);
        // 设置已分配的逾期金额
        currentUser.setAllocatedAmount(currentUser.getAllocatedAmount().subtract(caseInfo.getTotalOverdueAmount()));
        //切片总体差额    切片平均金额-切片已分配金额-存量金额
        currentUser.setTotalDifferenceAmount(avgAmount.subtract(currentUser.getAllocatedAmount()).subtract(currentUser.getStockAmount()));
        //切片件均金额差额  切片总体差额/切片件数差额
        currentUser.setAvgDifferenceAmount(currentUser.getDifferenceCount() == 0 ? BigDecimal.ZERO :
                currentUser.getTotalDifferenceAmount().divide(new BigDecimal(currentUser.getDifferenceCount()), TWO, RoundingMode.DOWN));
        //切片差额率
        currentUser.setDifferenceRate(currentUser.getTotalDifferenceAmount().divide(avgAmount, FOUR, RoundingMode.DOWN));
        log.info("当前经办:{},件数差额:{},件均金额差额:{},差额率:{}", currentUser.getHandleId(), currentUser.getDifferenceCount(), currentUser.getAvgDifferenceAmount(), currentUser.getDifferenceRate());
    }


}
