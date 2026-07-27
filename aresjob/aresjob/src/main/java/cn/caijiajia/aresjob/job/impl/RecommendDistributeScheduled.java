package cn.caijiajia.aresjob.job.impl;


import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.service.*;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * 人案匹配分案
 */
@Service
@Slf4j
public class RecommendDistributeScheduled {

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcTaskLogService plcTaskLogService;

    @Autowired
    private PlcDayJobLogService plcDayJobLogService;

    @Autowired
    private PlcRecommendRuleFlagService plcRecommendRuleFlagService;

    @Autowired
    private UserService userService;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private PlcCaseInfoService plcCaseInfoService;

    @Autowired
    private PlcRuleCodeService plcRuleCodeService;
    @Autowired
    private TenantCaseDistributeService tenantCaseDistributeService;

    @Autowired
    private CaseHandleAlgorithmImpl caseHandleAlgorithmImpl;

    @Autowired
    private CaseHandleNoStockAlgorithmImpl caseHandleNoStockAlgorithmImpl;

    private static final String PRODUCTION = "PRODUCTION";

    private static final String FAILURE = "FAILURE";

    private static final String SUCCESS = "SUCCESS";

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
        String caseInfoJobStatus = plcBatchJobStatusMapper.findStatus(batchNo, CollectionJobEnum.CASE_INFO_JOB.name());
        if(StringUtils.isEmpty(caseInfoJobStatus) || !CollectionJobStatusEnum.DONE.name().equals(caseInfoJobStatus)){
            return ;
        }
        /*
         *   查找所有有效的规则码信息(智能推荐)
         */
        List<PlcRecommendRuleFlag> plcRecommendRuleFlags = plcRecommendRuleFlagService.findByStatusAndBatchNo(RecommendRuleFlagStatus.READY.name(), batchNo);
        if(CollectionUtils.isEmpty(plcRecommendRuleFlags)){
            log.info("智能推荐分案-当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            return;
        }
        List<String> ruleCodes=plcRecommendRuleFlags.stream().map(x->x.getRuleCode()).collect(Collectors.toList());
        // 将标记好的规则码置为处理中
        plcRecommendRuleFlagService.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.RUNING.name(),ruleCodes,batchNo );
        //step1. 读取中间表查询哪些规则码已经准备好可以分案
        List<PlcRuleCode> ruleCodeList = plcRuleCodeService.findByRuleCodes(ruleCodes);
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            plcRecommendRuleFlagService.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.READY.name(),ruleCodes,batchNo );
            return;
        }
        ruleCodeSize = ruleCodeList.size();
        // 新增一条分案任务，状态为处理中
        PlcTaskLog taskLog = plcTaskLogService.insertTaskLog(batchNo,PRODUCTION);
        CountDownLatch latch = new CountDownLatch(ruleCodeList.size());
        ruleCodeList.forEach(ruleCode -> AsyncProcessQueue.execute(() -> {
            /**
             * 当前规则码下的经办信息
             */
            try {
                List<PlcHandle> handleList =plcTaskLogService.getPlcHandleByRuleId(ruleCode.getId());
                if (CollectionUtils.isEmpty(handleList)) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("智能推荐分案-该规则码下{}:没有配置的经办信息!", ruleCode.getRuleCode());
                    return;
                }
                //催收资源
                List<PlcUser> userList = userService.userList(handleList.stream().map(PlcHandle::getUserId).collect(Collectors.toList()));
                //催收资源明细
                List<PlcUser> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
                allUserInfo.addAll(userList);
                //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                List<PlcUser> users = tenantCaseDistributeService.collectionFiltration(handleList.stream().map(PlcHandle::getUserId).collect(Collectors.toList()));
                if (CollectionUtils.isEmpty(users)) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("智能推荐分案-该规则码下{}:催收资源未参与分案!", ruleCode.getRuleCode());
                    return;
                }
                /*
                 * 查找属于该规则码下需要分案的客户
                 **/
                List<PlcCaseInfo> caseInfoList = plcCaseInfoService.caseInfosByRuleCodeAndbatchNo(ruleCode.getRuleCode(), batchNo);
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
                if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS.name())) {
                    PlcCaseInfo caseInfo = caseInfoList.stream().sorted(Comparator.comparing(PlcCaseInfo::getOverdueDays).reversed()).collect(Collectors.toList()).get(0);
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
                    case "CASE_HANDLE":
                        //人案匹配考虑存量算法
                        LinkedList<AllotRunningModel> caseHandleResult = caseHandleAlgorithmImpl.execute(ruleCode, caseInfoList, users);
                        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog.getId(), null, allUserInfo, caseHandleResult,null);
                        break;
                    case "CASE_HANDLE_NO_STOCK" :
                        //人案匹配不考虑存量算法
                        LinkedList<AllotRunningModel> caseHandleNoStockResult = caseHandleNoStockAlgorithmImpl.execute(ruleCode, caseInfoList, users);
                        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog.getId(), null, allUserInfo, caseHandleNoStockResult,null);
                        break;
                    default:
                        break;
                }
                plcTaskLogService.updatePlcTaskLog(taskLog.getId(), caseInfoList.size(), userList.size());
                //运行的规则码
                runSize.append(ruleCode.getRuleCode()).append(",");
            } catch (Exception e) {
                e.printStackTrace();
                log.error("智能推荐分案-规则码code：{},分案失败：{}", ruleCode.getRuleCode(), e);
                plcTaskLogService.updateTaskLogStatus(taskLog.getId(), FAILURE, null);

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

        //更新智能推荐分案规则码标记状态
        if(!StringUtils.isEmpty(runSize.toString())){
            List<String> runRuleCodes=Arrays.asList(runSize.toString().split(","));
            plcRecommendRuleFlagService.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.DONE.name(),runRuleCodes,batchNo );
        }
        if(!StringUtils.isEmpty(notRunSize.toString())){
            List<String> runRuleCodes=Arrays.asList(notRunSize.toString().split(","));
            plcRecommendRuleFlagService.updateRecommendRuleFlagStatus(RecommendRuleFlagStatus.READY.name(),runRuleCodes,batchNo );
        }

        // 更新分案任务的状态
        plcTaskLogService.updateTaskLogStatus(taskLog.getId(), SUCCESS, null);
        //插入日批监控日志
        String formatLog = String.format("智能推荐分案,运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeSize, runSize, notRunSize);
        plcDayJobLogService.saveAllotCaseJobLog(batchNo, beginDate, formatLog);
    }

    private String getBatchNo() {
        return BatchNoUtil.getSimpleBatchNo();
    }



}
