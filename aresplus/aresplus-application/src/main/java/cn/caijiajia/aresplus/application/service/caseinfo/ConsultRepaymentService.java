package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.negotiate.NegotiateRepaymentConverter;
import cn.caijiajia.aresplus.application.repository.negotiate.NegotiateRepaymentRepository;
import cn.caijiajia.aresplus.application.service.EncryptService;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.utils.BigDecimalUtil;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.caseinfo.ConsultRepaymentListBo;
import cn.caijiajia.aresplus.domain.bo.caseinfo.MedCaseConsultApprovalBO;
import cn.caijiajia.aresplus.domain.vo.caseinfo.ConsultRepaymentQueryVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.negotiate.MedNegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentApprovalStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.NotaryFlag;
import cn.caijiajia.aresplus.dto.enums.negotiate.UserScene;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.bo.MedCaseLeaveMsgBo;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 协商还款
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ConsultRepaymentService {
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private MedCaseInfoMapper medCaseInfoMapper;
    @Resource
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Resource
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Resource
    private PlcNegotiateRepaymentPlanMapper plcNegotiateRepaymentPlanMapper;
    @Resource
    private NegotiateRepaymentRepository negotiateRepaymentRepository;
    @Resource
    private Approval approval;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private EncryptService encryptService;
    @Resource
    private NegotiateRepaymentConverter negotiateRepaymentConverter;
    @Resource
    private DistributedLock distributedLock;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private Configs configs;

    /**
     * 协商还款自动计算信息查询接口
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentAutoCalculateResp>
     */
    public CommonResult<ConsultRepaymentAutoCalculateResp> calculateConsultRepayment(ConsultRepaymentAutoCalculateReq req) {
        // 查询案件
        String caseNumber = req.getCaseNumber();
        String uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_ERROR_MSG);
        }
        // 查询客户金额
        BaseUserModel baseUserModel = req.getBaseUserModel();
        CaseInfoResp caseInfoResp = this.getTotalUnpaidAmtByCaseNumber(uid, caseNumber, baseUserModel);
        if (caseInfoResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.CALCULATE_TOTAL_UNPAID_AMT_ERROR);
        }
        // 客户剩余未还总额
        BigDecimal totalUnpaidAmt = caseInfoResp.getTotalUnpaidAmount();
        // 客户剩余未还本金总额
        BigDecimal totalUnpaidPrincipal = caseInfoResp.getTotalUnpaidPrincipal();
        if (totalUnpaidAmt == null || totalUnpaidPrincipal == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.CALCULATE_TOTAL_UNPAID_AMT_ERROR);
        }
        // 客户剩余未还总额、客户剩余未还本金总额均需要大于0
        if (totalUnpaidAmt.compareTo(BigDecimal.ZERO) <= 0 || totalUnpaidPrincipal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.TOTAL_UNPAID_AMT_ZERO_ERROR);
        }
        // 组装返回
        ConsultRepaymentAutoCalculateResp resp = new ConsultRepaymentAutoCalculateResp();
        resp.setTotalUnpaidAmt(totalUnpaidAmt);
        // 协商还款金额
        BigDecimal consultAmt = req.getConsultAmt();
        if (consultAmt != null) {
            // 减免金额: 客户剩余未还总额 - 协商还款金额
            BigDecimal exemptionAmt = totalUnpaidAmt.subtract(consultAmt);
            // 协商还款金额占未还本金比例: 协商还款金额 / 客户剩余未还本金总额
            BigDecimal consultAmtProportion = consultAmt.divide(totalUnpaidPrincipal, 4, RoundingMode.HALF_UP).multiply(BigDecimalUtil.ONE_HUNDRED);
            resp.setExemptionAmt(exemptionAmt);
            resp.setConsultAmtProportion(BigDecimalUtil.getString(consultAmtProportion) + "%");
        }
        // 首期还款日最大天数限制
        resp.setConsultFirstPayDateNumLimit(configs.getConsultFirstPayDateNumLimit());
        // 查询当前案件进行中或结清的协商还款
        PlcNegotiateRepayment plcNegotiateRepayment = this.getPendingOrSettledConsultRepayment(caseNumber);
        if (plcNegotiateRepayment != null) {
            resp.setId(plcNegotiateRepayment.getNegotiateNo());
            resp.setRepayStatus(plcNegotiateRepayment.getStatus());
        }
        return CommonResultUtil.success(resp);
    }

    /**
     * 协商还款新增
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentAddResp>
     */
    public CommonResult<ConsultRepaymentAddResp> addConsultRepayment(ConsultRepaymentAddReq req) {
        // 查询案件
        String caseNumber = req.getCaseNumber();
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_ERROR_MSG);
        }
        // 查询调解案件
        MedCaseInfo medCaseInfo = medCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (medCaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调解案件不存在！");
        }
        // 校验
        ConsultRepaymentAddResp resp = new ConsultRepaymentAddResp();
        boolean isCheckError = this.checkBeforeAdd(req, resp, medCaseInfo);
        if (isCheckError) {
            return CommonResultUtil.success(resp);
        }
        // 组装数据
        String negotiateNo = IdGenerator.getSnowflakeNextIdStr(Constants.NEGOTIATE_NO_PREFIX);
        PlcNegotiateRepayment plcNegotiateRepayment = this.assemblePlcNegotiateRepayment(negotiateNo, req, caseInfo);
        List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList = this.assemblePlcNegotiateRepaymentPlan(negotiateNo, req.getStageInfos());
        // 组装审批内容数据
        MedCaseConsultApprovalBO medCaseConsultApprovalBO = this.assembleMedCaseConsultApproval(plcNegotiateRepayment, plcNegotiateRepaymentPlanList,
                resp, caseInfo, medCaseInfo);
        // 发起审批
        BaseUserModel baseUserModel = req.getBaseUserModel();
        Long userId = baseUserModel.getUserId();
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.MEDIATION_CONSULT_REPAYMENT.name());
        approvalCreateReq.setApplyUserId(userId);
        approvalCreateReq.setData(JsonUtil.writeValueAsString(medCaseConsultApprovalBO));
        approvalCreateReq.setCaseNumber(caseNumber);
        ApprovalResultResp approvalResultResp = approval.createAndAutoApproval(approvalCreateReq);
        if (approvalResultResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "发起调解协商还款审批失败");
        }
        // 审批号
        String applyNo = approvalResultResp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "发起调解协商还款审批失败");
        }
        // 保存
        String applyStatus = approvalResultResp.getApplyStatus();
        String approvalStatus = ApplyStatus.PASS.name().equals(applyStatus) ? NegotiateRepaymentApprovalStatus.SUCCESS.getCode() : null;
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = this.assemblePlcNegotiateRepaymentAudit(negotiateNo, applyNo, approvalStatus, baseUserModel);
        negotiateRepaymentRepository.saveNegotiateRepayment(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, plcNegotiateRepaymentAudit);
        // 审批后
        this.tryConsultRepaymentAfterApproval(approvalResultResp);
        // 返回
        return CommonResultUtil.success();
    }

    /**
     * 协商还款审批后处理
     *
     * @param resp resp
     */
    public void tryConsultRepaymentAfterApproval(ApprovalResultResp resp) {
        // 非调解协商还款审批不处理
        String applyCategory = resp.getApplyCategory();
        if (!ApplyCategory.MEDIATION_CONSULT_REPAYMENT.name().equals(applyCategory)) {
            log.error("not med leave case,resp:{}", resp);
            return;
        }
        // 审批中不处理
        String applyStatus = resp.getApplyStatus();
        if (ApplyStatus.PENDING.name().equals(applyStatus)) {
            log.debug("approval pending,resp:{}", resp);
            return;
        }
        // 查询审批详情
        String applyNo = resp.getApplyNo();
        ApprovalDetailResp approvalDetailResp = approval.getApproval(applyNo);
        if (approvalDetailResp == null) {
            log.error("approvalDetailResp is null,resp:{}", resp);
            return;
        }
        // 解析数据
        String data = approvalDetailResp.getData();
        MedCaseConsultApprovalBO medCaseConsultApprovalBO = JsonUtil.readValue(data, new TypeReference<MedCaseConsultApprovalBO>() {
        });
        if (medCaseConsultApprovalBO == null) {
            log.error("medCaseConsultApprovalBO is null,resp:{},data:{}", resp, data);
            return;
        }
        // 加锁
        String key = RedisLockKey.MED_CONSULT_REPAYMENT_APPLY_PASS.getCode() + applyNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("tryLock fail,applyNo:{}", applyNo);
            return;
        }
        try {
            // 查询数据
            String negotiateNo = medCaseConsultApprovalBO.getNegotiateNo();
            PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
            if (plcNegotiateRepayment == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协商还款信息不存在");
            }
            // 是否已处理完毕
            if (!MedNegotiateRepaymentStatus.ARES_APPLY.getCode().equals(plcNegotiateRepayment.getStatus())) {
                log.debug("consultRepayment is already processed,applyNo:{}", applyNo);
                return;
            }
            String sourceStatus = MedNegotiateRepaymentStatus.ARES_APPLY.getCode();
            // 拒绝或过期
            if (ApplyStatus.REJECT.name().equals(applyStatus) || ApplyStatus.OVERDUE.name().equals(applyStatus)) {
                // 状态
                String targetStatus = MedNegotiateRepaymentStatus.ARES_APPLY_FAIL.getCode();
                String approvalStatus = NegotiateRepaymentApprovalStatus.FAIL.getCode();
                // 更新
                negotiateRepaymentRepository.updateStatusByNegotiateNo(negotiateNo, sourceStatus, targetStatus, approvalStatus);
                return;
            }
            // 通过
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                // 客户是否全部结清
                String uid = plcNegotiateRepayment.getUid();
                String caseNumber = plcNegotiateRepayment.getCaseNumber();
                String tenantCode = plcNegotiateRepayment.getTenantCode();
                boolean isPayOff = this.isCustomerPayoff(uid, caseNumber, tenantCode);
                // 状态
                String targetStatus = isPayOff ? MedNegotiateRepaymentStatus.SETTLED.getCode() : MedNegotiateRepaymentStatus.REPAYMENT_IN_PROGRESS.getCode();
                String approvalStatus = NegotiateRepaymentApprovalStatus.SUCCESS.getCode();
                // 更新
                negotiateRepaymentRepository.updateStatusByNegotiateNo(negotiateNo, sourceStatus, targetStatus, approvalStatus);
                // 客户是否全部结清
                if (isPayOff) {
                    // 结清后，无需在留案
                    return;
                }
                // 是否要自动留案
                String autoLeaveCase = medCaseConsultApprovalBO.getAutoLeaveCase();
                if (!CommonFlag.YES.getCodeStringValue().equals(autoLeaveCase)) {
                    return;
                }
                // 发送协商还款审批通过消息
                MedCaseLeaveMsgBo msgBo = new MedCaseLeaveMsgBo();
                msgBo.setMedNo(medCaseConsultApprovalBO.getMedNo());
                msgBo.setMedLeaveDate(DateUtils.format(medCaseConsultApprovalBO.getMedLeaveDate()));
                msgBo.setApplyRealName(approvalDetailResp.getApplyRealName());
                this.sendMedCaseLeaveMsg(msgBo);
            }
        } catch (Exception e) {
            log.error("error,applyNo:{}", applyNo, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 协商还款更新
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentUpdateResp>
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<ConsultRepaymentUpdateResp> updateConsultRepayment(ConsultRepaymentUpdateReq req) {
        // 组装协商还款明细更新
        List<ConsultRepaymentUpdateReq.StageInfo> stageInfos = req.getStageInfos();
        List<PlcNegotiateRepaymentPlan> updatePlcConsultRepaymentDetailList = this.assembleUpdateConsultRepaymentDetail(stageInfos);
        plcNegotiateRepaymentPlanMapper.batchUpdateSelective(updatePlcConsultRepaymentDetailList);
        // 协商还款编号
        String negotiateNo = req.getId();
        // 更新协商还款条件
        Condition<PlcNegotiateRepayment> plcNegotiateRepaymentCondition = new Condition<>(PlcNegotiateRepayment.class);
        plcNegotiateRepaymentCondition.and()
                .andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, MedNegotiateRepaymentStatus.REPAYMENT_IN_PROGRESS.getCode());
        // 更新协商还款
        PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
        updatePlcNegotiateRepayment.setNegotiateNo(negotiateNo);
        // 是否协商还款明细均结清
        if (this.isAllConsultRepaymentDetailSettled(negotiateNo)) {
            // 如果不存在，则结清协商还款
            updatePlcNegotiateRepayment.setStatus(MedNegotiateRepaymentStatus.SETTLED.getCode());
        }
        int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, plcNegotiateRepaymentCondition,
                new Hints<>().ignoreNullValue(true));
        if (row == 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款已完成更新，请勿重复操作！");
        }
        return CommonResultUtil.success();
    }

    /**
     * 协商还款列表查询
     *
     * @param req req
     * @return CommonResult<PageResponse<ConsultRepaymentListResp>>
     */
    public CommonResult<PageResponse<ConsultRepaymentListResp>> listConsultRepayment(ConsultRepaymentListReq req) {
        // 构建查询条件
        ConsultRepaymentQueryVo queryVo = this.assembleListQueryVo(req);
        // 查询
        PageResponse<ConsultRepaymentListResp> pageResponse;
        List<ConsultRepaymentListBo> consultRepaymentListBoList;
        try (Page<PlcTenant> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询数据
            consultRepaymentListBoList = plcNegotiateRepaymentMapper.selectMedConsultRepayment(queryVo);
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // 转换为响应对象
        pageResponse.setContent(negotiateRepaymentConverter.toConsultRepaymentListResp(consultRepaymentListBoList));
        return CommonResultUtil.success(pageResponse);
    }

    /**
     * 获取协商还款详情
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentGetResp>
     */
    public CommonResult<ConsultRepaymentGetResp> getConsultRepayment(ConsultRepaymentGetReq req) {
        // 查询
        String negotiateNo = req.getId();
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.DATA_ERROR_MSG);
        }
        // 查询协商还款明细
        List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList = plcNegotiateRepaymentPlanMapper.selectByNegotiateNo(negotiateNo);
        // 查询客户金额
        String uid = plcNegotiateRepayment.getUid();
        String caseNumber = plcNegotiateRepayment.getCaseNumber();
        BaseUserModel baseUserModel = req.getBaseUserModel();
        CaseInfoResp caseInfoResp = this.getTotalUnpaidAmtByCaseNumber(uid, caseNumber, baseUserModel);
        if (caseInfoResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.CALCULATE_TOTAL_UNPAID_AMT_ERROR);
        }
        // 客户剩余未还总额
        BigDecimal totalUnpaidAmt = caseInfoResp.getTotalUnpaidAmount();
        if (totalUnpaidAmt == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.CALCULATE_TOTAL_UNPAID_AMT_ERROR);
        }
        // 组装数据
        ConsultRepaymentGetResp consultRepaymentGetResp = new ConsultRepaymentGetResp();
        consultRepaymentGetResp.setId(negotiateNo);
        consultRepaymentGetResp.setTotalUnpaidAmt(totalUnpaidAmt);
        consultRepaymentGetResp.setConsultAmt(plcNegotiateRepayment.getNegotiateAmount());
        consultRepaymentGetResp.setExemptionAmt(plcNegotiateRepayment.getDeductAmount());
        consultRepaymentGetResp.setConsultDate(plcNegotiateRepayment.getApplyTime());
        consultRepaymentGetResp.setConsultAmtProportion(BigDecimalUtil.getString(plcNegotiateRepayment.getConsultAmtProportion()) + "%");
        consultRepaymentGetResp.setConsultPeriods(plcNegotiateRepayment.getStageNo());
        consultRepaymentGetResp.setFirstRepayDate(plcNegotiateRepayment.getFirstRepaymentDate());
        consultRepaymentGetResp.setDescription(plcNegotiateRepayment.getRemark());
        consultRepaymentGetResp.setStageInfos(this.assembleStageInfoResp(plcNegotiateRepaymentPlanList));
        return CommonResultUtil.success(consultRepaymentGetResp);
    }

    /**
     * 计算案件金额
     *
     * @param uid           uid
     * @param caseNumber    客户号
     * @param baseUserModel 用户信息
     * @return CaseInfoResp
     */
    private CaseInfoResp getTotalUnpaidAmtByCaseNumber(String uid, String caseNumber, BaseUserModel baseUserModel) {
        // 查询渠道客户号
        String channelCustNo = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumber(caseNumber);
        // 获取客户未还金额信息
        return this.getCustomerLeftAmt(uid, channelCustNo, baseUserModel.getSelectTenantCode());
    }

    /**
     * 客户是否全部结清
     *
     * @param uid        uid
     * @param caseNumber 客户号
     * @param tenantCode 租户信息
     * @return boolean true-是，false-否
     */
    private boolean isCustomerPayoff(String uid, String caseNumber, String tenantCode) {
        // 查询渠道客户号
        String channelCustNo = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumber(caseNumber);
        // 获取客户未还金额信息
        CaseInfoResp caseInfoResp = this.getCustomerLeftAmt(uid, channelCustNo, tenantCode);
        // 是否均结清
        return caseInfoResp != null && caseInfoResp.getTotalUnpaidAmount().compareTo(BigDecimal.ZERO) <= 0;
    }

    /**
     * 获取客户未还金额信息
     *
     * @param uid           uid
     * @param channelCustNo 渠道客户唯一标识
     * @param tenantCode    租户
     * @return CaseInfoResp
     */
    private CaseInfoResp getCustomerLeftAmt(String uid, String channelCustNo, String tenantCode) {
        CaseInfoReq caseInfoReq = new CaseInfoReq();
        caseInfoReq.setUid(uid);
        caseInfoReq.setTenantCode(tenantCode);
        caseInfoReq.setFilterTagType(true);
        caseInfoReq.setChannelCustNo(channelCustNo);
        return collectionChannelFeignClient.getCaseInfo(caseInfoReq);
    }

    /**
     * 查询当前案件进行中或结清的协商还款
     *
     * @param caseNumber 客户号
     * @return PlcNegotiateRepayment
     */
    private PlcNegotiateRepayment getPendingOrSettledConsultRepayment(String caseNumber) {
        // 指定状态
        final List<String> statusList = Arrays.asList(MedNegotiateRepaymentStatus.ARES_APPLY.getCode(),
                MedNegotiateRepaymentStatus.REPAYMENT_IN_PROGRESS.getCode(),
                MedNegotiateRepaymentStatus.SETTLED.getCode());
        return negotiateRepaymentRepository.getByCaseNumberAndStatus(caseNumber, statusList);
    }

    /**
     * 发送调解留案消息
     *
     * @param medCaseLeaveMsgBo 调解留案
     */
    private void sendMedCaseLeaveMsg(MedCaseLeaveMsgBo medCaseLeaveMsgBo) {
        rabbitTemplate.convertAndSend(RabbitConstants.MED_CASE_LEAVE_MSG, null, medCaseLeaveMsgBo);
        log.info("sendMedCaseLeaveMsg-end：{}", medCaseLeaveMsgBo);
    }

    /**
     * 添加协商还款前校验
     *
     * @param req         req
     * @param resp        resp
     * @param medCaseInfo medCaseInfo
     * @return true-有异常，false-无异常
     */
    private boolean checkBeforeAdd(ConsultRepaymentAddReq req, ConsultRepaymentAddResp resp, MedCaseInfo medCaseInfo) {
        // 还款计划的期数与协商还款期数一致
        Integer consultPeriods = req.getConsultPeriods();
        List<ConsultRepaymentAddReq.StageInfo> stageInfos = req.getStageInfos();
        if (consultPeriods != stageInfos.size()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "还款计划期数与协商还款期数不一致！");
        }
        // by 期号升序排序
        stageInfos.sort(Comparator.comparingInt(ConsultRepaymentAddReq.StageInfo::getConsultPeriods));
        // 最大期数
        int maxConsultPeriods = stageInfos.stream()
                .map(ConsultRepaymentAddReq.StageInfo::getConsultPeriods)
                .max(Comparator.comparingInt(Integer::intValue))
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协商还款期数信息异常！"));
        // 最大期数与协商还款期数是否一致
        if (maxConsultPeriods != stageInfos.size()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "还款计划期数与协商还款期数不一致！");
        }

        // 首期还款日与第一期的应还日期一致
        Date firstRepayDate = req.getFirstRepayDate();
        ConsultRepaymentAddReq.StageInfo firstStageInfo = stageInfos.get(0);
        Date firstStageRepayDate = firstStageInfo.getConsultRepayDate();
        if (firstRepayDate.compareTo(firstStageRepayDate) != 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "首期还款日与第一期的应还日期不一致！");
        }
        // 协商日期
        Date consultDate = req.getConsultDate();
        // 协商日期≤当前日期，即不可选未来日期
        if (consultDate.after(DateUtils.getTimeAtStartOfDay(new Date()))) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协商日期不可选未来日期!");
        }
        // 首期还款日 - 协商日期 ≤ 30,首期还款不可超过当前日期一个月(30天)后,30天可配置
        Integer consultFirstPayDateNumLimit = configs.getConsultFirstPayDateNumLimit();
        int daysBetween = DateUtils.daysBt(firstRepayDate, consultDate);
        if (daysBetween > consultFirstPayDateNumLimit) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "首期还款日不能晚于协商日期超过" + consultFirstPayDateNumLimit + "天！");
        }
        // 还款计划越大期数的协商还款日需大于期数小的协商还款日
        for (int i = 0; i < stageInfos.size() - 1; i++) {
            if (stageInfos.get(i).getConsultRepayDate().compareTo(stageInfos.get(i + 1).getConsultRepayDate()) >= 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "还款计划越大期数的协商还款日需大于期数小的协商还款日！");
            }
        }

        // 协商还款金额
        BigDecimal consultAmt = req.getConsultAmt();
        // 客户剩余未还总额
        BigDecimal totalUnpaidAmt = req.getTotalUnpaidAmt();
        if (consultAmt.compareTo(totalUnpaidAmt) > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协商还款金额不可大于客户剩余未还总额!");
        }
        // 还款计划所有应还金额之和等于协商还款金额
        BigDecimal totalStageAmt = stageInfos.stream().map(stageInfo -> {
                    // 每期应还金额
                    BigDecimal consultAmtStageInfo = stageInfo.getConsultAmt();
                    if (consultAmtStageInfo.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "还款计划每期应还金额必须大于0！");
                    }
                    return consultAmtStageInfo;
                }
        ).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (req.getConsultAmt().compareTo(totalStageAmt) != 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "还款计划所有应还金额之需要等于协商还款金额！");
        }

        // 当案件已存在协商还款时
        String caseNumber = req.getCaseNumber();
        PlcNegotiateRepayment plcNegotiateRepayment = this.getPendingOrSettledConsultRepayment(caseNumber);
        if (plcNegotiateRepayment != null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该案件已添加协商还款，请至调解下的协商还款菜单查看！");
        }

        // 自动留案
        String agreeLeaveCase = req.getAgreeLeaveCase();
        // 【调解截止日期】
        Date medExpiryDate = medCaseInfo.getMedExpiryDate();
        // 取最后一期
        ConsultRepaymentAddReq.StageInfo lastStageInfo = stageInfos.get(stageInfos.size() - 1);
        // 取最后一期的【协商应还日】
        Date consultRepayDate = lastStageInfo.getConsultRepayDate();
        // 【协商应还日】对应月底最后一天
        Date consultRepayDateMonthEnd = DateUtils.getTimeAtEndOfDay(DateUtils.getLastDayOfMonth(consultRepayDate));
        // 判断调解案件的【调解截止日期】是否小于协商还款最后一期【协商应还日】对应自然月的月底。
        boolean isNeedAutoLeaveCase = medExpiryDate.before(consultRepayDateMonthEnd);
        if (isNeedAutoLeaveCase) {
            resp.setAutoLeaveCase(CommonFlag.YES.getCodeStringValue());
            resp.setMedLeaveDate(consultRepayDateMonthEnd);
            // 是否同意自动留案
            return !CommonFlag.YES.getCodeStringValue().equals(agreeLeaveCase);
        }
        return false;
    }

    /**
     * 是否所有协商还款明细结清
     *
     * @param negotiateNo 协商还款编号
     * @return boolean  true-是，false-否
     */
    private boolean isAllConsultRepaymentDetailSettled(String negotiateNo) {
        Condition<PlcNegotiateRepaymentPlan> condition = new Condition<>(PlcNegotiateRepaymentPlan.class);
        condition.and().andEqual(PlcNegotiateRepaymentPlan::getNegotiateNo, negotiateNo)
                .andNotEqual(PlcNegotiateRepaymentPlan::getStatus, MedNegotiateRepaymentStatus.SETTLED.getCode());
        long count = plcNegotiateRepaymentPlanMapper.countByCondition(condition);
        return count == 0;
    }

    /**
     * 组装调解协商还款审批对象
     *
     * @param plcNegotiateRepayment         协商还款
     * @param plcNegotiateRepaymentPlanList 协商还款明细
     * @param resp                          留案响应
     * @param caseInfo                      案件
     * @param medCaseInfo                   调解案件
     * @return MedCaseConsultApprovalBO
     */
    private MedCaseConsultApprovalBO assembleMedCaseConsultApproval(PlcNegotiateRepayment plcNegotiateRepayment,
                                                                    List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList,
                                                                    ConsultRepaymentAddResp resp,
                                                                    CaseInfo caseInfo,
                                                                    MedCaseInfo medCaseInfo) {
        MedCaseConsultApprovalBO medCaseConsultApprovalBO = new MedCaseConsultApprovalBO();
        // 调解案件信息
        medCaseConsultApprovalBO.setMedNo(medCaseInfo.getMedNo());
        medCaseConsultApprovalBO.setChannelCustNo(medCaseInfo.getChannelCustNo());
        medCaseConsultApprovalBO.setApplyName(medCaseInfo.getApplyName());
        medCaseConsultApprovalBO.setRespondentName(caseInfo.getCustomerName());
        medCaseConsultApprovalBO.setMedFilingDate(medCaseInfo.getMedFilingDate());
        medCaseConsultApprovalBO.setMedExpiryDate(medCaseInfo.getMedExpiryDate());
        // 协商还款信息
        medCaseConsultApprovalBO.setConsultAmt(BigDecimalUtil.getString(plcNegotiateRepayment.getNegotiateAmount()));
        medCaseConsultApprovalBO.setExemptionAmt(BigDecimalUtil.getString(plcNegotiateRepayment.getDeductAmount()));
        medCaseConsultApprovalBO.setConsultAmtProportion(BigDecimalUtil.getString(plcNegotiateRepayment.getConsultAmtProportion()) + "%");
        medCaseConsultApprovalBO.setConsultDate(plcNegotiateRepayment.getApplyTime());
        medCaseConsultApprovalBO.setConsultPeriods(plcNegotiateRepayment.getStageNo());
        medCaseConsultApprovalBO.setDescription(plcNegotiateRepayment.getRemark());
        // 协商还款明细
        List<MedCaseConsultApprovalBO.StageInfo> stageInfos = plcNegotiateRepaymentPlanList.stream()
                .map(plcConsultRepaymentDetail -> {
                    MedCaseConsultApprovalBO.StageInfo stageInfo = new MedCaseConsultApprovalBO.StageInfo();
                    stageInfo.setConsultPeriods(plcConsultRepaymentDetail.getStageNo());
                    stageInfo.setConsultRepayDate(plcConsultRepaymentDetail.getRepaymentDate());
                    stageInfo.setConsultAmt(BigDecimalUtil.getString(plcConsultRepaymentDetail.getTotalAmount()));
                    return stageInfo;
                })
                .collect(Collectors.toList());
        medCaseConsultApprovalBO.setStageInfos(stageInfos);
        medCaseConsultApprovalBO.setNegotiateNo(plcNegotiateRepayment.getNegotiateNo());
        // 留案信息
        if (resp != null) {
            medCaseConsultApprovalBO.setAutoLeaveCase(resp.getAutoLeaveCase());
            Date medLeaveDate = resp.getMedLeaveDate();
            medCaseConsultApprovalBO.setMedLeaveDate(medLeaveDate);
            medCaseConsultApprovalBO.setMedLeaveDateDesc(medLeaveDate);
        }
        return medCaseConsultApprovalBO;
    }

    /**
     * 组装协商还款
     *
     * @param negotiateNo 协商还款编号
     * @param req         req
     * @param caseInfo    caseInfo
     * @return PlcNegotiateRepayment
     */
    private PlcNegotiateRepayment assemblePlcNegotiateRepayment(String negotiateNo, ConsultRepaymentAddReq req, CaseInfo caseInfo) {
        // 查询案件
        String caseNumber = req.getCaseNumber();
        // 查询金额
        String uid = caseInfo.getUid();
        BaseUserModel baseUserModel = req.getBaseUserModel();
        // 查询渠道客户号
        String channelCustNo = plcCaseInfoExtMapper.selectChannelCustNoByCaseNumber(caseNumber);
        CaseInfoResp caseInfoResp = this.getCustomerLeftAmt(uid, channelCustNo, baseUserModel.getSelectTenantCode());
        if (caseInfoResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.CALCULATE_TOTAL_UNPAID_AMT_ERROR);
        }
        // 客户剩余未还总额
        BigDecimal totalUnpaidAmt = caseInfoResp.getTotalUnpaidAmount();
        BigDecimal totalUnpaidPrincipal = caseInfoResp.getTotalUnpaidPrincipal();
        if (totalUnpaidAmt == null || totalUnpaidPrincipal == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.CALCULATE_TOTAL_UNPAID_AMT_ERROR);
        }
        // 校验客户剩余未还总额是否与请求参数一致
        if (totalUnpaidAmt.compareTo(req.getTotalUnpaidAmt()) != 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户剩余未还总额已发生改变，请刷新后重新发起！");
        }
        // 客户剩余未还总额、客户剩余未还本金总额均需要大于0
        if (totalUnpaidAmt.compareTo(BigDecimal.ZERO) <= 0 || totalUnpaidPrincipal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.TOTAL_UNPAID_AMT_ZERO_ERROR);
        }
        // 协商还款金额
        BigDecimal consultAmt = req.getConsultAmt();
        // 减免金额: 客户剩余未还总额 - 协商还款金额
        BigDecimal exemptionAmt = totalUnpaidAmt.subtract(consultAmt);
        // 协商还款金额占未还本金比例: 协商还款金额 / 客户剩余未还本金总额
        BigDecimal consultAmtProportion = consultAmt.divide(totalUnpaidPrincipal, 4, RoundingMode.HALF_UP).multiply(BigDecimalUtil.ONE_HUNDRED);
        // 协商还款金额占本金比例必须 >= 60%
        if (consultAmtProportion.compareTo(BigDecimal.valueOf(60)) < 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协商还款金额占未还本金比例必须 >= 60%");
        }
        // 客户名称
        String customerName = caseInfo.getCustomerName();
        Long userId = baseUserModel.getUserId();
        String realName = baseUserModel.getRealName();
        // 组装
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setNegotiateNo(negotiateNo);
        plcNegotiateRepayment.setUid(uid);
        plcNegotiateRepayment.setCaseNumber(caseNumber);
        plcNegotiateRepayment.setName(customerName);
        plcNegotiateRepayment.setLeftAmount(totalUnpaidAmt);
        plcNegotiateRepayment.setNegotiateAmount(consultAmt);
        plcNegotiateRepayment.setDeductAmount(exemptionAmt);
        plcNegotiateRepayment.setStageNo(req.getConsultPeriods());
        plcNegotiateRepayment.setFirstRepaymentDate(req.getFirstRepayDate());
        plcNegotiateRepayment.setNotaryFlag(NotaryFlag.NO_NOTARY.getCode());
        plcNegotiateRepayment.setApplyName(realName);
        plcNegotiateRepayment.setApplyTime(req.getConsultDate());
        plcNegotiateRepayment.setRemark(req.getDescription());
        plcNegotiateRepayment.setStatus(MedNegotiateRepaymentStatus.ARES_APPLY.getCode());
        plcNegotiateRepayment.setOperatorId(userId);
        plcNegotiateRepayment.setConsultAmtProportion(consultAmtProportion);
        plcNegotiateRepayment.setTenantCode(baseUserModel.getSelectTenantCode());
        return plcNegotiateRepayment;
    }

    /**
     * 组装还款计划明细
     *
     * @param stageInfos stageInfos
     * @return List<PlcNegotiateRepaymentPlan>
     */
    private List<PlcNegotiateRepaymentPlan> assemblePlcNegotiateRepaymentPlan(String negotiateNo, List<ConsultRepaymentAddReq.StageInfo> stageInfos) {
        if (CollectionUtils.isEmpty(stageInfos)) {
            return Collections.emptyList();
        }
        return stageInfos.stream().map(stageInfo -> {
            PlcNegotiateRepaymentPlan plcNegotiateRepaymentPlan = new PlcNegotiateRepaymentPlan();
            plcNegotiateRepaymentPlan.setNegotiateNo(negotiateNo);
            plcNegotiateRepaymentPlan.setStageNo(stageInfo.getConsultPeriods());
            plcNegotiateRepaymentPlan.setRepaymentDate(stageInfo.getConsultRepayDate());
            plcNegotiateRepaymentPlan.setTotalAmount(stageInfo.getConsultAmt());
            plcNegotiateRepaymentPlan.setStatus(MedNegotiateRepaymentStatus.ARES_APPLY.getCode());
            return plcNegotiateRepaymentPlan;
        }).collect(Collectors.toList());
    }

    /**
     * 组装协商还款审批信息
     *
     * @param negotiateNo    协商还款编号
     * @param approvalNo     审批编号
     * @param approvalStatus 审批状态
     * @param baseUserModel  baseUserModel
     * @return PlcNegotiateRepaymentAudit
     */
    private PlcNegotiateRepaymentAudit assemblePlcNegotiateRepaymentAudit(String negotiateNo, String approvalNo, String approvalStatus, BaseUserModel baseUserModel) {
        // 用户场景
        UserScene userScene = UserScene.getUserScene(baseUserModel.getDepartmentType());
        // 组装
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        plcNegotiateRepaymentAudit.setNegotiateNo(negotiateNo);
        if (userScene != null) {
            plcNegotiateRepaymentAudit.setUserScene(userScene.getCode());
        }
        plcNegotiateRepaymentAudit.setApprovalNo(approvalNo);
        plcNegotiateRepaymentAudit.setApprovalStatus(approvalStatus);
        return plcNegotiateRepaymentAudit;
    }

    /**
     * 组装协商还款明细更新
     *
     * @param stageInfos 协商还款明细更新信息
     * @return List<PlcNegotiateRepaymentPlan>
     */
    private List<PlcNegotiateRepaymentPlan> assembleUpdateConsultRepaymentDetail(List<ConsultRepaymentUpdateReq.StageInfo> stageInfos) {
        return stageInfos.stream().map(stageInfo -> {
            Long detailId = encryptService.decrypt(stageInfo.getDetailId());
            // 校验
            String repayStatus = stageInfo.getRepayStatus();
            if (!MedNegotiateRepaymentStatus.REPAYMENT_IN_PROGRESS.getCode().equals(repayStatus)
                    && !MedNegotiateRepaymentStatus.SETTLED.getCode().equals(repayStatus)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不允许更为此状态，请重新选择！");
            }
            PlcNegotiateRepaymentPlan updatePlcNegotiateRepaymentPlan = new PlcNegotiateRepaymentPlan();
            updatePlcNegotiateRepaymentPlan.setId(detailId);
            updatePlcNegotiateRepaymentPlan.setStatus(repayStatus);
            return updatePlcNegotiateRepaymentPlan;
        }).collect(Collectors.toList());
    }

    /**
     * 组装协商还款列表查询条件
     *
     * @param req req
     * @return ConsultRepaymentQueryVo
     */
    private ConsultRepaymentQueryVo assembleListQueryVo(ConsultRepaymentListReq req) {
        // 组装
        ConsultRepaymentQueryVo queryVo = negotiateRepaymentConverter.toConsultRepaymentQueryVo(req);
        // 客户姓名
        String customerName = req.getCustomerName();
        if (StringUtils.isNotBlank(customerName)) {
            queryVo.setCustomerName("%" + customerName + "%");
        }
        // 当前用户
        BaseUserModel baseUserModel = req.getBaseUserModel();
        queryVo.setUserId(baseUserModel.getUserId());
        queryVo.setTenantCode(baseUserModel.getSelectTenantCode());
        return queryVo;
    }

    /**
     * 组装协商还款明细-响应
     *
     * @param plcNegotiateRepaymentPlanList 协商还款明细
     * @return List<ConsultRepaymentGetResp.ConsultRepaymentDetailResp>
     */
    private List<ConsultRepaymentGetResp.ConsultRepaymentDetailResp> assembleStageInfoResp(List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList) {
        if (CollectionUtils.isEmpty(plcNegotiateRepaymentPlanList)) {
            return Collections.emptyList();
        }
        return plcNegotiateRepaymentPlanList.stream().map(plcNegotiateRepaymentPlan -> {
            ConsultRepaymentGetResp.ConsultRepaymentDetailResp consultRepaymentDetailResp = new ConsultRepaymentGetResp.ConsultRepaymentDetailResp();
            consultRepaymentDetailResp.setDetailId(encryptService.encrypt(plcNegotiateRepaymentPlan.getId()));
            consultRepaymentDetailResp.setConsultPeriods(plcNegotiateRepaymentPlan.getStageNo());
            consultRepaymentDetailResp.setConsultRepayDate(plcNegotiateRepaymentPlan.getRepaymentDate());
            consultRepaymentDetailResp.setConsultAmt(plcNegotiateRepaymentPlan.getTotalAmount());
            consultRepaymentDetailResp.setRepayStatus(plcNegotiateRepaymentPlan.getStatus());
            consultRepaymentDetailResp.setRepayStatusDesc(MedNegotiateRepaymentStatus.getDescByCode(plcNegotiateRepaymentPlan.getStatus()));
            return consultRepaymentDetailResp;
        }).collect(Collectors.toList());
    }

}