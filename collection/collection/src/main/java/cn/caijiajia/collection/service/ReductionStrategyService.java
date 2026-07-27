package cn.caijiajia.collection.service;

import cn.caijiajia.collection.ares.PlcDepartment;
import cn.caijiajia.collection.ares.domain.PlcUser;
import cn.caijiajia.collection.ares.mapper.*;
import cn.caijiajia.collection.bo.ReductionStrategyAmtBO;
import cn.caijiajia.collection.collectionengine.ReductionConf;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.ReductionStrategyReq;
import cn.caijiajia.collection.common.req.ReductionUserDataReq;
import cn.caijiajia.collection.common.resp.ReductionStrategyResp;
import cn.caijiajia.collection.common.resp.ReductionUserDataResp;
import cn.caijiajia.collection.common.vo.ReductionUserDataVO;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.PriceFormatUtils;
import cn.caijiajia.collectionbase.common.Constants;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * ReductionStrategyService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ReductionStrategyService {
    @Resource
    private PlcConstantConfigMapper plcConstantConfigMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcHandleMapper plcHandleMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;
    @Resource
    private TnqBillClientV2 tnqBillClientV2;
    @Resource
    private Configs configs;

    /**
     * 执行额度经营计划
     *
     * @param req 策略参数
     * @return ReductionStrategyResp
     */
    public ReductionStrategyResp executeAmtStrategy(ReductionStrategyReq req) {
        // 组装请求
        RunBizFlowReq runBizFlowReq = this.assembleAmtBizFlowReq(req);
        // 执行经营计划
        RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
        if (runBizFlowResp == null) {
            // 响应空
            return null;
        }
        log.debug("run reduction amt bizflow,req:{},resp facts:{}", JSONObject.toJSONString(req), JSONObject.toJSONString(runBizFlowResp.getFacts()));
        // 组装响应
        ReductionConf reductionConf = configs.getReductionConf();
        if (Version.V1.getCode().equals(reductionConf.getVersion())) {
            // v1版本
            return this.assembleAmtStrategyRespV1(runBizFlowResp);
        }
        // v2版本
        return this.assembleAmtStrategyRespV2(runBizFlowResp);
    }

    /**
     * 执行用户数据经营计划
     *
     * @param req 策略参数
     * @return ReductionUserDataResp
     */
    public ReductionUserDataResp getUserData(ReductionUserDataReq req) {
        // 组装请求
        RunBizFlowReq runBizFlowReq = this.assembleUserDataBizFlowReq(req);
        // 执行经营计划
        RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
        if (runBizFlowResp == null) {
            // 响应空
            return null;
        }
        log.debug("run reduction user data bizflow,req:{},resp facts:{}", JSONObject.toJSONString(req), JSONObject.toJSONString(runBizFlowResp.getFacts()));
        // 组装响应
        return this.assembleUserDataStrategyResp(runBizFlowResp);
    }

    /**
     * 构建额度经营计划请求
     *
     * @param req 策略参数
     * @return RunBizFlowReq
     */
    private RunBizFlowReq assembleAmtBizFlowReq(ReductionStrategyReq req) {
        // 构建经营计划请求
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        // 流水号
        runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
        // 租户
        runBizFlowReq.setTenant(Tenant.SHUHE.getCode());
        // uid
        String uid = req.getUid();
        runBizFlowReq.setUid(uid);
        // bizKey
        runBizFlowReq.setBizKey(this.getAmtBizFlowKey());
        // 请求入参
        // 构建经营计划所需要参数
        Map<String, Object> facts = this.assembleAmtStrategyFacts(req);
        runBizFlowReq.setFacts(facts);
        return runBizFlowReq;
    }

    /**
     * 构建用户数据经营计划请求
     *
     * @param req 策略参数
     * @return RunBizFlowReq
     */
    private RunBizFlowReq assembleUserDataBizFlowReq(ReductionUserDataReq req) {
        // 构建经营计划请求
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        // 流水号
        runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
        // 租户
        runBizFlowReq.setTenant(Tenant.SHUHE.getCode());
        // bizKey
        runBizFlowReq.setBizKey(this.getUserDataBizFlowKey());
        // 请求入参
        // 构建经营计划所需要参数
        Map<String, Object> facts = this.assembleUserDataStrategyFacts(req);
        runBizFlowReq.setFacts(facts);
        return runBizFlowReq;
    }

    /**
     * 构建额度经营计划所需要参数
     *
     * @param req 策略参数
     * @return Map<String, Object>
     */
    private Map<String, Object> assembleAmtStrategyFacts(ReductionStrategyReq req) {
        // uid
        String uid = req.getUid();
        // 调整分类：中文
        String adjustType = req.getAdjustType();
        // 调整范围：英文
        String adjustExceed = req.getAdjustExceed();
        // 发起人类型
        String submitRefer = req.getSubmitRefer();
        // 入参
        Map<String, Object> facts = new HashMap<>(16);
        // uid
        facts.put("uid", uid);
        // 客户号
        String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
        facts.put("caseNumber", caseNumber);
        // 主催
        Long collectorId = plcCaseInfoRecordMapper.selectCollectorByCaseNumber(caseNumber);
        if (collectorId != null) {
            facts.put("collectorId", collectorId);
        }
        ReductionConf reductionConf = configs.getReductionConf();
        // 减免类型:NORMAL-普通减免/SPECIAL-特殊减免/ACCOUNT_LOSS-账损减免
        String adjustTypeCode = AdjustType.getCodeByDesc(adjustType);
        adjustTypeCode = StringUtils.isBlank(adjustTypeCode) ? adjustType : adjustTypeCode;
        facts.put("reduction_type", adjustTypeCode);
        // 减免范围: O-只查询逾期的分期/U-逾期计划及M0当期/A-全部
        facts.put("reduction_range", adjustExceed);
        // AO侧客户最大可减免金额
        Integer aoUidMaxAdjustAmount = req.getAoUidMaxAdjustAmount();
        // 账务可减免金额(单位：元)
        if (aoUidMaxAdjustAmount != null) {
            facts.put("AO_reduction_amount", PriceFormatUtils.getStringFormatValue(aoUidMaxAdjustAmount, true));
        }
        PlcUser plcUser = this.getUser(req);
        if (plcUser != null) {
            Long userId = plcUser.getId();
            // 发起人id
            facts.put("operatorId", userId);
            // 发起人
            facts.put("operator", plcUser.getUserName());
            // 经办所属职场
            facts.put("job_market", plcUser.getJobMarket());
            // 经办类型:贷后经办（非顶级机构）、客服（客服接口调用）、投诉（顶级机构&人员类型：投诉组）、中台（顶级机构&人员类型：非投诉组）
            if (StringUtils.isBlank(submitRefer)) {
                submitRefer = this.getSubmitRefer(plcUser);
            }
            // 获取部门
            PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());
            if (plcDepartment != null) {
                // 经办所属机构
                facts.put("department", plcDepartment.getDeptName());
                // 经办对应催收方式
                facts.put("collection_type", plcDepartment.getDeptType());
            }
            // 队列名称
            String queueName = this.getUserQueueName(userId);
            if (StringUtils.isNotBlank(queueName)) {
                facts.put("queue", queueName);
            }
        }
        // 发起人类型
        if (Version.V1.getCode().equals(reductionConf.getVersion())) {
            // 发起人员类型
            facts.put("submit_refer", SubmitRefer.COLLECTION.getDesc());
        } else {
            // 发起人员类型
            facts.put("submit_refer", submitRefer);
        }
        // 组装成分金额
        this.getAmtStrategyBnpAmount(uid, facts);
        return facts;
    }

    /**
     * 构建用户数据经营计划所需要参数
     *
     * @param req 策略参数
     * @return Map<String, Object>
     */
    private Map<String, Object> assembleUserDataStrategyFacts(ReductionUserDataReq req) {
        // 经办Id
        Long handlerId = req.getHandlerId();
        PlcUser plcUser = plcUserMapper.selectByPrimaryKey(handlerId);
        // 入参
        if (plcUser == null) {
            throw new CjjClientException(ErrorResponseConstants.REDUCTION_HANDLER_UNKNOWN_ERROR_CODE, ErrorResponseConstants.REDUCTION_HANDLER_UNKNOWN_ERROR_MSG);
        }
        Map<String, Object> facts = new HashMap<>(16);
        Long userId = plcUser.getId();
        // 发起人id
        facts.put("operatorId", userId);
        // 发起人
        facts.put("operator", plcUser.getUserName());
        // 经办所属职场
        facts.put("job_market", plcUser.getJobMarket());
        // 经办类型:贷后经办（非顶级机构）、客服（客服接口调用）、投诉（顶级机构&人员类型：投诉组）、中台（顶级机构&人员类型：非投诉组）
        String submitRefer = this.getSubmitRefer(plcUser);
        facts.put("submit_refer", submitRefer);
        // 获取部门
        PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());
        if (plcDepartment != null) {
            // 经办所属机构
            facts.put("department", plcDepartment.getDeptName());
            // 经办对应催收方式
            facts.put("collection_type", plcDepartment.getDeptType());
        }
        // 队列名称
        String queueName = this.getUserQueueName(userId);
        if (StringUtils.isNotBlank(queueName)) {
            facts.put("queue", queueName);
        }
        return facts;
    }

    /**
     * 解析额度经营计划返回参数
     *
     * @param resp resp
     * @return ReductionStrategyResp
     */
    private ReductionStrategyResp assembleAmtStrategyRespV2(RunBizFlowResp resp) {
        Map<String, Object> respMap = resp.getFacts();
        if (respMap == null) {
            // 响应空
            return null;
        }
        ReductionStrategyResp reductionStrategyResp = new ReductionStrategyResp();
        // 最大可减免金额(单位：元)
        String largestReductionAmount = respMap.get("largestReductionAmount") == null ? null : respMap.get("largestReductionAmount").toString();
        if (StringUtils.isNotBlank(largestReductionAmount)) {
            // 最大可减免金额(单位：分)
            reductionStrategyResp.setLargestReductionAmount(PriceFormatUtils.getIntegerFormatValue(largestReductionAmount, false));
        }
        // 经办最大可减免金额(单位：元)
        String userLargestReductionAmount = respMap.get("userLargestReductionAmount") == null ? null : respMap.get("userLargestReductionAmount").toString();
        if (StringUtils.isNotBlank(userLargestReductionAmount)) {
            // 经办最大可减免金额(单位：分)
            reductionStrategyResp.setUserLargestReductionAmount(PriceFormatUtils.getIntegerFormatValue(userLargestReductionAmount, false));
        }
        // 客户最大可减免金额(单位：元)
        String customerLargestReductionAmount = respMap.get("customerLargestReductionAmount") == null ? null : respMap.get("customerLargestReductionAmount").toString();
        if (StringUtils.isNotBlank(customerLargestReductionAmount)) {
            // 客户最大可减免金额(单位：分)
            reductionStrategyResp.setCustomerLargestReductionAmount(PriceFormatUtils.getIntegerFormatValue(customerLargestReductionAmount, false));
        }
        // 原因
        String reason = respMap.get("reason") == null ? null : respMap.get("reason").toString();
        if (StringUtils.isNotBlank(reason)) {
            reductionStrategyResp.setReason(reason);
        }
        // 版本
        reductionStrategyResp.setVersion(Version.V2.getCode());
        return reductionStrategyResp;
    }

    /**
     * 解析额度经营计划返回参数
     *
     * @param resp resp
     * @return ReductionStrategyResp
     */
    @Deprecated
    private ReductionStrategyResp assembleAmtStrategyRespV1(RunBizFlowResp resp) {
        Map<String, Object> respMap = resp.getFacts();
        if (respMap == null) {
            // 响应空
            return null;
        }
        ReductionStrategyResp reductionStrategyResp = new ReductionStrategyResp();
        // 客户等级
        String customerLevel = respMap.get("customerLevel") == null ? null : respMap.get("customerLevel").toString();
        if (StringUtils.isBlank(customerLevel) || CollectionConstants.DEFAULT_ERROR.equals(customerLevel)) {
            return null;
        }
        reductionStrategyResp.setCustomerLevel(customerLevel);
        // 本次是否可进行逾期计划调整或逾期及最近一期M0调整
        String canCurrentPlanAdjust = respMap.get("canCurrentPlanAdjust") == null ? null : respMap.get("canCurrentPlanAdjust").toString();
        if (StringUtils.isBlank(canCurrentPlanAdjust) || CollectionConstants.DEFAULT_ERROR.equals(canCurrentPlanAdjust)) {
            return null;
        }
        reductionStrategyResp.setCanCurrentPlanAdjust(Boolean.valueOf(canCurrentPlanAdjust));
        // 本次是否可进行全部计划调整
        String canAllPlanAdjust = respMap.get("canAllPlanAdjust") == null ? null : respMap.get("canAllPlanAdjust").toString();
        if (StringUtils.isBlank(canAllPlanAdjust) || CollectionConstants.DEFAULT_ERROR.equals(canAllPlanAdjust)) {
            return null;
        }
        reductionStrategyResp.setCanAllPlanAdjust(Boolean.valueOf(canAllPlanAdjust));
        // 近6月历史贡献总息费(单位：元)
        String lastSixInterestChargesAmount = respMap.get("lastSixInterestChargesAmount") == null ? null : respMap.get("lastSixInterestChargesAmount").toString();
        if (StringUtils.isBlank(lastSixInterestChargesAmount) || CollectionConstants.DEFAULT_ERROR.equals(lastSixInterestChargesAmount)) {
            return null;
        }
        reductionStrategyResp.setLastSixInterestChargesAmount(new BigDecimal(lastSixInterestChargesAmount)
                .multiply(new BigDecimal(100))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue());
        // 版本
        reductionStrategyResp.setVersion(Version.V1.getCode());
        return reductionStrategyResp;
    }

    /**
     * 解析用户数据经营计划返回参数
     *
     * @param resp resp
     * @return ReductionUserDataResp
     */
    private ReductionUserDataResp assembleUserDataStrategyResp(RunBizFlowResp resp) {
        Map<String, Object> respMap = resp.getFacts();
        if (respMap == null) {
            // 响应空
            return null;
        }
        ReductionUserDataResp reductionUserDataResp = new ReductionUserDataResp();
        // 客户最大可减免金额(单位：元)
        String reductionData = respMap.get("reductionData") == null ? null : respMap.get("reductionData").toString();
        if (StringUtils.isNotBlank(reductionData)) {
            // 解析
            List<ReductionUserDataVO> reductionDataList = JSONArray.parseArray(reductionData, ReductionUserDataVO.class);
            // 客户最大可减免金额(单位：分)
            reductionUserDataResp.setReductionDataList(reductionDataList);
        }
        // 原因reductionData
        String description = respMap.get("description") == null ? null : respMap.get("description").toString();
        if (StringUtils.isNotBlank(description)) {
            reductionUserDataResp.setDescription(description);
        }
        return reductionUserDataResp;
    }

    /**
     * 获取用户信息
     *
     * @param req 策略参数
     * @return PlcUser 用户
     */
    private PlcUser getUser(ReductionStrategyReq req) {
        Long handlerId = req.getHandlerId();
        if (handlerId != null) {
            return plcUserMapper.selectByPrimaryKey(handlerId);
        }
        // o系统uid
        String oSystemUserUid = req.getOSystemUserUid();
        if (StringUtils.isBlank(oSystemUserUid)) {
            return null;
        }
        // 根据O系统uid查询用户Id
        return plcUserMapper.selectByUserUid(oSystemUserUid);
    }

    /**
     * 组装成分金额
     *
     * @param uid   客户Uid
     * @param facts 参数
     */
    private void getAmtStrategyBnpAmount(String uid, Map<String, Object> facts) {
        // 组装成分金额
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList(LoanStatusEnum.N.getLoanStatus(), LoanStatusEnum.O.getLoanStatus(),
                LoanStatusEnum.T.getLoanStatus()));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        } catch (Exception e) {
            log.error("get tnq bill error,uid:{}", uid, e);
        }
        if (tnqBillRespFeignV2 == null) {
            log.debug("get tnq bill fail,uid:{}", uid);
            return;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            log.debug("no loan,uid:{}", uid);
            return;
        }
        // 逾期费项
        ReductionStrategyAmtBO overdueReductionStrategyAmtBO = new ReductionStrategyAmtBO();
        overdueReductionStrategyAmtBO.init();
        // 全部费项
        ReductionStrategyAmtBO allReductionStrategyAmtBO = new ReductionStrategyAmtBO();
        allReductionStrategyAmtBO.init();
        // M0费项
        ReductionStrategyAmtBO m0ReductionStrategyAmtBO = new ReductionStrategyAmtBO();
        m0ReductionStrategyAmtBO.init();
        loanList.forEach(loan -> {
            List<LoanTermNewItemFeignV2> termList = loan.getTermList();
            if (CollectionUtils.isNotEmpty(termList)) {
                termList.forEach(term -> {
                    term.getBnpList().forEach(bnp -> {
                        String bnpType = bnp.getBnpType();
                        // 本金
                        if (BnpTypeEnum.PRINCIPAL.getBnpType().equals(bnpType)) {
                            // 逾期
                            if (TermStatus.O.equals(term.getTermStatus())) {
                                overdueReductionStrategyAmtBO.addPrinciple(bnp.getUnpaidAmt());
                            }
                            // M0
                            if (CollectionConstants.M0.equals(term.getExceedStatus())) {
                                m0ReductionStrategyAmtBO.addPrinciple(bnp.getUnpaidAmt());
                            }
                            // 全部
                            allReductionStrategyAmtBO.addPrinciple(bnp.getUnpaidAmt());
                        }
                        // 利息
                        if (BnpTypeEnum.INTEREST.getBnpType().equals(bnpType)) {
                            // 逾期
                            if (TermStatus.O.equals(term.getTermStatus())) {
                                overdueReductionStrategyAmtBO.addInterest(bnp.getUnpaidAmt());
                            }
                            // M0
                            if (CollectionConstants.M0.equals(term.getExceedStatus())) {
                                m0ReductionStrategyAmtBO.addInterest(bnp.getUnpaidAmt());
                            }
                            // 全部
                            allReductionStrategyAmtBO.addInterest(bnp.getUnpaidAmt());
                        }
                        // 罚息
                        if (BnpTypeEnum.PENALTY.getBnpType().equals(bnpType)) {
                            // 逾期
                            if (TermStatus.O.equals(term.getTermStatus())) {
                                overdueReductionStrategyAmtBO.addPenalty(bnp.getUnpaidAmt());
                            }
                            // M0
                            if (CollectionConstants.M0.equals(term.getExceedStatus())) {
                                m0ReductionStrategyAmtBO.addPenalty(bnp.getUnpaidAmt());
                            }
                            // 全部
                            allReductionStrategyAmtBO.addPenalty(bnp.getUnpaidAmt());
                        }
                        // 担保费
                        if (BnpTypeEnum.GUARANTEE_FEE.getBnpType().equals(bnpType)) {
                            // 逾期
                            if (TermStatus.O.equals(term.getTermStatus())) {
                                overdueReductionStrategyAmtBO.addGuaranteeFee(bnp.getUnpaidAmt());
                            }
                            // M0
                            if (CollectionConstants.M0.equals(term.getExceedStatus())) {
                                m0ReductionStrategyAmtBO.addGuaranteeFee(bnp.getUnpaidAmt());
                            }
                            // 全部
                            allReductionStrategyAmtBO.addGuaranteeFee(bnp.getUnpaidAmt());
                        }
                        // 滞纳金（违约金）
                        if (BnpTypeEnum.LATE_FEE.getBnpType().equals(bnpType)) {
                            // 逾期
                            if (TermStatus.O.equals(term.getTermStatus())) {
                                overdueReductionStrategyAmtBO.addLateFee(bnp.getUnpaidAmt());
                            }
                            // M0
                            if (CollectionConstants.M0.equals(term.getExceedStatus())) {
                                m0ReductionStrategyAmtBO.addLateFee(bnp.getUnpaidAmt());
                            }
                            // 全部
                            allReductionStrategyAmtBO.addLateFee(bnp.getUnpaidAmt());
                        }
                        // 资产管理咨询费
                        if (BnpTypeEnum.AMC_FEE.getBnpType().equals(bnpType)) {
                            // 逾期
                            if (TermStatus.O.equals(term.getTermStatus())) {
                                overdueReductionStrategyAmtBO.addAmcFee(bnp.getUnpaidAmt());
                            }
                            // M0
                            if (CollectionConstants.M0.equals(term.getExceedStatus())) {
                                m0ReductionStrategyAmtBO.addAmcFee(bnp.getUnpaidAmt());
                            }
                            // 全部
                            allReductionStrategyAmtBO.addAmcFee(bnp.getUnpaidAmt());
                        }
                    });
                });
            }
        });
        // 逾期费项
        Map<String, Object> ovdAmountMap = new HashMap<>(5);
        ovdAmountMap.put("principle", PriceFormatUtils.getStringFormatValue(overdueReductionStrategyAmtBO.getPrinciple(), true));
        ovdAmountMap.put("interest", PriceFormatUtils.getStringFormatValue(overdueReductionStrategyAmtBO.getInterest(), true));
        ovdAmountMap.put("penalty", PriceFormatUtils.getStringFormatValue(overdueReductionStrategyAmtBO.getPenalty(), true));
        ovdAmountMap.put("guaranteeFee", PriceFormatUtils.getStringFormatValue(overdueReductionStrategyAmtBO.getGuaranteeFee(), true));
        ovdAmountMap.put("lateFee", PriceFormatUtils.getStringFormatValue(overdueReductionStrategyAmtBO.getLateFee(), true));
        ovdAmountMap.put("amcFee", PriceFormatUtils.getStringFormatValue(overdueReductionStrategyAmtBO.getAmcFee(), true));
        facts.put("ovd_amount", ovdAmountMap);
        // 全部费项
        Map<String, Object> allAmountMap = new HashMap<>(5);
        allAmountMap.put("principle", PriceFormatUtils.getStringFormatValue(allReductionStrategyAmtBO.getPrinciple(), true));
        allAmountMap.put("interest", PriceFormatUtils.getStringFormatValue(allReductionStrategyAmtBO.getInterest(), true));
        allAmountMap.put("penalty", PriceFormatUtils.getStringFormatValue(allReductionStrategyAmtBO.getPenalty(), true));
        allAmountMap.put("guaranteeFee", PriceFormatUtils.getStringFormatValue(allReductionStrategyAmtBO.getGuaranteeFee(), true));
        allAmountMap.put("lateFee", PriceFormatUtils.getStringFormatValue(allReductionStrategyAmtBO.getLateFee(), true));
        allAmountMap.put("amcFee", PriceFormatUtils.getStringFormatValue(allReductionStrategyAmtBO.getAmcFee(), true));
        facts.put("all_amount", allAmountMap);
        // M0费项
        Map<String, Object> m0AmountMap = new HashMap<>(5);
        m0AmountMap.put("principle", PriceFormatUtils.getStringFormatValue(m0ReductionStrategyAmtBO.getPrinciple(), true));
        m0AmountMap.put("interest", PriceFormatUtils.getStringFormatValue(m0ReductionStrategyAmtBO.getInterest(), true));
        m0AmountMap.put("penalty", PriceFormatUtils.getStringFormatValue(m0ReductionStrategyAmtBO.getPenalty(), true));
        m0AmountMap.put("guaranteeFee", PriceFormatUtils.getStringFormatValue(m0ReductionStrategyAmtBO.getGuaranteeFee(), true));
        m0AmountMap.put("lateFee", PriceFormatUtils.getStringFormatValue(m0ReductionStrategyAmtBO.getLateFee(), true));
        m0AmountMap.put("amcFee", PriceFormatUtils.getStringFormatValue(m0ReductionStrategyAmtBO.getAmcFee(), true));
        facts.put("m0_amount", m0AmountMap);
    }

    /**
     * 获取用户队列信息
     *
     * @param userId 用户Id
     * @return String
     */
    private String getUserQueueName(Long userId) {
        // 规则码
        String ruleCode = plcHandleMapper.selectRuleCodeByUserId(userId);
        if (StringUtils.isBlank(ruleCode)) {
            return null;
        }
        // 换取队列
        return plcConstantConfigMapper.selectQueueNameByRuleCode(Constants.ROLE_CODE_GROUP, ruleCode);
    }

    /**
     * 根据用户，判断经办类型
     *
     * @param plcUser 用户
     * @return String
     */
    private String getSubmitRefer(PlcUser plcUser) {
        // 经办类型:贷后（非顶级机构）、客服（客服接口调用）、投诉（顶级机构&人员类型：投诉组）、中台（顶级机构&人员类型：非投诉组）
        Long deptId = plcUser.getDeptId();
        // 判断是否顶级机构
        if (cn.caijiajia.collectionbase.common.Constants.TOP_DEPT_ID.equals(deptId)) {
            // 人员类型
            String userType = plcUser.getUserType();
            // 判断是否是投诉组
            if (UserType.personnelType34.getCode().equals(userType)) {
                // 投诉
                return SubmitRefer.COMPLAINTS.getDesc();
            }
            // 中台
            return SubmitRefer.MIDDLE_STATION.getDesc();
        }
        // 贷后
        return SubmitRefer.COLLECTION_USER.getDesc();
    }

    /**
     * 获取额度版本经营计划
     *
     * @return String
     */
    public String getAmtBizFlowKey() {
        ReductionConf reductionConf = configs.getReductionConf();
        if (Version.V1.getCode().equals(reductionConf.getVersion())) {
            return reductionConf.getAmtBizFlowKeyV1();
        }
        return reductionConf.getAmtBizFlowKeyV2();
    }

    /**
     * 获取用户数据经营计划
     *
     * @return String
     */
    public String getUserDataBizFlowKey() {
        ReductionConf reductionConf = configs.getReductionConf();
        return reductionConf.getUserDataBizFlowKey();
    }
}
