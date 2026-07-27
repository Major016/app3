package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcDayJobLogMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcRuleCodeMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.service.*;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * 分案
 * @author liuyafei
 */
@Service
@Slf4j
public class TenantCaseDistributeService extends CollectionAbstractService<CollectionContext, PlcRuleCode> {

    public final static List JOB_LIST = Arrays.asList(CollectionJobEnum.TENANT_CASE_INFO_JOB.toString(),
            CollectionJobEnum.TENANT_CASE_RESULT_INFO_JOB.toString(),
            CollectionJobEnum.TENANT_LONE_INFO_JOB.toString(),
            CollectionJobEnum.TENANT_PERSONAL_CONTACT_INFO_JOB.toString());


    @Resource(name = "aresjob")
    private RedisClient redisClient;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;
    @Autowired
    private PlcTaskLogService plcTaskLogService;
    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private AllotCaseService allotCaseService;
    @Resource(name = "waterInjectionAlgorithmImpl")
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    @Resource(name = "numberAverageAlgorithmImpl")
    private NumberAverageAlgorithmImpl numberAverageAlgorithmImpl;
    @Autowired
    private AllocatedCaseService allocatedCaseService;
    @Autowired
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithmImpl;
    @Autowired
    private PlcDayJobLogMapper plcDayJobLogMapper;
    @Autowired
    private Configs configs;
    @Override
    public boolean isExecute(CollectionContext collectionContext) {
        //加锁
        String key = getRedisKey(collectionContext);
        try {
            distributedLock.lock(key);
            //判断5个job是否完成
            int numStatus = plcBatchJobService.countStatusByBatchNoJobTenant(collectionContext.getBatchNo(), JOB_LIST,collectionContext.getTenantCode());
            if(numStatus!=JOB_LIST.size()){
                log.info("日批数据导入未完成");
                return false;
            }
            String distributeStatus = plcBatchJobService.getStatusByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode());
            if(CollectionJobStatusEnum.DONE.toString().equals(distributeStatus)){
                log.info("已完成分案JOB");
                return false;
            }
            if(CollectionJobStatusEnum.RUN_ING.toString().equals(distributeStatus)){
                log.info("正在执行分案JOB");
                return false;
            }
            if(StringUtils.isEmpty(distributeStatus)){
                initParentJob(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode());
            }
        } finally {
            distributedLock.unlock(key);
        }
        return true;



    }

    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<PlcRuleCode> getData(String batchNo, CollectionContext context) {
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        plcRuleCodeExample.createCriteria().andRuleCategoryEqualTo(RuleCategory.TEL.toString())
                .andStatusEqualTo(CommonState.ENABLED.toString()).andTenantCodeEqualTo(context.getTenantCode())
                .andCodeDistributeTypeEqualTo(CodeDistributeTypeEnum.PRE_ALGORITHM_DISTRIBUTE.name());

        return plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
    }

    @Override
    public void dealData(CollectionContext context, List<PlcRuleCode> list) {

        final Long taskLogId=plcTaskLogService.savePlcTaskLog(JSON.toJSONString(list.stream().map(PlcRuleCode::getRuleCode).collect(Collectors.toList())),context.getBatchNo());
        log.info("taskLogId:{}",taskLogId);
        log.info("开始执行分案JOB，开始时间：{}", LocalDateUtils.getDateStr());
        StringBuilder runSize = new StringBuilder();
        StringBuilder notRunSize = new StringBuilder();
        Date beginDate = new Date();

        CountDownLatch latch = new CountDownLatch(list.size());
        list.forEach(plcRuleCode -> {
            AsyncProcessQueue.execute(() -> {
                try {
                    ruleCaseDistribute(plcRuleCode, runSize, notRunSize, context.getBatchNo(), taskLogId,context.getTenantCode());
                } catch (Exception e) {
                    log.error("规则码code：{},分案失败", plcRuleCode.getRuleCode(), e);
                    plcTaskLogService.updateTaskLogStatus(taskLogId, "FAILURE", null);
                } finally {
                    latch.countDown();
                }
            });
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("分案算法执行时countDownLatch等待异常", e);
        }
        // 更新分案任务的状态
        plcTaskLogService.updateTaskLogStatus(taskLogId, "SUCCESS", null);
        log.info("执行分案JOB结束，结束时间：{}",  LocalDateUtils.getDateStr());
        //插入日批监控日志
        String formatLog = String.format("运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", list.size(), runSize, notRunSize);
        saveAllotCaseJobLog(context.getBatchNo(), beginDate, formatLog);


    }

    public void saveAllotCaseJobLog(String batchNo, Date beginDate, String formatLog){
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        Date now = new Date();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(CollectionJobEnum.TENANT_CASE_DISTRIBUTE_JOB.toString());
        dayJobLog.setBeginTime(beginDate);
        dayJobLog.setEndTime(now);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setCreatedAt(beginDate);
        dayJobLog.setUpdatedAt(now);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((now.getTime() - beginDate.getTime()) / 1000)));
        dayJobLog.setRunJobLog(formatLog);
        plcDayJobLogMapper.insertSelective(dayJobLog);
    }

    @Override
    public void postExecute(CollectionContext collectionContext) {
        plcBatchJobService.updateStatusByBatchNoJobTenant(collectionContext.getBatchNo(),collectionContext.getCollectionJobEnum().toString(),collectionContext.getTenantCode(),CollectionJobStatusEnum.DONE.toString(),0L);
    }

    @Override
    public int dataSplitQuantity() {
        return 0;
    }

    public String getRedisKey(CollectionContext collectionContext){

        return RedisConstant.REDIS_KEY_PREFIX + collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getTenantCode();
    }

    private void ruleCaseDistribute(PlcRuleCode plcRuleCode,StringBuilder runSize, StringBuilder notRunSize, String batchNo, Long taskLogId,String tenantCode){
        List<PlcHandle> plcHandleList =plcTaskLogService.getPlcHandleByRuleId(plcRuleCode.getId());
        if(CollectionUtils.isEmpty(plcHandleList)){
            notRunSize.append(plcRuleCode.getRuleCode()).append(",");
            log.info("该规则码下{}:没有配置的经办信息!", plcRuleCode.getRuleCode());
            return;
        }
        List<PlcUser> plcUserList = plcTaskLogService.getPlcUserById(plcHandleList.stream().map(PlcHandle::getUserId).collect(Collectors.toList()));
        //催收资源明细
        List<PlcUser> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
        allUserInfo.addAll(plcUserList);
        //判断催收资源的分案系数是否都为0
        if (proportionAllNull(plcUserList)) {
            //未运行的规则码
            notRunSize.append(plcRuleCode.getRuleCode()).append(",");
            log.info("该规则码下{}:催收资源分案系数都为0!", plcRuleCode.getRuleCode());
            return;
        }
        List<PlcUser> collectionUsers = collectionFiltration(plcHandleList.stream().map(PlcHandle::getUserId).collect(Collectors.toList()));
        if (collectionUsers.isEmpty()) {
            //未运行的规则码
            notRunSize.append(plcRuleCode.getRuleCode()).append(",");
            log.info("该规则码下{}:催收资源未参与分案!", plcRuleCode.getRuleCode());
            return;
        }
        Long maxDueDay =plcCaseResultInfoExtMapper.getMaxDueDaysCaseInfosByRuleCode(batchNo,tenantCode,plcRuleCode.getRuleCode());
        if(maxDueDay==null){
            //未运行的规则码
            notRunSize.append(plcRuleCode.getRuleCode()).append(",");
            log.info("该规则码下{}:没有客户信息!", plcRuleCode.getRuleCode());
            return;
        }
        /**
         * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
         * 小于案件最大逾期天数则不分案
         */
        if (Objects.equals(plcRuleCode.getLockEndDate(), "OVERDUE_DAYS")) {
            if (plcRuleCode.getExpireDay() < maxDueDay) {
                //未运行的规则码
                notRunSize.append(plcRuleCode.getRuleCode()).append(",");
                log.info("该规则码下{}:设置逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案!", plcRuleCode.getRuleCode());
                return;
            }
        }

        Integer processCaseSize=ruleBatchProcess(batchNo,collectionUsers,plcRuleCode,taskLogId,allUserInfo,tenantCode);
        plcTaskLogService.updatePlcTaskLog(taskLogId, processCaseSize, plcUserList.size());
        //运行的规则码
        runSize.append(plcRuleCode.getRuleCode()).append(",");
    }
    public Integer ruleBatchProcess(String batchNo,List<PlcUser> plcUserList,PlcRuleCode plcRuleCode,Long taskId,List<PlcUser> allUserInfo,String tenantCode){
        List<PlcCaseInfo> plcCaseInfoList = plcCaseInfoMapper.caseInfosByRuleCode(batchNo,tenantCode,plcRuleCode.getRuleCode());
        Integer caseListSize = plcCaseInfoList.size();
        log.info("规则码:{}分案开始,待处理[{}]条数据", plcRuleCode.getRuleCode(), caseListSize);
        distributionModeAllot(plcCaseInfoList,plcUserList,plcRuleCode,taskId,allUserInfo,tenantCode);
        // 执行后批次参数处理
        log.info("规则码:{}分案结束,此次处理数量[{}]", plcRuleCode.getRuleCode(), caseListSize);
        return caseListSize;
    }

    public void distributionModeAllot(List<PlcCaseInfo> plcCaseInfoList,List<PlcUser> plcUserList,PlcRuleCode plcRuleCode,Long taskId,List<PlcUser> allUserInfo,String tenantCode){
        switch (plcRuleCode.getDistributionMode()) {
            case "NUMBER_AVERAGE":
                //户数均分
                if (org.apache.commons.lang3.StringUtils.equals(configs.getAresAllocationConfig(), "1")) {
                    LinkedList<AllotRunningModel> allotRunningModels = numberAverageAlgorithmImpl.execute(plcRuleCode, plcCaseInfoList, plcUserList);
                    numberAverageAlgorithmImpl.saveAllotCaseInfo(plcRuleCode, taskId, null, plcUserList, allotRunningModels);
                }else {
                    allotCaseService.allotNumberAverage(plcCaseInfoList, plcUserList, plcRuleCode, taskId, allUserInfo,tenantCode);
                }
                break;
            //户数注水
            case "NUMBER_WATER":
                allotCaseService.allotNumberWater(plcCaseInfoList, plcUserList, plcRuleCode, taskId, allUserInfo);
                break;
            case "NUMBER_AVERAGE_SLICING_ALGORITHM":
                allotCaseService.allotNumberAverageSlicingAlgorithm(plcCaseInfoList, plcUserList, plcRuleCode, taskId, allUserInfo);
                break;
            case "INJECTION_ALGORITHM":
                LinkedList<AllotRunningModel> allocatedUsers = waterInjectionAlgorithm.execute(plcRuleCode, plcCaseInfoList, plcUserList);
                allocatedCaseService.saveAllotCaseInfo(plcRuleCode, taskId, null, allUserInfo, allocatedUsers,null);
                break;
            case "NUMBER_AVERAGE_SLICE_NO_STOCK":
                LinkedList<AllotRunningModel> allocatedUserList = numberAverageSliceNoStockAlgorithmImpl.execute(plcRuleCode, plcCaseInfoList, plcUserList);
                allocatedCaseService.saveAllotCaseInfo(plcRuleCode, taskId, null, allUserInfo, allocatedUserList,null);
                break;
            default:
                break;
        }

    }



    /**
     * 判断规则码下催收资源的分案系数是否都为0
     *
     * @param userList
     * @return true 分案系数全部为0
     */
    public Boolean proportionAllNull(List<PlcUser> userList) {
        Boolean flag = Boolean.FALSE;
        List<PlcUser> collect = userList.stream().filter(user -> user.getProportion().compareTo(new BigDecimal(0)) == 0).collect(Collectors.toList());
        if (userList.size() == collect.size()) {
            flag = Boolean.TRUE;
        }
        return flag;
    }

    public List<PlcUser> collectionFiltration(List<Long> userIds) {
        List<PlcUser> users = new ArrayList<>();
        //排班总开关
        PlcConstantConfig constantConfig = plcTaskLogService.findConstantConfig(null, "workforcePlans", "未找到对应的排班常量信息");
        if(constantConfig==null){
            log.error("未找到对应的排班常量信息");
            return users;
        }
       String paramValue = constantConfig.getParamValue();
        // 0=停用，1=启用
        switch (paramValue) {
            case "0":
                //排班停用，只考虑用户的分案开关
                users =plcTaskLogService.getPlcUserByIdSwitch(userIds,"OPEN");
                break;
            case "1":
                //排班启用，需要考虑用户的排班是否参与分案 ，再考虑用户的分案开关

                List<PlcUserScheduling> userSchedulings = plcTaskLogService.getPlcUserSchedulingByDate("Y",userIds);
                if (!userSchedulings.isEmpty()) {
                    users = plcTaskLogService.getPlcUserByIdSwitch(userSchedulings.stream().map(PlcUserScheduling::getUserId).collect(Collectors.toList()), "OPEN");
                }
                break;
            default:
        }
        return users;
    }
}
