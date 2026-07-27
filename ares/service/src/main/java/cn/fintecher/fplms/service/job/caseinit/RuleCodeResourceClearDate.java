//package cn.fintecher.fplms.service.job.caseinit;
//
//import cn.fintecher.fplms.common.enums.*;
//import cn.fintecher.fplms.common.utils.SplitIndexUtil;
//import cn.fintecher.fplms.entity.domain.*;
//import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
//import cn.fintecher.fplms.service.job.context.RuleCodeResourceContext;
//import cn.fintecher.fplms.service.repository.*;
//import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
//import cn.fintecher.fplms.service.service.CaseTurnRecordService;
//import com.google.common.util.concurrent.ThreadFactoryBuilder;
//import org.apache.commons.collections4.CollectionUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;
//import java.util.*;
//import java.util.concurrent.*;
//import java.util.stream.Collectors;
//
///**
// * 规则码级别的催收资源清空
// */
//@Service
//public class RuleCodeResourceClearDate {
//    protected final Logger logger = LoggerFactory.getLogger(RuleCodeResourceClearDate.class);
//    @Autowired
//    private QueueRepository queueRepository;
//    @Autowired
//    private CaseInfoRecordRepository caseInfoRecordRepository;
//    @Autowired
//    private CaseInfoRepository caseInfoRepository;
//    @Autowired
//    private CaseTurnRecordRepository turnRecordRepository;
//    @Autowired
//    private JdbcTempleteInParam jdbcTempleteInParam;
//    @Autowired
//    private CaseTurnRecordService caseTurnRecordService;
//    @Autowired
//    private BatchJobStatusChildRepository batchJobStatusChildRepository;
//
//
//    private static Executor threadPool = new ThreadPoolExecutor(4, 15, 5, TimeUnit.MINUTES
//            , new ArrayBlockingQueue<>(1000), new ThreadFactoryBuilder().setNameFormat("rule_code_empty_day-%d").build());
//
//
//    public void initCaseInfoByRuleCode(RuleCodeResourceContext ruleCodeResourceContext){
//        logger.info("开始执行规则码资源清空业务，当前分片:{}",ruleCodeResourceContext.getShardingItem());
//        //重跑的时候判断是否执行
//        String itemStatus=batchJobStatusChildRepository.findStatus(ruleCodeResourceContext.getBatchNo(),DayBatchImportConstant.RULE_CODE_RESOURCE_CLEAR_JOB,ruleCodeResourceContext.getShardingItem().toString());
//        if(DayBatchImportConstant.DONE.equals(itemStatus)){
//            logger.info("日切job的batchNo:{}的子任务:{}已经执行过，无需重复执行",ruleCodeResourceContext.getBatchNo(),ruleCodeResourceContext.getShardingItem());
//            return;
//        }
//        if(DayBatchImportConstant.RUN_ING.equals(itemStatus)){
//            logger.info("日切job的batchNo:{}的子任务:{}正在执行中，无需重复执行",ruleCodeResourceContext.getBatchNo(),ruleCodeResourceContext.getShardingItem());
//            return;
//        }
//        if(StringUtils.isBlank(itemStatus)){
//            //创建一条规则码日清的子任务
//            batchJobStatusChildRepository.saveAndFlush(getChildJobStatus(0L,DayBatchImportConstant.RUN_ING,ruleCodeResourceContext.getBatchNo(), DayBatchImportConstant.RULE_CODE_RESOURCE_CLEAR_JOB,ruleCodeResourceContext.getShardingItem()));
//        }
//        List<String> dateOverCodeList = queueRepository.findRuleCodeByDate();
//        if(CollectionUtils.isEmpty(dateOverCodeList)){
//            batchJobStatusChildRepository.updateDoneAndCount(0L, ruleCodeResourceContext.getBatchNo(),DayBatchImportConstant.RULE_CODE_RESOURCE_CLEAR_JOB, ruleCodeResourceContext.getShardingItem().toString());
//            return;
//        }
//        updateCaseHandleByRuleCode(dateOverCodeList,ruleCodeResourceContext);
//    }
//
//    /**
//     * 根据规则码进行初始化
//     * @param dateOverCodeList
//     */
//    public void updateCaseHandleByRuleCode(List<String> dateOverCodeList, RuleCodeResourceContext ruleCodeResourceContext) {
//
//        try{
//            //查到相关需要清空的案件信息
//            List<String> caseids = caseInfoRecordRepository.findRecordCaseIdByCode(dateOverCodeList, DepartmentType.TEL.name(), ruleCodeResourceContext.getShardingTotal(), ruleCodeResourceContext.getShardingItem());
//            logger.info("规则码资源清空job当前分片:{},应执行总数",ruleCodeResourceContext.getShardingItem(),caseids.size());
//            ruleCodeResourceContext.setCaseCount(caseids.size());
//            ruleCodeResourceContext.setCaseFailCount(0);
//            if (CollectionUtils.isEmpty(caseids)) {
//                batchJobStatusChildRepository.updateDoneAndCount(0L, ruleCodeResourceContext.getBatchNo(),DayBatchImportConstant.RULE_CODE_RESOURCE_CLEAR_JOB, ruleCodeResourceContext.getShardingItem().toString());
//                return;
//            }
//            // case_numbers 切为15
//            int splitQuantity = caseids.size() / 15 + (caseids.size() % 15 == 0 ? 0 : 1);
//            List<List<String>> splitLists = SplitIndexUtil.groupListByQuantity(caseids, splitQuantity);
//
//            CountDownLatch countDownLatch = new CountDownLatch(splitLists.size());
//            for (List<String> list : splitLists) {
//                threadPool.execute(new RuleCodeEmptyDateTask(list, countDownLatch,ruleCodeResourceContext));
//            }
//            /*主线程等待更新最终日志结果*/
//            countDownLatch.await();
//            //更新当前分片子任务状态为DONE
//            Long successCount=Long.valueOf(ruleCodeResourceContext.getCaseCount()-ruleCodeResourceContext.getCaseFailCount());
//            batchJobStatusChildRepository.updateDoneAndCount(successCount,ruleCodeResourceContext.getBatchNo(), DayBatchImportConstant.RULE_CODE_RESOURCE_CLEAR_JOB,String.valueOf(ruleCodeResourceContext.getShardingItem()));
//        }catch (Exception e){
//            logger.error("规则码清空异常",e);
//        }
//    }
//
//    private class RuleCodeEmptyDateTask implements Runnable {
//
//        private List<String> caseNumbers;
//
//        private CountDownLatch countDownLatch;
//
//        private RuleCodeResourceContext ruleCodeResourceContext;
//
//        public RuleCodeEmptyDateTask(List<String> caseNumbers, CountDownLatch countDownLatch ,RuleCodeResourceContext ruleCodeResourceContext) {
//            this.caseNumbers = caseNumbers;
//            this.countDownLatch = countDownLatch;
//            this.ruleCodeResourceContext=ruleCodeResourceContext;
//        }
//
//        @Override
//        public void run() {
//            int failCount=0;
//            logger.info("开始规则码资源日清日job，当前线程名称:{}", Thread.currentThread().getName());
//            try {
//                List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumbers, 500);
//                if (CollectionUtils.isEmpty(lists)) {
//                    logger.error("规则码资源日清日job数据进行初始化拆分id后为空");
//                    return;
//                }
//                for (List<String> ids : lists) {
//                    ArrayList<CaseTurnRecord> turnRecords = new ArrayList<>();
//                    if (!CollectionUtils.isEmpty(ids)) {
//                        try {
//                            List<CaseInfoRecordJdbc> all = jdbcTempleteInParam.getCaseInfoRecordJdbcs(ids);
//                            if (!CollectionUtils.isEmpty(all)) {
//                                all.forEach(caseInfoRecord -> {
//                                    //主催id不为空，需记转出流水
//                                    if (caseInfoRecord.getCurrentCollectorId() != null || caseInfoRecord.getDeptId() != null) {
//                                        turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.MONTHLY_CUT_RECYCLING, TurnProperty.MAJOR));
//                                    }
//                                    //协催ID不为空，需记转出流水
//                                    if (caseInfoRecord.getAssistCollectorId() != null) {
//                                        turnRecords.add(jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.SHIFT_OUT, TurnType.MONTHLY_CUT_RECYCLING, TurnProperty.ASSIST));
//                                    }
//                                });
//                                caseInfoRepository.updateCaseInfoByCase(ids);
//                                try {
//                                    caseInfoRecordRepository.clearRecordByCase(ids);
//                                } catch (Exception e) {
//                                    logger.error("规则码资源清空job批量删除案件池表case_info_record数据失败",e);
//                                    ids.forEach(caseNumber -> {
//                                        logger.info("规则码资源清空job批量删除案件池表失败,转为单条删除,caseNumber={}",caseNumber);
//                                        caseInfoRecordRepository.clearRecordByCase(Collections.singletonList(caseNumber));
//                                    });
//                                }
//                                turnRecords.forEach(caseTurnRecord -> caseTurnRecordService.setCaseTurnInTime(caseTurnRecord));
//                                turnRecordRepository.saveAll(turnRecords);
//                            }
//                        } catch (Exception e) {
//                            failCount += ids.size();
//                            logger.error("规则码资源清空电催催收资源清空失败：{}", e);
//                        }
//                    }
//                }
//
//            } catch (Exception e) {
//                logger.error("电催规则码资源清空异常", e);
//            } finally {
//                ruleCodeResourceContext.setCaseFailCount(failCount);
//                if (countDownLatch != null) {
//                    countDownLatch.countDown();
//                }
//            }
//        }
//
//    }
//
//    /**
//     * 获取子任务实体
//     * @param count
//     * @param batchNo
//     * @param jobType
//     * @param shardingItem
//     * @return
//     */
//    public BatchJobStatusChild getChildJobStatus(Long count,String status,String batchNo,String jobType,Integer shardingItem){
//        BatchJobStatusChild batchJobStatus = new BatchJobStatusChild();
//        batchJobStatus.setStatus(status);
//        batchJobStatus.setShardingItem(shardingItem.toString());
//        batchJobStatus.setBatchNo(batchNo);
//        batchJobStatus.setJobType(jobType);
//        batchJobStatus.setCompleteCount(count);
//        batchJobStatus.setDay(new Date());
//        batchJobStatus.setCreatedAt(new Date());
//        batchJobStatus.setUpdatedAt(new Date());
//        return batchJobStatus;
//    }
//}
