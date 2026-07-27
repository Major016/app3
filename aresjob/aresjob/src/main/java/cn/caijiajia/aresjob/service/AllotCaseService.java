package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.config.SwitchConfigs;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.HandleResponse;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.util.AlgorithmUtils;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AllotCaseService {
    @Autowired
    private PlcTaskLogService plcTaskLogService;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private MonthAllotRecordService monthAllotRecordService;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcAllotResultDetailMapper plcAllotResultDetailMapper;
    @Autowired
    private PlcCollectionDetailMapper plcCollectionDetailMapper;
    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;
    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    /**
     * 户数均分-切片算法
     *
     * @param caseInfoList 可分配客户信息
     * @param users        分案开关为开启的经办信息
     * @param ruleCode     规则码信息
     * @param taskLog      分案任务
     * @param allUserInfo  当前规则码下未过滤的经办
     */
    public void allotNumberAverageSlicingAlgorithm(List<PlcCaseInfo> caseInfoList,
                                                   List<PlcUser> users,
                                                   PlcRuleCode ruleCode,
                                                   Long taskLog,
                                                   List<PlcUser> allUserInfo) {
        log.info("切片算法,开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        List<HandleResponse> handlers = this.handleResponses(users);

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlers);
        LinkedList<AllotRunningModel> distributeModels = initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Major");
        distributeCase(caseInfoList, distributeModels, ruleCode);

        distributeModels.forEach(distribute -> {
            BigDecimal allocatedAmountAvg = BigDecimal.ZERO;
            if (distribute.getCaseInfo().size() != 0) {
                allocatedAmountAvg = distribute.getAllocatedAmount()
                        .divide(new BigDecimal(distribute.getCaseInfo().size()), 2, RoundingMode.HALF_UP);
            }

            log.info("切片算法,规则码：{},案件分配结束,分配催收员:{},分案系数:{},案件累计金额:{},案件数:{},新分配件均:{}",
                    ruleCode.getRuleCode(),
                    distribute.getHandleId(),
                    distribute.getProportion(),
                    distribute.getAllocatedAmount(), distribute.getCaseInfo().size(),
                    allocatedAmountAvg);
        });

        //处理分案过程的数据
        dealWithAllotResult(distributeModels, taskLog, ruleCode, null, allUserInfo, caseInfoList.size());
    }

    public LinkedList<AllotRunningModel> distributeCase(List<PlcCaseInfo> caseInfoList, LinkedList<AllotRunningModel> distributeModels, PlcRuleCode ruleCode) {

        // 根据逾期天数对所有的案件进行归并，把逾期天数相同的案件当作一个切片
        Map<Long, List<PlcCaseInfo>> caseInfoMap = caseInfoList.stream()
                .sorted(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount))
                .collect(Collectors.toMap(PlcCaseInfo::getOverdueDays,
                        caseInfo -> {
                            List<PlcCaseInfo> caseInfos = new ArrayList<>();
                            caseInfos.add(caseInfo);
                            return caseInfos;
                        },
                        (List<PlcCaseInfo> value1, List<PlcCaseInfo> value2) -> {
                            value1.addAll(value2);
                            return value1;
                        }
                ));


        // 切片集合
        LinkedList<Long> dayLinkedList = new LinkedList<>(caseInfoMap.keySet());

        // 待分配案件数量
        int distributeSize = caseInfoList.size();

        log.info("-----------------------按轮次分配切片开始分案--------------------------------------");
        // other切片里案件
        LinkedList<PlcCaseInfo> otherList = new LinkedList<>();
        Map<Long, LinkedList<PlcCaseInfo>> surplusCaseMap = new HashMap<>(dayLinkedList.size());
        // 分配次数
        int count = 0;
        for (int i = 0; i < distributeSize; i++) {

            /*
             * 1.对切片进行排序,排序方向一大一小，最终结果例如：1,9,2,8,3,7,4,6,5
             * 2.切片排序完成后，对切片内根据总逾期金额进行排序
             * 3.对于切片内排完顺序的案件，进行切片分案
             */

            Long day = (count % 2 == 0) ? dayLinkedList.pollFirst() : dayLinkedList.pollLast();

            if (null != day) {
                log.info("切片算法,规则码:{},切片:{},待分配案件数:{}", ruleCode.getRuleCode(), day, caseInfoMap.get(day).size());
                // 按照分案次数进行排序
                LinkedList<PlcCaseInfo> caseInfoLinkedList = new LinkedList<>(caseInfoMap.get(day));

                // 统计未达到应分配案件数经办数量
                long handCount = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).count();
                // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
                if (caseInfoLinkedList.size() < handCount) {
                    // 当前切片该剩余“待分配案件数”大于“当前待分配用户”，案件收进other切片，进行新一轮分案
                    otherList.addAll(caseInfoLinkedList);
                } else {
                    // 进行轮询分案
                    count = allocatedCaseForSlicingAlgorithm(caseInfoLinkedList, distributeModels, ruleCode, day, otherList, surplusCaseMap, count);
                }
            }
        }

        if (!otherList.isEmpty()) {
            if (count % 2 == 0) {
                otherList = otherList.stream()
                        .sorted(Comparator.comparing(PlcCaseInfo::getOverdueDays).thenComparing(PlcCaseInfo::getTotalOverdueAmount).reversed())
                        .collect(Collectors.toCollection(LinkedList::new));
            } else {
                otherList = otherList.stream()
                        .sorted(Comparator.comparing(PlcCaseInfo::getOverdueDays).thenComparing(PlcCaseInfo::getTotalOverdueAmount))
                        .collect(Collectors.toCollection(LinkedList::new));
            }

            log.info("-----------------------other切片开始分案--------------------------------------");

            // 存在other切片，对案件进行重新分配
            allocatedCaseForOther(otherList, distributeModels, ruleCode, count);
        }

        if (!otherList.isEmpty()) {

            log.info("-----------------------剩余案件开始分案--------------------------------------");

            // 还有剩余的未分配案件
            // 将所有本次参与分配的用户按【分案系数】降序排序
            distributeModels.sort(Comparator.comparing(AllotRunningModel::getProportion).reversed());

            // 将剩余未分配案件（排序不变）依次分配用户
            outer:
            if (!otherList.isEmpty()) {
                int lastListSize = otherList.size();

                for (int i = 0; i < lastListSize; i++) {
                    for (AllotRunningModel runDistributeModel : distributeModels) {
                        PlcCaseInfo caseInfo = otherList.pollFirst();
                        if (null == caseInfo) {
                            break outer;
                        }
                        distribute(runDistributeModel, caseInfo, ruleCode);
                    }
                }
            }
        }

        distributeModels.forEach(distribute -> {

            BigDecimal allocatedAmountAvg = BigDecimal.ZERO;
            if (distribute.getCaseInfo().size() != 0) {
                allocatedAmountAvg = distribute.getAllocatedAmount()
                        .divide(new BigDecimal(distribute.getCaseInfo().size()), 2, RoundingMode.HALF_UP);
            }

            log.info("切片算法,规则码:{},案件分配结束,分配催收员:{},分案系数:{},案件累计金额:{},案件数:{},新分配件均:{}",
                    ruleCode.getRuleCode(),
                    distribute.getHandleId(),
                    distribute.getProportion(),
                    distribute.getAllocatedAmount(),
                    distribute.getCaseInfo().size(),
                    allocatedAmountAvg);

        });

        return distributeModels;
    }

    /**
     * 其他切片分配
     *
     * @param caseInfoLinkedList 可分配案件
     * @param distributeModels   分配模型
     * @return
     */
    private int allocatedCaseForOther(LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                      LinkedList<AllotRunningModel> distributeModels,
                                      PlcRuleCode ruleCode,
                                      int count) {

        // 统计未达到应分配案件数经办数量
        long handCount = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).count();
        if (handCount == 0) {
            // 没有可以分配的经办
            return count;
        }

        // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
        if (caseInfoLinkedList.size() < handCount) {
            // 当前切片该剩余“待分配案件数”大于“当前待分配用户”，不进行other切片
            return count;
        }

        List<AllotRunningModel> waitAllotModelList;

        if (count % 2 == 0) {
            waitAllotModelList = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag)
                    .sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage))
                    .collect(Collectors.toList());
        } else {
            waitAllotModelList = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag)
                    .sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage).reversed())
                    .collect(Collectors.toList());
        }

        // 计算可以分配多少轮
        int round = caseInfoLinkedList.size();

        out:
        for (int k = 0; k < round; k++) {

            if (count % 2 == 0) {
                waitAllotModelList.sort(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage));
            } else {
                waitAllotModelList.sort(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage).reversed());
            }

            for (AllotRunningModel runDistributeModel : waitAllotModelList) {
                if (runDistributeModel.getAllocatedFlag()) {
                    PlcCaseInfo caseInfo = (count % 2 == 0) ? caseInfoLinkedList.pollFirst() : caseInfoLinkedList.pollLast();

                    if (null == caseInfo) {
                        break out;
                    }
                    distribute(runDistributeModel, caseInfo, ruleCode);

                    if (caseInfoLinkedList.isEmpty()) {
                        break out;
                    }
                }
            }

            count++;
        }

        if (!waitAllotModelList.isEmpty()) {
            // 重新装回整个模型里
            for (AllotRunningModel wait : waitAllotModelList) {
                ListIterator<AllotRunningModel> iterator=distributeModels.listIterator();//实例化迭代器
                while(iterator.hasNext()){

                    AllotRunningModel runDistributeModel=iterator.next();//读取当前集合数据元素
                    if (runDistributeModel.getHandleId().equals(wait.getHandleId())) {
                        iterator.remove();
                        iterator.add(wait);
                        break;
                    }
//                for (AllotRunningModel runDistributeModel : distributeModels) {
//                    if (runDistributeModel.getHandleId().equals(wait.getHandleId())) {
//                        distributeModels.remove(runDistributeModel);
//                        distributeModels.add(wait);
//                        break;
//                    }
                }
            }
        }

        return count;
    }

    /**
     * 切片分配
     *
     * @param caseInfoLinkedList 可分配案件
     * @param distributeModels   分配模型
     * @return
     */
    private int allocatedCaseForSlicingAlgorithm(LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                                 LinkedList<AllotRunningModel> distributeModels,
                                                 PlcRuleCode ruleCode,
                                                 Long day,
                                                 LinkedList<PlcCaseInfo> otherList,
                                                 Map<Long, LinkedList<PlcCaseInfo>> surplusCaseMap,
                                                 int count) {
        log.info("count:{}", count);

        //计算可以分配多少轮
        int round = caseInfoLinkedList.size() / distributeModels.size() + 1;

        out:
        for (int k = 0; k <= round; k++) {
            // 统计未达到应分配案件数经办数量
            long handCount = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).count();
            // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
            if (caseInfoLinkedList.size() < handCount) {
                break;
            }

            if (count > 0) {
                // 分配完一轮后，进行新一轮分配后，对于经办已分配的案件金额进行重新排序
                if (count % 2 == 0) {
                    distributeModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
                } else {
                    distributeModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount).reversed());
                }
            }

            for (AllotRunningModel runDistributeModel : distributeModels) {
                if (runDistributeModel.getAllocatedFlag()) {
                    PlcCaseInfo caseInfo = (count % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();

                    if (caseInfo == null) {
                        break out;
                    }
                    distribute(runDistributeModel, caseInfo, ruleCode);

                    if (caseInfoLinkedList.isEmpty()) {
                        break out;
                    }
                }
            }
        }

        count++;

        // 处理剩余案件
        if (!caseInfoLinkedList.isEmpty()) {
            surplusCaseMap.put(day, caseInfoLinkedList);
        }

        if (!caseInfoLinkedList.isEmpty()) {
            otherList.addAll(caseInfoLinkedList);
        }

        return count;
    }

    private void distribute(AllotRunningModel runDistributeModel, PlcCaseInfo caseInfo, PlcRuleCode ruleCode) {
        log.info("切片算法,规则码:{},案件分配,客户号:{},逾期天数:{}, 逾期金额:{},分配催收员:{},案件累计金额:{}",
                ruleCode.getRuleCode(),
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
                .divide(new BigDecimal(runDistributeModel.getAllocatedCount()), 0, RoundingMode.HALF_UP);
        runDistributeModel.setAmountAverage(amountAverage);

        // 当前经办已分配数量 >= 本轮应分配数据，则将当前经办剔除
        if (runDistributeModel.getAllocatedCount() >= (runDistributeModel.getThisCaseCount())) {
            log.info("切片算法,规则码：{},经办：{},已经达到应分配案件数:{}", ruleCode.getRuleCode(), runDistributeModel.getHandleId(), runDistributeModel.getThisCaseCount());
            runDistributeModel.setAllocatedFlag(false);
        }

    }


    /**
     * 初始化模型
     *
     * @param caseInfoList
     * @param handlerList
     * @param ruleCode
     * @param type
     * @return
     */
    public LinkedList<AllotRunningModel> initDistributeModel(List<PlcCaseInfo> caseInfoList, LinkedList<HandleResponse> handlerList, PlcRuleCode ruleCode, String type) {
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        if (handlerList.isEmpty()) {
            return distributeModels;
        }

        //参与分案的经办分案系数之和
        BigDecimal allHandleProportion = handlerList.stream().map(HandleResponse::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        log.info("切片算法，规则码：{}，参与分案的经办分案系数之和:{}", ruleCode.getRuleCode(), allHandleProportion);

        // 经办总案件数
        List<Long> idList = new ArrayList<>();
        handlerList.forEach(user -> idList.add(user.getId()));
        Integer userCaseCount;
        if ("Assist".equals(type)) {
            userCaseCount = plcTaskLogService.findAssistCountByHandCode(idList);
        } else {
            userCaseCount = plcTaskLogService.findCountByHandCode(idList);
        }
        log.info("切片算法，规则码：{}，已分配案件数:{}", ruleCode.getRuleCode(), userCaseCount);

        // 待分配案件数量
        int distributeSize = caseInfoList.size();
        // 初次分案前对所有经办进行乱序排列
        Collections.shuffle(handlerList);
        //实例化迭代器
        Iterator<HandleResponse> iterator = handlerList.iterator();
        while (iterator.hasNext()) {
            //读取当前集合数据元素
            HandleResponse user = iterator.next();
//        for (HandleResponse user : handlerList) {
            List<String> byHandCode;
            if ("Assist".equals(type)) {
                byHandCode = plcTaskLogService.findByAssistCollectorCode(user.getId());
            } else {
                byHandCode = plcTaskLogService.findByHandCode(user.getId());
            }
            // 经办已分配案件数
            int handCaseSize = byHandCode.size();
            // 经办应分配案件数
            BigDecimal multiply;
            // if (allHandleProportion.equals(BigDecimal.ZERO)){
            if (allHandleProportion.compareTo(BigDecimal.ZERO) == 0) {
                multiply = BigDecimal.ZERO;
            } else {
                // 应分配案件数=((待分配案件数+已分配案件总数) / 所有经办的分案系数和) * 经办分案系数 - 经办已分配案件数
                multiply = new BigDecimal(distributeSize).add(new BigDecimal(userCaseCount))
                        .divide(allHandleProportion, 0, RoundingMode.DOWN)
                        .multiply(user.getProportion())
                        .subtract(new BigDecimal(handCaseSize))
                        .setScale(0, RoundingMode.DOWN);
            }

            int thisLoanInfoCount = multiply.intValue();
            log.info("切片算法，规则码：{},经办:{},应分配案件数:{}", ruleCode.getRuleCode(), user.getRealName(), thisLoanInfoCount);
            if (thisLoanInfoCount < 0) {
                // 需要将当前经办清除 handlerList.remove(user);
                iterator.remove();
                log.info("切片算法，规则码：{},应分配案件数小于0移除经办:{}", ruleCode, user.getRealName());
                return initDistributeModel(caseInfoList, handlerList, ruleCode, type);
            }

            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setThisCaseCount(thisLoanInfoCount);
            preExecution.setHandleId(user.getId());
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            distributeModels.add(preExecution);
        }

        return distributeModels;
    }

    public List<HandleResponse> handleResponses(List<PlcUser> users) {
        List<HandleResponse> handleResponses = new ArrayList<>();
        users.forEach(user -> {
            HandleResponse handleResponse = new HandleResponse();
            handleResponse.setId(user.getId());
            handleResponse.setUserId(user.getId());
            handleResponse.setCaseSwitch(user.getCaseSwitch());
            handleResponse.setProportion(user.getProportion());
            handleResponse.setEmployeeNumber(user.getEmployeeNumber());
            handleResponse.setRealName(user.getRealName());
            handleResponse.setUserStatus(user.getUserStatus());
            handleResponses.add(handleResponse);
        });
        return handleResponses;

    }


    /**
     * 户数注水
     *
     * @param caseInfoList 待分配的案件
     * @param users        经办
     * @param ruleCode     规则码
     * @param taskLog      分案任务
     * @Description
     */
    public void allotNumberWater(List<PlcCaseInfo> caseInfoList, List<PlcUser> users, PlcRuleCode ruleCode, Long taskLog, List<PlcUser> allUserInfo) {
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
        /*
         * 分配数据模型
         **/
//        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, AllotRunningModel> allotModelMap = new HashMap<>();
        for (PlcUser user : users) {
            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setHandleId(user.getId());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            // 经办名下存量案件逾期总金额
            preExecution.setStockOverdueMoney(plcCaseResultInfoExtMapper.getOverdueMoneyByCurrentId(user.getId()));
//            distributeModels.add(preExecution);
            allotModelMap.put(user.getId(), preExecution);
        }
        List<Long> collectorIds = users.stream().map(PlcUser::getId).collect(Collectors.toList());

        List<PlcMonthAllocatedRec> monthAllocatedRecords = plcTaskLogService.findMonthAllocatedRecords(ruleCode.getRuleCode(),collectorIds);
        Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap = new HashMap<>();
        if (monthAllocatedRecords.size() > 0) {
            monthAllocatedRecords.forEach(record -> {
                queueAllocatedRecMap.put(record.getUserId(), record);
//                AllotRunningModel preExecution = distributeModels.stream().filter(allotRunningModel -> Objects.equals(record.getUserId(), allotRunningModel.getHandleId())).findFirst().get();
//                preExecution.setMonthAllocateCount(record.getAllocatedNumber());
//                preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
            });
        }
        // 将案件按逾期金额进行降序排序
        caseInfoList.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<PlcCaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //进行分案
        allocatedCaseForNumberWaterSort(caseInfoLinkedList, allotModelMap, queueAllocatedRecMap, ruleCode);

        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        //处理分案中的数据
        dealWithAllotResult(runningModels, taskLog, ruleCode, queueAllocatedRecMap, allUserInfo, caseInfoList.size());
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());

    }

    public void allocatedCaseForNumberWaterSort(LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                                Map<Long, AllotRunningModel> allotModelMap,
                                                Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap,
                                                PlcRuleCode ruleCode) {
        log.info("当前执行户数注水,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
        while (caseInfoLinkedList.size() > 0) {
            List<AllotRunningModel> allotRunningModels = allotRunningModels(allotModelMap);
            AllotRunningModel runningModel = allotRunningModels.get(0);
            AllotRunningModel allotRunningModel = allotModelMap.get(runningModel.getHandleId());
            PlcCaseInfo caseInfo = caseInfoLinkedList.pollFirst();
            // 每次分配累加存量案件
            allotRunningModel.setStockOverdueMoney(allotRunningModel.getStockOverdueMoney().add(caseInfo.getTotalOverdueAmount()));
            caseInfoLinkedList.remove(caseInfo);
            allotModelMap.put(runningModel.getHandleId(), allotRunningModel);
            List<PlcCaseInfo> alloted = allotRunningModel.getCaseInfo();
            alloted.add(caseInfo);
            allotRunningModel.setCaseInfo(alloted);
            // 月度记录
            monthAllotRecordService.allocatedRecData(caseInfo, allotRunningModel, queueAllocatedRecMap);
        }
        log.info("已完成户数注水,规则码:{},结束时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
    }
    private List<AllotRunningModel> allotRunningModels(Map<Long, AllotRunningModel> allotModelMap) {
        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        runningModels.sort(Comparator.comparing(AllotRunningModel::getStockOverdueMoney));
        return runningModels;
    }


    public void allotNumberAverage(List<PlcCaseInfo> caseInfoList, List<PlcUser> users, PlcRuleCode ruleCode, Long taskId, List<PlcUser> allUserInfo, String tenantCode){
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), DateUtil.date());
        // 案件数量
        int distributeSize = caseInfoList.size();
        PlcRuleCodeAlgorithm ruleCodeAlgorithm = plcTaskLogService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> getAmountByRuleCode(ruleCodeAlgorithm.getAmountType(), (PlcCaseInfo) caseInfo)).reversed()).collect(Collectors.toList());
        //Collections.reverse(caseInfoList);

        LinkedList<PlcCaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //参与分案的经办分案系数之和
        BigDecimal allHandleProportion = users.stream().map(PlcUser::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, BigDecimal.ROUND_HALF_UP);
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        List<Long> collectorCodes = users.stream().map(PlcUser::getId).collect(Collectors.toList());
        List<PlcMonthAllocatedRec> monthAllocatedRecords = plcTaskLogService.findMonthAllocatedRecords(ruleCode.getRuleCode(), collectorCodes);
        Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap = monthAllocatedRecords.stream().collect(Collectors.toMap(k -> k.getUserId(), v -> v, (v1, v2) -> v1));

        for (PlcUser user : users) {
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
            PlcMonthAllocatedRec record = queueAllocatedRecMap.get(user.getId());
            preExecution.setMonthAllocatedRecord(record);
            if (Objects.nonNull(record)) {
                preExecution.setMonthAllocateCount(record.getAllocatedNumber());
                preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
            }
            preExecution.setRandomValue(Math.random());
            distributeModels.add(preExecution);
        }
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount).thenComparing(AllotRunningModel::getRandomValue));
        log.info("规则码:{},第一次排序:{}", distributeModels);
        //计算可以分配多少轮
        int round = caseInfoLinkedList.size() > distributeModels.size() ? (caseInfoLinkedList.size() / distributeModels.size()) : (caseInfoLinkedList.size() / distributeModels.size() + 1);
        // 进行轮询分案
        allocatedCaseForNumberAvg(round, caseInfoLinkedList, distributeModels, queueAllocatedRecMap, ruleCode);
        //处理分案过程的数据
        dealWithAllotResult(distributeModels, taskId, ruleCode, queueAllocatedRecMap, allUserInfo, distributeSize);
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
    }
    public void dealWithAllotResult(List<AllotRunningModel> distributedMode,
                                    Long taskId,
                                    PlcRuleCode ruleCode,
                                    Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap,
                                    List<PlcUser> allUserInfo, int caseInfoSize) {
        if (distributedMode.isEmpty()) {
            log.info("本次规则码运行未分配任何实体,规则码code{}", ruleCode.getRuleCode());
            return;
        }
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        dealWithAllotData(hasDistributedMode, taskId, ruleCode, queueAllocatedRecMap, allUserInfo, caseInfoSize);
    }


    /**
     * 对案件流转、月度、分案记录进行落库
     *
     * @param distributedMode      分案模型
     * @param taskLogId            分案任务日志ID
     * @param ruleCode             规则码信息
     * @param queueAllocatedRecMap 月度分案信息
     * @param allUserInfo          规则码下未过滤的用户
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void dealWithAllotData(List<AllotRunningModel> distributedMode,
                                  Long taskLogId,
                                  PlcRuleCode ruleCode,
                                  Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap,
                                  List<PlcUser> allUserInfo, int caseInfoSize) {
        //所有经办
        Map<Long, UserModel> userModelMap = getAllUserModel(distributedMode);
        List<PlcCaseTurnRecord> caseTurnRecords;
        List<PlcCaseInfoRecord> insertCaseInfoRecords;
        List<PlcCaseInfoRecord> updatedCaseInfoRecords;
        List<PlcCaseInfo> caseInfos;

        caseTurnRecords = new ArrayList<>();
        insertCaseInfoRecords = new ArrayList<>();
        updatedCaseInfoRecords = new ArrayList<>();
        caseInfos = new ArrayList<>();


        for (AllotRunningModel runDistributeModel : distributedMode) {
            List<PlcCaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(userModel)) {
                continue;
            }
            List<String> caseNumberList = caseInfoList.stream().map(PlcCaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
            Map<String, PlcCaseInfoRecord> caseInfoRecordMap = optionalCaseNumberPresent(caseNumberList);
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
                caseTurnRecord = initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, TurnType.AUTOMATIC);

                //公共信息设置
                setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);
                caseInfos.add(caseInfo);
                caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
                caseTurnRecords.add(caseTurnRecord);
                // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
                if (caseInfoRecordMap.get(caseInfo.getCaseNumber()) != null) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    //有主催信息 记录转出流水
                    PlcCaseInfoRecord caseInfoRecordDb = caseInfoRecordMap.get(caseInfo.getCaseNumber());
                    if (caseInfoRecordDb.getCurrentCollectorId() != null) {
                        caseTurnRecords.add(shiftOutCaseTurnRecord(caseInfoRecordDb));
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
            });
        }
        log.info("分案规则码：{},落库数据准备完成,修改案件数量为[{}]", ruleCode.getRuleCode(), caseInfos.size());
        monthAllocatedRecordsProcess(ruleCode, queueAllocatedRecMap, taskLogId);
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
        saveAllotResultDetails(allCaseInfoRecord);
        log.info("规则码{},分案结果信息入库完成", ruleCode.getRuleCode());
        //催收资源明细(0428排除兜底规则)
        saveCollectionDetail(allUserInfo, taskLogId, ruleCode);
        log.info("规则码{},催收资源明细入库完成", ruleCode.getRuleCode());
    }
    public void saveCollectionDetail(List<PlcUser> userList, Long taskLogId,PlcRuleCode ruleCode){
        if (userList.isEmpty() || taskLogId == null) {
            return;
        }
        userList.forEach(user -> {
            PlcCollectionDetail detail = new PlcCollectionDetail();
            detail.setUserId(user.getId());
            detail.setRealName(user.getRealName());
            detail.setCaseSwitch(user.getCaseSwitch());
            detail.setProportion(user.getProportion());
            detail.setTaskId(taskLogId);
            detail.setCreatedAt(new Date());
            detail.setUpdatedAt(new Date());
            detail.setRuleCode(ruleCode.getRuleCode());
            plcCollectionDetailMapper.insertSelective(detail);
        });
    }

    public void saveAllotResultDetails(List<PlcCaseInfoRecord> caseInfoRecordList){
        caseInfoRecordList.forEach(caseInfoRecord -> {
            PlcAllotResultDetail allotResultDetail = new PlcAllotResultDetail();
            allotResultDetail.setCaseNumber(caseInfoRecord.getCaseNumber());
            allotResultDetail.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            allotResultDetail.setCurrentCollectorRealName(caseInfoRecord.getCurrentCollectorRealName());
            allotResultDetail.setDeptId(caseInfoRecord.getCurrentDeptId());
            allotResultDetail.setDeptCode(caseInfoRecord.getDeptCode());
            allotResultDetail.setDeptName(caseInfoRecord.getDeptName());
            allotResultDetail.setCurrentCollectorCode(caseInfoRecord.getCurrentCollectorCode());
            allotResultDetail.setRuleCode(caseInfoRecord.getRuleCode());
            allotResultDetail.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
            allotResultDetail.setRuleCategory(caseInfoRecord.getRuleCategory());
            allotResultDetail.setCreatedAt(new Date());
            allotResultDetail.setUpdatedAt(new Date());
            plcAllotResultDetailMapper.insertSelective(allotResultDetail);
        });
    }
    /**
     * 分案后月度记录保存(兼容兜底批次汇总)
     *
     * @param ruleCode
     * @param queueAllocatedRecMap
     * @param taskLogId
     */
    private void monthAllocatedRecordsProcess(PlcRuleCode ruleCode, Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap, Long taskLogId) {
        if (null == queueAllocatedRecMap || queueAllocatedRecMap.isEmpty()) {
            return;
        }
        List<PlcMonthAllocatedRec> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());

        monthAllotRecordService.saveAllMonthAllotRecord(monthAllocatedRecords, ruleCode, TurnProperty.MAJOR);
        log.info("规则码{},月度分案记录入库完成", ruleCode.getRuleCode());

    }

    public PlcCaseTurnRecord shiftOutCaseTurnRecord(PlcCaseInfoRecord caseInfoRecord) {
        PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        caseTurnRecord.setTurnType(TurnType.AUTOMATIC.toString());
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT.toString());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.toString());
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        caseTurnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        return caseTurnRecord;
    }

    public void setPublicResource(PlcCaseInfo caseInfo, PlcCaseTurnRecord caseTurnRecord, PlcCaseInfoRecord caseInfoRecord, PlcRuleCode ruleCode) {
        //流转流水
        caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
        caseTurnRecord.setLeaveDueDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays().intValue()));

        // 客户信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED.toString());
        caseInfo.setRuleCode(ruleCode.getRuleCode());
        caseInfo.setRuleCategory(ruleCode.getRuleCategory());
        caseInfo.setRuleName(ruleCode.getRuleName());
        //分案信息
        caseInfoRecord.setRuleCategory(ruleCode.getRuleCategory());
        caseInfoRecord.setRuleCode(ruleCode.getRuleCode());
        caseInfoRecord.setCaseExpireDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays().intValue()));
    }
    /**
     * 计算留存到期日
     *
     * @param ruleCode   留存日期类型
     * @param overdueDay 逾期天数
     * @return
     */
    public Date calculateExpireDate(PlcRuleCode ruleCode, int overdueDay) {
        Date now = new Date();
        String dateStr = null;
        switch (ruleCode.getLockEndDate()) {
            case "N_DAY":
                dateStr = DateUtil.formatDate(DateUtil.offsetDay(now, ruleCode.getExpireDay() - 1));
                break;
            case "DAY_OF_MONTH":
                dateStr = DateUtil.formatDate(DateUtil.endOfDay(dayOfMonth(ruleCode)));
                break;
            case "OVERDUE_DAYS":
                dateStr = DateUtil.formatDate(DateUtil.endOfDay(DateUtil.offsetDay(now, ruleCode.getExpireDay() - overdueDay)));
                break;
            default:
                break;
        }
        return DateUtil.parse(dateStr, "yyyy-MM-dd");
    }

    public Date dayOfMonth(PlcRuleCode ruleCode) {
        Date retainDate = null;
        Date now = new Date();
        int year = DateUtil.year(now);
        // 累加月份
        DateTime dateTime = null;
        //1本月  2下月 3下下月
        switch (ruleCode.getExpireMonth()) {
            case 1:
                dateTime = new DateTime();
                break;
            case 2:
                dateTime = DateUtil.offsetMonth(DateUtil.date(), 1);
                break;
            case 3:
                dateTime = DateUtil.offsetMonth(DateUtil.date(), 2);
                break;
            default:
                throw new CjjClientException(500,"不支持的到期日配置类型");
        }
        //计算累加后的月为几月
        int monthNew = DateUtil.month(dateTime) + 1;
        //是否闰年
        boolean leapYear = DateUtil.isLeapYear(year);
        //获得指定月份的总天数
        int days = DateUtil.lengthOfMonth(monthNew, leapYear);
        if (ruleCode.getExpireDay() > days) {
            retainDate = DateUtil.endOfMonth(dateTime);
        } else {
            Date date = dateTime.toJdkDate();
            retainDate = LocalDateUtils.getSomeMonthSomeDay(date, monthNew, ruleCode.getExpireDay());
        }
        return retainDate;
    }

    public PlcCaseTurnRecord initCaseTurnRecord(PlcCaseTurnRecord caseTurnRecord, PlcCaseInfo caseInfo, UserModel userModel, PlcCaseInfoRecord caseInfoRecord, TurnType turnType) {
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        //流转动作
        caseTurnRecord.setTurnType(turnType.toString());
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO.toString());
        //流转属性
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.toString());
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setDeptId(userModel.getDeptId());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        return caseTurnRecord;
    }

    public Map<String, PlcCaseInfoRecord> optionalCaseNumberPresent(List<String> caseNumberList) {
        // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
        PlcCaseInfoRecordExample example = new PlcCaseInfoRecordExample();
        example.createCriteria().andCaseNumberIn(caseNumberList);
        List<PlcCaseInfoRecord> caseInfoRecords = plcCaseInfoRecordMapper.selectByExample(example);


        if (CollectionUtil.isEmpty(caseInfoRecords)) {
            return new HashMap<>();
        }
        Map<String, PlcCaseInfoRecord> caseInfoRecordMap = new HashMap<>(caseNumberList.size());
        caseInfoRecords.forEach(caseInfoRecord -> caseInfoRecordMap.put(caseInfoRecord.getCaseNumber(), caseInfoRecord));
        return caseInfoRecordMap;
    }

    public Map<Long, UserModel> getAllUserModel(List<AllotRunningModel> distributedMode) {
        List<UserModel> allUser = plcTaskLogService.getAllUserInfo(distributedMode);
        return allUser.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
    }

    public void allocatedCaseForNumberAvg(Integer round,
                                           LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                           LinkedList<AllotRunningModel> distributeModels,
                                           Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap,
                                           PlcRuleCode ruleCode) {
        log.info("当前执行户数均分,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
        for (int k = 1; k <= round; k++) {
            for (AllotRunningModel runDistributeModel : distributeModels) {
                //满足分配案件跳出,不进行分案
                if (Boolean.TRUE.equals(runDistributeModel.getFlag())) {
                    continue;
                }
                PlcCaseInfo caseInfo = (k % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                if (Objects.isNull(caseInfo)) {
                    break ;
                }
                //此次已分配的案件数量和案件金额
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo)));
                List<PlcCaseInfo> alloted = runDistributeModel.getCaseInfo();
                alloted.add(caseInfo);
                runDistributeModel.setCaseInfo(alloted);
                // 月度记录
                monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
                // 当前经办已分配数量 == 本次应分配数量 将分配标识置为true
                if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
                    runDistributeModel.setFlag(true);
                }
                if (caseInfoLinkedList.isEmpty()) {
                    break ;
                }
            }
        }
        //处理剩余案件
        if (!caseInfoLinkedList.isEmpty()) {
            dealWithSurplusForNumberAvg(distributeModels, caseInfoLinkedList, queueAllocatedRecMap);
        }
        log.info("已完成户数均分,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());

    }
    /**
     * 户数均分处理剩余案件
     *
     * @param allotRunningModels
     * @param caseInfoLinkedList
     * @param queueAllocatedRecMap
     */
    private void dealWithSurplusForNumberAvg(LinkedList<AllotRunningModel> allotRunningModels,
                                             LinkedList<PlcCaseInfo> caseInfoLinkedList,
                                             Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap) {
        log.info("处理剩余案件,时间:{},案件数量:{}", LocalDateUtils.getDateStr(), caseInfoLinkedList.size());
        // 排序
        caseInfoLinkedList.sort(Comparator.comparing(PlcCaseInfo::getTotalOverdueAmount).reversed());
        List<AllotRunningModel> runningModels = allotRunningModels.stream().filter(allot -> allot.getFlag() == false).collect(Collectors.toList());
        //1.剩余案件先满足此次应分配案件数量
        int r1 = 1;
        loop1:
        if (!runningModels.isEmpty()){
            allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
            while (caseInfoLinkedList.size() > 0) {
                for (AllotRunningModel runDistributeModel : allotRunningModels) {
                    if (runDistributeModel.getFlag()) {
                        continue;
                    }
                    PlcCaseInfo caseInfo = (r1 % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                    if(Objects.isNull(caseInfo)){
                        break loop1;
                    }
                    r1++;
                    //此次已分配数量
                    runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                    //此次已分配金额
                    runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo)));
                    List<PlcCaseInfo> alloted = runDistributeModel.getCaseInfo();
                    alloted.add(caseInfo);
                    runDistributeModel.setCaseInfo(alloted);
                    // 月度记录
                    monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
                    if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
                        runDistributeModel.setFlag(true);
                    }
                    //剩余经办都满足应分配案件后，跳出
                    List<AllotRunningModel> isSatisfyInfoS = allotRunningModels.stream().filter(allot -> allot.getFlag() == false).collect(Collectors.toList());
                    if (isSatisfyInfoS.isEmpty()) {
                        break loop1;
                    }
                    if (caseInfoLinkedList.isEmpty()) {
                        break loop1;
                    }
                }
            }
        }
        // 2.最后剩余的案件均撒，排除系数为0的不分
        int r2 = 1;
        loop2:
        while (caseInfoLinkedList.size() > 0) {
            allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
            for (AllotRunningModel runDistributeModel : allotRunningModels) {
                //分案系数为0的不分
                if (runDistributeModel.getProportion().compareTo(new BigDecimal(0)) == 0) {
                    continue;
                }
                PlcCaseInfo caseInfo = (r2 % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                if(Objects.isNull(caseInfo)){
                    break loop2;
                }
                r2++;
                //此次已分配数量
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                //此次已分配金额
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(getAmountByRuleCode(runDistributeModel.getAmountType(), caseInfo)));
                List<PlcCaseInfo> alloted = runDistributeModel.getCaseInfo();
                alloted.add(caseInfo);
                runDistributeModel.setCaseInfo(alloted);
                // 月度记录a
                monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
                if (caseInfoLinkedList.isEmpty()) {
                    break loop2;
                }
            }
        }
        log.info("剩余案件分配结束,时间:{}", LocalDateUtils.getDateStr());
    }

    public BigDecimal getAmountByRuleCode(String amountType, PlcCaseInfo caseInfo) {
        // 开关未开，返回逾期总金额
        if (!Objects.equals(switchConfigs.getAresTelNewAlgorithmSwitch(), 1)) {
            return caseInfo.getTotalOverdueAmount();
        }
        return AlgorithmUtils.getAmountByAmountType(caseInfo, amountType);
    }


}
