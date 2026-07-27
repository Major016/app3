package cn.fintecher.fplms.service.job;

import cn.caijiajia.hydra.common.constant.JobTypeEnum;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 预测外呼分案
 */
@Service
@Slf4j
public class RecommendDistributeScheduled {

    @Autowired
    private PlcRecommendRuleFlagRepository plcRecommendRuleFlagRepository;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private CaseTaskLogService caseTaskLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private DayJobLogService dayJobLogService;

    @Resource(name = "numberAverageSliceNoStockAlgorithmImpl")
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private PlcRecommendCaseService plcRecommendCaseService;

    @Resource(name = "waterInjectionAlgorithmImpl")
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;


    public void distributeCaseByRuleCode() {
        String batchNo=getBatchNo();
        //日批监控日志
        Date beginDate = new Date();
        int ruleCodeSize;
        StringBuilder runSize = new StringBuilder();
        StringBuilder notRunSize = new StringBuilder();
        /*
         *查询当前批次案件导入job是否成功
         */
        String caseInfoJobStatus=batchJobStatusRepository.findStatus(batchNo, DayBatchImportConstant.CASE_INFO_JOB);
        if(StringUtils.isEmpty(caseInfoJobStatus) || !DayBatchImportConstant.DONE.equals(caseInfoJobStatus)){
            return ;
        }
        /*
         *   查找所有有效的规则码信息(智能推荐)
         */
        BooleanBuilder recommendRuleCodeBuilder=new BooleanBuilder();
        recommendRuleCodeBuilder.and(QPlcRecommendRuleFlag.plcRecommendRuleFlag.status.eq(RecommendRuleFlagStatus.READY));
        List<PlcRecommendRuleFlag> plcRecommendRuleFlags = IterableUtils.toList(plcRecommendRuleFlagRepository.findAll(recommendRuleCodeBuilder));
        if(CollectionUtils.isEmpty(plcRecommendRuleFlags)){
            log.info("智能推荐分案-当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            return;
        }
        List<String> ruleCodes=plcRecommendRuleFlags.stream().map(x->x.getRuleCode()).collect(Collectors.toList());
        // 将标记好的规则码置为处理中
        plcRecommendRuleFlagRepository.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.RUNING.name(),ruleCodes,batchNo );
        BooleanBuilder ruleCodeBuilder = new BooleanBuilder();
        //step1. 读取中间表查询哪些规则码已经准备好可以分案
        ruleCodeBuilder.and(QRuleCode.ruleCode1.ruleCode.in(ruleCodes));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(ruleCodeBuilder));
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            plcRecommendRuleFlagRepository.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.READY.name(),ruleCodes,batchNo );
            return;
        }
        ruleCodeSize = ruleCodeList.size();
        // 新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLog(TaskType.PRODUCTION);
        CountDownLatch latch = new CountDownLatch(ruleCodeList.size());
        ruleCodeList.forEach(ruleCode -> AsyncProcessQueue.execute(() -> {
            /**
             * 当前规则码下的经办信息
             */
            try {
                List<Handle>  handleList= new ArrayList<>(ruleCode.getHandleSet());
                if (CollectionUtils.isEmpty(handleList)) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("智能推荐分案-该规则码下{}:没有配置的经办信息!", ruleCode.getRuleCode());
                    return;
                }
                //催收资源
                List<User> userList = userService.userList(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                //催收资源明细
                List<User> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
                allUserInfo.addAll(userList);
                //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                List<User> users = allotCaseService.collectionFiltration(userList.stream().map(User::getId).collect(Collectors.toList()));
                /*
                 * 过滤分案开关 如果经办的分案开关为关闭状态，则不分配
                 **/
//                            List<User> users = userList.stream().filter(user -> Objects.equals(user.getCaseSwitch().name(), SwitchState.OPEN.name())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(users)) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("智能推荐分案-该规则码下{}:催收资源未参与分案!", ruleCode.getRuleCode());
                    return;
                }
                /*
                 * 查找属于该规则码下需要分案的客户
                 **/
                List<CaseInfo> caseInfoList = plcRecommendCaseService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
                if (CollectionUtils.isEmpty(caseInfoList)) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("智能推荐分案-该规则码下{}:没有客户信息!", ruleCode.getRuleCode());
                    return;
                }
                /**
                 * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
                 * 小于案件最大逾期天数则不分案
                 */
                if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
                    CaseInfo caseInfo = caseInfoList.stream().sorted(Comparator.comparing(CaseInfo::getOverdueDays).reversed()).collect(Collectors.toList()).get(0);
                    if (ruleCode.getExpireDay() < caseInfo.getOverdueDays()) {
                        // 未运行的规则码
                        notRunSize.append(ruleCode.getRuleCode()).append(",");
                        log.info("智能推荐分案-该规则码下{}:设置逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案!", ruleCode.getRuleCode());
                        return;
                    }
                }
                //校验是否有分案算法
                if(Objects.isNull(ruleCode.getDistributionMode()) || Objects.isNull(ruleCode.getCodeDistributeType()) || !ruleCode.getCodeDistributeType().equals(CodeDistributeTypeEnum.SMART_RECOMMEND.name())){
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("智能推荐分案-该规则码下{}:未配置分配算法或者分配模式设置异常!", ruleCode.getRuleCode());
                    return;
                }
                switch (ruleCode.getDistributionMode()) {
                    case NUMBER_AVERAGE:
                        // 户数均分
                        allotCaseService.allotNumberAverage(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                        break;
                    case NUMBER_WATER:
                        // 户数注水
                        allotCaseService.allotNumberWater(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                        break;
                    case NUMBER_AVERAGE_SLICING_ALGORITHM:
                        // 户数均分-切片算法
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
                    default:
                        break;
                }
                caseTaskLogService.updateTaskLog(taskLog.getId(), caseInfoList.size(), userList.size());
                //运行的规则码
                runSize.append(ruleCode.getRuleCode()).append(",");
            } catch (Exception e) {
                e.printStackTrace();
                log.error("智能推荐分案-规则码code：{},分案失败：{}", ruleCode.getRuleCode(), e);
                caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, null);
            } finally {
                latch.countDown();
            }
        }));
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("智能推荐分案异常{}", e);
            Thread.currentThread().interrupt();
        }



            /*for(RuleCode ruleCode:ruleCodeList){
                *//**
                 * 当前规则码下的经办信息
                 *//*

                    List<Handle> handleList = new ArrayList<>(ruleCode.getHandleSet());
                    if (handleList.isEmpty()) {
                        //未运行的规则码
                        notRunSize.append(ruleCode.getRuleCode()).append(",");
                        log.info("智能推荐分案-该规则码下{}:没有配置的经办信息!", ruleCode.getRuleCode());
                        return;
                    }
                    //催收资源
                    List<User> userList = userService.userList(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                    //催收资源明细
                    List<User> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
                    allUserInfo.addAll(userList);
                    //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                    List<User> users = allotCaseService.collectionFiltration(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                    *//*
                     * 过滤分案开关 如果经办的分案开关为关闭状态，则不分配
                     **//*
//                            List<User> users = userList.stream().filter(user -> Objects.equals(user.getCaseSwitch().name(), SwitchState.OPEN.name())).collect(Collectors.toList());
                    if (users.isEmpty()) {
                        //未运行的规则码
                        notRunSize.append(ruleCode.getRuleCode()).append(",");
                        log.info("智能推荐分案-该规则码下{}:催收资源未参与分案!", ruleCode.getRuleCode());
                        return;
                    }
                    *//*
                     * 查找属于该规则码下需要分案的客户
                     **//*
                    List<CaseInfo> caseInfoList = plcRecommendCaseService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
                    if (caseInfoList.isEmpty()) {
                        //未运行的规则码
                        notRunSize.append(ruleCode.getRuleCode()).append(",");
                        log.info("智能推荐分案-该规则码下{}:没有客户信息!", ruleCode.getRuleCode());
                        return;
                    }
                    *//**
                     * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
                     * 小于案件最大逾期天数则不分案
                     *//*
                    if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
                        CaseInfo caseInfo = caseInfoList.stream().sorted(Comparator.comparing(CaseInfo::getOverdueDays).reversed()).collect(Collectors.toList()).get(0);
                        if (ruleCode.getExpireDay() < caseInfo.getOverdueDays()) {
                            // 未运行的规则码
                            notRunSize.append(ruleCode.getRuleCode()).append(",");
                            log.info("智能推荐分案-该规则码下{}:设置逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案!", ruleCode.getRuleCode());
                            return;
                        }
                    }
                    //校验是否有分案算法
                    if(Objects.isNull(ruleCode.getDistributionMode())){
                        notRunSize.append(ruleCode.getRuleCode()).append(",");
                        log.info("智能推荐分案-该规则码下{}:未配置分配模式!", ruleCode.getRuleCode());
                        return;
                    }
                    switch (ruleCode.getDistributionMode()) {
                        case NUMBER_AVERAGE:
                            // 户数均分
                            allotCaseService.allotNumberAverage(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                            break;
                        case NUMBER_WATER:
                            // 户数注水
                            allotCaseService.allotNumberWater(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                            break;
                        case NUMBER_AVERAGE_SLICING_ALGORITHM:
                            // 户数均分-切片算法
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
                        default:
                            break;
                    }
                    caseTaskLogService.updateTaskLog(taskLog.getId(), caseInfoList.size(), userList.size());
                    //运行的规则码
                    runSize.append(ruleCode.getRuleCode()).append(",");
                    caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, null);
            }*/



        //更新智能推荐分案规则码标记状态
        if(!StringUtils.isEmpty(runSize.toString())){
            List<String> runRuleCodes=Arrays.asList(runSize.toString().split(","));
            plcRecommendRuleFlagRepository.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.DONE.name(),runRuleCodes,batchNo );
        }
        if(!StringUtils.isEmpty(notRunSize.toString())){
            List<String> runRuleCodes=Arrays.asList(notRunSize.toString().split(","));
            plcRecommendRuleFlagRepository.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.READY.name(),runRuleCodes,batchNo );
        }

        // 更新分案任务的状态
        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.SUCCESS, null);
        //插入日批监控日志
        String formatLog = String.format("智能推荐分案,运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeSize, runSize, notRunSize);
        dayJobLogService.saveAllotCaseJobLog(batchNo, beginDate, formatLog);
    }

    private String getBatchNo() {
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        return DateUtils.convert2Str(currentDate, DateUtils.YMD)+"001";
    }

}
