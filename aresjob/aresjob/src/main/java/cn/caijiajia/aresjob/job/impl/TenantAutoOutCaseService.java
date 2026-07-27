package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.AutoOutJobContext;
import cn.caijiajia.aresjob.model.AllotInputDTO;
import cn.caijiajia.aresjob.model.OutSourceAllotOutputDTO;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.service.OutSourceAllotService;
import cn.caijiajia.aresjob.service.algorithm.AlgorithmAbstractHandler;
import cn.caijiajia.aresjob.service.algorithm.AlgorithmHandlerFactory;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.AresJobUtil;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: TenantAutoOutCaseService
 *
 * @author: feiyang.duan
 * @date: 2022/11/11 2:41 PM
 * @description: 自动委外job实现类
 */
@Service
@Slf4j
public class TenantAutoOutCaseService extends CollectionAbstractService<AutoOutJobContext, Long> {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Autowired
    private PlcRuleCodeExtMapper plcRuleCodeExtMapper;

    @Autowired
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;

    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private PlcRuleCodeAlgorithmMapper plcRuleCodeAlgorithmMapper;

    @Autowired
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;

    @Autowired
    private PlcOutAllotResultMapper plcOutAllotResultMapper;

    @Autowired
    private OutSourceAllotService outSourceAllotService;

    @Autowired
    private AlgorithmHandlerFactory algorithmHandlerFactory;

    @Autowired
    private PlcOutCompanyDistributeConfigMapper plcOutCompanyDistributeConfigMapper;

    @Autowired
    private PlcConstantConfigMapper plcConstantConfigMapper;

    @Override
    public void runJob(AutoOutJobContext context) {
        super.runJob(context);
    }

    @Override
    public boolean isExecute(AutoOutJobContext context) {
        // 分布式lock
        String key = RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode();

        try {
            distributedLock.lock(key);
            // 判断前置依赖job是否完成
            PlcBatchJobStatusExample dependencyExample = new PlcBatchJobStatusExample();
            dependencyExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_UPDATE_RULE_CODE_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> updateRuleCodeJobList = plcBatchJobStatusMapper.selectByExample(dependencyExample);
            if (CollectionUtils.isEmpty(updateRuleCodeJobList)) {
                return false;
            }
            PlcBatchJobStatus updateRuleCodeJob = updateRuleCodeJobList.get(0);
            if (!Objects.equals(updateRuleCodeJob.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                return false;
            }
            // 判断当前主job是否为空,空则初始化主job
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
            if (CollectionUtils.isEmpty(parentStatusList)) {
                // 初始化主job
                this.initParentJob(context.getBatchNo(), CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name(), context.getTenantCode());
            }
            // 判断当前子job是否正在运行中
            PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name())
                    .andShardingItemEqualTo(context.getShardingItem() + "")
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
            if (CollectionUtils.isEmpty(childList)) {
                // 初始化子job
                this.initChildJob(context.getBatchNo(), CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name(), context.getShardingItem(), context.getTenantCode());
            } else {
                return false;
            }
        } finally {
            // 分布式unlock
            distributedLock.unlock(key);
        }
        return true;
    }

    @Override
    public String getBatchNo(AutoOutJobContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<Long> getData(String batchNo, AutoOutJobContext context) {
        List<Long> ids;
        // 查出需要进行自动委外的规则码
        PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
        plcRuleCodeExample.createCriteria().andOutSourceWayEqualTo(OutSourceWay.AUTOMATIC.name())
                .andStatusEqualTo(CommonState.ENABLED.name())
                .andTenantCodeEqualTo(context.getTenantCode());
        List<PlcRuleCode> ruleCodeList = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            ids = new ArrayList<>();
        } else {
            List<String> ruleCodes = ruleCodeList.stream().map(PlcRuleCode::getRuleCode).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(ruleCodes)) {
                List<Long> totalIds = plcCaseResultInfoExtMapper.queryIdByBatchNoAndRuleCode(batchNo, AresJobUtil.convertListToString(ruleCodes), context.getTenantCode());
                if (context.getShardingTotal() == 0 || context.getShardingTotal() == 1) {
                    ids = totalIds;
                } else {
                    // 分片查询规则码
                    List<String> shardingRuleCodeList =
                            plcRuleCodeExtMapper.queryAutomaticBySharding(context.getShardingTotal(), context.getShardingItem(), context.getTenantCode());
                    if (CollectionUtils.isEmpty(shardingRuleCodeList)) {
                        ids = new ArrayList<>();
                    } else {
                        ids = plcCaseResultInfoExtMapper.queryIdByBatchNoAndRuleCode(batchNo, AresJobUtil.convertListToString(shardingRuleCodeList), context.getTenantCode());
                    }
                }
            } else {
                ids = new ArrayList<>();
            }
        }
        return ids;
    }

    @Override
    public void dealData(AutoOutJobContext context, List<Long> data) {
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        UserModel userModel = new UserModel();
        userModel.setUserId(0L);
        userModel.setUserName("system");
        userModel.setRealName("system");
        userModel.setIsSystem(Boolean.TRUE);

        // 查出待分配对象
        PlcCaseResultInfoExample plcCaseResultInfoExample = new PlcCaseResultInfoExample();
        plcCaseResultInfoExample.createCriteria().andIdIn(data);
        List<String> caseNumberList = plcCaseResultInfoMapper.selectByExample(plcCaseResultInfoExample).stream().map(PlcCaseResultInfo::getCustomerNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(caseNumberList)) {
            return;
        }
        PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberIn(caseNumberList);
        List<PlcCaseInfo> caseInfoList = plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
        // 根据规则码分组
        Map<String, List<PlcCaseInfo>> caseInfoMap = caseInfoList.stream().collect(Collectors.groupingBy(PlcCaseInfo::getRuleCode));
        caseInfoMap.forEach((ruleCodeString, toAllotCaseList) -> {
            // 如果规则码未配置算法,则按照规则码表中的outCompanyId,全部分配给该公司
            PlcRuleCodeExample plcRuleCodeExample = new PlcRuleCodeExample();
            plcRuleCodeExample.createCriteria().andRuleCodeEqualTo(ruleCodeString);
            List<PlcRuleCode> plcRuleCodeList = plcRuleCodeMapper.selectByExample(plcRuleCodeExample);
            if (CollectionUtils.isEmpty(plcRuleCodeList)) {
                return;
            }
            PlcRuleCode ruleCode = plcRuleCodeList.get(0);
            PlcRuleCodeAlgorithmExample algorithmExample = new PlcRuleCodeAlgorithmExample();
            algorithmExample.createCriteria().andRuleCodeEqualTo(ruleCode.getRuleCode());
            List<PlcRuleCodeAlgorithm> algorithmList = plcRuleCodeAlgorithmMapper.selectByExample(algorithmExample);
            // 未配置算法,走老逻辑,挨个分配
            if (CollectionUtils.isEmpty(algorithmList)) {
                firstLoop:
                for (PlcCaseInfo caseInfo : toAllotCaseList) {
                    // 剔除已经出催的
                    if (Objects.equals(caseInfo.getCollectionStatus(), "出催")) {
                        continue firstLoop;
                    }
                    // 剔除委外中的
                    if (Objects.nonNull(caseInfo.getOutsourceId())) {
                        continue firstLoop;
                    }
                    // 对案件进行分配外包公司
                    try {
                        PlcOutSourceCompany plcOutSourceCompany = plcOutSourceCompanyMapper.selectByPrimaryKey(ruleCode.getOutCompanyId());
                        if (Objects.isNull(plcOutSourceCompany)) {
                            continue firstLoop;
                        }
                        PlcOutSourceBatchRecord outSourceBatchRecord = outSourceAllotService.saveOutSourceBatchForJob(plcOutSourceCompany, ruleCode, userModel, context.getBatchNo());
                        outSourceAllotService.outSourceAllot(outSourceBatchRecord, caseInfo, userModel);
                        // 记录分配结果日志表
                        this.saveCaseOutAllotResult(caseInfo, ruleCode.getOutCompanyId(), caseInfo.getTotalOverdueAmount(), "SUCCESS", "成功", context.getBatchNo());
                        context.getSuccessNum().incrementAndGet();
                        log.info("客户caseNumber={},委外委托成功", caseInfo.getCaseNumber());
                    } catch (Exception e) {
                        // 失败处理
                        this.saveCaseOutAllotResult(caseInfo, ruleCode.getOutCompanyId(), caseInfo.getTotalOverdueAmount(), "FAILED", "系统异常", context.getBatchNo());
                        context.getFailedNum().incrementAndGet();
                        log.error("委外自动分配外包公司处理失败,caseNumber={}", caseInfo.getCaseNumber(), e);
                    }
                }
            }
            // 配置算法,走新的分配逻辑
            else {
                try {
                    this.dealAllotForAlgorithm(ruleCode, algorithmList.get(0), toAllotCaseList, userModel, context);
                } catch (Exception e) {
                    log.error("ruleCode={}委外算法执行异常", ruleCode.getRuleCode(), e);
                    // 失败处理
                    for (PlcCaseInfo failedCase : toAllotCaseList) {
                        this.saveCaseOutAllotResult(failedCase, 0L, BigDecimal.ZERO, "FAILED", "系统异常", context.getBatchNo());
                        context.getFailedNum().incrementAndGet();
                    }
                }
            }
        });

    }

    @Override
    public void postExecute(AutoOutJobContext context) {
        // 更新子job状态
        PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                .andJobTypeEqualTo(CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name())
                .andTenantCodeEqualTo(context.getTenantCode())
                .andShardingItemEqualTo(context.getShardingItem() + "");
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(childExample);
        PlcBatchJobStatusChild childJob = plcBatchJobStatusChildrens.get(0);
        childJob.setStatus(CollectionJobStatusEnum.DONE.name());
        Date now = new Date();
        childJob.setDay(now);
        childJob.setCompleteCount(context.getSuccessNum().longValue());
        childJob.setUpdatedAt(now);
        plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);

        // 更新父job状态
        // 分布式lock
        String key = RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode();

        try {
            distributedLock.lock(key);
            // 查询子job状态为DONE的
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andStatusEqualTo(CollectionJobStatusEnum.DONE.name());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);

            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_AUTO_OUT_CASE_JOB.name());
            List<PlcBatchJobStatus> parentJobs = plcBatchJobStatusMapper.selectByExample(parentExample);
            PlcBatchJobStatus parentJobStatus = CollectionUtils.isEmpty(parentJobs) ? null : parentJobs.get(0);
            // 子job状态为DONE的数量是否和shardingTotal相等
            if (childList.size() == context.getShardingTotal() && Objects.nonNull(parentJobStatus)
                    && !Objects.equals(parentJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                // 查出子job成功的数量
                long totalSuccessNum = childList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
                // 更新父job
                parentJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
                parentJobStatus.setCompleteCount(totalSuccessNum);
                parentJobStatus.setUpdatedAt(new Date());
                plcBatchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return 0;
    }

    /**
     * 执行委外算法分配
     *
     * @param ruleCode        规则码
     * @param toAllotCaseList 案件
     */
    private void dealAllotForAlgorithm(PlcRuleCode ruleCode, PlcRuleCodeAlgorithm algorithm, List<PlcCaseInfo> toAllotCaseList, UserModel userModel, AutoOutJobContext context) {
        toAllotCaseList.removeIf(caseInfo -> {
            // 剔除已经出催的
            if (Objects.equals(caseInfo.getCollectionStatus(), "出催")) {
                return true;
            }
            // 剔除委外中的
            if (Objects.nonNull(caseInfo.getOutsourceId())) {
                return true;
            }
            return false;
        });
        // 查出该规则码配置的公司
        PlcOutCompanyDistributeConfigExample configExample = new PlcOutCompanyDistributeConfigExample();
        configExample.createCriteria().andRuleCodeEqualTo(ruleCode.getRuleCode());
        List<PlcOutCompanyDistributeConfig> companyList = plcOutCompanyDistributeConfigMapper.selectByExample(configExample);
        if (CollectionUtils.isEmpty(companyList)) {
            // 失败处理
            for (PlcCaseInfo failedCase : toAllotCaseList) {
                this.saveCaseOutAllotResult(failedCase, 0L, BigDecimal.ZERO, "FAILED", "委外算法未配置分配公司", context.getBatchNo());
            }
            return;
        }
        int retryTimes = 1;
        if (Objects.equals(ruleCode.getDistributionMode(), DistributionMode.BALANCE_FACTOR_AVG_OUT.name())) {
            PlcConstantConfigExample plcConstantConfigExample = new PlcConstantConfigExample();
            plcConstantConfigExample.createCriteria().andParamCodeEqualTo("balance_factor_retry_times").andParamStatusEqualTo(1);
            PlcConstantConfig plcConstantConfig = plcConstantConfigMapper.selectByExample(plcConstantConfigExample).get(0);
            retryTimes = Integer.parseInt(plcConstantConfig.getParamValue());
        }
        boolean amountGapCheck = true;
        List<OutSourceAllotOutputDTO> outputDTOList = new ArrayList<>();
        int roundTime = 0;
        loop:
        while (amountGapCheck) {
            log.info("规则码ruleCode={}开始执行委外算法，差值校验次数={}", ruleCode.getRuleCode(), retryTimes);
            AllotInputDTO allotInputDTO = new AllotInputDTO();
            allotInputDTO.setRuleCode(ruleCode.getRuleCode());
            allotInputDTO.setCaseInfoList(new ArrayList<>(toAllotCaseList));
            allotInputDTO.setAllocatedList(companyList.stream().map(PlcOutCompanyDistributeConfig::getCompanyId).collect(Collectors.toList()));
            // ***进行算法分案***
            AlgorithmAbstractHandler handler = algorithmHandlerFactory.getHandlerMap(ruleCode.getDistributionMode());
            outputDTOList = handler.dealAllot(allotInputDTO);
            outputDTOList.forEach(company ->
                    log.info("算法分配成功,ruleCode={},companyId={},分配到案件数={}", ruleCode.getRuleCode(), company.getCompanyId(), company.getAllotResult().size()));
            // 校验平均金额差值,差值达到做失败处理
            amountGapCheck = this.checkGapLimit(outputDTOList, algorithm);
            roundTime++;
            if (roundTime == retryTimes) {
                break loop;
            }
        }
        if (!amountGapCheck) {
            CountDownLatch countDownLatch = new CountDownLatch(outputDTOList.size());
            outputDTOList.forEach(outSourceAllotOutputDTO -> {
                AsyncProcessQueue.execute(() -> {
                    PlcOutSourceCompany plcOutSourceCompany = plcOutSourceCompanyMapper.selectByPrimaryKey(outSourceAllotOutputDTO.getCompanyId());
                    if (Objects.isNull(plcOutSourceCompany)) {
                        return;
                    }
                    try {
                        // v2版本生成委外批次方法
                        PlcOutSourceBatchRecord outSourceBatchRecord = outSourceAllotService.saveOutSourceBatchForJobV2(plcOutSourceCompany, ruleCode, algorithm.getHandLevel(), outSourceAllotOutputDTO, userModel);
                        // 对案件进行分配外包公司
                        outSourceAllotOutputDTO.getAllotResult().forEach(caseInfo -> {
                            BigDecimal amount = BigDecimal.ZERO;
                            if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                                amount = caseInfo.getTotalUnpaidAmount();
                            } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                                amount = caseInfo.getTotalOverdueAmount();
                            }
                            try {
                                // 分配操作
                                outSourceAllotService.outSourceAllot(outSourceBatchRecord, caseInfo, userModel);
                                // 记录分配结果日志表
                                this.saveCaseOutAllotResult(caseInfo, outSourceAllotOutputDTO.getCompanyId(), amount, "SUCCESS", "成功", context.getBatchNo());
                                // 记录成功数
                                context.getSuccessNum().incrementAndGet();
                                log.info("客户caseNumber={},委外委托成功", caseInfo.getCaseNumber());
                            } catch (Exception e) {
                                // 失败处理
                                this.saveCaseOutAllotResult(caseInfo, outSourceAllotOutputDTO.getCompanyId(), amount, "FAILED", "系统异常", context.getBatchNo());
                                log.error("委外自动分配外包公司处理失败,caseNumber={}", caseInfo.getCaseNumber(), e);
                            }
                        });
                    } catch (Exception e) {
                        log.error("ruleCode={},companyId={}生成委外批次失败", ruleCode.getRuleCode(), outSourceAllotOutputDTO.getCompanyId(), e);
                        outSourceAllotOutputDTO.getAllotResult().forEach(caseInfo -> {
                            // 失败处理
                            BigDecimal amount = BigDecimal.ZERO;
                            if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                                amount = caseInfo.getTotalUnpaidAmount();
                            } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                                amount = caseInfo.getTotalOverdueAmount();
                            }
                            this.saveCaseOutAllotResult(caseInfo, outSourceAllotOutputDTO.getCompanyId(), amount, "FAILED", "系统异常", context.getBatchNo());
                        });
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            });
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                log.error("自动委外线程回归主线程同步异常", e);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("线程中断异常", e);
            }
        } else {
            outputDTOList.forEach(dto -> dto.getAllotResult().forEach(caseInfo -> {
                // 记录由于触发金额差值限制导致分配失败的结果日志
                BigDecimal amount = BigDecimal.ZERO;
                if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                    amount = caseInfo.getTotalUnpaidAmount();
                } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                    amount = caseInfo.getTotalOverdueAmount();
                }
                this.saveCaseOutAllotResult(caseInfo, dto.getCompanyId(), amount, "FAILED", "平均金额超过差值范围", context.getBatchNo());
            }));
        }
    }

    /**
     * 校验是否达到评价金额波动限值
     *
     * @return true=达到  、 false=未达到
     */
    private boolean checkGapLimit(List<OutSourceAllotOutputDTO> dtoList, PlcRuleCodeAlgorithm algorithm) {
        // 空或0代表不限制金额波动
        if (Objects.isNull(algorithm.getGapLimit()) || Objects.equals(algorithm.getGapLimit(), (byte) 0)) {
            return false;
        }
        // 所有总欠款金额
        BigDecimal allTotalUnPaidAmount = BigDecimal.ZERO;
        // 所有总逾期金额
        BigDecimal allTotalOverDueAmount = BigDecimal.ZERO;
        // 所有案件数
        int allCaseNum = 0;
        for (OutSourceAllotOutputDTO outSourceAllotOutputDTO : dtoList) {
            List<PlcCaseInfo> allotResult = outSourceAllotOutputDTO.getAllotResult();
            // 当前公司总金额
            BigDecimal companyTotalAmount = BigDecimal.ZERO;
            for (PlcCaseInfo caseInfo : allotResult) {
                allTotalUnPaidAmount = allTotalUnPaidAmount.add(caseInfo.getTotalUnpaidAmount());
                allTotalOverDueAmount = allTotalOverDueAmount.add(caseInfo.getTotalOverdueAmount());
                allCaseNum++;
                if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                    companyTotalAmount = companyTotalAmount.add(caseInfo.getTotalUnpaidAmount());
                } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                    companyTotalAmount = companyTotalAmount.add(caseInfo.getTotalOverdueAmount());
                }
            }
            // 设置每个公司的平均金额
            if (companyTotalAmount.compareTo(BigDecimal.ZERO) == 0) {
                outSourceAllotOutputDTO.setAvgAmount(BigDecimal.ZERO);
            } else {
                outSourceAllotOutputDTO.setAvgAmount(companyTotalAmount.divide(new BigDecimal(allotResult.size()), 4, RoundingMode.HALF_UP));
            }
        }
        // 所有总平均欠款金额
        BigDecimal allAvgUnPaidAmount = allCaseNum == 0 ? BigDecimal.ZERO : allTotalUnPaidAmount.divide(new BigDecimal(allCaseNum), 4, RoundingMode.HALF_UP);
        // 所有总平均逾期金额
        BigDecimal allAvgOverDueAmount = allCaseNum == 0 ? BigDecimal.ZERO : allTotalOverDueAmount.divide(new BigDecimal(allCaseNum), 4, RoundingMode.HALF_UP);

        // 需要被比较的平均金额
        BigDecimal comparedAmount = BigDecimal.ZERO;
        if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
            comparedAmount = allAvgUnPaidAmount;
        } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
            comparedAmount = allAvgOverDueAmount;
        }
        // 校验是否某个公司达到金额波动限值
        for (OutSourceAllotOutputDTO dto : dtoList) {
            if (CollectionUtils.isEmpty(dto.getAllotResult())) {
                continue;
            }
            BigDecimal divide = dto.getAvgAmount().divide(comparedAmount, 4, RoundingMode.HALF_UP);
            BigDecimal gap = divide.subtract(BigDecimal.ONE).abs().multiply(new BigDecimal(100));
            if (gap.compareTo(new BigDecimal(algorithm.getGapLimit())) > 0) {
                log.info("ruleCode={},companyId={},配置差值={},实际差值={}", algorithm.getRuleCode(), dto.getCompanyId(), algorithm.getGapLimit(), gap);
                return true;
            }
        }
        return false;
    }

    /**
     * 记录案件委外结果日志表
     *
     * @param caseInfo  案件
     * @param companyId 公司id
     * @param amount    金额(默认逾期金额,也可能是总欠款金额)
     * @param status    SUCCESS=成功 FAILED=失败
     * @param content   信息文本(可能是失败原因)
     */
    private void saveCaseOutAllotResult(PlcCaseInfo caseInfo, Long companyId, BigDecimal amount, String status, String content, String batchNo) {
        PlcOutAllotResult outAllotResult = new PlcOutAllotResult();
        outAllotResult.setRuleCode(caseInfo.getRuleCode());
        outAllotResult.setBatchNo(batchNo);
        outAllotResult.setCaseNumber(caseInfo.getCaseNumber());
        outAllotResult.setAmount(amount);
        outAllotResult.setCompanyId(companyId);
        outAllotResult.setDistributeStatus(status);
        outAllotResult.setFailedContent(content);
        Date now = new Date();
        outAllotResult.setCreatedAt(now);
        outAllotResult.setUpdatedAt(now);
        plcOutAllotResultMapper.insertSelective(outAllotResult);
    }
}
