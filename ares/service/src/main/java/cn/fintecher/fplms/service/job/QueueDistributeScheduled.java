package cn.fintecher.fplms.service.job;


import cn.caijiajia.collectionbase.algorithm.model.AllocatedThreadContext;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.PlcRuleCodeDistributionRespository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import cn.fintecher.fplms.service.service.enums.CodeDistributeTypeEnum;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.fintecher.fplms.service.utils.MemoryPaginationUtils;
import cn.hutool.core.collection.CollectionUtil;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * 执行分案
 *
 * @Description 执行分案
 * @Date 2021 /05/28 16:10
 */
@Service
public class QueueDistributeScheduled {

    private final static Logger logger = LoggerFactory.getLogger(QueueDistributeScheduled.class);

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private CaseTaskLogService caseTaskLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Autowired
    private DayJobLogService dayJobLogService;

    @Autowired
    private ManualDayJobLogService manualDayJobLogService;

    /**
     * The Manual allot for major service.
     */
    @Autowired
    ManualAllotForMajorService manualAllotForMajorService;

    @Resource(name = "waterInjectionAlgorithmImpl")
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    @Resource(name = "numberAverageSliceNoStockAlgorithmImpl")
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    @Autowired
    private AllocatedCaseService allocatedCaseService;
    @Autowired
    private CollectionDetailService collectionDetailService;
    @Autowired
    private MonthAllotRecordService monthAllotRecordService;
    @Autowired
    private Configs configs;

    @Autowired
    PlcRuleCodeDistributionRespository plcRuleCodeDistributionRespository;

    /**
     * Distribute case by rule code.
     *
     * @param batchNo   the batch no
     * @param userModel the user model
     * @param runMode the user model
     */
    public void distributeCaseByRuleCode(String batchNo, UserModel userModel,String runMode) {
        //日批监控日志
        Date beginDate = new Date();

        StringBuilder runSize = new StringBuilder();
        StringBuilder notRunSize = new StringBuilder();
        /*
         *   查找所有有效的规则码信息(电催)
         */
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.TEL)).and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)).and(QRuleCode.ruleCode1.tenantCode.eq(Tenant.SHUHE.getCode()));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        if (ruleCodeList.isEmpty()) {
            logger.info("当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            return;
        }
        // 剔除不为算法预分配的rule_code
        ruleCodeList.removeIf(ruleCode -> {
            if (StringUtils.isBlank(ruleCode.getCodeDistributeType())) {
                return false;
            }
            return !Objects.equals(ruleCode.getCodeDistributeType(), CodeDistributeTypeEnum.PRE_ALGORITHM_DISTRIBUTE.name());
        });
        //新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLog(TaskType.PRODUCTION);
        CountDownLatch latch = new CountDownLatch(ruleCodeList.size());
        ruleCodeList.forEach(ruleCode -> {
            if (isDouDiRule(ruleCode.getRuleCode())) {
                // 0508线程执行大数量级案件量的规则码
                AsyncProcessQueue.execute(() -> {
                    /**
                     * 当前兜底规则码
                     */
                    try {
                        ruleCaseDistribute(ruleCode, runSize, notRunSize, batchNo, taskLog,runMode);
                    } catch (Exception e) {
                        logger.error("规则码code：{},分案失败", ruleCode.getRuleCode(), e);
                        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, null);
                    } finally {
                        latch.countDown();
                    }
                });
            }else {
                // 0508half线程执行少数量级案件量的规则码
                AsyncProcessQueue.executeHalf(() -> {
                    try {
                        ruleCaseDistribute(ruleCode, runSize, notRunSize, batchNo, taskLog,runMode);
                    } catch (Exception e) {
                        logger.error("规则码code：{},分案失败", ruleCode.getRuleCode(), e);
                        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, null);
                    } finally {
                        latch.countDown();
                    }
                });
            }
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            logger.error("分案算法执行时countDownLatch等待异常", e);
        }
        // 更新分案任务的状态
        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.SUCCESS, null);
        //插入日批监控日志
        String formatLog = String.format("运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeList.size(), runSize, notRunSize);
        dayJobLogService.saveAllotCaseJobLog(batchNo, beginDate, formatLog);
        //用户不为空的为手动运行规则码
        if (Objects.nonNull(userModel)) {
            manualDayJobLogService.saveManualDayJob(userModel, TaskStatus.SUCCESS, ruleCodeList.size(), runSize.toString(), notRunSize.toString(), null, OperatorType.MANUAL_RULE_CODE);
        }
    }

    /**
     * Distribute case by rule code.
     *
     * @param batchNo   the batch no
     * @param userModel the user model
     * @param runMode the runMode
     */
    public void distributeCaseByRuleCodeSerial(String batchNo, UserModel userModel,String runMode) {
        //日批监控日志
        Date beginDate = new Date();

        StringBuilder runSize = new StringBuilder();
        StringBuilder notRunSize = new StringBuilder();
        /*
         *   查找所有有效的规则码信息(电催)
         */
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.TEL)).and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)).and(QRuleCode.ruleCode1.tenantCode.eq(Tenant.SHUHE.getCode()));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        if (ruleCodeList.isEmpty()) {
            logger.info("当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            return;
        }
        // 剔除不为算法预分配的rule_code
        ruleCodeList.removeIf(ruleCode -> {
            if (StringUtils.isBlank(ruleCode.getCodeDistributeType())) {
                return false;
            }
            return !Objects.equals(ruleCode.getCodeDistributeType(), CodeDistributeTypeEnum.PRE_ALGORITHM_DISTRIBUTE.name());
        });
        //新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLog(TaskType.PRODUCTION);
        ruleCodeList.forEach(ruleCode -> {
            //先保存一条记录
            TaskLog taskLogRule = caseTaskLogService.insertTaskLogByRuleCode(TaskType.RULE_CODE_DISTRIBUTE,ruleCode.getRuleCode(),taskLog.getId()+"");
            try {
                ruleCaseDistribute(ruleCode, runSize, notRunSize, batchNo, taskLog,runMode);
                caseTaskLogService.updateTaskLogStatus(taskLogRule.getId(), TaskStatus.SUCCESS, null);
            } catch (Exception e) {
                logger.error("规则码code：{},分案失败", ruleCode.getRuleCode(), e);
                caseTaskLogService.updateTaskLogStatus(taskLogRule.getId(), TaskStatus.FAILURE, null);
            }
        });
        // 更新分案任务的状态
        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.SUCCESS, null);
        //插入日批监控日志
        String formatLog = String.format("运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeList.size(), runSize, notRunSize);
        dayJobLogService.saveAllotCaseJobLog(batchNo, beginDate, formatLog);
        //用户不为空的为手动运行规则码
        if (Objects.nonNull(userModel)) {
            manualDayJobLogService.saveManualDayJob(userModel, TaskStatus.SUCCESS, ruleCodeList.size(), runSize.toString(), notRunSize.toString(), null, OperatorType.MANUAL_RULE_CODE);
        }
    }

    private void ruleCaseDistribute(RuleCode ruleCode, StringBuilder runSize, StringBuilder notRunSize, String batchNo, TaskLog taskLog,String runMode) {
        List<Handle> handleList = new ArrayList<>(ruleCode.getHandleSet());
        if (handleList.isEmpty()) {
            //未运行的规则码
            notRunSize.append(ruleCode.getRuleCode()).append(",");
            logger.info("该规则码下{}:没有配置的经办信息!", ruleCode.getRuleCode());
            return;
        }
        //催收资源
        List<User> userList = userService.userList(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
        //催收资源明细
        List<User> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
        allUserInfo.addAll(userList);
        //判断催收资源的分案系数是否都为0
        if (allotCaseService.proportionAllNull(userList)) {
            //未运行的规则码
            notRunSize.append(ruleCode.getRuleCode()).append(",");
            logger.info("该规则码下{}:催收资源分案系数都为0!", ruleCode.getRuleCode());
            return;
        }
        //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
        List<User> users = allotCaseService.collectionFiltration(userList.stream().map(User::getId).collect(Collectors.toList()));
        /*
         * 过滤分案开关 如果经办的分案开关为关闭状态，则不分配
         **/
//      List<User> users = userList.stream().filter(user -> Objects.equals(user.getCaseSwitch().name(), SwitchState.OPEN.name())).collect(Collectors.toList());
        if (users.isEmpty()) {
            //未运行的规则码
            notRunSize.append(ruleCode.getRuleCode()).append(",");
            logger.info("该规则码下{}:催收资源未参与分案!", ruleCode.getRuleCode());
            return;
        }

        /*
         * 查找属于该规则码下的客户信息
         **/
        // 0424改为单独排序查询
        CaseInfo maxDueCaseInfo = caseInfoRecordService.getMaxDueDaysCaseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
        if (Objects.isNull(maxDueCaseInfo)) {
            //未运行的规则码
            notRunSize.append(ruleCode.getRuleCode()).append(",");
            logger.info("该规则码下{}:没有客户信息!", ruleCode.getRuleCode());
            return;
        }
        /**
         * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
         * 小于案件最大逾期天数则不分案
         */
        if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
            if (ruleCode.getExpireDay() < maxDueCaseInfo.getOverdueDays()) {
                //未运行的规则码
                notRunSize.append(ruleCode.getRuleCode()).append(",");
                logger.info("该规则码下{}:设置逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案!", ruleCode.getRuleCode());
                return;
            }
        }
        Integer processCaseSize;
        // 0424 若为兜底规则增加分批处理
        if (isDouDiRule(ruleCode.getRuleCode())) {
            processCaseSize = douDiRuleBatchProcess(batchNo, users, ruleCode, taskLog, allUserInfo,runMode);
        }else {
            processCaseSize = ruleBatchProcess(batchNo, users, ruleCode, taskLog, allUserInfo,runMode);
        }
        caseTaskLogService.updateTaskLog(taskLog.getId(), processCaseSize, userList.size());
        //运行的规则码
        runSize.append(ruleCode.getRuleCode()).append(",");
    }

    private boolean isDouDiRule(String ruleCode) {
        return configs.getCaseDistributeDouDiRules().contains(ruleCode);
    }

    /**
     * 兜底规则码执行后的月度汇总记录保存
     * @param ruleCode
     */
    private void postSaveMonthAllocatedRecords(RuleCode ruleCode, List<User> users) {
        // 缓存月度记录
        List<MonthAllocatedRecord> monthAllocatedRds = allotCaseService.getMonthAllocatedRedisForDouDiRule(ruleCode.getRuleCode());
        logger.info("规则码{},月度分案记录缓存开始汇总保存", ruleCode.getRuleCode());
        if (CollectionUtil.isNotEmpty(monthAllocatedRds)) {
            // 查询数据库汇总
            List<Long> collectorCodes = users.stream().map(User::getId).collect(Collectors.toList());
            List<MonthAllocatedRecord> monthAllocatedRecordsDb = allotCaseService.findMonthAllocatedRecords(ruleCode, collectorCodes);
            logger.info("规则码{},月度分案记录缓存汇总DB保存,rdsRecords={}，dbRecords={}", ruleCode.getRuleCode(), monthAllocatedRds, monthAllocatedRecordsDb);
            if (CollectionUtil.isNotEmpty(monthAllocatedRecordsDb)) {
                monthAllocatedRds.forEach(record -> monthAllocatedRecordsDb.stream().forEach(dbRecord -> {
                    if (record.getUserId().equals(dbRecord.getUserId())) {
                        record.setId(dbRecord.getId());
                        record.setAllocatedAmount(dbRecord.getAllocatedAmount().add(record.getAllocatedAmount()));
                        record.setAllocatedNumber(Math.addExact(dbRecord.getAllocatedNumber(), record.getAllocatedNumber()));
                        record.setRuleCode(dbRecord.getRuleCode());
                        record.setAllocatedYear(dbRecord.getAllocatedYear());
                        record.setAllocatedMonth(dbRecord.getAllocatedMonth());
                        record.setTurnProperty(dbRecord.getTurnProperty());
                        record.setCreatedAt(dbRecord.getCreatedAt());
                    }
                }));
            }
            monthAllotRecordService.saveAllMonthAllotRecord(monthAllocatedRds, ruleCode, TurnProperty.MAJOR);
        }
        logger.info("规则码{},月度分案记录入库完成", ruleCode.getRuleCode());
        // 删除执行中的缓存
        allotCaseService.deleteMonthAllocatedRedisForDouDiRule(ruleCode.getRuleCode());
        logger.info("规则码{},删除分配执行中缓存的月度汇总记录集合信息", ruleCode.getRuleCode());
    }

    /**
     * 兜底规则批次处理
     * @param batchNo 批次号
     * @return 返回数量
     */
    private Integer douDiRuleBatchProcess(String batchNo, List<User> users, RuleCode ruleCode, TaskLog taskLog, List<User> allUserInfo,String runMode) {
        List<CaseInfo> allCaseInfoList = caseInfoRecordService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
        if (CollectionUtil.isEmpty(allCaseInfoList)) {
            return 0;
        }
        //查询plc_case_info_record表排除已经分案的
        Set caseNumbers =caseInfoRecordService.getCaseNumbersByRuleCode(ruleCode.getRuleCode());
        if(CollectionUtil.isNotEmpty(caseNumbers)){
            //过滤已分案的
            allCaseInfoList = allCaseInfoList.stream().filter(caseInfo -> !caseNumbers.contains(caseInfo.getCaseNumber())).collect(Collectors.toList());
        }
        if (CollectionUtil.isEmpty(allCaseInfoList)){
            return 0;
        }
        int processSizeNum = 0;
        Integer batchPageSize = configs.getCaseDistributeDouDiRuleBatchSize();
        int totalNum = allCaseInfoList.size();
        int totalPageNum = totalNum % batchPageSize > 0 ? totalNum / batchPageSize + 1 : totalNum / batchPageSize;
        CountDownLatch douDiLatch = new CountDownLatch(totalPageNum);
        for (int batchPageNum = 1; batchPageNum <= totalPageNum; batchPageNum++) {
            // 兜底规则码批次
            List<CaseInfo> caseInfoList = MemoryPaginationUtils.nextPageRecords(allCaseInfoList, batchPageNum, batchPageSize);
            if (CollectionUtil.isEmpty(caseInfoList)) {
                continue;
            }
            logger.info("规则码:{}分案批次开始,batchPageNum={},待处理[{}]条数据", ruleCode.getRuleCode(), batchPageNum, caseInfoList.size());
            AsyncProcessQueue.execute(() -> {
                try {
                    distributionModeAllot(caseInfoList, users, ruleCode, new TaskLog(), allUserInfo);
                } catch (Exception e) {
                    //捕获异常，记录信息
                    if(RunMode.JOB.name().equals(runMode)){
                        PlcRuleCodeDistribution plcRuleCodeDistribution = new PlcRuleCodeDistribution();
                        plcRuleCodeDistribution.setBatchNo(batchNo);
                        plcRuleCodeDistribution.setIsFallback(1);
                        plcRuleCodeDistribution.setRuleCode(ruleCode.getRuleCode());
                        plcRuleCodeDistribution.setStatus("INIT");
                        plcRuleCodeDistribution.setCreatedAt(new Date());
                        plcRuleCodeDistribution.setUpdatedAt(new Date());
                        plcRuleCodeDistributionRespository.saveAndFlush(plcRuleCodeDistribution);
                    }

                    logger.error("分案算法执行时，分配执行操作异常", e);
                } finally {
                    douDiLatch.countDown();
                }
            });
            // 执行后批次参数处理
            processSizeNum = processSizeNum + caseInfoList.size();
            logger.info("规则码:{}分案批次完成,next batchPageNum={},已处理数量[{}]", ruleCode.getRuleCode(), batchPageNum, processSizeNum);
        }
        try {
            douDiLatch.await();
        } catch (InterruptedException e) {
            logger.error("分案算法执行时douDiLatch等待异常", e);
        }
        // 兜底规则-月度记录汇总保存一次
        postSaveMonthAllocatedRecords(ruleCode, users);
        // 兜底规则-催收资源明细插入一次
        collectionDetailService.saveCollectionDetail(allUserInfo, taskLog.getId(), ruleCode);
        logger.info("规则码{},催收资源用户数[{}]入库一次完成", ruleCode.getRuleCode(), allUserInfo.size());
        logger.info("规则码:{}分案结束,一共处理[{}]条数据", ruleCode.getRuleCode(), processSizeNum);
        return processSizeNum;
    }

    /**
     * 非兜底规则处理
     * @param batchNo 批次号，用于标识本次处理的批次。
     * @param users 用户列表，即将案件分配给这些用户处理。
     * @param ruleCode 规则码，用于确定案件的分配规则。
     * @param taskLog 任务日志，记录本次处理的任务相关信息。
     * @param allUserInfo 全部用户信息列表，用于在分配案件时参考。
     * @return 返回案件列表的大小，即本次处理的案件数量。
     */
    private Integer ruleBatchProcess(String batchNo, List<User> users, RuleCode ruleCode, TaskLog taskLog, List<User> allUserInfo,String runMode) {
        List<CaseInfo> caseInfoList = caseInfoRecordService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
        Integer caseListSize = caseInfoList.size();
        logger.info("规则码:{}分案开始,待处理[{}]条数据", ruleCode.getRuleCode(), caseListSize);
        try{
            distributionModeAllot(caseInfoList, users, ruleCode, taskLog, allUserInfo);
        }catch (Exception e){
            //捕获异常 插入信息; todo
            if(RunMode.JOB.name().equals(runMode)){
                PlcRuleCodeDistribution plcRuleCodeDistribution = new PlcRuleCodeDistribution();
                plcRuleCodeDistribution.setBatchNo(batchNo);
                plcRuleCodeDistribution.setIsFallback(0);
                plcRuleCodeDistribution.setRuleCode(ruleCode.getRuleCode());
                plcRuleCodeDistribution.setStatus("INIT");
                plcRuleCodeDistribution.setCreatedAt(new Date());
                plcRuleCodeDistribution.setUpdatedAt(new Date());
                plcRuleCodeDistributionRespository.saveAndFlush(plcRuleCodeDistribution);
            }
            logger.error("分案算法执行时，分配执行操作异常", e);
            caseListSize=0;
        }

        // 执行后批次参数处理
        logger.info("规则码:{}分案结束,此次处理数量[{}]", ruleCode.getRuleCode(), caseListSize);
        return caseListSize;
    }

    /**
     * 分配执行
     *
     * @param caseInfoList 待分配的案件列表，每个案件是一个CaseInfo对象。
     * @param users        可用的用户列表，案件将被分配给这些用户。
     * @param ruleCode     分配规则码，包含分配模式和其他相关规则信息。
     * @param taskLog      任务日志对象，用于记录分配过程中的操作日志。
     * @param allUserInfo  所有用户的信息列表，可能包含分配目标用户之外的其他用户信息。
     */
    public void distributionModeAllot(List<CaseInfo> caseInfoList, List<User> users, RuleCode ruleCode, TaskLog taskLog, List<User> allUserInfo) {
        switch (ruleCode.getDistributionMode()) {
            case NUMBER_AVERAGE:
                //户数均分
                allotCaseService.allotNumberAverage(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                break;
            //户数注水
            case NUMBER_WATER:
                allotCaseService.allotNumberWater(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                break;
            case NUMBER_AVERAGE_SLICING_ALGORITHM:
                allotCaseService.allotNumberAverageSlicingAlgorithm(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                break;
            case INJECTION_ALGORITHM:
                LinkedList<AllotRunningModel> allocatedUsers = waterInjectionAlgorithm.execute(ruleCode, caseInfoList, users);
                allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, null, allUserInfo, allocatedUsers,null);
                break;
            case NUMBER_AVERAGE_SLICE_NO_STOCK:
                LinkedList<AllotRunningModel> allocatedUserList = numberAverageSliceNoStockAlgorithm.execute(ruleCode, caseInfoList, users);
                allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, null, allUserInfo, allocatedUserList,null);
                break;
            case NUM_AVG_SLICING_ALGORITHM_V2:
                allotCaseService.allotNumberAverageSlicingAlgorithmV2(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                break;
            // 户数均分随机蛇形分配算法(不考虑存量)
            case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
//                runSnakeAllotCase(ruleCode, caseInfoList, users, users);
                break;
            // 户数注水随机(默认考虑存量)
            case NUMBER_WATER_RANDOM:
                runNumberWaterAllotCase(ruleCode, caseInfoList, users, taskLog.getId(), allUserInfo);
                break;
            // 户数注水(机构切片算法)
            case NUMBER_WATER_RANDOM_DEPT:
                runNumberWaterDeptAllotCase(ruleCode, caseInfoList, users, taskLog.getId(), allUserInfo);
                break;
            default:
                break;
        }
    }

    /**
     * 运行户数注水随机(默认考虑存量)
     *
     * @param ruleCode       规则编码
     * @param caseInfoList   案例信息列表
     * @param needAllotUsers 需要分配的用户列表
     * @param taskLogId      任务日志ID
     * @param allUsers       所有用户列表
     */
    public void runNumberWaterAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers, Long taskLogId, List<User> allUsers) {
        AllocatedThreadContext.set(new DistributeContext());
        try {
            allotCaseService.runNumberWaterAllotCase(ruleCode, caseInfoList, needAllotUsers);
            // 分配结果信息保存
            allocatedCaseService.saveAllotCaseResult(ruleCode, taskLogId, allUsers);
        } finally {
            // 清理线程变量
            AllocatedThreadContext.clearThreadObject();
        }
    }

    /**
     * 运行户数注水(机构切片算法)
     *
     * @param ruleCode       规则编码
     * @param caseInfoList   案例信息列表
     * @param needAllotUsers 需要分配的用户列表
     * @param taskLogId      任务日志ID
     * @param allUsers       所有用户列表
     */
    public void runNumberWaterDeptAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers, Long taskLogId, List<User> allUsers) {
        AllocatedThreadContext.set(new DistributeContext());
        try {
            allotCaseService.runNumberWaterDeptAllotCase(ruleCode, caseInfoList, needAllotUsers);
            // 分配结果信息保存
            allocatedCaseService.saveAllotCaseResult(ruleCode, taskLogId, allUsers);
        } finally {
            // 清理线程变量
            AllocatedThreadContext.clearThreadObject();
        }
    }


    /**
     * 手工规则码分案
     *
     * @param batchNo      the batch no
     * @param handRuleCode the hand rule code
     * @param userModel    the user model
     * @param runMode    the user model
     */
    public void distributeCaseByHandRuleCode(String batchNo, String handRuleCode,UserModel userModel,String runMode) {
        //日批监控日志
        Date beginDate = new Date();
        StringBuilder runSize = new StringBuilder();
        StringBuilder notRunSize = new StringBuilder();
        /*
         *   查找所有有效的规则码信息(电催)
         */
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.TEL)).
                and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)).
                and(QRuleCode.ruleCode1.tenantCode.eq(Tenant.SHUHE.getCode())).
                and(QRuleCode.ruleCode1.ruleCode.eq(handRuleCode));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        if (ruleCodeList.isEmpty()) {
            logger.info("当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            return;
        }
        // 剔除不为算法预分配的rule_code
        ruleCodeList.removeIf(ruleCode -> {
            if (StringUtils.isBlank(ruleCode.getCodeDistributeType())) {
                return false;
            }
            return !Objects.equals(ruleCode.getCodeDistributeType(), CodeDistributeTypeEnum.PRE_ALGORITHM_DISTRIBUTE.name());
        });
        //新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLog(TaskType.PRODUCTION);
        ruleCodeList.forEach(ruleCode -> {
            try {
                ruleCaseDistribute(ruleCode, runSize, notRunSize, batchNo, taskLog,runMode);
            } catch (Exception e) {
                logger.error("规则码code：{},分案失败", ruleCode.getRuleCode(), e);
                caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, null);
            }
        });
        // 更新分案任务的状态
        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.SUCCESS, null);
        //插入日批监控日志
        String formatLog = String.format("运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeList.size(), runSize, notRunSize);
        dayJobLogService.saveAllotCaseJobLog(batchNo, beginDate, formatLog);
        //用户不为空的为手动运行规则码
        if (Objects.nonNull(userModel)) {
            manualDayJobLogService.saveManualDayJob(userModel, TaskStatus.SUCCESS, ruleCodeList.size(), runSize.toString(), notRunSize.toString(), null, OperatorType.MANUAL_RULE_CODE);
        }
    }
}
