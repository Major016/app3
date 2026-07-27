package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecordExample;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.context.RuleCodeResourceContext;
import cn.caijiajia.aresjob.service.CaseTurnRecordService;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/4/20
 */
@Service
public class RuleCodeResourceClearDate {
    protected final Logger logger = LoggerFactory.getLogger(RuleCodeResourceClearDate.class);
    @Autowired
    private PlcRuleCodeExtMapper queueRepository;
    @Autowired
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Autowired
    private PlcCaseTurnRecordExtMapper plcCaseTurnRecordExtMapper;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    @Autowired
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;
    @Autowired
    private Configs configs;

    private static Executor threadPool = new ThreadPoolExecutor(4, 15, 5, TimeUnit.MINUTES
            , new ArrayBlockingQueue<>(1000), new ThreadFactoryBuilder().setNameFormat("rule_code_empty_day-%d").build());


    public void initCaseInfoByRuleCode(RuleCodeResourceContext ruleCodeResourceContext){
        logger.info("开始执行规则码资源清空业务，当前分片:{}",ruleCodeResourceContext.getShardingItem());
        //重跑的时候判断是否执行
        String itemStatus=plcBatchJobService.getChildStatusByBatchNoJobWithOutTenant(ruleCodeResourceContext.getBatchNo(), CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString(),ruleCodeResourceContext.getShardingItem().toString());
        if(CollectionJobStatusEnum.DONE.toString().equals(itemStatus)){
            logger.info("日切job的batchNo:{}的子任务:{}已经执行过，无需重复执行",ruleCodeResourceContext.getBatchNo(),ruleCodeResourceContext.getShardingItem());
            return;
        }
        if(CollectionJobStatusEnum.RUN_ING.toString().equals(itemStatus)){
            logger.info("日切job的batchNo:{}的子任务:{}正在执行中，无需重复执行",ruleCodeResourceContext.getBatchNo(),ruleCodeResourceContext.getShardingItem());
            return;
        }
        if(StringUtils.isBlank(itemStatus)){
            //创建一条规则码日清的子任务
            plcBatchJobStatusChildMapper.insert(getChildJobStatus(0L,CollectionJobStatusEnum.RUN_ING.toString(),ruleCodeResourceContext.getBatchNo(), CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString(),ruleCodeResourceContext.getShardingItem()));
        }
        List<String> dateOverCodeList = queueRepository.findRuleCodeByDate();
        if(CollectionUtils.isEmpty(dateOverCodeList)){
            plcBatchJobService.updateByCompleteCountAndBatchNoAndStatusWithOutTenant(ruleCodeResourceContext.getBatchNo(),CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString(), ruleCodeResourceContext.getShardingItem().toString());
            return;
        }
        updateCaseHandleByRuleCode(dateOverCodeList,ruleCodeResourceContext);
    }

    /**
     * 根据规则码进行初始化
     * @param dateOverCodeList
     */
    public void updateCaseHandleByRuleCode(List<String> dateOverCodeList, RuleCodeResourceContext ruleCodeResourceContext) {
        List<String> stringdateOverCodeList = dateOverCodeList.stream().map(s -> "'" + s + "'").collect(Collectors.toList());
        String ruleCodeString = String.join(",", stringdateOverCodeList);
        try{
            //查到相关需要清空的案件信息
            List<String> casecaseNumbers = plcCaseInfoRecordExtMapper.findRecordCaseIdByCode(ruleCodeString, DepartmentType.TEL.name(), ruleCodeResourceContext.getShardingTotal(), ruleCodeResourceContext.getShardingItem());
            logger.info("规则码资源清空job当前分片:{},应执行总数:{}",ruleCodeResourceContext.getShardingItem(),casecaseNumbers.size());
            ruleCodeResourceContext.setCaseCount(casecaseNumbers.size());
            ruleCodeResourceContext.setCaseFailCount(0);
            if (CollectionUtils.isEmpty(casecaseNumbers)) {
                plcBatchJobService.updateByCompleteCountAndBatchNoAndStatusWithOutTenant(ruleCodeResourceContext.getBatchNo(),CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString(), ruleCodeResourceContext.getShardingItem().toString());
                return;
            }
            int splitQuantity = casecaseNumbers.size() / 15 + (casecaseNumbers.size() % 15 == 0 ? 0 : 1);
            List<List<String>> splitLists = SplitIndexUtil.groupListByQuantity(casecaseNumbers, splitQuantity);
            CountDownLatch countDownLatch = new CountDownLatch(splitLists.size());
            for (List<String> list : splitLists) {
                threadPool.execute(new RuleCodeEmptyDateTask(list, countDownLatch,ruleCodeResourceContext));
            }
            /*主线程等待更新最终日志结果*/
            countDownLatch.await();
            //更新当前分片子任务状态为DONE
            Long successCount=Long.valueOf(ruleCodeResourceContext.getCaseCount()-ruleCodeResourceContext.getCaseFailCount());
            plcBatchJobService.updateByBatchNoAndJobTypeAndShardingItemWithOutTenant(successCount,ruleCodeResourceContext.getBatchNo(), CollectionJobEnum.RULE_CODE_RESOURCE_CLEAR_JOB.toString(),String.valueOf(ruleCodeResourceContext.getShardingItem()));
        }catch (Exception e){
            logger.error("规则码清空异常",e);
        }
    }

    private class RuleCodeEmptyDateTask implements Runnable {

        private List<String> caseNumbers;

        private CountDownLatch countDownLatch;

        private RuleCodeResourceContext ruleCodeResourceContext;

        public RuleCodeEmptyDateTask(List<String> caseNumbers, CountDownLatch countDownLatch ,RuleCodeResourceContext ruleCodeResourceContext) {
            this.caseNumbers = caseNumbers;
            this.countDownLatch = countDownLatch;
            this.ruleCodeResourceContext=ruleCodeResourceContext;
        }

        @Override
        public void run() {
            int failCount=0;
            logger.info("开始规则码资源日清日job，当前线程名称:{}", Thread.currentThread().getName());
            try {
                int batchMaxCount = configs.getDayClearBatchMaxCount();
                List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumbers, batchMaxCount);
                if (CollectionUtils.isEmpty(lists)) {
                    logger.error("规则码资源日清日job数据进行初始化拆分id后为空");
                    return;
                }
                for (List<String> caseNumbers : lists) {
                    ArrayList<PlcCaseTurnRecord> turnRecords = new ArrayList<>();
                    if (!CollectionUtils.isEmpty(caseNumbers)) {
                        try {
                            PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
                            plcCaseInfoRecordExample.createCriteria()
                                    .andCaseNumberIn(caseNumbers);
                            List<PlcCaseInfoRecord> plcCaseInfoRecords = plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
                            if (!CollectionUtils.isEmpty(plcCaseInfoRecords)) {
                                plcCaseInfoRecords.forEach(caseInfoRecord -> {
                                    //主催id不为空，需记转出流水
                                    if ((caseInfoRecord.getCurrentCollectorId() != null && caseInfoRecord.getCurrentCollectorId()!=0L) || (caseInfoRecord.getCurrentDeptId() != null && caseInfoRecord.getCurrentDeptId() != 0L)) {
                                        turnRecords.add(getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.MONTHLY_CUT_RECYCLING, TurnProperty.MAJOR));
                                    }
                                    //协催ID不为空，需记转出流水
                                    if (caseInfoRecord.getAssistCollectorId() != null && caseInfoRecord.getAssistCollectorId() != 0L) {
                                        turnRecords.add(getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.MONTHLY_CUT_RECYCLING, TurnProperty.ASSIST));
                                    }
                                });
                                List<String> stringList = caseNumbers.stream().map(s -> "'" + s + "'").collect(Collectors.toList());
                                String caseNumberString = String.join(",", stringList);
                                plcCaseInfoExtMapper.updateAllocatedStatusByCaseNumberList(caseNumberString);
                                try {
                                    plcCaseInfoRecordExtMapper.deleteByCaseNumber(caseNumberString);
                                } catch (Exception e) {
                                    logger.error("规则码资源清空job批量删除案件池表case_info_record数据失败",e);
                                    caseNumbers.forEach(caseNumber -> {
                                        logger.info("规则码资源清空job批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
                                        plcCaseInfoRecordExtMapper.deleteByCaseNumber(("'" + caseNumber + "'"));
                                    });
                                }
                                turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
                                plcCaseTurnRecordExtMapper.batchInsert(turnRecords);
                            }
                        } catch (Exception e) {
                            failCount += caseNumbers.size();
                            logger.error("规则码资源清空电催催收资源清空失败：{}", e);
                        }
                    }
                }

            } catch (Exception e) {
                logger.error("电催规则码资源清空异常", e);
            } finally {
                ruleCodeResourceContext.setCaseFailCount(failCount);
                if (countDownLatch != null) {
                    countDownLatch.countDown();
                }
            }
        }

    }

    /**
     * 获取子任务实体
     * @param count
     * @param batchNo
     * @param jobType
     * @param shardingItem
     * @return
     */
    public PlcBatchJobStatusChild getChildJobStatus(Long count, String status, String batchNo, String jobType, Integer shardingItem){
        PlcBatchJobStatusChild batchJobStatus = new PlcBatchJobStatusChild();
        batchJobStatus.setStatus(status);
        batchJobStatus.setShardingItem(shardingItem.toString());
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }

    /**
     * 记录操作流水
     */
    public PlcCaseTurnRecord getCaseFlowRecord(PlcCaseInfoRecord caseInfoRecord, TurnGoal turnGoal , TurnType turnType, TurnProperty property){
        Date now = new Date();
        PlcCaseTurnRecord turnRecord = new PlcCaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal.name());
        turnRecord.setTurnType(turnType.name());
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        switch (property){
            case MAJOR:
                turnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
                turnRecord.setDeptName(caseInfoRecord.getDeptName());
                turnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                break;
            case ASSIST:
                turnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
                turnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
                turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
                break;
            default:
                break;
        }
        turnRecord.setTurnProperty(property.name());
        turnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate()!=null?caseInfoRecord.getCaseExpireDate():plcCaseInfoExtMapper.queryEntrustEndDateByCaseNumber(caseInfoRecord.getCaseNumber()));
        turnRecord.setCaseTurnTime(now);
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCreatedAt(now);
        turnRecord.setUpdatedAt(now);
        return turnRecord;
    }
}
