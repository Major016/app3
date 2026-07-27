package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import cn.caijiajia.collectionbase.enums.AlgorithmAmountTypeEnum;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.service.mediate.distribute.AllocatingCaseService;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatus;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatusExample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;

/**
 * The type Case distribute service.
 *
 * @author Vinson
 * @version 1.0
 * @description: 案件算法分配
 * @date 2024 /8/5 21:15
 */
@Slf4j
@Service
public class CaseDistributeService extends MedAbstractService<MedContext, RuleCodeModel> {

    @Resource
    private DistributedLock distributedLock;
    @Resource
    private BatchJobStatusMapper batchJobStatusMapper;

    @Resource
    private AllocatingCaseService allocatingCaseService;
    @Resource(name = ThreadPoolConstants.THEMIS_MED_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolMedCoreTaskExecutor;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * The Job list.
     */
    public final static List<String> JOB_LIST = Arrays.asList(MedJobTypeEnum.MED_ORDER_INFO_IMPORT_JOB.toString(),
            MedJobTypeEnum.MED_CONTACT_INFO_IMPORT_JOB.toString());

    /**
     * Get redis key string.
     *
     * @param medContext the med context
     * @return the string
     */
    public String getRedisKey(MedContext medContext){
        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }

    /**
     * Is execute boolean.
     *
     * @param medContext the med context
     * @return the boolean
     */
    @Override
    public boolean isExecute(MedContext medContext) {
        //加锁
        String key = getRedisKey(medContext);
        try {
            distributedLock.lock(key);
            //判断2个job是否完成
            int numStatus = getDependenceNumByBatchNoJobChannel(medContext.getBatchNo(), JOB_LIST, medContext.getChannel());
            if(numStatus!=JOB_LIST.size()){
                log.info("日批立案数据导入依赖任务未完成");
                return false;
            }
            String distributeStatus = getStatusByBatchNoJobChannel(medContext.getBatchNo(), MedJobTypeEnum.MED_DISTRIBUTE_JOB.toString(), medContext.getChannel());
            if(JobStatus.DONE.toString().equals(distributeStatus)){
                log.info("已完成规则码分案JOB");
                return false;
            }
            if(JobStatus.RUNNING.toString().equals(distributeStatus)){
                log.info("正在执行规则码分案JOB");
                return false;
            }
            if(StringUtils.isEmpty(distributeStatus)){
                initParentJob(medContext.getBatchNo(), MedJobTypeEnum.MED_DISTRIBUTE_JOB.toString(), medContext.getChannel());
            }
        } finally {
            distributedLock.unlock(key);
        }
        return true;
    }

    /**
     * Gets batch no.
     *
     * @param context the context
     * @return the batch no
     */
    @Override
    public String getBatchNo(MedContext context) {
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    /**
     * Gets data.
     *
     * @param batchNo the batch no
     * @param context the context
     * @return the data
     */
    @Override
    public List<RuleCodeModel> getData(String batchNo, MedContext context) {
        // 获取配置的调解规则码列表
        ResponseEntity<List<RuleCodeResponse>> ruleRespList = aresPlusFeignClient.getRuleCodesByType(RuleCategory.MEDIATION.name());
        if (ruleRespList == null || CollectionUtils.isEmpty(ruleRespList.getBody())) {
            log.warn("案件算法分案跑批获取数据异常：未配置渠道{}下的调解规则码", context.getChannel());
            return null;
        }
        List<RuleCodeResponse> ruleCodeList = ruleRespList.getBody();
        if (ruleCodeList == null || ruleCodeList.isEmpty()) {
            log.warn("案件算法分案跑批获取数据异常：未配置渠道{}下的调解规则码", context.getChannel());
            return null;
        }
        List<RuleCodeModel> dataList = new ArrayList<>(ruleCodeList.size());
        for (RuleCodeResponse ruleCode : ruleCodeList) {
            if (ruleCode.getDistributionMode() == null) {
                log.warn("案件算法分案跑批获取数据异常：规则码{}未配置分配算法模式,则跳过", ruleCode.getRuleCode());
                continue;
            }
            RuleCodeModel ruleCodeModel = new RuleCodeModel();
            ruleCodeModel.setRuleId(ruleCode.getId());
            ruleCodeModel.setRuleCode(ruleCode.getRuleCode());
            ruleCodeModel.setLockEndDate(ruleCode.getLockEndDate().name());
            ruleCodeModel.setExpireDay(ruleCode.getExpireDay());
            ruleCodeModel.setExpireDate(ruleCode.getExpireDate());
            ruleCodeModel.setExpireMonth(ruleCode.getExpireMonth());
            // 获取算法配置，调解业务固定为逾期总金额字段进行维度算法
            ruleCodeModel.setAlgorithmType(ruleCode.getDistributionMode().name());
            ruleCodeModel.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
            dataList.add(ruleCodeModel);
        }

        return dataList;
    }

    /**
     * Deal data.
     * @param context the context
     * @param ruleCodeList ruleCodeList
     */
    @Override
    public void dealData(MedContext context, List<RuleCodeModel> ruleCodeList) {
        log.info("开始执行调解案件规则码分配，批次号{}，渠道{}", context.getBatchNo(), context.getChannel());
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            log.info("调解案件规则码分配job执行时没有规则码数据，分片号={}", context.getShardingItem());
            return;
        }
        // 获取配置的调解规则码列表
        CountDownLatch latch = new CountDownLatch(ruleCodeList.size());
        ruleCodeList.forEach(ruleCode -> {
            // By规则码多线程执行
            threadPoolMedCoreTaskExecutor.execute(() -> {
                try {
                    int sucCount = allocatingCaseService.ruleCaseDistribute(ruleCode, context.getBatchNo(), context.getChannel());
                    context.getCompleteCount().addAndGet(sucCount);
                    log.info("规则码：{},本批次分案成功数量：{}，共计{}", ruleCode.getRuleCode(), sucCount, context.getCompleteCount().get());
                } catch (Exception e) {
                    log.error("规则码：{},分案失败", ruleCode.getRuleCode(), e);
                } finally {
                    latch.countDown();
                }
            });
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("调解案件规则码分配job执行时countDownLatch等待异常", e);
        }
    }

    /**
     * post execute.
     * @param medContext 上下文对象
     */
    @Override
    public void postExecute(MedContext medContext) {
        // 判断是否有异常
        if (medContext.getErrorCount().intValue() > 0) {
            log.error("调解案件规则码分配job有异常案件，分片号={}，失败数量={}", medContext.getShardingItem(), medContext.getErrorCount().intValue());
        }
        // 查询父job
        BatchJobStatusExample parentExample = new BatchJobStatusExample();
        parentExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                .andChannelEqualTo(medContext.getChannel())
                .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name());
        List<BatchJobStatus> parentJobs = batchJobStatusMapper.selectByExample(parentExample);
        if (CollectionUtils.isEmpty(parentJobs)) {
            log.error("调解案件规则码分配job没有父job，分片号={}", medContext.getShardingItem());
            return;
        }
        BatchJobStatus parentJobStatus = parentJobs.get(0);
        if(!Objects.equals(parentJobStatus.getStatus(), JobStatus.DONE.name())) {
            // 更新父job状态
            parentJobStatus.setStatus(JobStatus.DONE.name());
            parentJobStatus.setTotal(medContext.getCompleteCount().intValue() + medContext.getErrorCount().intValue());
            parentJobStatus.setSuccTotal(medContext.getCompleteCount().intValue());
            parentJobStatus.setFailedTotal(medContext.getErrorCount().intValue());
            parentJobStatus.setCompleteTime(new Date());
            batchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
        }
    }

    /**
     * data split quantity.
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return 2000;
    }
}
