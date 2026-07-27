package cn.fintecher.fplms.service.job.schedulejob;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.OutSourceWay;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.entity.middletable.MtBatchJobStatus;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.ImportRecourceJob;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.jdbc.OutAllotResultExtRepository;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.service.OutSourceAllotService;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 委外案件自动分配外包公司job处理器
 */
@Service
public class AutoOutCaseHandler extends ImportRecourceJob {

    private final static Logger log = LoggerFactory.getLogger(AutoOutCaseHandler.class);


    private String batchNo = "";

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    @Autowired
    private BatchJobStatusChildRepository batchJobStatusChildRepository;

    @Autowired
    private CaseResultInfoRepository caseResultInfoRepository;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private RuleCodeService ruleCodeService;

    @Autowired
    private OutSourceAllotService outSourceAllotService;

    @Autowired
    private OutSourceCompanyRepository outSourceCompanyRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private AlgorithmHandlerFactory algorithmHandlerFactory;

    @Autowired
    private OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;

    @Autowired
    private OutAllotResultRepository outAllotResultRepository;

    @Autowired
    private DayJobLogRepository dayJobLogRepository;

    @Autowired
    private OutAllotResultExtRepository outAllotResultExtRepository;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;


    @Override
    public String getBatchNo() {
        return batchNo;
    }

    @Override
    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    @Override
    public void incrementRedis(String batchNo, List<Long> ids) {
        redisTemplate.opsForValue().increment(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + batchNo, ids.size());
    }

    /*
           @version1:查出需要进行自动委外的规则码
           @version2:由于目前(>2022年9月)一个规则码下的案件会分配给多个公司,且分配给公司的方式需要进行一定的算法逻辑下进行,
           故需要把整个规则码下的案件一次性取出来做算法进行分案,并进行改造。
           原先是根据案件id分片处理,现在只能根据规则码id进行分片处理。
         */
    @Override
    public List<Long> getIndexs(String batchNo, int shardingTotal, int shardingItem) {
        List<Long> ids;
        long totalNum;
        // 查出需要进行自动委外的规则码
        List<RuleCode> ruleCodeList = ruleCodeRepository.findByOutSourceWayAndTenantCode(OutSourceWay.AUTOMATIC.name(), Tenant.SHUHE.getCode());
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            ids = new ArrayList<>();
            totalNum = 0L;
        } else {
            List<String> ruleCodes = ruleCodeList.stream().filter(code -> Objects.equals(code.getStatus(), CommonState.ENABLED))
                    .map(RuleCode::getRuleCode).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(ruleCodes)) {
                List<Long> totalIds = caseResultInfoRepository.findIdsByBatchNoAndRuleCode(batchNo, ruleCodes);
                totalNum = totalIds.size();
                if (shardingTotal == 0 || shardingTotal == 1) {
                    ids = totalIds;
                } else {
                    // 分片查询规则码
                    List<String> shardingRuleCodeList = ruleCodeRepository.findAutomaticBySharding(shardingTotal, shardingItem,Tenant.SHUHE.getCode());
                    if (CollectionUtils.isEmpty(shardingRuleCodeList)) {
                        ids = new ArrayList<>();
                    } else {
                        ids = caseResultInfoRepository.findIdsByBatchNoAndRuleCode(batchNo, shardingRuleCodeList);
                    }
                }
            } else {
                ids = new ArrayList<>();
                totalNum = 0L;
            }
        }
        if (CollectionUtils.isEmpty(ids)) {
            Long updateRuleCodeCount = redisTemplate.opsForValue().increment(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + batchNo, 0);
            batchJobStatusChildRepository.updateDoneAndCount(0L, batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB, String.valueOf(shardingItem));
            Long finishNum = batchJobStatusChildRepository.findDoneStatusByType(batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB, DayBatchImportConstant.DONE);
            if (Objects.equals(totalNum, updateRuleCodeCount) || shardingTotal == finishNum) {
                redisTemplate.delete(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + batchNo);
                batchJobStatusRepository.updateDoneAndCount(updateRuleCodeCount, batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB);
            }
        }
        return ids;
    }

    public boolean judgejobSwitch(String batchNo, int shardingItem) {
        this.setBatchNo(batchNo);
        String jobStatus = batchJobStatusRepository.findStatus(batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB);
        // 判断父job是否完成
        if (DayBatchImportConstant.DONE.equals(jobStatus)) {
            logger.info("委外案件自动分配外包公司JOB已完成");
            return false;
        }
        BatchJobStatusChild batchJobStatusChild = this.getChildJobStatus(0L, DayBatchImportConstant.RUN_ING, batchNo,
                DayBatchImportConstant.AUTO_OUT_CASE_JOB, shardingItem);
        batchJobStatusChildRepository.saveAndFlush(batchJobStatusChild);
        String status = batchJobStatusRepository.findStatusByCaseAllot(batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB);
        if (!DayBatchImportConstant.RUN_ING.equals(status)) {
            try {
                BatchJobStatus batchJobStatus = new BatchJobStatus();
                batchJobStatus.setStatus(DayBatchImportConstant.RUN_ING);
                batchJobStatus.setBatchNo(batchNo);
                batchJobStatus.setJobType(DayBatchImportConstant.AUTO_OUT_CASE_JOB);
                batchJobStatus.setCompleteCount(0L);
                Date now = new Date();
                batchJobStatus.setDay(now);
                batchJobStatus.setCreatedAt(now);
                batchJobStatus.setUpdatedAt(now);
                batchJobStatus.setTenantCode(Tenant.SHUHE.getCode());
                batchJobStatusRepository.saveAndFlush(batchJobStatus);
            } catch (Exception e) {
                logger.error("委外案件自动分配外包公司JOB记录插入失败:{}", e.getMessage());
            }
        }
        logger.info("委外案件自动分配外包公司JOB当前节点：{}", shardingItem);
        return true;
    }

    @Override
    public boolean judgejobSwitch(List<MtBatchJobStatus> mtBatchJobStatus, int shardingItem) {
        return false;
    }

    @Override
    public void runImportResource(int shardingTotal, int shardingItem) {
        String batchNo = getBatchNo();
        List<Long> list = getIndexs(batchNo, shardingTotal, shardingItem);
        if (CollectionUtils.isEmpty(list)) {
            logger.info("当前批次未查到数据");
            return;
        }
        List<List<Long>> lists = Collections.singletonList(list);
        if (CollectionUtils.isEmpty(lists)) {
            logger.error("拆分id后为空");
            return;
        }
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(subList -> {
            AsyncProcessQueue.execute(() -> {
                try {
                    logger.info("当前线程:{}", Thread.currentThread().getName());
                    importResourceByIds(subList);
                } catch (Exception e) {
                    logger.error("导入数据源异常具体id为：{}", subList, e);
                } finally {
                    countDownLatch.countDown();
                    incrementRedis(batchNo, subList);
                }
            });
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            logger.error("e=", e);
        }
        insertJobLog(shardingItem, list.size(), shardingTotal);
    }

    @Override
    public void importResourceByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        UserModel userModel = new UserModel();
        userModel.setUserId(0L);
        userModel.setUserName("system");
        userModel.setRealName("system");
        userModel.setIsSystem(Boolean.TRUE);

        // 查出待分配对象
        List<String> caseNumberList = caseResultInfoRepository.findAllById(ids).stream().map(CaseResultInfo::getCustomerNo).collect(Collectors.toList());
        List<CaseInfo> caseInfoList = caseInfoRepository.findAllByCaseNumbers(caseNumberList);
        // 根据规则码分组
        Map<String, List<CaseInfo>> caseInfoMap = caseInfoList.stream().collect(Collectors.groupingBy(CaseInfo::getRuleCode));
        caseInfoMap.forEach((ruleCodeString, toAllotCaseList) -> {
            log.info("委外规则码={}开始执行自动委外，案件数={}",ruleCodeString,toAllotCaseList.size());
            // 如果规则码未配置算法,则按照规则码表中的outCompanyId,全部分配给该公司
            RuleCode ruleCode = ruleCodeRepository.findFirstByRuleCode(ruleCodeString);
            if (Objects.isNull(ruleCode)) {
                return;
            }
            RuleCodeAlgorithm algorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
            // 未配置算法,走老逻辑,挨个分配
            if (Objects.isNull(algorithm)) {
                // BUG-21336：收集每个案件的 customerTemp，循环结束后批量提交异步同步任务（事务外）
                List<OutSourceCustomerTemp> tempsForAsync = new ArrayList<>();
                firstLoop:
                for (CaseInfo caseInfo : toAllotCaseList) {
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
                        Optional<OutSourceCompany> companyOptional = outSourceCompanyRepository.findById(ruleCode.getOutCompanyId());
                        if (!companyOptional.isPresent()) {
                            continue firstLoop;
                        }
                        OutSourceBatchRecord outSourceBatchRecord = outSourceAllotService.saveOutSourceBatchForJob(companyOptional.get(), ruleCode, userModel, this.batchNo);
                        OutSourceCustomerTemp temp = outSourceAllotService.outSourceAllot(outSourceBatchRecord, caseInfo, userModel);
                        if (Objects.nonNull(temp)) {
                            tempsForAsync.add(temp);
                        }
                        // 记录分配结果日志表
                        this.saveCaseOutAllotResult(caseInfo, ruleCode.getOutCompanyId(), caseInfo.getTotalOverdueAmount(), "SUCCESS", "成功");
                        log.info("客户caseNumber={},委外委托成功", caseInfo.getCaseNumber());
                    } catch (Exception e) {
                        // 失败处理
                        this.saveCaseOutAllotResult(caseInfo, ruleCode.getOutCompanyId(), caseInfo.getTotalOverdueAmount(), "FAILED", "系统异常");
                        log.error("委外自动分配外包公司处理失败,caseNumber={}", caseInfo.getCaseNumber(), e);
                    }
                }
                // BUG-21336：事务外批量提交异步同步任务，池满时 CallerRunsPolicy 兜底
                outSourceAllotService.submitAsyncBatch(tempsForAsync, userModel);
            }
            // 配置算法,走新的分配逻辑
            else {
                log.info("ruleCode={}配置了算法，开始执行算法",ruleCode.getRuleCode());
                try {
                    this.dealAllotForAlgorithm(ruleCode, algorithm, toAllotCaseList, userModel);
                } catch (Exception e) {
                    log.error("ruleCode={}委外算法执行异常", ruleCode.getRuleCode(), e);
                    // 失败处理
                    for (CaseInfo failedCase : toAllotCaseList) {
                        this.saveCaseOutAllotResult(failedCase, 0L, BigDecimal.ZERO, "FAILED", "系统异常");
                    }
                }
            }
        });
    }

    @Override
    public void insertJobLog(int shardingItem, long ids, int shardingTotal) {
        long totalNum;
        // 查出需要进行自动委外的规则码
        List<RuleCode> ruleCodeList = ruleCodeRepository.findByOutSourceWayAndTenantCode(OutSourceWay.AUTOMATIC.name(),Tenant.SHUHE.getCode());
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            totalNum = 0L;
        } else {
            List<String> ruleCodes = ruleCodeList.stream().filter(code -> Objects.equals(code.getStatus(), CommonState.ENABLED))
                    .map(RuleCode::getRuleCode).collect(Collectors.toList());
            List<Long> totalIds = caseResultInfoRepository.findIdsByBatchNoAndRuleCode(batchNo, ruleCodes);
            totalNum = totalIds.size();
        }
        Long finishTotalNum = redisTemplate.opsForValue().increment(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + batchNo, 0);
        redisTemplate.expire(DayBatchImportConstant.REDIS_ORDER_INFO_COUNT + batchNo, 2, TimeUnit.HOURS);
        batchJobStatusChildRepository.updateDoneAndCount(ids, batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB, String.valueOf(shardingItem));
        Long shardingFinishNum = batchJobStatusChildRepository.findDoneStatusByType(batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB, DayBatchImportConstant.DONE);
        if (Objects.equals(totalNum, finishTotalNum) || shardingTotal == shardingFinishNum) {
            batchJobStatusRepository.updateDoneAndCount(totalNum, batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB);
            redisTemplate.delete(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + batchNo);
            redisTemplate.delete(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + "errCount" + batchNo);
            redisTemplate.delete(DayBatchImportConstant.REDIS_AUTO_OUT_CASE_COUNT + "updateCount" + batchNo);
            // 记录委外分案结果统计数据
            try {
                this.saveAutoOutJobLogAfterDone();
            } catch (Exception e) {
                log.error("记录委外分案结果统计数据异常", e);
            }
        }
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
    private void saveCaseOutAllotResult(CaseInfo caseInfo, Long companyId, BigDecimal amount, String status, String content) {
        OutAllotResult outAllotResult = new OutAllotResult();
        outAllotResult.setRuleCode(caseInfo.getRuleCode());
        outAllotResult.setBatchNo(this.getBatchNo());
        outAllotResult.setCaseNumber(caseInfo.getCaseNumber());
        outAllotResult.setAmount(amount);
        outAllotResult.setCompanyId(companyId);
        outAllotResult.setDistributeStatus(status);
        outAllotResult.setFailedContent(content);
        Date now = new Date();
        outAllotResult.setCreatedAt(now);
        outAllotResult.setUpdatedAt(now);
        outAllotResultRepository.save(outAllotResult);
    }

    /**
     * 执行委外算法分配
     *
     * @param ruleCode        规则码
     * @param toAllotCaseList 案件
     */
    private void dealAllotForAlgorithm(RuleCode ruleCode, RuleCodeAlgorithm algorithm, List<CaseInfo> toAllotCaseList, UserModel userModel) {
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
        List<OutCompanyDistributeConfig> configList = outCompanyDistributeConfigRepository.findByRuleCode(ruleCode.getRuleCode());
        if (CollectionUtils.isEmpty(configList)) {
            // 失败处理
            for (CaseInfo failedCase : toAllotCaseList) {
                this.saveCaseOutAllotResult(failedCase, 0L, BigDecimal.ZERO, "FAILED", "委外算法未配置分配公司");
            }
            return;
        }
        int retryTimes = 1;
        if (Objects.equals(ruleCode.getDistributionMode(), DistributionMode.BALANCE_FACTOR_AVG_OUT)) {
            retryTimes = Integer.parseInt(constantConfigRepository.findParamValueByCode("balance_factor_retry_times"));
        }
        boolean amountGapCheck = true;
        List<OutSourceAllotOutputDTO> outputDTOList = new ArrayList<>();
        int roundTime = 0;
        loop:
        while (amountGapCheck) {
            log.info("规则码ruleCode={}开始执行委外算法，差值校验次数={}",ruleCode.getRuleCode(),retryTimes);
            AllotInputDTO allotInputDTO = new AllotInputDTO();
            allotInputDTO.setRuleCode(ruleCode.getRuleCode());
            allotInputDTO.setCaseInfoList(new ArrayList<>(toAllotCaseList));
            allotInputDTO.setAllocatedList(configList.stream().map(OutCompanyDistributeConfig::getCompanyId).collect(Collectors.toList()));
            // ***进行算法分案***
            AlgorithmAbstractHandler handler = algorithmHandlerFactory.getHandlerMap(ruleCode.getDistributionMode().name());
            outputDTOList = handler.dealAllot(allotInputDTO);
            outputDTOList.forEach(company -> {
                log.info("算法分配成功,ruleCode={},companyId={},分配到案件数={}", ruleCode.getRuleCode(), company.getCompanyId(), company.getAllotResult().size());
            });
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
                    Optional<OutSourceCompany> companyOptional = outSourceCompanyRepository.findById(outSourceAllotOutputDTO.getCompanyId());
                    if (!companyOptional.isPresent()) {
                        return;
                    }
                    try {
                        // v2版本生成委外批次方法
                        OutSourceBatchRecord outSourceBatchRecord = outSourceAllotService.saveOutSourceBatchForJobV2(companyOptional.get(), ruleCode, algorithm.getHandLevel(), outSourceAllotOutputDTO, userModel);
                        // BUG-21336：收集本公司分配的所有案件 temps，inner forEach 结束后批量提交（事务外）
                        List<OutSourceCustomerTemp> tempsForAsync = new ArrayList<>();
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
                                OutSourceCustomerTemp temp = outSourceAllotService.outSourceAllot(outSourceBatchRecord, caseInfo, userModel);
                                if (Objects.nonNull(temp)) {
                                    tempsForAsync.add(temp);
                                }
                                // 记录分配结果日志表
                                this.saveCaseOutAllotResult(caseInfo, outSourceAllotOutputDTO.getCompanyId(), amount, "SUCCESS", "成功");
                                log.info("客户caseNumber={},委外委托成功", caseInfo.getCaseNumber());
                            } catch (Exception e) {
                                // 失败处理
                                this.saveCaseOutAllotResult(caseInfo, outSourceAllotOutputDTO.getCompanyId(), amount, "FAILED", "系统异常");
                                log.error("委外自动分配外包公司处理失败,caseNumber={}", caseInfo.getCaseNumber(), e);
                            }
                        });
                        // BUG-21336：本公司全部分配完成后，事务外批量提交异步同步任务
                        outSourceAllotService.submitAsyncBatch(tempsForAsync, userModel);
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
                            this.saveCaseOutAllotResult(caseInfo, outSourceAllotOutputDTO.getCompanyId(), amount, "FAILED", "系统异常");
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
                this.saveCaseOutAllotResult(caseInfo, dto.getCompanyId(), amount, "FAILED", "平均金额超过差值范围");
            }));
        }
    }

    /**
     * 校验是否达到评价金额波动限值
     *
     * @return true=达到  、 false=未达到
     */
    private boolean checkGapLimit(List<OutSourceAllotOutputDTO> dtoList, RuleCodeAlgorithm algorithm) {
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
            List<CaseInfo> allotResult = outSourceAllotOutputDTO.getAllotResult();
            // 当前公司总金额
            BigDecimal companyTotalAmount = BigDecimal.ZERO;
            for (CaseInfo caseInfo : allotResult) {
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
     * 记录自动委外分案统计
     */
    private void saveAutoOutJobLogAfterDone() {
        // 获取job状态
        BooleanBuilder query = new BooleanBuilder();
        query.and(QBatchJobStatus.batchJobStatus.batchNo.eq(this.batchNo));
        query.and(QBatchJobStatus.batchJobStatus.jobType.eq(DayBatchImportConstant.AUTO_OUT_CASE_JOB));
        Iterable<BatchJobStatus> result = batchJobStatusRepository.findAll(query);
        List<BatchJobStatus> list = IterableUtils.toList(result);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        BatchJobStatus batchJobStatus = list.get(0);

        // 获取自动委外分配结果统计
        List<OutAllotResultCountDO> successList = outAllotResultExtRepository.queryCountByBatchAndStatus(this.getBatchNo(), "SUCCESS");
        List<OutAllotResultCountDO> failedList = outAllotResultExtRepository.queryCountByBatchAndStatus(this.getBatchNo(), "FAILED");
        Map<String, List<OutAllotResultCountDO>> successMap = successList.stream().collect(Collectors.groupingBy(OutAllotResultCountDO::getRuleCode));
        Map<String, List<OutAllotResultCountDO>> failedMap = failedList.stream().collect(Collectors.groupingBy(OutAllotResultCountDO::getRuleCode));

        Date now = new Date();
        // 写入统计数据
        successMap.forEach((k, v) -> {
            OutAllotResultCountDO successDO = v.get(0);
            DayJobLog dayJobLog = this.genDayJobLog(batchJobStatus, now, "SUCCESS", successDO);
            dayJobLogRepository.save(dayJobLog);
        });
        failedMap.forEach((k, v) -> {
            OutAllotResultCountDO failedDO = v.get(0);
            DayJobLog dayJobLog = this.genDayJobLog(batchJobStatus, now, "FAILED", failedDO);
            dayJobLogRepository.save(dayJobLog);
        });
    }

    private DayJobLog genDayJobLog(BatchJobStatus batchJobStatus, Date time, String status, OutAllotResultCountDO outAllotResultCountDO) {
        DayJobLog dayJobLog = new DayJobLog();
        dayJobLog.setBeginTime(batchJobStatus.getCreatedAt());
        dayJobLog.setEndTime(time);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((dayJobLog.getBeginTime().getTime() - time.getTime()) / 1000)));
        dayJobLog.setJobName(DayBatchImportConstant.AUTO_OUT_CASE_JOB);
        dayJobLog.setBatchNo(this.getBatchNo());
        dayJobLog.setRunJobStatus("0");
        StringBuilder jobLog = new StringBuilder("委外自动分案，运行规则码:");
        jobLog.append(outAllotResultCountDO.getRuleCode()).append(";分配");
        if (Objects.equals(status, "SUCCESS")) {
            jobLog.append("成功客户数:").append(outAllotResultCountDO.getCount());
        } else {
            jobLog.append("失败客户数:").append(outAllotResultCountDO.getCount());
        }
        dayJobLog.setRunJobLog(jobLog.toString());
        dayJobLog.setCreatedAt(time);
        dayJobLog.setUpdatedAt(time);
        return dayJobLog;
    }

}
