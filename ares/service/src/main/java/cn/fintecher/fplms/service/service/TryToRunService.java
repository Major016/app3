package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.AlgorithmType;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.model.response.TryToRunAllotDetail;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.HandleStockCaseInfoRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerEnum;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.helper.CaseAllotHelper;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.impl.InteriorTryToRunService;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import cn.fintecher.fplms.service.utils.AllotCaseReqConvert;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/12 16:05
 * @Description:
 */
@Service
@Slf4j
public class TryToRunService {

    @Autowired
    private HandleStockCaseInfoRepository handleStockCaseInfoRepository;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private UserService userService;

    @Autowired
    private CaseTaskLogService caseTaskLogService;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Autowired
    private TryToRunFileUploadService tryToRunFileUploadService;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    @Resource(name = "numberAverageSliceNoStockAlgorithmImpl")
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    @Resource(name = "waterInjectionAlgorithmImpl")
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private InteriorTryToRunService interiorTryToRunService;

    @Autowired
    private RuleCodeService ruleCodeService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private AlgorithmHandlerFactory algorithmHandlerFactory;

    @Autowired
    private CaseAllotHelper caseAllotHelper;
    @Autowired
    private AlgorithmHandle algorithmHandle;

    @Async
    public void tryToRunAllotCase(String ruleCodes, UserModel userModel) {
        List<String> codes = Arrays.asList(ruleCodes.split(","));
        AtomicInteger count = new AtomicInteger(0);
        StringJoiner joiner = new StringJoiner(",");
        //试跑催收资源明细
        AtomicInteger userCount = new AtomicInteger(0);
        Map<String,List<User>> userMap = new ConcurrentHashMap<>();

        // 试跑分案结果明细
        List<TryToRunAllotDetail> tryToRunAllotDetails = new CopyOnWriteArrayList<>(new ArrayList<>());
        /*
         *   查找所有有效的规则码信息(电催)
         */
        BooleanBuilder queueBuilder = new BooleanBuilder();
        QRuleCode code = QRuleCode.ruleCode1;
        queueBuilder.and(code.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST)).and(code.status.eq(CommonState.ENABLED).and(code.ruleCode.in(codes)));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        if (ruleCodeList.isEmpty()) {
            log.info("当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            joiner.add("当前没有符合运行条件的规则码");
            count.getAndIncrement();
            return;
        }
        //新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLogForTry(TaskType.TRY_TO_RUN, codes, userModel);
        CountDownLatch latch = new CountDownLatch(ruleCodeList.size());
        ruleCodeList.forEach(ruleCode -> {
            AsyncProcessQueue.execute(() -> {
                /**
                 * 当前规则码下的经办信息
                 */
                try {
                    List<Handle> handleList = new ArrayList<>(ruleCode.getHandleSet());
                    if (handleList.isEmpty()) {
                        log.info("该规则码下{}:没有配置经办信息!", ruleCode.getRuleCode());
                        joiner.add("规则码" + ruleCode.getRuleCode() + "没有配置经办信息");
                        count.getAndIncrement();
                        return;
                    }
                    //催收资源
                    List<User> userList = userService.userList(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                    userCount.addAndGet(userList.size());
                    userMap.put(ruleCode.getRuleCode(),userList);
                    //分案系数全部为0
                    if (allotCaseService.proportionAllNull(userList)){
                        log.info("该规则码下{}:催收资源分案系数都为0!", ruleCode.getRuleCode());
                        joiner.add("规则码" + ruleCode.getRuleCode() + "下的催收资源分案系数都为0");
                        count.getAndIncrement();
                        return;
                    }
                    //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                    List<User> users = allotCaseService.collectionFiltration(userList.stream().map(User::getId).collect(Collectors.toList()));
                    log.info("该规则码下{}:参与分案的催收资源的数量为{}", ruleCode.getRuleCode(), users.size());
                    if (users.isEmpty()) {
                        joiner.add("规则码" + ruleCode.getRuleCode() + "没有可分配的经办信息");
                        count.getAndIncrement();
                        return;
                    }
                    /*
                     * 查找属于该规则码下的客户信息
                     **/
                    // 查找最新的批次号
                    String batchNo = batchJobStatusRepository.findBatchJobStatus();
                    List<CaseInfo> caseInfoList = caseInfoRecordService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
                    log.info("该规则码下{}:参与分案的客户数量为{}", ruleCode.getRuleCode(), caseInfoList.size());
                    if (caseInfoList.isEmpty()) {
                        joiner.add("规则码" + ruleCode.getRuleCode() + "没有客户信息");
                        count.getAndIncrement();
                        return;
                    }
                    /**
                     * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
                     * 小于案件最大逾期天数则不分案
                     */
                    if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
                        CaseInfo caseInfo = caseInfoList.stream().sorted(Comparator.comparing(CaseInfo::getOverdueDays).reversed()).collect(Collectors.toList()).get(0);
                        if (ruleCode.getExpireDay() < caseInfo.getOverdueDays()) {
                            log.info("该规则码下{}:设置的逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案!", ruleCode.getRuleCode());
                            joiner.add("规则码" + ruleCode.getRuleCode() + "设置的逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案");
                            count.getAndIncrement();
                            return;
                        }
                    }
                    List<TryToRunAllotDetail> allotDetails = new ArrayList<>();
                    if (Objects.isNull(ruleCode.getDistributionMode())) {
                        log.info("该规则码下{}:未配置资源填充方式!", ruleCode.getRuleCode());
                        joiner.add("规则码" + ruleCode.getRuleCode() + "未配置资源填充方式");
                        count.getAndIncrement();
                        return;
                    }
                    switch (ruleCode.getDistributionMode()) {
                        case NUMBER_AVERAGE:
                            // 户数均分
                            allotDetails = allotNumberAverageForTryToRun(caseInfoList, users, ruleCode, taskLog);
                            break;
                        case NUMBER_WATER:
                            // 户数注水
                            allotDetails = allotNumberWaterTryToRun(caseInfoList, users, ruleCode, taskLog);
                            break;
                        case NUMBER_AVERAGE_SLICING_ALGORITHM:
                            // 户数均分-切片算法
                            allotDetails = allotNumberAverageSlicingAlgorithmForMajor(caseInfoList, users, ruleCode, taskLog);
                            break;
                        case INJECTION_ALGORITHM:
                            //注水线算法
                            LinkedList<AllotRunningModel> allocatedUsers = waterInjectionAlgorithm.execute(ruleCode, caseInfoList, users);
                            allotDetails = allocatedCaseService.tryToRunAllotDealResult(allocatedUsers, ruleCode);
                            break;
                        case NUMBER_AVERAGE_SLICE_NO_STOCK:
                            // 户数均分(切片不考虑存量)
                            LinkedList<AllotRunningModel> allotRunningModel = numberAverageSliceNoStockAlgorithm.execute(ruleCode, caseInfoList, users);
                            allotDetails = allocatedCaseService.tryToRunAllotDealResult(allotRunningModel, ruleCode);
                            break;
                        case NUM_AVG_SLICING_ALGORITHM_V2:
                            // 户数均分-切片算法第二版
                            allotDetails = allotNumberAverageSlicingAlgorithmForMajorV2(caseInfoList, users, ruleCode, taskLog);
                            break;
                        // 户数均分随机蛇形分配算法(不考虑存量)
                        case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                            allotDetails = tryToRunSnakeAllotCase(ruleCode, caseInfoList, users);
                            break;
                        // 户数注水随机(默认考虑存量)
                        case NUMBER_WATER_RANDOM:
                            allotDetails = tryToRunNumWaterAllotCase(ruleCode, caseInfoList, users);
                            break;
                        // 户数注水(机构切片算法)
                        case NUMBER_WATER_RANDOM_DEPT:
                            allotDetails = tryToRunNumWaterDeptAllotCase(ruleCode, caseInfoList, users);
                            break;
                        default:
                            break;
                    }
                    // 插入分案结果明细
                    tryToRunAllotDetails.addAll(allotDetails);
                    caseTaskLogService.updated(taskLog.getId(),tryToRunAllotDetails.size(),userCount.get());
                } catch (Exception e) {
                    log.error("规则码code：{},分案失败：{}", ruleCode.getRuleCode(), e);
                    joiner.add("规则码" + ruleCode.getRuleCode() + "分案失败" + e);
                    count.getAndIncrement();
                    caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, joiner.toString());
                } finally {
                    latch.countDown();
                }
            });
        });
        try {
            latch.await();
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        // 更新分案任务的状态
        TaskStatus taskStatus = TaskStatus.SUCCESS;
        if (ruleCodeList.size() == count.get()) {
            taskStatus = TaskStatus.FAILURE;
        }
        if (Objects.equals(taskStatus, TaskStatus.SUCCESS)) {
            //将催收资源数据和分案结果明细上传到OSS
            tryToRunFileUploadService.uploadTryFile(taskLog.getId(),userMap,tryToRunAllotDetails,codes);
        }
        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), taskStatus, joiner.toString());
    }


    /**
     * 户数均分
     *
     * @param caseInfoList 可分配客户信息
     * @param users        分案开关为开启的经办信息
     * @param ruleCode     规则码信息
     * @param taskLog      分案任务
     */
    public List<TryToRunAllotDetail> allotNumberAverageForTryToRun(List<CaseInfo> caseInfoList,
                                                                   List<User> users,
                                                                   RuleCode ruleCode,
                                                                   TaskLog taskLog) {
        log.info("试跑,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
        // 案件数量
        int distributeSize = caseInfoList.size();
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        RuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> this.getAmountByRuleCode(ruleCodeAlgorithm, caseInfo))).collect(Collectors.toList());
        Collections.reverse(caseInfoList);

        LinkedList<CaseInfo> dataSourceLinkedList = Lists.newLinkedList(caseInfoList);
        //参与分案的经办分案系数之和
        users = users.stream().filter(v -> v.getProportion().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
        BigDecimal allHandleProportion = users.stream().map(User::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, BigDecimal.ROUND_HALF_UP);
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        for (User user : users) {
            AllotRunningModel preExecution = new AllotRunningModel();
            //经办本次分案数量, 个人系数 * 案件数量 / 总系数
            BigDecimal multiply =  user.getProportion().multiply(new BigDecimal(distributeSize)).divide(allHandleProportion,4,BigDecimal.ROUND_HALF_UP).setScale(4, BigDecimal.ROUND_HALF_UP);
            int thisLoanInfoCount = multiply.intValue();
            preExecution.setThisCaseCount(thisLoanInfoCount);
            if (thisLoanInfoCount==0){
                preExecution.setFlag(true);
            }
            preExecution.setHandleId(user.getId());
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            preExecution.setRandomValue(Math.random());
            distributeModels.add(preExecution);
        }
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount).thenComparing(AllotRunningModel::getRandomValue));
        // 案件分配执行
        allotCaseService.allocatedCaseForNumberAvg(dataSourceLinkedList, distributeModels, new HashMap<>(), ruleCode);
        //处理分案过程的数据
        List<TryToRunAllotDetail> tryToRunAllotDetails = dealWithAllotResult(distributeModels, ruleCode);
        log.info("试跑结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        return tryToRunAllotDetails;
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
    public List<TryToRunAllotDetail> allotNumberWaterTryToRun(List<CaseInfo> caseInfoList,
                                                              List<User> users,
                                                              RuleCode ruleCode,
                                                              TaskLog taskLog) {
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
        /*
         * 分配数据模型
         **/
//        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, AllotRunningModel> allotModelMap = new HashMap<>();
        for (User user : users) {
            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setHandleId(user.getId());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            // 经办名下存量案件逾期总金额
            BigDecimal stockOverdueMoney = handleStockCaseInfoRepository.findByUserId(user.getId());
            if (Objects.nonNull(stockOverdueMoney)) {
                preExecution.setStockOverdueMoney(stockOverdueMoney);
            }
//            distributeModels.add(preExecution);
            allotModelMap.put(user.getId(), preExecution);
        }
        // 将案件按逾期金额进行降序排序
        caseInfoList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //进行分案
        numberWater(caseInfoLinkedList, allotModelMap, ruleCode);

        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        //处理分案中的数据
        List<TryToRunAllotDetail> allotDetails = dealWithAllotResult(runningModels, ruleCode);
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        return allotDetails;
    }

    /**
     * 户数均分-切片
     *
     * @param caseInfoList 待分配的案件
     * @param users        经办
     * @param ruleCode     规则码
     * @param taskLog      分案任务
     * @Description
     */
    public List<TryToRunAllotDetail> allotNumberAverageSlicingAlgorithmForMajor(List<CaseInfo> caseInfoList,
                                                                                List<User> users,
                                                                                RuleCode ruleCode,
                                                                                TaskLog taskLog) {
        log.info("切片分案开始,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        List<HandleResponse> handleResponseLinkedList = allotCaseService.handleResponses(users);
        LinkedList<AllotRunningModel> distributeModels = allotCaseService.initDistributeModel(caseInfoList, new LinkedList<>(handleResponseLinkedList), ruleCode, "Major");

        // 算法
        distributeModels = allotCaseService.distributeCase(caseInfoList, distributeModels, ruleCode);

        //处理分案中的数据
        List<TryToRunAllotDetail> allotDetails = dealWithAllotResult(distributeModels, ruleCode);
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        return allotDetails;
    }


    /**
     * 户数均分-切片
     *
     * @param caseInfoList 待分配的案件
     * @param users        经办
     * @param ruleCode     规则码
     * @param taskLog      分案任务
     * @Description
     */
    public List<TryToRunAllotDetail> allotNumberAverageSlicingAlgorithmForMajorV2(List<CaseInfo> caseInfoList,
                                                                                  List<User> users,
                                                                                  RuleCode ruleCode,
                                                                                  TaskLog taskLog) {
        log.info("切片分案开始,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        List<HandleResponse> handleResponseLinkedList = allotCaseService.handleResponses(users);
        LinkedList<AllotRunningModel> distributeModels = allotCaseService.initDistributeModel(caseInfoList, new LinkedList<>(handleResponseLinkedList), ruleCode, "Major");

        // 新算法
        AlgorithmAbstractHandler handler = algorithmHandlerFactory.getHandlerMap(AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL.name());
        AllotInputDTO allotInputDTO = new AllotInputDTO();
        allotInputDTO.setCaseInfoList(caseInfoList);
        allotInputDTO.setRuleCode(ruleCode.getRuleCode());
        allotInputDTO.setDistributeModels(distributeModels);
        handler.dealAllot(allotInputDTO);


        //处理分案中的数据
        List<TryToRunAllotDetail> allotDetails = dealWithAllotResult(distributeModels, ruleCode);
        log.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        return allotDetails;
    }

    public List<TryToRunAllotDetail> dealWithAllotResult(List<AllotRunningModel> distributedMode,
                                                         RuleCode ruleCode) {
        List<TryToRunAllotDetail> tryToRunAllotDetails = new ArrayList<>();
        if (distributedMode.isEmpty()) {
            log.info("本次规则码运行未分配任何实体,规则码code{}", ruleCode.getRuleCode());
            return tryToRunAllotDetails;
        }
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        //处理分案数据进行入库操作
        return interiorTryToRunService.dealWithAllotData(hasDistributedMode, ruleCode);
    }

    public void numberWater(LinkedList<CaseInfo> caseInfoLinkedList,
                            Map<Long, AllotRunningModel> allotModelMap,
                            RuleCode ruleCode) {
        log.info("试跑-当前规则码:{},执行户数注水算法,开始时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
        while (caseInfoLinkedList.size() > 0) {
            List<AllotRunningModel> allotRunningModels = allotRunningModels(allotModelMap);
            AllotRunningModel runningModel = allotRunningModels.get(0);
            AllotRunningModel allotRunningModel = allotModelMap.get(runningModel.getHandleId());
            CaseInfo caseInfo = caseInfoLinkedList.pollFirst();
            // 每次分配累加存量案件
            allotRunningModel.setStockOverdueMoney(allotRunningModel.getStockOverdueMoney().add(caseInfo.getTotalOverdueAmount()));
            allotModelMap.put(runningModel.getHandleId(), allotRunningModel);
            List<CaseInfo> alloted = allotRunningModel.getCaseInfo();
            alloted.add(caseInfo);
            allotRunningModel.setCaseInfo(alloted);
            caseInfoLinkedList.remove(caseInfo);
        }
        log.info("试跑-已完成户数注水,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
    }

    /**
     * 每分完一个案件重新对经办名下存量案件进行升序排序
     *
     * @param allotModelMap
     * @return
     */
    private List<AllotRunningModel> allotRunningModels(Map<Long, AllotRunningModel> allotModelMap) {
        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        runningModels.sort(Comparator.comparing(AllotRunningModel::getStockOverdueMoney));
        return runningModels;
    }

    private BigDecimal getAmountByRuleCode(RuleCodeAlgorithm ruleCodeAlgorithm, CaseInfo caseInfo) {
        // 开关未开，返回逾期总金额
        if (!Objects.equals(switchConfigs.getAresTelNewAlgorithmSwitch(), 1)) {
            return caseInfo.getTotalOverdueAmount();
        }
        return caseAllotHelper.getAllotAmountByAlgorithm(ruleCodeAlgorithm, caseInfo);
    }

    /**
     * 试跑蛇形分配案例的函数。
     * 根据给定的规则代码和案例信息列表，尝试对用户进行蛇形分配。
     * 此方法主要用于测试和演示如何根据规则和案例信息进行用户分配。
     *
     * @param ruleCode 规则代码，用于确定分配规则。
     * @param caseInfoList 案例信息列表，包含待分配的案例。
     * @param users 用户列表，是待分配的对象。
     * @return 返回一个详细列表，包含每个案例的分配详情。
     */
    public List<TryToRunAllotDetail> tryToRunSnakeAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> users) {
        if (CollectionUtils.isEmpty(caseInfoList)) {
            log.warn("分配案件失败，有效待分配案件为空");
            return new ArrayList<>();
        }
        // 规则码不为空则查询规则码信息
        if (ruleCode == null) {
            log.warn("分配案件失败，有效待分配的规则码为空");
            return new ArrayList<>();
        }
        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());

        // 获取待分配经办信息和分案上下文
        RuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(AllotCaseReqConvert.toTryAllotCaseInfoModelList(ruleCode, caseInfoList));
        distributeContext.setAlgorithmType(AlgorithmType.NUM_AVG_NOSTOCK_RANDOM_SNAKE);
        distributeContext.setAmountType(ruleCodeAlgorithm.getAmountType());
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setRuleCode(ruleCode.getRuleCode());
        List<UserInfoModel> userInfoModels = caseInfoRecordService.getUserInfoModels(users, ruleCode, caseNumbers);
        // 获取具体算法实现类并执行分案
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userInfoModels);
        // 保存分案结果数据
        return interiorTryToRunService.dealWithAllTryRunAllotData(distributeContext, ruleCode, userInfoModels);
    }

    /**
     * 试跑-户数注水随机分案
     *
     * @param ruleCode 规则代码，用于确定水资源分配的规则。
     * @param caseInfoList 案例信息列表，包含需要进行水资源分配的案例。
     * @param users 用户列表，用于模拟或实际操作水资源分配的用户。
     * @return 返回一个详细列表，包含每个尝试运行的分配案例的详细信息。
     */
    public List<TryToRunAllotDetail> tryToRunNumWaterAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> users) {
        if (CollectionUtils.isEmpty(caseInfoList)) {
            log.warn("分配案件失败，有效待分配案件为空");
            return new ArrayList<>();
        }
        // 规则码不为空则查询规则码信息
        if (ruleCode == null) {
            log.warn("分配案件失败，有效待分配的规则码为空");
            return new ArrayList<>();
        }
        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());
        // 获取待分配经办信息和分案上下文
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(AllotCaseReqConvert.toTryAllotCaseInfoModelList(ruleCode, caseInfoList));
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setRuleCode(ruleCode.getRuleCode());
        List<UserInfoModel> userInfoModels = caseInfoRecordService.getUserInfoModels(users, ruleCode, caseNumbers);
        // 获取具体算法实现类并执行分案
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userInfoModels);
        // 保存分案结果数据
        return interiorTryToRunService.dealWithAllTryRunAllotData(distributeContext, ruleCode, userInfoModels);
    }

    /**
     * 试跑-户数注水随机分案
     *
     * @param ruleCode 规则代码，用于确定水资源分配的规则。
     * @param caseInfoList 案例信息列表，包含需要进行水资源分配的案例。
     * @param users 用户列表，用于模拟或实际操作水资源分配的用户。
     * @return 返回一个详细列表，包含每个尝试运行的分配案例的详细信息。
     */
    public List<TryToRunAllotDetail> tryToRunNumWaterDeptAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> users) {
        if (CollectionUtils.isEmpty(caseInfoList)) {
            log.warn("分配案件失败，有效待分配案件为空");
            return new ArrayList<>();
        }
        // 规则码不为空则查询规则码信息
        if (ruleCode == null) {
            log.warn("分配案件失败，有效待分配的规则码为空");
            return new ArrayList<>();
        }
        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());
        // 获取待分配经办信息和分案上下文
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(AllotCaseReqConvert.toTryAllotCaseInfoModelList(ruleCode, caseInfoList));
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM_DEPT);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setRuleCode(ruleCode.getRuleCode());
        List<UserInfoModel> userInfoModels = caseInfoRecordService.getUserInfoModels(users, ruleCode, caseNumbers);
        // 获取具体算法实现类并执行分案
        distributeContext =algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userInfoModels);
        // 保存分案结果数据
        return interiorTryToRunService.dealWithAllTryRunAllotData(distributeContext, ruleCode, userInfoModels);
    }
}
