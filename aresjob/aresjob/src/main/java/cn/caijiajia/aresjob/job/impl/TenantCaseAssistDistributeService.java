package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.dao.PlcAssistAllotResultDAO;
import cn.caijiajia.aresjob.ares.domain.PlcAssistAllotResult;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcCaseTurnRecord;
import cn.caijiajia.aresjob.collectionchannel.dao.AdsAppCollectPushAssistBatchResultDiDAO;
import cn.caijiajia.aresjob.collectionchannel.dao.AdsAppCollectPushAssistCaseDistributeDiDAO;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.constant.ThreadPoolConstants;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.enums.RedisCacheConfig;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.AssistCaseDistributeContext;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.model.DistributeSaveDataDTO;
import cn.caijiajia.aresjob.repository.PlcAssistAllotResultRepository;
import cn.caijiajia.aresjob.service.CaseAssistDistributeService;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.service.auth.CaseAuthService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.JsonUtil;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.RedisClient;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * 租户案件协催分案Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class TenantCaseAssistDistributeService extends CollectionAbstractService<AssistCaseDistributeContext, String> {
    @Resource
    private AdsAppCollectPushAssistBatchResultDiDAO adsAppCollectPushAssistBatchResultDiDAO;
    @Resource
    private AdsAppCollectPushAssistCaseDistributeDiDAO adsAppCollectPushAssistCaseDistributeDiDAO;
    @Resource
    private PlcAssistAllotResultDAO plcAssistAllotResultDAO;
    @Resource
    private PlcAssistAllotResultRepository plcAssistAllotResultRepository;
    @Resource
    private CaseAssistDistributeService caseAssistDistributeService;
    @Resource
    private CaseAuthService caseAuthService;
    @Resource
    private PlcBatchJobService plcBatchJobService;
    @Resource(name = ThreadPoolConstants.ARESJOB_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource(name = "aresjob")
    private RedisClient redisClient;

    @Override
    public String getBatchNo(AssistCaseDistributeContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public boolean isExecute(AssistCaseDistributeContext context) {
        String batchNo = context.getBatchNo();
        String tenantCode = context.getTenantCode();
        int count = adsAppCollectPushAssistBatchResultDiDAO.countByParam(batchNo, tenantCode, CommonFlag.YES.getCode());
        if (count == 0) {
            log.info("AdsAppCollectPushAssistBatchResultDi not done,context:{}", context);
            return false;
        }
        // 是否分片任务可执行
        return this.isExecuteSharding(context);
    }

    @Override
    public List<String> getData(String batchNo, AssistCaseDistributeContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        String tenantCode = context.getTenantCode();
        List<String> allAssistRuleCodeList = adsAppCollectPushAssistCaseDistributeDiDAO.selectByBatchNoAndTenantCode(batchNo, tenantCode);
        if (CollectionUtils.isEmpty(allAssistRuleCodeList)) {
            return Collections.emptyList();
        }
        List<String> currentShardingAssistRuleCodeList = allAssistRuleCodeList;
        // 是否分片方式执行
        if (shardingTotal != 1) {
            // 分片
            // 排序
            allAssistRuleCodeList.sort(Comparator.comparing(String::toString));
            // 分片
            currentShardingAssistRuleCodeList = IntStream.range(0, allAssistRuleCodeList.size()).filter(index -> index % shardingTotal == shardingItem).mapToObj(allAssistRuleCodeList::get).collect(Collectors.toList());
        }
        // 删除当前分片中，需要重跑的规则码
        this.deleteNeedRerunRuleCodeResult(context, currentShardingAssistRuleCodeList);
        // 总数
        context.setCurrentShardingDataNum((long) currentShardingAssistRuleCodeList.size());
        return currentShardingAssistRuleCodeList;
    }

    @Override
    public void dealData(AssistCaseDistributeContext context, List<String> assistRuleCodeList) {
        // 批次号
        String batchNo = context.getBatchNo();
        // 租户Code
        String tenantCode = context.getTenantCode();
        // 保存数据最大重试次数
        Integer saveDataRetryTimes = context.getSaveDataRetryTimes();
        // 保存数据重试间隔(单位:S)
        Integer saveDataRetryInterval = context.getSaveDataRetryInterval();
        // 建立重试机制
        Retryer<Boolean> retryer = RetryerBuilder.<Boolean>newBuilder()
                // 代码异常重试
                .retryIfException()
                // 结果异常重试
                .retryIfResult(result -> !result)
                // 停止策略
                .withStopStrategy(StopStrategies.stopAfterAttempt(saveDataRetryTimes))
                // 等待策略
                .withWaitStrategy(WaitStrategies.randomWait(saveDataRetryInterval, TimeUnit.SECONDS)).build();
        // 遍历处理
        assistRuleCodeList.forEach(assistRuleCode -> {
            try {
                // 是否可执行该规则码
                if (!this.isCanRun(context, assistRuleCode)) {
                    log.info("assistRuleCode cannot run,context:{},assistRuleCode:{}", context, assistRuleCode);
                    // 成功+1
                    context.getCompleteCount().addAndGet(1);
                    return;
                }
                // 分案
                DistributeSaveDataDTO distributeSaveDataDTO = caseAssistDistributeService.distributeByRuleCode(batchNo, tenantCode, assistRuleCode);
                boolean isSuc = retryer.call(() -> {
                    // 落表
                    boolean writeDbResult = this.saveDistributeResult(context, assistRuleCode, distributeSaveDataDTO);
                    log.info("saveDistributeResult batchNo:{},tenantCode:{},assistRuleCode:{},writeDbResult:{}", batchNo, tenantCode, assistRuleCode, writeDbResult);
                    return writeDbResult;
                });
                // 是否成功
                if (isSuc) {
                    // 成功+1
                    context.getCompleteCount().addAndGet(1);
                }
            } catch (Exception e) {
                log.error("assist distribute error,batchNo:{},assistRuleCode:{}", batchNo, assistRuleCode, e);
            }
        });
    }

    @Override
    public void postExecute(AssistCaseDistributeContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String tenantCode = context.getTenantCode();
        Integer shardingItem = context.getShardingItem();
        // 总数
        Long currentShardingDataNum = context.getCurrentShardingDataNum();
        // 成功数
        long completeCount = context.getCompleteCount().longValue();
        // 失败数
        long errorCount = currentShardingDataNum - completeCount;
        // 子Job存在失败情况，则暂停子Job等待下一轮重试
        String status = errorCount > 0 ? CollectionJobStatusEnum.PAUSED.name() : CollectionJobStatusEnum.DONE.name();
        // 更新子Job
        plcBatchJobService.updateChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, status, completeCount, String.valueOf(shardingItem));
        log.info("child job done,context:{}", context);

        // 更新父Job
        Integer shardingTotal = context.getShardingTotal();
        // 查询所有DONE的子Job
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildList = plcBatchJobService.selectByBatchNoAndJobTypeAndStatus(batchNo, jobType, tenantCode);
        // 是否都全部完成
        if (shardingTotal > plcBatchJobStatusChildList.size()) {
            log.info("child job not all done,context:{}", context);
            return;
        }
        // 保存父Job等待锁时间（毫秒）
        Integer saveFatherJobLockWaitMillis = context.getSaveFatherJobLockWaitMillis();
        // 加锁：aresjob:{jobType}:{batchNo}:{tenantCode}:{shardingItem}
        String lockKey = String.join(Constants.COLON_EN, RedisConstant.REDIS_KEY_PREFIX, jobType, batchNo, tenantCode);
        boolean isLock = distributedLock.tryLockV1(lockKey, saveFatherJobLockWaitMillis, -1);
        if (!isLock) {
            log.info("lock job type fail,context:{}", context);
            return;
        }
        try {
            // 统计完成数量
            long totalCompleteCount = plcBatchJobStatusChildList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
            // 写入父Job
            int row = plcBatchJobService.saveFatherJobWhenDone(batchNo, jobType, tenantCode, totalCompleteCount);
            log.info("father job done,context:{},row:{}", context, row);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public int dataSplitQuantity() {
        // 未使用
        return 500;
    }

    /**
     * 是否分片任务可执行
     *
     * @param context 上下文
     * @return boolean true 是 false 否
     */
    private boolean isExecuteSharding(JobContext context) {
        String batchNo = context.getBatchNo();
        String tenantCode = context.getTenantCode();
        // 初始化当前Job
        String jobType = context.getCollectionJobEnum().name();
        Integer shardingItem = context.getShardingItem();
        boolean isRerunJob = context.isRerunJob();
        // 是否重跑Job
        if (isRerunJob) {
            // 当前父Job是否完成
            String fatherJobStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo, jobType, tenantCode);
            if (StringUtils.isNotBlank(fatherJobStatus)) {
                // 更新父Job：RUN_ING
                plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, CollectionJobStatusEnum.RUN_ING.toString(), 0L);
            }
            // 查询当前子Job
            String currentChildJobStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, String.valueOf(shardingItem));
            // 子Job是否存在
            if (StringUtils.isBlank(currentChildJobStatus)) {
                // 初始化子Job：RUN_ING
                this.initChildJob(batchNo, jobType, shardingItem, tenantCode);
            } else {
                // 更新子Job
                plcBatchJobService.updateChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, CollectionJobStatusEnum.RUN_ING.name(), 0L, String.valueOf(shardingItem));
            }
            return true;
        }
        // 当前父Job是否完成
        String fatherJobStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo, jobType, tenantCode);
        if (CollectionJobStatusEnum.DONE.name().equals(fatherJobStatus)) {
            log.info("currentJobStatus done,context:{}", context);
            return false;
        }
        // 当前子Job是否完成
        String currentChildJobStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, String.valueOf(shardingItem));
        if (CollectionJobStatusEnum.DONE.name().equals(currentChildJobStatus)) {
            log.info("currentChildJobStatus done,context:{}", context);
            return false;
        }
        // 子Job是否存在
        if (StringUtils.isBlank(currentChildJobStatus)) {
            // 初始化子Job：RUN_ING
            this.initChildJob(batchNo, jobType, shardingItem, tenantCode);
        } else {
            // 更新子Job
            plcBatchJobService.updateChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, CollectionJobStatusEnum.RUN_ING.name(), 0L, String.valueOf(shardingItem));
        }
        return true;
    }

    /**
     * 该规则码是否可以执行
     *
     * @param context  上下文
     * @param ruleCode 规则码
     * @return boolean true 是 false 否
     */
    private boolean isCanRun(AssistCaseDistributeContext context, String ruleCode) {
        String batchNo = context.getBatchNo();
        String tenantCode = context.getTenantCode();
        // 需要重新跑的规则码
        Set<String> rerunAssistRuleCodes = context.getRerunAssistRuleCodes();
        // 是否重跑规则码包含当前处理规则码
        if (CollectionUtils.isNotEmpty(rerunAssistRuleCodes) && rerunAssistRuleCodes.contains(ruleCode)) {
            return true;
        }
        // 是否当前处理规则码未分案
        long count = plcAssistAllotResultDAO.countRuleCodeByParam(batchNo, ruleCode, tenantCode);
        return count == 0;
    }

    /**
     * 删除需要重跑的规则码分案结果
     *
     * @param context                           上下文
     * @param currentShardingAssistRuleCodeList 当前片处理的规则码
     */
    private void deleteNeedRerunRuleCodeResult(AssistCaseDistributeContext context, List<String> currentShardingAssistRuleCodeList) {
        String batchNo = context.getBatchNo();
        String tenantCode = context.getTenantCode();
        // 需要重新跑的规则码
        Set<String> rerunAssistRuleCodes = context.getRerunAssistRuleCodes();
        // 是否存在需要重跑的规则码
        if (CollectionUtils.isEmpty(rerunAssistRuleCodes)) {
            return;
        }
        // 删除重跑的规则码分案结果
        Set<String> currentShardingRerunAssistRuleCodeList = currentShardingAssistRuleCodeList.stream().filter(rerunAssistRuleCodes::contains).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(currentShardingRerunAssistRuleCodeList)) {
            log.info("currentShardingRerunAssistRuleCodeList is blank,context:{}", context);
            return;
        }
        int row = plcAssistAllotResultDAO.deleteByParam(batchNo, tenantCode, currentShardingRerunAssistRuleCodeList);
        log.info("delete ruleCode allot result success,batchNo:{},tenantCode:{},currentShardingRerunAssistRuleCodeList:{},row:{}", batchNo, tenantCode, currentShardingRerunAssistRuleCodeList, row);
    }

    /**
     * 保存数据
     *
     * @param context               上下文
     * @param assistRuleCode        协催规则码
     * @param distributeSaveDataDTO 分配结果数据
     * @return boolean true 成功 false 失败
     */
    private boolean saveDistributeResult(AssistCaseDistributeContext context, String assistRuleCode, DistributeSaveDataDTO distributeSaveDataDTO) {
        // 批次号
        String batchNo = context.getBatchNo();
        // 租户Code
        String tenantCode = context.getTenantCode();
        // 是否空跑
        boolean emptyRun = context.isEmptyRun();
        // 保存数据等待锁时间（毫秒）
        Integer saveDataLockWaitMillis = context.getSaveDataLockWaitMillis();
        // 分案结果是否成功
        Boolean distributeResult = distributeSaveDataDTO.getDistributeResult();
        // 协催分案结果
        List<PlcAssistAllotResult> insertPlcAssistAllotResultList = distributeSaveDataDTO.getInsertPlcAssistAllotResultList();
        // 要更新的案件分案记录
        List<PlcCaseInfoRecord> updatePlcCaseInfoRecordList = distributeSaveDataDTO.getUpdatePlcCaseInfoRecordList();
        // 要写入的流水
        List<PlcCaseTurnRecord> insertPlcCaseTurnRecordList = distributeSaveDataDTO.getInsertPlcCaseTurnRecordList();
        // 加锁：保障多分片并发情况数据排队落表，避免表写入锁竞争
        String lockKey = RedisConstant.TENANT_CASE_ASSIST_DISTRIBUTE_SAVE_RESULT;
        // tryLock with watch dog
        boolean isLock = distributedLock.tryLockV1(lockKey, saveDataLockWaitMillis, -1);
        if (!isLock) {
            throw new CjjServerException(ErrorResponseConstant.COMMON_CODE, "保存协催分案结果，加锁失败！");
        }
        try {
            // 是否空跑
            if (emptyRun) {
                // 空跑时,不改变案件分配，仅落数据到缓存
                RedisCacheConfig redisCacheConfig = RedisCacheConfig.TENANT_CASE_ASSIST_DISTRIBUTE_RESULT;
                String redisKey = String.join(Constants.COLON_EN, redisCacheConfig.getCode(), batchNo, tenantCode, assistRuleCode);
                // 落数据到缓存
                String json = JsonUtil.writeValueAsString(distributeSaveDataDTO);
                redisClient.getRedisOps().opsForValue().set(redisKey, json);
                redisClient.getRedisOps().expire(redisKey, redisCacheConfig.getExpire(), redisCacheConfig.getTimeUnit());
                log.info("emptyRun,batchNo:{},tenantCode:{},assistRuleCode:{},json:{}", batchNo, tenantCode, assistRuleCode, json);
                // 协催分案结果落表，用于查看
                return plcAssistAllotResultRepository.batchInsert(insertPlcAssistAllotResultList);
            }
            // 实跑
            // 保存数据
            if (distributeResult != null && distributeResult) {
                // 写分案成功数据
                boolean result = plcAssistAllotResultRepository.saveAllotCaseResult(updatePlcCaseInfoRecordList, insertPlcCaseTurnRecordList, insertPlcAssistAllotResultList);
                // 是否成功
                if (result) {
                    // 尝试刷新案件权限
                    this.tryRefreshAuth(batchNo, assistRuleCode, updatePlcCaseInfoRecordList);
                }
                return result;
            }
            // 写分案失败数据
            return plcAssistAllotResultRepository.batchInsert(insertPlcAssistAllotResultList);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 尝试刷新案件权限
     *
     * @param batchNo                     批次号
     * @param assistRuleCode              协催规则码
     * @param updatePlcCaseInfoRecordList 要更新的案件分案记录
     */
    private void tryRefreshAuth(String batchNo, String assistRuleCode, List<PlcCaseInfoRecord> updatePlcCaseInfoRecordList) {
        try {
            if (CollectionUtils.isEmpty(updatePlcCaseInfoRecordList)) {
                return;
            }
            List<Long> updatePlcCaseInfoRecordIdList = updatePlcCaseInfoRecordList.stream().map(PlcCaseInfoRecord::getId).collect(Collectors.toList());
            threadPoolTaskExecutor.execute(() -> {
                caseAuthService.tryInitCaseAuthById(updatePlcCaseInfoRecordIdList);
                log.info("tryRefreshAuth end,batchNo:{},assistRuleCode:{}", batchNo, assistRuleCode);
            });
        } catch (Exception e) {
            log.error("tryRefreshAuth error,batchNo:{},assistRuleCode:{}", batchNo, assistRuleCode, e);
        }
    }
}