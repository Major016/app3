package cn.fintecher.fplms.service.job.batchday;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.AllocatedBo;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.middletable.MtBatchJobStatus;
import cn.fintecher.fplms.entity.middletable.MtModelDecisionResult;
import cn.fintecher.fplms.entity.middletable.QMtBatchJobStatus;
import cn.fintecher.fplms.entity.middletable.QMtModelDecisionResult;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.dto.RecommendOfflineDeadTimeDTO;
import cn.fintecher.fplms.service.job.ImportRecourceJob;
import cn.fintecher.fplms.service.job.QueueDistributeScheduled;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.repository.mt.MtBatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.mt.MtModelDecisionResultRepository;
import cn.fintecher.fplms.service.service.AllotCaseService;
import cn.fintecher.fplms.service.service.CaseInfoRecordService;
import cn.fintecher.fplms.service.service.CaseTaskLogService;
import cn.fintecher.fplms.service.service.UserService;
import cn.fintecher.fplms.service.utils.BatchUtil;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * 人案导入任务
 */
@Service
public class CaseHandleJob extends ImportRecourceJob {
    private String batchNo;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private MtModelDecisionResultRepository mtModelDecisionResultRepository;

    @Autowired
    private MtBatchJobStatusRepository mtBatchJobStatusRepository;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    @Autowired
    private BatchJobStatusChildRepository batchJobStatusChildRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private HandleRepository handleRepository;

    @Autowired
    private CaseAuthComponent caseAuthComponent;

    @Autowired
    private Configs configs;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Autowired
    private UserService userService;

    @Autowired
    private CaseTaskLogService caseTaskLogService;

    @Autowired
    private QueueDistributeScheduled queueDistributeScheduled;


    public static final String LOCK_KEY = "ares:job:caseHandleJob";

    private static Map<String, RuleCode> ruleCodeMap = new HashMap<>();


    public boolean judgejobSwitch(Integer shardingItem) {
        distributedLock.lock(LOCK_KEY);
        try {
            setBatchNo(BatchUtil.getBatchNo());

            logger.info("人案导入batchNo:{}", getBatchNo());
            //当日人案数据是否准备完成

            QMtBatchJobStatus qMtBatchJobStatus = QMtBatchJobStatus.mtBatchJobStatus;
            Optional<MtBatchJobStatus> mtBatchJob = mtBatchJobStatusRepository.findOne(qMtBatchJobStatus.batchNo.eq(getBatchNo())
                    .and(qMtBatchJobStatus.jobType.eq(DayBatchImportConstant.MODEL_DECISION_RESULT_JOB)
                            .and(qMtBatchJobStatus.status.eq(DayBatchImportConstant.DONE))));
            //当日分案结果是否导入完成
            QBatchJobStatus qCaseResultInfo = QBatchJobStatus.batchJobStatus;
            Optional<BatchJobStatus> caseResultInfo = batchJobStatusRepository.findOne(qCaseResultInfo.batchNo.eq(getBatchNo())
                    .and(qCaseResultInfo.jobType.eq(DayBatchImportConstant.CASE_RESULT_INFO_JOB)
                            .and(qCaseResultInfo.status.eq(DayBatchImportConstant.DONE))));
            //当日案件导入是否完成
            QBatchJobStatus qCaseInfo = QBatchJobStatus.batchJobStatus;
            Optional<BatchJobStatus> caseInfo = batchJobStatusRepository.findOne(qCaseInfo.batchNo.eq(getBatchNo())
                    .and(qCaseInfo.jobType.eq(DayBatchImportConstant.CASE_INFO_JOB)
                            .and(qCaseInfo.status.eq(DayBatchImportConstant.DONE))));
            //未完成 返回false
            if(!(mtBatchJob.isPresent() && caseResultInfo.isPresent() && caseInfo.isPresent())){
                logger.info("人案导入前置job未完成，人案数据:{}, 分案结果:{}, 案件导入：{}", mtBatchJob.isPresent(), caseResultInfo.isPresent(), caseInfo.isPresent());
                return false;
            }

            // 当日主job是否完成（DONE），若完成，则返回false不执行
            QBatchJobStatus parentJobQuery = QBatchJobStatus.batchJobStatus;
            boolean parentDone = batchJobStatusRepository.exists(parentJobQuery.batchNo.eq(getBatchNo())
                    .and(parentJobQuery.jobType.eq(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB))
                    .and(parentJobQuery.status.eq(DayBatchImportConstant.DONE)));
            if (parentDone) {
                return false;
            }

            //当日是否已执行人案匹配
            QBatchJobStatusChild qCaseHandleMatchChile = QBatchJobStatusChild.batchJobStatusChild;
            boolean existsCaseHandleMatchChile = batchJobStatusChildRepository.exists(qCaseHandleMatchChile.batchNo.eq(getBatchNo())
                    .and(qCaseHandleMatchChile.jobType.eq(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB)
                            .and(qCaseHandleMatchChile.shardingItem.eq(shardingItem.toString()))));
            if (!existsCaseHandleMatchChile) {
                batchJobStatusChildRepository.saveAndFlush(getChildJobStatus(0L,DayBatchImportConstant.RUN_ING,batchNo, DayBatchImportConstant.CASE_HANDLE_MATCH_JOB,shardingItem));
            }else {
                return false;
            }

            //当日是否已执行人案匹配
            QBatchJobStatus qCaseHandleMatch = QBatchJobStatus.batchJobStatus;
            boolean existsCaseHandleMatch = batchJobStatusRepository.exists(qCaseHandleMatch.batchNo.eq(getBatchNo())
                    .and(qCaseHandleMatch.jobType.eq(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB)));
            if (!existsCaseHandleMatch) {
                try {
                    batchJobStatusRepository.saveAndFlush(getJobStatus(0L,DayBatchImportConstant.RUN_ING, batchNo, DayBatchImportConstant.CASE_HANDLE_MATCH_JOB));
                }catch (Exception e){
                    logger.warn("人案导入记录已存在", e);
                }
            }
            return true;
        } finally {
            distributedLock.unlock(LOCK_KEY);
        }
    }

    @Override
    public String getBatchNo() {
        return batchNo;
    }

    @Override
    public void setBatchNo(String batchNo) {
        this.batchNo =batchNo;
    }

    @Override
    public void incrementRedis(String batchNo, List<Long> ids) {
    }

    @Override
    public List<Long> getIndexs(String batchNo , int shardingTotal, int shardingItem){
        Iterable<RuleCode> ruleCodes = ruleCodeRepository.findAll(QRuleCode.ruleCode1.codeDistributeType.eq(CodeDistributeTypeEnum.OFF_LINE_MODEL.name()).
                and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)));
        if (IterableUtils.isEmpty(ruleCodes)) {
            return Lists.newArrayList();
        }
        List<RuleCode> ruleCodes1 = IterableUtils.toList(ruleCodes);
        List<Long> ruleIds = ruleCodes1.stream().map(RuleCode::getId).collect(Collectors.toList());
        Iterable<Handle> handles = handleRepository.findAll(QHandle.handle.ruleId.in(ruleIds));
        List<Handle> handles1 = IterableUtils.toList(handles);
        List<Long> userIds = handles1.stream().map(Handle::getUserId).distinct().collect(Collectors.toList());
        List<Long> ids = getIds(userIds, shardingTotal, shardingItem);
        return ids;
    }

    @Override
    public void importResourceByIds(List<Long> ids) {
        //查询当日案件
        Iterable<MtModelDecisionResult> mtModelDecisionResults =
                mtModelDecisionResultRepository.findAll(QMtModelDecisionResult.mtModelDecisionResult.batchNo.eq(getBatchNo()).
                and(QMtModelDecisionResult.mtModelDecisionResult.collectorId.in(ids)));
        if (!IterableUtils.isEmpty(mtModelDecisionResults)) {

            ArrayList<CaseInfo> caseInfos = Lists.newArrayList();
            ArrayList<CaseInfoRecord> caseInfoRecords = Lists.newArrayList();
            ArrayList<CaseTurnRecord> caseTurnRecords = Lists.newArrayList();
            Map<Long, Map<String, AllocatedBo>> monthAllocated = Maps.newHashMap();
            for (MtModelDecisionResult v : mtModelDecisionResults) {
                CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(v.getCaseNumber());
                //处理待分配案件
                if (Objects.nonNull(caseInfo) && Objects.equals(caseInfo.getAllocatedStatus(), AllocatedStatus.TO_BE_DISTRIBUTED)) {
                    //保存分案信息
                    Optional<User> userOptional = userRepository.findById(v.getCollectorId());
                    if (userOptional.isPresent()) {
                        User user = userOptional.get();
                        RuleCode ruleCode;
                        if(ruleCodeMap.containsKey(v.getRuleCode())){
                            ruleCode = ruleCodeMap.get(v.getRuleCode());
                        }else {
                            ruleCode = ruleCodeRepository.findFirstByRuleCode(v.getRuleCode());
                            ruleCodeMap.put(ruleCode.getRuleCode(), ruleCode);
                        }
                        //更新案件
                        buildCaseInfo(caseInfos, caseInfo, ruleCode);
                        //新增分案 保存案件信息
                        buildCaseInfoRecord(caseInfoRecords, caseTurnRecords, user, ruleCode, caseInfo);
                        //更新月度分案金额
                        buildMonthAllocatedRecord(monthAllocated, v, caseInfo);
                    }
                }
            }
            caseInfoRepository.saveAll(caseInfos);
            caseInfoRecordRepository.saveAll(caseInfoRecords);
            caseTurnRecordRepository.saveAll(caseTurnRecords);
            //更新月度分案金额
            saveMonthAllocated(monthAllocated);
            //水平越权
            caseInfoRecords.forEach(v -> caseAuthComponent.initRecordAuthDetail(v));
            //更新执行数量到缓存
            redisTemplate.opsForValue().increment(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB+batchNo, IterableUtils.toList(mtModelDecisionResults).size());
        }
    }



    public void postHandle(int shardingItem,List ids,int shardingTotal) {
        ruleCodeMap.clear();
        //缓存中总数据数
        Long contactInfoCount = redisTemplate.opsForValue().increment(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB+batchNo, 0);
        //更改子表完成量
        Long childCount = mtModelDecisionResultRepository.count(QMtModelDecisionResult.mtModelDecisionResult.batchNo.eq(getBatchNo()).
                and(QMtModelDecisionResult.mtModelDecisionResult.collectorId.in(ids)));
        batchJobStatusChildRepository.updateDoneAndCount(childCount,batchNo, DayBatchImportConstant.CASE_HANDLE_MATCH_JOB,String.valueOf(shardingItem));
        distributedLock.lock(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB + batchNo);
        try {
            //查询分片DONE数量
            Long doneStatusByType = batchJobStatusChildRepository.findDoneStatusByType(batchNo, DayBatchImportConstant.CASE_HANDLE_MATCH_JOB, DayBatchImportConstant.DONE);
            //更改主表状态
            if (shardingTotal==doneStatusByType){
                logger.info("人案匹配job开始执行离线部分未产出兜底。。。");
                List<String> ruleCodes = mtModelDecisionResultRepository.findRuleCodeBybatchNo(batchNo);
                BooleanBuilder query = new BooleanBuilder();
                query.and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)).and(QRuleCode.ruleCode1.codeDistributeType.eq(CodeDistributeTypeEnum.OFF_LINE_MODEL.name()));
                Iterable<RuleCode> ruleCodeIterable = ruleCodeRepository.findAll(query);
                List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeIterable);
                if (!CollectionUtils.isEmpty(ruleCodeList)) {
                    ruleCodeList.removeIf(v -> ruleCodes.contains(v.getRuleCode()));
                }
                logger.info("人案匹配job部分未产出规则码{}", ruleCodeList);
                int count = this.executeBaseDistribute(ruleCodeList);
                logger.info("人案匹配job部分未产出兜底数量：{}", count);
                redisTemplate.delete(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB+batchNo);
                mtBatchJobStatusRepository.updateOver(batchNo,DayBatchImportConstant.MODEL_DECISION_RESULT_JOB);
                batchJobStatusRepository.updateDoneAndCount(contactInfoCount,batchNo, DayBatchImportConstant.CASE_HANDLE_MATCH_JOB);
            }
        }catch (Exception e){
            logger.error("更新批次异常", e);
        }finally {
            distributedLock.unlock(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB + batchNo);
        }
    }

    @Override
    public void insertJobLog(int shardingItem,long ids,int shardingTotal) {}

    @Override
    public boolean judgejobSwitch(List<MtBatchJobStatus> mtBatchJobStatus, int shardingItem) {
        return false;
    }



    private void buildCaseInfo(List<CaseInfo> caseInfos, CaseInfo caseInfo, RuleCode ruleCode) {
        //更新案件信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED);
        caseInfo.setRuleCode(ruleCode.getRuleCode());
        caseInfo.setRuleCategory(ruleCode.getRuleCategory());
        caseInfo.setRuleName(ruleCode.getRuleName());
        caseInfos.add(caseInfo);
    }
    private void buildCaseInfoRecord(List<CaseInfoRecord> caseInfoRecords, List<CaseTurnRecord> caseTurnRecords, User user, RuleCode ruleCode, CaseInfo caseInfo){
        CaseInfoRecord caseInfoRecord;
        if (CollectionUtils.isEmpty(caseInfo.getCaseInfoRecords())) {
            //不存在新增
            caseInfoRecord = new CaseInfoRecord();
        }else {
            //存在变更
            caseInfoRecord = caseInfo.getCaseInfoRecords().get(0);
        }
        caseInfoRecord.setCurrentCollectorId(user.getId());
        caseInfoRecord.setCurrentCollectorRealName(user.getRealName());
        caseInfoRecord.setCurrentCollectorCode(user.getEmployeeNumber());
        caseInfoRecord.setDeptId(user.getDepartment().getId());
        caseInfoRecord.setDeptCode(user.getDepartment().getDeptCode());
        caseInfoRecord.setDeptName(user.getDepartment().getDeptName());
        caseInfoRecord.setOperatorId(Constants.SYSTEM_ID);
        caseInfoRecord.setOperatorRealName(Constants.SYSTEM_STR);
        caseInfoRecord.setRuleCategory(ruleCode.getRuleCategory());
        caseInfoRecord.setRuleCode(ruleCode.getRuleCode());
        caseInfoRecord.setCaseExpireDate(allotCaseService.calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        caseInfoRecord.setDistributeTime(new Date());
        caseInfoRecord.setCreatedAt(new Date());
        caseInfoRecord.setUpdatedAt(new Date());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecords.add(caseInfoRecord);
        buildTurnRecord(caseTurnRecords, caseInfo, caseInfoRecord, user, ruleCode);
    }

    private void buildMonthAllocatedRecord(Map<Long, Map<String, AllocatedBo>> monthAllocated,
                                           MtModelDecisionResult mtModelDecisionResult,
                                           CaseInfo caseInfo){
        if (monthAllocated.containsKey(mtModelDecisionResult.getCollectorId())) {
            Map<String, AllocatedBo> allocatedBoMap = monthAllocated.get(mtModelDecisionResult.getCollectorId());

            String ruleCode = caseInfo.getRuleCode();
            if (allocatedBoMap.containsKey(ruleCode)) {
                AllocatedBo codeAllocatedBo = allocatedBoMap.get(caseInfo.getRuleCode());
                codeAllocatedBo.setAllocatedAmount(codeAllocatedBo.getAllocatedAmount().add(mtModelDecisionResult.getAmount()));
                codeAllocatedBo.setAllocatedNumber(codeAllocatedBo.getAllocatedNumber() + 1);
            }else {
                AllocatedBo codeAllocatedBo = new AllocatedBo();
                codeAllocatedBo.setAllocatedNumber(1);
                codeAllocatedBo.setAllocatedAmount(mtModelDecisionResult.getAmount());
                allocatedBoMap.put(ruleCode, codeAllocatedBo);
            }
        }else {
            Map<String, AllocatedBo> decimalMap = Maps.newHashMap();
            AllocatedBo codeAllocatedBo = new AllocatedBo();
            codeAllocatedBo.setAllocatedNumber(1);
            codeAllocatedBo.setAllocatedAmount(mtModelDecisionResult.getAmount());
            decimalMap.put(caseInfo.getRuleCode(), codeAllocatedBo);
            monthAllocated.put(mtModelDecisionResult.getCollectorId(), decimalMap);
        }
    }

    private void buildTurnRecord(List<CaseTurnRecord> caseTurnRecords, CaseInfo caseInfo, CaseInfoRecord caseInfoRecord, User user, RuleCode ruleCode){
        Date date = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setCaseTurnTime(date);
        caseTurnRecord.setCaseTurnInTime(date);
        caseTurnRecord.setTurnType(TurnType.MODEL_AUTO);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        caseTurnRecord.setOperatorId(Constants.SYSTEM_ID);
        caseTurnRecord.setDeptId(user.getDepartment().getId());
        caseTurnRecord.setDeptName(user.getDepartment().getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
        caseTurnRecord.setLeaveDueDate(allotCaseService.calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        caseTurnRecord.setCreatedAt(date);
        caseTurnRecord.setUpdatedAt(date);
        caseTurnRecords.add(caseTurnRecord);
    }

    void saveMonthAllocated(Map<Long, Map<String, AllocatedBo>> monthAllocated){
        String year = DateUtils.convert2Str(new Date(), DateUtils.Y);
        String month = DateUtils.convert2Str(new Date(), DateUtils.M);
        List<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList();
        for (Map.Entry<Long, Map<String, AllocatedBo>> userAllocated: monthAllocated.entrySet()) {
            Long userId = userAllocated.getKey();
            Map<String, AllocatedBo> allocatedBoMap = userAllocated.getValue();
            for (Map.Entry<String, AllocatedBo> allocatedBo: allocatedBoMap.entrySet()) {
                String ruleCode = allocatedBo.getKey();
                AllocatedBo ruleCodeAllocatedBo = allocatedBo.getValue();
                QMonthAllocatedRecord qMonthAllocatedRecord = QMonthAllocatedRecord.monthAllocatedRecord;
                Optional<MonthAllocatedRecord> one = monthAllocatedRecRepository.findOne(qMonthAllocatedRecord.userId.eq(userId).
                        and(qMonthAllocatedRecord.ruleCode.eq(ruleCode)).
                        and(qMonthAllocatedRecord.allocatedYear.eq(Integer.parseInt(year)).
                        and(qMonthAllocatedRecord.allocatedMonth.eq(Integer.parseInt(month)))));
                MonthAllocatedRecord monthAllocatedRecord;
                if (one.isPresent()) {
                    monthAllocatedRecord = one.get();
                    monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount().add(ruleCodeAllocatedBo.getAllocatedAmount()));
                    monthAllocatedRecord.setAllocatedNumber(monthAllocatedRecord.getAllocatedNumber() + ruleCodeAllocatedBo.getAllocatedNumber());
                }else {
                    monthAllocatedRecord = new MonthAllocatedRecord();
                    monthAllocatedRecord.setRuleCode(ruleCode);
                    monthAllocatedRecord.setUserId(userId);
                    monthAllocatedRecord.setHandleCode(userRepository.findEmployeeNumberById(userId));
                    monthAllocatedRecord.setAllocatedYear(Integer.parseInt(year));
                    monthAllocatedRecord.setAllocatedMonth(Integer.parseInt(month));
                    monthAllocatedRecord.setAllocatedAmount(ruleCodeAllocatedBo.getAllocatedAmount());
                    monthAllocatedRecord.setAllocatedNumber(ruleCodeAllocatedBo.getAllocatedNumber());
                    monthAllocatedRecord.setTurnProperty(TurnProperty.MAJOR);
                    monthAllocatedRecord.setCreatedAt(new Date());
                    monthAllocatedRecord.setUpdatedAt(new Date());
                }
                monthAllocatedRecords.add(monthAllocatedRecord);
            }
            monthAllocatedRecRepository.saveAll(monthAllocatedRecords);
        }


    }


    @Override
    public void runImportResource(int shardingTotal,int shardingItem){
        String batchNo = getBatchNo();
        List<Long> list = getIndexs(batchNo, shardingTotal, shardingItem);
        if(!CollectionUtils.isEmpty(list)){
            Integer userCount = configs.getCaseHandleMatchThreadUserCount();
            List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(list, userCount);
            CountDownLatch countDownLatch = new CountDownLatch(lists.size());
            lists.forEach(listId ->{
                AsyncProcessQueue.execute(()->{
                    try {
                        logger.info("当前线程:{}",Thread.currentThread().getName());
                        importResourceByIds(listId);
                    }catch (Exception e){
                        logger.error("人案数据导入异常,id为:{}",listId);
                        logger.error("异常",e);
                    }finally {
                        countDownLatch.countDown();
                    }
                });
            });
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                logger.error(e.getMessage());
            }
        }else {
            logger.warn("人案导入当前批次未查到数据, shardingItem:{}",shardingItem);
        }
        postHandle(shardingItem,list,shardingTotal);
    }

    /**
     * job是否已经完成
     */
    public boolean jobIsDone() {
        QBatchJobStatus parentJobQuery = QBatchJobStatus.batchJobStatus;
        return batchJobStatusRepository.exists(parentJobQuery.batchNo.eq(getBatchNo())
                .and(parentJobQuery.jobType.eq(DayBatchImportConstant.CASE_HANDLE_MATCH_JOB))
                .and(parentJobQuery.status.in(DayBatchImportConstant.DONE, DayBatchImportConstant.RUN_ING)));
    }

    /**
     * 是否要执行兜底逻辑
     * @return
     */
    public boolean isExecuteBase() {
        // 是否到兜底逻辑的执行时间
        RecommendOfflineDeadTimeDTO date = configs.getAresRecommendOfflineDeadTimeV2();
        Date limitTime = DateUtils.addHourAndMinute(DateUtils.currentDay(), date.getHour(), date.getMinute());
        if (new Date().getTime() < limitTime.getTime()) {
            // 未到兜底时间，返回false
            return false;
        }

        // 当日人案数据是否准备完成
        QMtBatchJobStatus qMtBatchJobStatus = QMtBatchJobStatus.mtBatchJobStatus;
        Optional<MtBatchJobStatus> mtBatchJob = mtBatchJobStatusRepository.findOne(qMtBatchJobStatus.batchNo.eq(getBatchNo())
                .and(qMtBatchJobStatus.jobType.eq(DayBatchImportConstant.MODEL_DECISION_RESULT_JOB)
                        .and(qMtBatchJobStatus.status.eq(DayBatchImportConstant.DONE))));
        //当日分案结果是否导入完成
        QBatchJobStatus qCaseResultInfo = QBatchJobStatus.batchJobStatus;
        Optional<BatchJobStatus> caseResultInfo = batchJobStatusRepository.findOne(qCaseResultInfo.batchNo.eq(getBatchNo())
                .and(qCaseResultInfo.jobType.eq(DayBatchImportConstant.CASE_RESULT_INFO_JOB)
                        .and(qCaseResultInfo.status.eq(DayBatchImportConstant.DONE))));
        //当日案件导入是否完成
        QBatchJobStatus qCaseInfo = QBatchJobStatus.batchJobStatus;
        Optional<BatchJobStatus> caseInfo = batchJobStatusRepository.findOne(qCaseInfo.batchNo.eq(getBatchNo())
                .and(qCaseInfo.jobType.eq(DayBatchImportConstant.CASE_INFO_JOB)
                        .and(qCaseInfo.status.eq(DayBatchImportConstant.DONE))));
        // 人案仍然未准备完成 && 分案结果导入已完成 && 案件导入已完成
        if (!mtBatchJob.isPresent() && caseResultInfo.isPresent() && caseInfo.isPresent()) {
            logger.info("人案导入前置job未完成，人案数据:{}, 分案结果:{}, 案件导入：{}", mtBatchJob.isPresent(), caseResultInfo.isPresent(), caseInfo.isPresent());
            return true;
        }
        return false;
    }

    /**
     * 兜底分配
     */
    public int executeBaseDistribute(List<RuleCode> ruleCodeList) {
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            return 0;
        }
        //新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLog(TaskType.PRODUCTION);
        int count = 0;
        StringJoiner errorMsg = new StringJoiner(",");
        for (RuleCode ruleCode : ruleCodeList) {
            try {
                if (Objects.isNull(ruleCode.getDistributionMode())) {
                    errorMsg.add(ruleCode.getRuleCode() + "没有配置资源填充方式!");
                    logger.info("人案离线该规则码下{}:没有配置资源填充方式!", ruleCode.getRuleCode());
                    continue;
                }
                logger.info("人案离线规则码:{}强制户数均分分案开始", ruleCode.getRuleCode());
                List<Handle> handleList = new ArrayList<>(ruleCode.getHandleSet());
                if (handleList.isEmpty()) {
                    errorMsg.add(ruleCode.getRuleCode() + "没有配置的经办信息!");
                    logger.info("人案离线该规则码下{}:没有配置的经办信息!", ruleCode.getRuleCode());
                    continue;
                }
                //催收资源
                List<User> userList = userService.userList(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                //催收资源明细
                List<User> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
                allUserInfo.addAll(userList);
                //判断催收资源的分案系数是否都为0
                if (allotCaseService.proportionAllNull(userList)) {
                    errorMsg.add(ruleCode.getRuleCode() + "催收资源分案系数都为0!");
                    logger.info("人案离线该规则码下{}:催收资源分案系数都为0!", ruleCode.getRuleCode());
                    continue;
                }
                //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                List<User> users = allotCaseService.collectionFiltration(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                if (users.isEmpty()) {
                    errorMsg.add(ruleCode.getRuleCode() + "催收资源均未参与分案!");
                    logger.info("人案离线该规则码下{}:催收资源均未参与分案!", ruleCode.getRuleCode());
                    continue;
                }
                List<CaseInfo> caseInfoList = caseInfoRecordService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo);
                if (CollectionUtils.isEmpty(caseInfoList)) {
                    errorMsg.add(ruleCode.getRuleCode() + "待分配案件数量为0!");
                    logger.info("人案离线该规则码下{}:待分配案件数量为0!", ruleCode.getRuleCode());
                    continue;
                }
                int size = caseInfoList.size();
                queueDistributeScheduled.distributionModeAllot(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                caseTaskLogService.updateTaskLog(taskLog.getId(), caseInfoList.size(), users.size());
                logger.info("人案离线规则码:{}强制户数均分分案结束", ruleCode.getRuleCode());
                //水平越权
                Iterable<CaseInfoRecord> all = caseInfoRecordRepository.findAll(QCaseInfoRecord.caseInfoRecord.ruleCode.eq(ruleCode.getRuleCode())
                        .and(QCaseInfoRecord.caseInfoRecord.createdAt.after(DateUtils.currentDay())));
                all.forEach(v -> caseAuthComponent.initRecordAuthDetail(v));
                count = count + size;
            } catch (Exception e) {
                errorMsg.add(ruleCode.getRuleCode() + "兜底分案异常!");
                logger.error("人案离线规则码:{} 兜底分案异常", ruleCode.getRuleCode(), e);
            }
        }
        // 更新分案任务的状态
        List<String> ruleCodes = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
        caseTaskLogService.updateTaskLogStatusAndRuleCodes(taskLog.getId(), TaskStatus.SUCCESS, errorMsg.toString(), ruleCodes.toString());
        return count;
    }

}
