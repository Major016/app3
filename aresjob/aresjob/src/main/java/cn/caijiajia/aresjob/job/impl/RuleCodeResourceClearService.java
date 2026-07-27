package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.context.RuleCodeResourceContext;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description 规则码资源清空
 * @Date 2023/4/20
 */
@Service
@Slf4j
public class RuleCodeResourceClearService {
    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private RuleCodeResourceClearDate ruleCodeResourceClearDate;

    @Resource(name = "aresjob")
    private RedisClient redisClient;

    @Autowired
    private PlcDayJobLogMapper plcDayJobLogMapper;

    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    private static final String DISTRIBUTE_LOCK_CONSTANT="ares:resource:clear:job:lock:";
    private static final String RULE_CODE_EMPTY_DAY_EXEC_COUNT="rule.code.empty.day.exec.count";
    private static final String RULE_CODE_EMPTY_DAY_FAIL_COUNT="rule.code.empty.day.fail.count";

    public String getJobType() {
        return CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString();
    }


    public void run(RuleCodeResourceContext ruleCodeResourceContext) {
        String batchNo = ruleCodeResourceContext.getBatchNo();
        // 是否可以执行
        if (!isExecute(ruleCodeResourceContext)) {
            log.info("规则码资源清空job校验未通过，不执行，当前分片id:{}",ruleCodeResourceContext.getShardingItem());
            return;
        }
        ruleCodeResourceClearDate.initCaseInfoByRuleCode(ruleCodeResourceContext);
        postExecute(ruleCodeResourceContext);
    }

    public boolean isExecute(RuleCodeResourceContext ruleCodeResourceContext) {
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + getJobType() + ruleCodeResourceContext.getBatchNo();
        distributedLock.lock(lockKey);
        try {
            String resourceClearStatus=plcBatchJobService.getStatusByBatchNoJobWithOutTenant(ruleCodeResourceContext.getBatchNo(),this.getJobType());
            if(StringUtils.isNotBlank(resourceClearStatus) && CollectionJobStatusEnum.DONE.toString().equals(resourceClearStatus)){
                return false;
            }
            if(StringUtils.isBlank(resourceClearStatus)){
                initParentJob(ruleCodeResourceContext.getBatchNo(), CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString(),null);
            }
            return true;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public void postExecute(RuleCodeResourceContext ruleCodeResourceContext) {

        //记录成功失败总数
        redisClient.getRedisOps().opsForValue().increment(RULE_CODE_EMPTY_DAY_EXEC_COUNT+ruleCodeResourceContext.getBatchNo(), ruleCodeResourceContext.getCaseCount());
        redisClient.getRedisOps().opsForValue().increment(RULE_CODE_EMPTY_DAY_FAIL_COUNT+ruleCodeResourceContext.getBatchNo(), ruleCodeResourceContext.getCaseFailCount());
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + getJobType() + ruleCodeResourceContext.getBatchNo();
        distributedLock.lock(lockKey);
        try {
            int childJobDoneCount=plcBatchJobService.getDoneStatusNumByBatchNoJobWithOutTenant(ruleCodeResourceContext.getBatchNo(),CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString());
            if(childJobDoneCount==Long.valueOf(ruleCodeResourceContext.getShardingTotal())){
                //所有的规则码清空子job处理完成，更新资源清空日父job状态为成功
                Long execCount= redisClient.getRedisOps().opsForValue().increment(RULE_CODE_EMPTY_DAY_EXEC_COUNT+ruleCodeResourceContext.getBatchNo(), 0);
                Long failCount= redisClient.getRedisOps().opsForValue().increment(RULE_CODE_EMPTY_DAY_FAIL_COUNT+ruleCodeResourceContext.getBatchNo(), 0);
                plcBatchJobService.updateByBatchNoAndJobTypeWithOutTenant(execCount-failCount,ruleCodeResourceContext.getBatchNo(),CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString());
                //对于固定N号清空资源日期的规则码变更下次资源清空的时间。
                Date emptyDay= DateUtil.getTimeAtStartOfDay(DateUtil.getYesterDay(new Date()));
                PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
                plcRuleCodeExample.createCriteria()
                        .andEmptyTheDateEqualTo(emptyDay)
                        .andStatusEqualTo(CommonState.ENABLED.toString())
                        .andRuleCategoryEqualTo(RuleCategory.TEL.toString())
                        .andEmptyTypeEqualTo(EmptyType.N_DAY.toString());
                List<PlcRuleCode> ruleCodeArrayList = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
                //下个月的当日
                ruleCodeArrayList.stream().forEach(item->{
                    log.info("【RuleCodeResourceClearService】更新清空日期 规则码：{},更新前清空日期：{}",item.getRuleCode(),DateUtil.convert2Str(item.getEmptyTheDate(),DateUtil.YMD2));
                    int currentYear =DateUtil.getYearFromDate(new Date());
                    int currentMonth = DateUtil.getMonthFromDate(new Date());
                    int emptyMonth = DateUtil.getMonthFromDate(item.getEmptyTheDate());
                    int nextEmptyMonth= currentMonth;
                    //判断是否跨月执行，如果是跨月执行则不需要月份加1
                    if(currentMonth==emptyMonth){
                        nextEmptyMonth = nextEmptyMonth+1;
                    }
                    //Calendar.MONTH返回的月份是实际月份-1，需要+1才是实际月份
                    nextEmptyMonth=nextEmptyMonth+1;
                    String date = currentYear +"-"+ nextEmptyMonth +"-"+item.getDateNumber();//拼接日期
                    String nextMonthFirst=currentYear +"-"+ nextEmptyMonth +"-"+01;//下月1号
                    Date date1;
                    Date date2;
                    try {
                        date1 =DateUtil.convert2Date(date,DateUtil.YMD2);
                        date2 = DateUtil.convert2Date(nextMonthFirst,DateUtil.YMD2);
                    }catch (ParseException p){
                        throw new CjjClientException(1000000, "日期转换异常"+p.getMessage());
                    }
                    if(date1.getTime()> DateUtil.getMonthEnd(date2).getTime()){ //33号...月底最后一天
                        item.setEmptyTheDate(DateUtil.getTimeAtStartOfDay(DateUtil.getMonthEnd(date2)));
                    }else {
                        item.setEmptyTheDate(DateUtil.getTimeAtStartOfDay(date1));
                    }
                    log.info("【RuleCodeResourceClearService】更新清空日期 规则码：{},更新后清空日期：{}",item.getRuleCode(),DateUtil.convert2Str(item.getEmptyTheDate(),DateUtil.YMD2));
                    item.setUpdatedAt(new Date());
                    plcRuleCodeMapper.updateByPrimaryKeySelective(item);

                    //相对于月中需要清空月度累计分案金额的规则码，需要在月中的时候需要把当月累计分案金额全部给清空掉。
                    if(Objects.nonNull(item.getMiddleMonthClear()) && item.getMiddleMonthClear()){
                        Integer clearMonth = currentMonth+1;
                        Integer clearYear = currentYear;
                        PlcMonthAllocatedRecExample plcMonthAllocatedRecExample = new PlcMonthAllocatedRecExample();
                        plcMonthAllocatedRecExample.createCriteria()
                                .andRuleCodeEqualTo(item.getRuleCode())
                                .andAllocatedMonthEqualTo(clearMonth)
                                .andAllocatedYearEqualTo(clearYear)
                                .andTurnPropertyEqualTo(TurnProperty.MAJOR.toString());
                        List<PlcMonthAllocatedRec> monthAllocatedRecordList=plcMonthAllocatedRecMapper.selectByExample(plcMonthAllocatedRecExample);
                        if(CollectionUtils.isNotEmpty(monthAllocatedRecordList)){
                            monthAllocatedRecordList.stream().forEach(
                                    monthAllocatedRecord->{
                                        monthAllocatedRecord.setAllocatedAmount(new BigDecimal("0.00000"));
                                        monthAllocatedRecord.setUpdatedAt(new Date());
                                        plcMonthAllocatedRecMapper.updateByPrimaryKeySelective(monthAllocatedRecord);
                                    }
                            );
                        }
                    }

                });

                saveJobLog(ruleCodeResourceContext.getBatchNo());
                redisClient.getRedisOps().delete(RULE_CODE_EMPTY_DAY_EXEC_COUNT+ruleCodeResourceContext.getBatchNo());
                redisClient.getRedisOps().delete(RULE_CODE_EMPTY_DAY_FAIL_COUNT+ruleCodeResourceContext.getBatchNo());
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 获取任务实体
     * @param count
     * @param batchNo
     * @param jobType
     * @return
     */
    public PlcBatchJobStatus getJobStatus(Long count, String status, String batchNo, String jobType){
        PlcBatchJobStatus batchJobStatus = new PlcBatchJobStatus();
        batchJobStatus.setStatus(status);
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }

    /**
     * 记录跑批详情
     */
    public void saveJobLog(String batchNo){
        PlcBatchJobStatusExample batchJobStatusExample = new PlcBatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString());
        List<PlcBatchJobStatus> plcBatchJobStatusList = plcBatchJobStatusMapper.selectByExample(batchJobStatusExample);
        if(CollectionUtils.isEmpty(plcBatchJobStatusList) || Objects.isNull(plcBatchJobStatusList.get(0).getDay())) {
            log.info("未查到类型：{},批次号：{}的开始时间");
            return;
        }
        Date begin =plcBatchJobStatusList.get(0).getDay();
        Date date = new Date();
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString());
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        String runDuration= LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000));
        dayJobLog.setRunDuration(runDuration);
        Long execCount = redisClient.getRedisOps().opsForValue().increment(RULE_CODE_EMPTY_DAY_EXEC_COUNT+batchNo, 0);
        Long failCount = redisClient.getRedisOps().opsForValue().increment(RULE_CODE_EMPTY_DAY_FAIL_COUNT + batchNo, 0);
        String logstr ="规则码资源清空案件数量："+(execCount)+",成功清空案件数："+(execCount-failCount)+",失败数量："+failCount;
        log.info("规则码资源清空开始时间:{},结束时间:{},总耗时:{}",begin,new Date(),runDuration);
        dayJobLog.setRunJobLog(logstr);
        plcDayJobLogMapper.insertSelective(dayJobLog);
    }
    public PlcBatchJobStatus initParentJob(String batchNo, String jobType,String tenantCode) {
        PlcBatchJobStatus batchJobStatus = new PlcBatchJobStatus();
        batchJobStatus.setStatus(CollectionJobStatusEnum.RUN_ING.name());
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(0L);
        Date now = new Date();
        batchJobStatus.setDay(now);
        batchJobStatus.setCreatedAt(now);
        batchJobStatus.setUpdatedAt(now);
        batchJobStatus.setTenantCode(tenantCode);
        plcBatchJobStatusMapper.insertSelective(batchJobStatus);
        return batchJobStatus;
    }
}
