package cn.caijiajia.collection.service;

import cn.caijiajia.collection.ares.PlcDepartment;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.*;
import cn.caijiajia.collection.bo.CollectionChargeUpMsgBo;
import cn.caijiajia.collection.collectionengine.ReductionConf;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CollectionStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.ReductionFrontDataReq;
import cn.caijiajia.collection.common.resp.ReductionFrontDataResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.CollectionChargeUpRecord;
import cn.caijiajia.collection.dto.QueueNameRuleCodeDto;
import cn.caijiajia.collection.dto.ReductionAdjustAmountDTO;
import cn.caijiajia.collection.dto.ReductionInterestChargesDTO;
import cn.caijiajia.collection.dto.ReductionStrategyDTO;
import cn.caijiajia.collection.mapper.CollectionChargeUpRecordMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.PriceFormatUtils;
import cn.caijiajia.collectionbase.common.Constants;
import cn.caijiajia.collectionbase.enums.SubmitRefer;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 减免
 *
 * @author shijianpeng
 */
@Service
public class ReductionService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private TnqBillClientV2 tnqBillClientV2;
    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;
    @Resource
    private PlcConstantConfigMapper plcConstantConfigMapper;
    @Resource
    private PlcReductionRuleMapper plcReductionRuleMapper;
    @Resource
    private PlcReductionRuleProportionMapper plcReductionRuleProportionMapper;
    @Resource
    private PlcReductionMonthDataMapper plcReductionMonthDataMapper;
    @Resource
    private PlcHandleMapper plcHandleMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private CollectionChargeUpRecordMapper collectionChargeUpRecordMapper;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    /**
     * 减免推荐系数
     */
    public static final String REDUCTION_RECOMMENDATION_FACTOR = "ReductionRecommendationFactor";
    /**
     * 符合要求的息费
     */
    public static final Set<String> BNP_TYPES = new HashSet<>(Arrays.asList(BnpTypeEnum.PENALTY.getBnpType(),
            BnpTypeEnum.GUARANTEE_FEE.getBnpType(),
            BnpTypeEnum.INTEREST.getBnpType(),
            BnpTypeEnum.LATE_FEE.getBnpType(),
            BnpTypeEnum.ADV_SETTLE_FEE.getBnpType(),
            BnpTypeEnum.COMPOUND.getBnpType(),
            BnpTypeEnum.AMC_FEE.getBnpType()));

    /**
     * 获取减免前置数据
     *
     * @param reductionFrontDataReq 入参
     * @return ReductionFrontDataResp
     */
    public ReductionFrontDataResp getFrontData(ReductionFrontDataReq reductionFrontDataReq) {
        Long handlerId = reductionFrontDataReq.getHandlerId();
        ReductionFrontDataResp resp = new ReductionFrontDataResp();
        if (handlerId != null) {
            resp.setUser(this.getUserData(handlerId));
        }
        String uid = reductionFrontDataReq.getUid();
        if (StringUtils.isNotBlank(uid)) {
            // 经办类型
            String submitRefer = handlerId == null ? SubmitRefer.NOT_COLLECTION.getDesc() : SubmitRefer.COLLECTION.getDesc();
            // 获取客户维度的数据
            resp.setCustomer(this.getCustomerData(uid, submitRefer));
        }
        return resp;
    }

    /**
     * 保存挂账记录
     *
     * @param collectionChargeUpMsgBoList 挂账记录
     */
    public void saveChargeUpRecord(List<CollectionChargeUpMsgBo> collectionChargeUpMsgBoList) {
        // 过滤掉非账损 或异常 的挂账记录
        collectionChargeUpMsgBoList.removeIf(item ->
                StringUtils.isBlank(item.getBankSerial())
                        || !CollectionConstants.SHUHE_COMPENSATION.equals(item.getChannel())
                        || StringUtils.isBlank(item.getRepayUid())
                        || null == item.getTransAmount());
        // 分批处理
        Lists.partition(collectionChargeUpMsgBoList, CollectionConstants.MYSQL_INSERT_BATCH_LIMIT)
                .forEach(page -> {
                    // 组装数据
                    List<CollectionChargeUpRecord> collectionChargeUpRecordList = this.assembleCollectionChargeUpRecord(page);
                    if (CollectionUtils.isEmpty(collectionChargeUpRecordList)) {
                        return;
                    }
                    // 获取流水号
                    List<String> bankSerialList = collectionChargeUpRecordList.stream()
                            .map(CollectionChargeUpRecord::getBankSerial).collect(Collectors.toList());
                    // 加锁
                    String lockKey = DistributedLockConstant.COLLECTION_CHARGE_UP_SAVE_LOCK;
                    boolean isLock = distributedLock.tryLock(lockKey);
                    if (isLock) {
                        try {
                            // 查询已存在的
                            Set<String> dbBankSerialList = collectionChargeUpRecordMapper.selectBankSerialByBankSerial(bankSerialList);
                            // 移除已存在的
                            if (CollectionUtils.isNotEmpty(dbBankSerialList)) {
                                logger.info("remove already exists bankSerial,dbBankSerialList:{}", dbBankSerialList);
                                collectionChargeUpRecordList.removeIf(item -> dbBankSerialList.contains(item.getBankSerial()));
                            }
                            // 是否还有数据
                            if (CollectionUtils.isEmpty(collectionChargeUpRecordList)) {
                                logger.info("all list already exists");
                                return;
                            }
                            // 批量插入
                            collectionChargeUpRecordMapper.batchInsertSelective(collectionChargeUpRecordList);
                        } finally {
                            distributedLock.unlock(lockKey);
                        }
                    } else {
                        logger.info("get lock failed,lockKey:{}", lockKey);
                    }
                });
    }

    /**
     * 批量组装数据
     *
     * @param collectionChargeUpMsgBoList 挂账记录
     * @return List<CollectionChargeUpRecord>
     */
    private List<CollectionChargeUpRecord> assembleCollectionChargeUpRecord(List<CollectionChargeUpMsgBo> collectionChargeUpMsgBoList) {
        // 获取所有uid
        List<String> uidList = collectionChargeUpMsgBoList.stream()
                .map(CollectionChargeUpMsgBo::getRepayUid)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(uidList)) {
            // 非法数据
            logger.info("chargeUp uid all blank");
            return Collections.emptyList();
        }
        // 查询贷后客户
        List<PlcCaseInfo> plcCaseInfoList = plcCaseInfoMapper.selectCaseNumberByUid(uidList);
        if (CollectionUtils.isEmpty(plcCaseInfoList)) {
            // 非贷后客户
            logger.info("chargeUp all not collection case");
            return Collections.emptyList();
        }
        // uid、客户号Map
        Map<String, String> uidAndCaseNumberMap = plcCaseInfoList.stream()
                .collect(Collectors.toMap(PlcCaseInfo::getUid, PlcCaseInfo::getCaseNumber, (k1, k2) -> k2));
        List<String> caseNumberList = new ArrayList<>(uidAndCaseNumberMap.values());
        // 查询贷后分案记录
        List<PlcCaseInfoRecord> plcCaseInfoRecordList = plcCaseInfoRecordMapper.selectByCaseNumber(caseNumberList);
        if (CollectionUtils.isEmpty(plcCaseInfoRecordList)) {
            // 非已分案贷后客户
            logger.info("chargeUp all not collection allot case");
            return Collections.emptyList();
        }
        // caseNumber、分案记录Map
        Map<String, PlcCaseInfoRecord> caseNumberAndCaseInfoRecordMap = plcCaseInfoRecordList.stream()
                .collect(Collectors.toMap(PlcCaseInfoRecord::getCaseNumber, item -> item,
                        (k1, k2) -> k2));
        // 临时数据
        int size = plcCaseInfoRecordList.size();
        Set<Long> currentCollectorIdSet = new HashSet<>(size);
        Set<Long> currentDeptIdSet = new HashSet<>(size);
        Set<String> ruleCodeSet = new HashSet<>(size);
        plcCaseInfoRecordList.forEach(plcCaseInfoRecord -> {
            currentCollectorIdSet.add(plcCaseInfoRecord.getCurrentCollectorId());
            currentDeptIdSet.add(plcCaseInfoRecord.getCurrentDeptId());
            ruleCodeSet.add(plcCaseInfoRecord.getRuleCode());
        });
        // 查询职场
        List<PlcUser> plcUserList = plcUserMapper.selectJobMarketByUserIds(currentCollectorIdSet);
        Map<Long, String> userIdAndJobMarketMap = plcUserList.stream()
                .filter(plcUser -> StringUtils.isNotBlank(plcUser.getJobMarket()))
                .collect(Collectors.toMap(PlcUser::getId, PlcUser::getJobMarket, (k1, k2) -> k2));
        // 查询机构负责人
        List<PlcDepartment> plcDepartmentList = plcDepartmentMapper.selectDeptOwnerUserNameByDeptId(currentDeptIdSet);
        Map<Long, String> deptIdAndDeptOwnerUserNameMap = plcDepartmentList.stream()
                .filter(plcDepartment -> StringUtils.isNotBlank(plcDepartment.getDeptOwnerUserName()))
                .collect(Collectors.toMap(PlcDepartment::getId, PlcDepartment::getDeptOwnerUserName, (k1, k2) -> k2));
        // 查询队列名称
        List<QueueNameRuleCodeDto> queueNameRuleCodeDtoList = plcConstantConfigMapper.selectQueueNameByRuleCodes(Constants.ROLE_CODE_GROUP, ruleCodeSet);
        Map<String, String> ruleCodeAndQueueNameMap = queueNameRuleCodeDtoList.stream()
                .filter(queueNameRuleCodeDto -> StringUtils.isNotBlank(queueNameRuleCodeDto.getQueueName()))
                .collect(Collectors.toMap(QueueNameRuleCodeDto::getRuleCode, QueueNameRuleCodeDto::getQueueName, (k1, k2) -> k2));
        // 组装数据
        return collectionChargeUpMsgBoList.stream().map(bo -> {
            // uid
            String uid = bo.getRepayUid();
            // 案件号
            String caseNumber = uidAndCaseNumberMap.get(uid);
            // 分案记录
            PlcCaseInfoRecord plcCaseInfoRecord = caseNumberAndCaseInfoRecordMap.get(caseNumber);
            Long userId = plcCaseInfoRecord.getCurrentCollectorId();
            Long deptId = plcCaseInfoRecord.getCurrentDeptId();
            String ruleCode = plcCaseInfoRecord.getRuleCode();
            // 数据
            CollectionChargeUpRecord collectionChargeUpRecord = new CollectionChargeUpRecord();
            collectionChargeUpRecord.setBankSerial(bo.getBankSerial());
            collectionChargeUpRecord.setChargeUpDate(bo.getChargeUpDate());
            collectionChargeUpRecord.setChannel(bo.getChannel());
            collectionChargeUpRecord.setUid(uid);
            collectionChargeUpRecord.setCaseNumber(caseNumber);
            collectionChargeUpRecord.setTransAmount(new BigDecimal(bo.getTransAmount()));
            collectionChargeUpRecord.setCollectorId(userId);
            collectionChargeUpRecord.setRuleCode(ruleCode);
            collectionChargeUpRecord.setDeptId(deptId);
            collectionChargeUpRecord.setDeptOwnerUserName(deptIdAndDeptOwnerUserNameMap.get(deptId));
            collectionChargeUpRecord.setJobMarket(userIdAndJobMarketMap.get(userId));
            collectionChargeUpRecord.setQueueName(ruleCodeAndQueueNameMap.get(ruleCode));
            return collectionChargeUpRecord;
        }).collect(Collectors.toList());
    }

    /**
     * 获取减免经办数据
     *
     * @param handlerId 经办ID
     * @return ReductionFrontDataResp.User
     */
    private ReductionFrontDataResp.User getUserData(Long handlerId) {
        PlcUser plcUser = plcUserMapper.selectByPrimaryKey(handlerId);
        if (plcUser == null) {
            throw new CjjClientException(ErrorResponseConstants.REDUCTION_HANDLER_UNKNOWN_ERROR_CODE, ErrorResponseConstants.REDUCTION_HANDLER_UNKNOWN_ERROR_MSG);
        }
        String ruleCode = plcHandleMapper.selectRuleCodeByUserId(handlerId);
        if (StringUtils.isBlank(ruleCode)) {
            logger.info("ruleCode is blank,handlerId:{}", handlerId);
            return ReductionFrontDataResp.User.defaultUser();
        }
        String currentMonthKey = DateUtils.convert2Str(new Date(), DateUtils.YM);
        PlcReductionMonthData plcReductionMonthData = plcReductionMonthDataMapper.selectLastestData(currentMonthKey, ruleCode);
        if (plcReductionMonthData == null) {
            logger.info("plcReductionMonthData is null,handlerId:{}", handlerId);
            return ReductionFrontDataResp.User.defaultUser();
        }
        BigDecimal canAdjustAmount = Optional.ofNullable(plcReductionMonthData.getCanAdjustAmount()).orElse(BigDecimal.ZERO);
        return ReductionFrontDataResp.User.builder()
                .ruleCode(ruleCode)
                .canAdjustNum(plcReductionMonthData.getCanAdjustNum())
                .canAdjustAmount(PriceFormatUtils.getIntegerFormatValue(canAdjustAmount, false))
                .build();
    }

    /**
     * 获取减免用户前置数据
     *
     * @param uid         uid
     * @param submitRefer 经办类型
     * @return ReductionFrontDataResp.Customer
     */
    private ReductionFrontDataResp.Customer getCustomerData(String uid, String submitRefer) {
        PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (plcCaseInfo == null) {
            return ReductionFrontDataResp.Customer.defaultCustomer();
        }
        // 非入催
        if (!CollectionStatusEnum.IN.getDesc().equals(plcCaseInfo.getCollectionStatus())) {
            logger.info("collectionStatus is not in,uid:{}", uid);
            return ReductionFrontDataResp.Customer.defaultCustomer();
        }
        // 非减免支持租户
        if (!configs.getReductionSupportTenantCodes().contains(plcCaseInfo.getTenantCode())) {
            logger.info("tenantCode not support,uid:{}", uid);
            return ReductionFrontDataResp.Customer.defaultCustomer();
        }
        // 获取策略输出的值
        String caseNumber = plcCaseInfo.getCaseNumber();
        ReductionStrategyDTO reductionStrategyDTO = this.getReductionStrategy(uid, caseNumber, submitRefer);
        ReductionAdjustAmountDTO reductionAdjustAmountDTO = this.calculateAdjustAmount(uid, reductionStrategyDTO.getCustomerLevel(), reductionStrategyDTO.getLastSixInterestChargesAmount());
        ReductionFrontDataResp.Customer customer = new ReductionFrontDataResp.Customer();
        customer.setRecommendationFactor(this.getRecommendationFactor());
        customer.setCanCurrentPlanAdjust(reductionStrategyDTO.getCanCurrentPlanAdjust());
        customer.setCanAllPlanAdjust(reductionStrategyDTO.getCanAllPlanAdjust());
        customer.setOverduePlanMaxAmount(reductionAdjustAmountDTO.getOverduePlanMaxAmount());
        customer.setCurrentPlanMaxAmount(reductionAdjustAmountDTO.getCurrentPlanMaxAmount());
        customer.setAllPlanMaxAmount(reductionAdjustAmountDTO.getAllPlanMaxAmount());
        return customer;
    }

    /**
     * 获取减免策略数据
     *
     * @param uid         uid
     * @param caseNumber  客户号
     * @param submitRefer 经办类型
     * @return ReductionStrategyDTO
     */
    private ReductionStrategyDTO getReductionStrategy(String uid, String caseNumber, String submitRefer) {
        ReductionStrategyDTO reductionStrategyDTO = new ReductionStrategyDTO();
        try {
            // 执行策略
            Map<String, Object> respMap = this.executeReductionStrategy(uid, caseNumber, submitRefer);
            logger.info("reduction bizFlow resp,uid:{},reductionStrategyResp:{}", uid, respMap);
            if (respMap != null) {
                // 客户等级
                String customerLevel = respMap.get("customerLevel") == null ? null : respMap.get("customerLevel").toString();
                if (StringUtils.isNotBlank(customerLevel) && !CollectionConstants.DEFAULT_ERROR.equals(customerLevel)) {
                    reductionStrategyDTO.setCustomerLevel(customerLevel);
                }
                // 本次是否可进行逾期计划调整或逾期及最近一期M0调整
                String canCurrentPlanAdjust = respMap.get("canCurrentPlanAdjust") == null ? null : respMap.get("canCurrentPlanAdjust").toString();
                if (StringUtils.isNotBlank(canCurrentPlanAdjust) && !CollectionConstants.DEFAULT_ERROR.equals(canCurrentPlanAdjust)) {
                    reductionStrategyDTO.setCanCurrentPlanAdjust(Boolean.valueOf(canCurrentPlanAdjust));
                }
                // 本次是否可进行全部计划调整
                String canAllPlanAdjust = respMap.get("canAllPlanAdjust") == null ? null : respMap.get("canAllPlanAdjust").toString();
                if (StringUtils.isNotBlank(canAllPlanAdjust) && !CollectionConstants.DEFAULT_ERROR.equals(canAllPlanAdjust)) {
                    reductionStrategyDTO.setCanAllPlanAdjust(Boolean.valueOf(canAllPlanAdjust));
                }
                // 近6月历史贡献总息费(单位：分)
                String lastSixInterestChargesAmount = respMap.get("lastSixInterestChargesAmount") == null ? null : respMap.get("lastSixInterestChargesAmount").toString();
                if (StringUtils.isNotBlank(lastSixInterestChargesAmount) && !CollectionConstants.DEFAULT_ERROR.equals(lastSixInterestChargesAmount)) {
                    reductionStrategyDTO.setLastSixInterestChargesAmount(new BigDecimal(lastSixInterestChargesAmount)
                            .multiply(new BigDecimal("100"))
                            .setScale(0, RoundingMode.HALF_UP)
                            .intValue());
                }
            }
        } catch (Exception e) {
            logger.error("uid:{}", uid, e);
        }
        // set default value
        if (StringUtils.isBlank(reductionStrategyDTO.getCustomerLevel())) {
            logger.info("set CustomerLevel,uid:{}", uid);
            reductionStrategyDTO.setCustomerLevel(configs.getReductionStrategyDTO().getCustomerLevel());
        }
        if (reductionStrategyDTO.getCanCurrentPlanAdjust() == null) {
            logger.info("set CanCurrentPlanAdjust,uid:{}", uid);
            reductionStrategyDTO.setCanCurrentPlanAdjust(configs.getReductionStrategyDTO().getCanCurrentPlanAdjust());
        }
        if (reductionStrategyDTO.getCanAllPlanAdjust() == null) {
            logger.info("set CanAllPlanAdjust,uid:{}", uid);
            reductionStrategyDTO.setCanAllPlanAdjust(configs.getReductionStrategyDTO().getCanAllPlanAdjust());
        }
        if (reductionStrategyDTO.getLastSixInterestChargesAmount() == null) {
            logger.info("set LastSixInterestChargesAmount,uid:{}", uid);
            reductionStrategyDTO.setLastSixInterestChargesAmount(configs.getReductionStrategyDTO().getLastSixInterestChargesAmount());
        }
        return reductionStrategyDTO;
    }

    /**
     * 执行策略
     *
     * @param uid         客户Uid
     * @param caseNumber  客户号
     * @param submitRefer 经办类型
     * @return Map<String, Object>
     */
    private Map<String, Object> executeReductionStrategy(String uid, String caseNumber, String submitRefer) {
        // 入参
        Map<String, Object> facts = new HashMap<>(2);
        // uid
        facts.put("uid", uid);
        // 客户号
        facts.put("caseNumber", caseNumber);
        // 经办类型
        if (StringUtils.isNotBlank(submitRefer)) {
            facts.put("submit_refer", submitRefer);
        }
        // 组装请求
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        // 流水号
        runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
        // 租户
        runBizFlowReq.setTenant(Tenant.SHUHE.getCode());
        // uid
        runBizFlowReq.setUid(uid);
        ReductionConf reductionConf = configs.getReductionConf();
        // bizKey
        runBizFlowReq.setBizKey(reductionConf.getAmtBizFlowKeyV1());
        // 请求入参
        runBizFlowReq.setFacts(facts);
        // 执行策略
        RunBizFlowResp resp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
        if (resp == null) {
            // 响应空
            return null;
        }
        return resp.getFacts();
    }

    /**
     * 计算减免调整金额
     *
     * @param uid                          uid
     * @param customerLevel                customerLevel
     * @param lastSixInterestChargesAmount lastSixInterestChargesAmount
     * @return ReductionAdjustAmountDTO
     */
    private ReductionAdjustAmountDTO calculateAdjustAmount(String uid, String customerLevel,
                                                           Integer lastSixInterestChargesAmount) {
        int overduePlanMaxAmount = 0;
        int currentPlanMaxAmount = 0;
        int allPlanMaxAmount = 0;
        ReductionAdjustAmountDTO reductionMaxAdjustAmountDTO = ReductionAdjustAmountDTO.builder()
                .overduePlanMaxAmount(overduePlanMaxAmount)
                .currentPlanMaxAmount(currentPlanMaxAmount)
                .allPlanMaxAmount(allPlanMaxAmount)
                .build();
        List<PlcReductionRuleProportion> plcReductionRuleProportionList = this.getPlcReductionRule(customerLevel);
        if (CollectionUtils.isEmpty(plcReductionRuleProportionList)) {
            logger.info("reductionRuleProportionList is empty, customerLevel:{}", customerLevel);
            return reductionMaxAdjustAmountDTO;
        }
        AtomicReference<BigDecimal> overdueReductionProportion = new AtomicReference<>();
        AtomicReference<BigDecimal> currentReductionProportion = new AtomicReference<>();
        AtomicReference<BigDecimal> allReductionProportion = new AtomicReference<>();
        AtomicReference<BigDecimal> overdueLastSixReductionProportion = new AtomicReference<>();
        AtomicReference<BigDecimal> currentLastSixReductionProportion = new AtomicReference<>();
        AtomicReference<BigDecimal> allLastSixReductionProportion = new AtomicReference<>();
        plcReductionRuleProportionList.forEach(reductionRuleProportion -> {
            Integer planType = reductionRuleProportion.getPlanType();
            Integer interestExpenseType = reductionRuleProportion.getInterestExpenseType();
            if (ReductionRulePlanType.OVERDUE.getCode().equals(planType)) {
                if (ReductionInterestExpenseType.OVERDUE_INTEREST_EXPENSE.getCode().equals(interestExpenseType)) {
                    overdueReductionProportion.set(reductionRuleProportion.getReductionProportion());
                }
                if (ReductionInterestExpenseType.LAST_SIX_INTEREST_EXPENSE.getCode().equals(interestExpenseType)) {
                    overdueLastSixReductionProportion.set(reductionRuleProportion.getReductionProportion());
                }
            }
            if (ReductionRulePlanType.CURRENT.getCode().equals(planType)) {
                if (ReductionInterestExpenseType.CURRENT_INTEREST_EXPENSE.getCode().equals(interestExpenseType)) {
                    currentReductionProportion.set(reductionRuleProportion.getReductionProportion());
                }
                if (ReductionInterestExpenseType.LAST_SIX_INTEREST_EXPENSE.getCode().equals(interestExpenseType)) {
                    currentLastSixReductionProportion.set(reductionRuleProportion.getReductionProportion());
                }
            }
            if (ReductionRulePlanType.ALL.getCode().equals(planType)) {
                if (ReductionInterestExpenseType.NO_CHARGE_OFF_INTEREST_EXPENSE.getCode().equals(interestExpenseType)) {
                    allReductionProportion.set(reductionRuleProportion.getReductionProportion());
                }
                if (ReductionInterestExpenseType.LAST_SIX_INTEREST_EXPENSE.getCode().equals(interestExpenseType)) {
                    allLastSixReductionProportion.set(reductionRuleProportion.getReductionProportion());
                }
            }
        });
        ReductionInterestChargesDTO reductionInterestChargesDTO = this.calculateInterestChargesAmount(uid);
        logger.info("overdue:{},overdueLastSix:{},current:{},currentLastSix:{},all:{},allLastSix:{}," +
                        "interestChargesDTO:{},lastSixInterestChargesAmount:{}",
                overdueReductionProportion, overdueLastSixReductionProportion,
                currentReductionProportion, currentLastSixReductionProportion,
                allReductionProportion, allLastSixReductionProportion,
                reductionInterestChargesDTO,
                lastSixInterestChargesAmount);
        Integer overdueInterestChargesAmount = reductionInterestChargesDTO.getOverdueInterestChargesAmount();
        Integer currentInterestChargesAmount = reductionInterestChargesDTO.getCurrentInterestChargesAmount();
        Integer allInterestChargesAmount = reductionInterestChargesDTO.getAllInterestChargesAmount();
        overduePlanMaxAmount = (overdueReductionProportion.get().movePointLeft(2).multiply(new BigDecimal(overdueInterestChargesAmount)))
                .min(overdueLastSixReductionProportion.get().movePointLeft(2).multiply(new BigDecimal(lastSixInterestChargesAmount)))
                .setScale(0, RoundingMode.DOWN)
                .intValue();
        currentPlanMaxAmount = (currentReductionProportion.get().movePointLeft(2).multiply(new BigDecimal(currentInterestChargesAmount)))
                .min(currentLastSixReductionProportion.get().movePointLeft(2).multiply(new BigDecimal(lastSixInterestChargesAmount)))
                .setScale(0, RoundingMode.DOWN)
                .intValue();
        allPlanMaxAmount = (allReductionProportion.get().movePointLeft(2).multiply(new BigDecimal(allInterestChargesAmount)))
                .min(allLastSixReductionProportion.get().movePointLeft(2).multiply(new BigDecimal(lastSixInterestChargesAmount)))
                .setScale(0, RoundingMode.DOWN)
                .intValue();
        reductionMaxAdjustAmountDTO.setOverduePlanMaxAmount(overduePlanMaxAmount);
        reductionMaxAdjustAmountDTO.setCurrentPlanMaxAmount(currentPlanMaxAmount);
        reductionMaxAdjustAmountDTO.setAllPlanMaxAmount(allPlanMaxAmount);
        return reductionMaxAdjustAmountDTO;
    }

    /**
     * 获取减免规则
     *
     * @param customerLevel 客户评级
     * @return List<PlcReductionRuleProportion>
     */
    private List<PlcReductionRuleProportion> getPlcReductionRule(String customerLevel) {
        PlcReductionRuleExample plcReductionRuleExample = new PlcReductionRuleExample();
        plcReductionRuleExample.createCriteria().andStatusEqualTo(ReductionRuleStatus.ENABLED.getCode());
        List<PlcReductionRule> plcReductionRuleList = plcReductionRuleMapper.selectByExample(plcReductionRuleExample);
        if (CollectionUtils.isEmpty(plcReductionRuleList)) {
            logger.info("plcReductionRuleList is empty, customerLevel:{}", customerLevel);
            return null;
        }
        PlcReductionRule plcReductionRule = plcReductionRuleList.get(0);
        String reductionRuleCode = plcReductionRule.getCode();
        PlcReductionRuleProportionExample plcReductionRuleProportionExample = new PlcReductionRuleProportionExample();
        plcReductionRuleProportionExample.createCriteria().andReductionRuleCodeEqualTo(reductionRuleCode).andCustomerLevelEqualTo(customerLevel);
        return plcReductionRuleProportionMapper.selectByExample(plcReductionRuleProportionExample);
    }

    /**
     * 计算金额
     *
     * @param uid uid
     * @return ReductionInterestChargesDTO
     */
    private ReductionInterestChargesDTO calculateInterestChargesAmount(String uid) {
        ReductionInterestChargesDTO reductionInterestChargesDTO = new ReductionInterestChargesDTO();
        AtomicInteger overdueInterestChargesAmount = new AtomicInteger(0);
        AtomicInteger currentInterestChargesAmount = new AtomicInteger(0);
        AtomicInteger allInterestChargesAmount = new AtomicInteger(0);
        reductionInterestChargesDTO.setOverdueInterestChargesAmount(overdueInterestChargesAmount.get());
        reductionInterestChargesDTO.setCurrentInterestChargesAmount(currentInterestChargesAmount.get());
        reductionInterestChargesDTO.setAllInterestChargesAmount(allInterestChargesAmount.get());
        final String exceed = "EXCEED";
        final String lending = "LENDING";
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setLendStatus(Arrays.asList(exceed, lending));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        if (tnqBillRespFeignV2 == null) {
            return reductionInterestChargesDTO;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            return reductionInterestChargesDTO;
        }
        loanList.forEach(loan -> {
            List<LoanTermNewItemFeignV2> termList = loan.getTermList();
            if (CollectionUtils.isNotEmpty(termList)) {
                AtomicBoolean isAddFirstUnpaid = new AtomicBoolean(false);
                AtomicBoolean isFirstUnpaid = new AtomicBoolean(false);
                termList.sort(Comparator.comparing(item -> Integer.valueOf(item.getTermNo())));
                termList.forEach(term -> {
                    if (TermStatus.O.equals(term.getTermStatus()) || TermStatus.U.equals(term.getTermStatus())) {
                        term.getBnpList().forEach(bnp -> {
                            if (BNP_TYPES.contains(bnp.getBnpType())) {
                                Integer unpaidAmt = bnp.getUnpaidAmt();
                                if (exceed.equals(loan.getLendStatus()) && TermStatus.O.equals(term.getTermStatus())) {
                                    overdueInterestChargesAmount.addAndGet(unpaidAmt);
                                    currentInterestChargesAmount.addAndGet(unpaidAmt);
                                }
                                allInterestChargesAmount.addAndGet(unpaidAmt);
                            }
                        });
                        if (!isFirstUnpaid.get()) {
                            isFirstUnpaid.set(TermStatus.U.equals(term.getTermStatus()));
                        }
                        if (isFirstUnpaid.get() && !isAddFirstUnpaid.get()) {
                            term.getBnpList().forEach(bnp -> {
                                if (BNP_TYPES.contains(bnp.getBnpType())) {
                                    Integer unpaidAmt = bnp.getUnpaidAmt();
                                    currentInterestChargesAmount.addAndGet(unpaidAmt);
                                }
                            });
                            isAddFirstUnpaid.set(true);
                        }
                    }
                });
            }
        });
        reductionInterestChargesDTO.setOverdueInterestChargesAmount(overdueInterestChargesAmount.get());
        reductionInterestChargesDTO.setCurrentInterestChargesAmount(currentInterestChargesAmount.get());
        reductionInterestChargesDTO.setAllInterestChargesAmount(allInterestChargesAmount.get());
        return reductionInterestChargesDTO;
    }

    /**
     * 获取减免推荐系数
     *
     * @return String
     */
    private String getRecommendationFactor() {
        PlcConstantConfigExample plcConstantConfigExample = new PlcConstantConfigExample();
        plcConstantConfigExample.createCriteria()
                .andParamCodeEqualTo(REDUCTION_RECOMMENDATION_FACTOR)
                .andParamStatusEqualTo(1);
        List<PlcConstantConfig> plcConstantConfigList = plcConstantConfigMapper.selectByExample(plcConstantConfigExample);
        if (CollectionUtils.isEmpty(plcConstantConfigList)) {
            logger.info("plcConstantConfigList is empty");
            return null;
        }
        return plcConstantConfigList.get(0).getParamValue();
    }

    /**
     * 息费类型
     *
     * @author shijianpeng
     */
    private enum ReductionInterestExpenseType {
        /**
         * 逾期息费
         */
        OVERDUE_INTEREST_EXPENSE(1, "逾期息费"),
        /**
         * 当期息费
         */
        CURRENT_INTEREST_EXPENSE(2, "当期息费"),
        /**
         * 未出账息费
         */
        NO_CHARGE_OFF_INTEREST_EXPENSE(3, "未出账息费"),
        /**
         * 近六个月历史贡献
         */
        LAST_SIX_INTEREST_EXPENSE(4, "近六个月历史贡献"),
        ;

        private final Integer code;
        private final String desc;

        ReductionInterestExpenseType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 减免计划
     *
     * @author shijianpeng
     */
    private enum ReductionRulePlanType {
        /**
         * 逾期计划
         */
        OVERDUE(1, "逾期计划"),
        /**
         * 逾期及最近一期M0
         */
        CURRENT(2, "逾期及最近一期M0"),
        /***
         * 全部计划
         */
        ALL(3, "全部计划"),
        ;

        private final Integer code;
        private final String desc;

        ReductionRulePlanType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 减免规则状态
     *
     * @author shijianpeng
     */
    private enum ReductionRuleStatus {
        /**
         * 停用
         */
        DISABLED(0, "停用"),
        /**
         * 启用
         */
        ENABLED(1, "启用");

        private final Integer code;
        private final String desc;

        ReductionRuleStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

}
