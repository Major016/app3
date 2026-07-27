package cn.caijiajia.aresplus.application.service.negotiate;

import cn.caijiajia.accountingoperation.common.bo.OrderComponentsInfo;
import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialAmountDto;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialDto;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.feignclient.NegotiateRepaymentFeignClient;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.negotiate.NegotiateRepaymentConverter;
import cn.caijiajia.aresplus.application.repository.negotiate.NegotiateRepaymentRepository;
import cn.caijiajia.aresplus.application.repository.notary.NotaryRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.service.caseinfo.CardService;
import cn.caijiajia.aresplus.application.service.loan.LoanService;
import cn.caijiajia.aresplus.application.service.notary.FeatureStoreService;
import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.aresplus.application.service.retry.RetryService;
import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.application.utils.PrivacyUtil;
import cn.caijiajia.aresplus.domain.bo.config.NegotiateConfig;
import cn.caijiajia.aresplus.domain.bo.negotiate.NegotiateRepaymentApprovalBO;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.loancore.NegotiateStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.*;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.model.event.NotaryApplyEvent;
import cn.caijiajia.aresplus.dto.model.event.NotaryApplyResultEvent;
import cn.caijiajia.aresplus.dto.model.event.NotaryCallBackEvent;
import cn.caijiajia.aresplus.dto.req.negotiate.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.resp.negotiate.*;
import cn.caijiajia.aresplus.dto.vo.negotiate.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.magicquery.constant.FeatureIdTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.LoanTermNegotiateItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Iterables;
import com.google.common.eventbus.AsyncEventBus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 协商还款
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class NegotiateRepaymentService {
    @Resource
    private Approval approval;
    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private NegotiateRepaymentApprovalService negotiateRepaymentApprovalService;
    @Resource
    private NotaryService notaryService;
    @Resource
    private FeatureStoreService featureStoreService;
    @Resource
    private LoanService loanService;
    @Resource
    private CardService cardService;
    @Resource
    private RetryService retryService;
    @Resource
    private NegotiateRepaymentSmsService negotiateRepaymentSmsService;
    @Resource
    private NegotiateRepaymentContractService negotiateRepaymentContractService;
    @Resource
    private NegotiateRepaymentRepository negotiateRepaymentRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private NotaryRepository notaryRepository;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Resource
    private PlcNegotiateRepaymentPlanMapper plcNegotiateRepaymentPlanMapper;
    @Resource
    private PlcNegotiateRepaymentAuditMapper plcNegotiateRepaymentAuditMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private Configs configs;
    @Resource
    private OssService ossService;
    @Resource
    private NegotiateRepaymentFeignClient negotiateRepaymentFeignClient;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;
    @Resource(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private NegotiateRepaymentConverter negotiateRepaymentConverter;
    /**
     * 协商还款限制订单：协商还款中、协商还款成功
     */
    private final List<String> NEGOTIATE_LIMIT_STATUS = Arrays.asList(NegotiateRepaymentStatus.INIT.getCode(), NegotiateRepaymentStatus.ARES_APPLY.getCode(), NegotiateRepaymentStatus.ARES_APPLY_SUCCESS.getCode(), NegotiateRepaymentStatus.BPM.getCode(), NegotiateRepaymentStatus.BPM_SUCCESS.getCode(), NegotiateRepaymentStatus.SMS_PUSH.getCode(), NegotiateRepaymentStatus.CONTRACT_SIGN.getCode(), NegotiateRepaymentStatus.NOTARY_APPLY.getCode(), NegotiateRepaymentStatus.NOTARY_SUCCESS.getCode(), NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode(), NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode(), NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode());

    /**
     * 协商还款-申请展示
     *
     * @param req       req
     * @param userModel userModel
     * @return NegotiateRepaymentApplyViewResp
     */
    public NegotiateRepaymentApplyViewResp viewNegotiateRepaymentApply(NegotiateRepaymentApplyViewReq req, UserModel userModel) {
        // req
        String caseNumber = req.getCaseNumber();
        // do
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // 过滤逾期订单
        List<String> overdueOrderNoList = plcLoanInfoMapper.selectOverdueOrderNoByCaseNumber(caseNumber);
        if (CollectionUtils.isEmpty(overdueOrderNoList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户没有符合“可协商还款”的订单！");
        }
        log.info("negotiate overdueOrderNoList:{}", overdueOrderNoList);
        // 过滤协商还款限制中的订单
        List<String> inNegotiateOrderNoList = plcNegotiateRepaymentMapper.selectOrderNoByOrderNoAndStatus(overdueOrderNoList, NEGOTIATE_LIMIT_STATUS);
        log.info("negotiate inNegotiateOrderNoList:{}", inNegotiateOrderNoList);
        overdueOrderNoList.removeAll(inNegotiateOrderNoList);
        if (CollectionUtils.isEmpty(overdueOrderNoList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户没有符合“可协商还款”的订单！");
        }
        // 过滤出支持协商还款的订单
        overdueOrderNoList = overdueOrderNoList.parallelStream().filter(this::isNegotiateRepaymentOrder).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(overdueOrderNoList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户没有符合“可协商还款”的订单！");
        }
        // 赋强公证中的订单
        List<String> inNotaryOrderNoList = notaryRepository.selectInNotaryOrderNoList(overdueOrderNoList);
        log.info("negotiate inNotaryOrderNoList:{}", inNotaryOrderNoList);
        List<NegotiateRepaymentOrderVO> orders = overdueOrderNoList.parallelStream().map(orderNo -> {
            // 赋强公证标识
            boolean isNotaryOrder = notaryService.isNotaryOrder(orderNo);
            NegotiateRepaymentOrderVO negotiateRepaymentOrderVO = new NegotiateRepaymentOrderVO();
            negotiateRepaymentOrderVO.setOrderNo(orderNo);
            negotiateRepaymentOrderVO.setSupportNotary(isNotaryOrder);
            negotiateRepaymentOrderVO.setInNotary(inNotaryOrderNoList.contains(orderNo));
            return negotiateRepaymentOrderVO;
        }).collect(Collectors.toList());
        // resp
        NegotiateRepaymentApplyViewResp resp = new NegotiateRepaymentApplyViewResp();
        resp.setCaseNumber(caseNumber);
        resp.setName(caseInfo.getCustomerName());
        resp.setOrders(orders);
        return resp;
    }

    /**
     * 协商还款-试算订单
     *
     * @param req       req
     * @param userModel userModel
     * @return NegotiateRepaymentTrailOrderResp
     */
    public NegotiateRepaymentTrailOrderResp trialNegotiateRepaymentOrder(NegotiateRepaymentTrailOrderReq req, UserModel userModel) {
        // req
        String caseNumber = req.getCaseNumber();
        String orderNo = req.getOrderNo();
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // do
        NegotiateRepaymentTrialReq negotiateRepaymentTrialReq = new NegotiateRepaymentTrialReq();
        negotiateRepaymentTrialReq.setUid(caseInfo.getUid());
        negotiateRepaymentTrialReq.setOrderNo(orderNo);
        negotiateRepaymentTrialReq.setHandleId(userModel.getUserId());
        negotiateRepaymentTrialReq.setInternalHandleId(userRepository.getInternalUserUid(userModel));
        NegotiateRepayTrialAmountResp negotiateRepayTrialAmountResp = negotiateRepaymentFeignClient.negotiateRepayTrialAmount(negotiateRepaymentTrialReq);
        if (negotiateRepayTrialAmountResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "试算异常！");
        }
        String code = negotiateRepayTrialAmountResp.getCode();
        String msg = negotiateRepayTrialAmountResp.getMsg();
        if (!NegotiateRepaymentResultEnum.SUCCESS.getCode().equals(code)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, msg);
        }
        NegotiateRepayTrialAmountDto data = negotiateRepayTrialAmountResp.getData();
        if (data == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "试算异常！");
        }
        List<Integer> negotiateStages = data.getNegotiateStages();
        if (CollectionUtils.isEmpty(negotiateStages)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "试算异常！");
        }
        // resp
        List<NegotiateRepaymentOrderPlanVO> orderPlans = negotiateStages.stream().map(negotiateStage -> {
            NegotiateRepaymentOrderPlanVO negotiateRepaymentOrderPlanVO = new NegotiateRepaymentOrderPlanVO();
            negotiateRepaymentOrderPlanVO.setStageNo(negotiateStage);
            return negotiateRepaymentOrderPlanVO;
        }).collect(Collectors.toList());
        NegotiateRepaymentTrailOrderResp resp = new NegotiateRepaymentTrailOrderResp();
        resp.setLeftAmount(PriceFormatUtils.transformRmb(data.getLeftAmount()));
        resp.setMinNegotiateAmount(PriceFormatUtils.transformRmb(data.getMinNegotiateAmount()));
        resp.setMaxNegotiateAmount(PriceFormatUtils.transformRmb(data.getMaxNegotiateAmount()));
        resp.setOrderPlans(orderPlans);
        resp.setMaxFirstRepaymentDate(data.getFirstRepaymentDate());
        return resp;
    }

    /**
     * 协商还款-试算分期
     *
     * @param req       req
     * @param userModel userModel
     * @return NegotiateRepaymentTrailOrderPlanResp
     */
    public NegotiateRepaymentTrailOrderPlanResp trialNegotiateRepaymentPlan(NegotiateRepaymentTrailOrderPlanReq req, UserModel userModel) {
        // req
        String caseNumber = req.getCaseNumber();
        String orderNo = req.getOrderNo();
        BigDecimal negotiateAmount = req.getNegotiateAmount();
        Integer negotiateStage = req.getNegotiateStage();
        Date firstRepaymentDate = req.getFirstRepaymentDate();
        // do
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        NegotiateRepaymentTrialReq negotiateRepaymentTrialReq = new NegotiateRepaymentTrialReq();
        negotiateRepaymentTrialReq.setUid(caseInfo.getUid());
        negotiateRepaymentTrialReq.setOrderNo(orderNo);
        negotiateRepaymentTrialReq.setNegotiateAmount(PriceFormatUtils.getIntegerFormatValue(negotiateAmount));
        negotiateRepaymentTrialReq.setNegotiateStage(negotiateStage);
        negotiateRepaymentTrialReq.setFirstRepaymentDate(firstRepaymentDate);
        negotiateRepaymentTrialReq.setHandleId(userModel.getUserId());
        negotiateRepaymentTrialReq.setInternalHandleId(userRepository.getInternalUserUid(userModel));
        NegotiateRepayTrialResp negotiateRepayTrialResp = negotiateRepaymentFeignClient.negotiateRepayTrialPlan(negotiateRepaymentTrialReq);
        if (negotiateRepayTrialResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "试算异常！");
        }
        String code = negotiateRepayTrialResp.getCode();
        String msg = negotiateRepayTrialResp.getMsg();
        if (!NegotiateRepaymentResultEnum.SUCCESS.getCode().equals(code)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, msg);
        }
        NegotiateRepayTrialDto data = negotiateRepayTrialResp.getData();
        if (data == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "试算异常！");
        }
        List<NegotiateRepayTrialDto.NegotiateStagePlanInfo> negotiateStagePlanList = data.getNegotiateStagePlan();
        if (CollectionUtils.isEmpty(negotiateStagePlanList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "试算异常！");
        }
        List<NegotiateRepaymentOrderPlanVO> negotiateRepaymentOrderPlanVOList = negotiateStagePlanList.stream().map(negotiationStagePlan -> {
            NegotiateRepaymentOrderPlanVO negotiateRepaymentOrderPlanVO = new NegotiateRepaymentOrderPlanVO();
            negotiateRepaymentOrderPlanVO.setStageNo(negotiationStagePlan.getStageNo());
            negotiateRepaymentOrderPlanVO.setTotalAmount(PriceFormatUtils.transformRmb(negotiationStagePlan.getTotalAmount()));
            negotiateRepaymentOrderPlanVO.setRepaymentDate(negotiationStagePlan.getRepaymentDate());
            return negotiateRepaymentOrderPlanVO;
        }).collect(Collectors.toList());
        // resp
        NegotiateRepaymentTrailOrderPlanResp resp = new NegotiateRepaymentTrailOrderPlanResp();
        resp.setOrderPlans(negotiateRepaymentOrderPlanVOList);
        return resp;
    }

    /**
     * 协商还款-申请文件上传
     *
     * @param req       req
     * @param userModel userModel
     * @return NegotiateRepaymentUploadResp
     */
    public NegotiateRepaymentUploadResp uploadNegotiateRepayment(NegotiateRepaymentUploadReq req, UserModel userModel) {
        // req
        byte[] file = req.getFile();
        String fileName = req.getFileName();
        String fileContentType = req.getFileContentType();
        // do
        // 新文件名称
        String newFileName = IdGenerator.randomUUID();
        // 新文件路径
        String fileOssPath = Constants.NEGOTIATE_FOLDER_NAME;
        boolean uploadResult;
        try {
            uploadResult = ossService.uploadFile(bucketName, fileOssPath, newFileName, new ByteArrayInputStream(file), fileContentType);
        } catch (Exception e) {
            log.info("negotiate upload fail,fileName:{},userId:{}", fileName, userModel.getUserId());
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        if (!uploadResult) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(FileCategoryEnum.NEGOTIATE_REPAYMENT.getCode());
        plcCollectionFileInfo.setFileName(fileName);
        plcCollectionFileInfo.setFilePath(fileOssPath + Constants.SEPARATOR + newFileName);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
        Long id = plcCollectionFileInfo.getId();
        log.info("negotiate upload suc,fileId:{},userId:{}", id, userModel.getUserId());
        // resp
        NegotiateRepaymentUploadResp resp = new NegotiateRepaymentUploadResp();
        resp.setFileId(id);
        return resp;
    }

    /**
     * 协商还款-尝试申请提交
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    public CommonResult<?> trySubmitNegotiateRepayment(NegotiateRepaymentSubmitReq req, UserModel userModel) {
        String orderNo = req.getOrderNo();
        String key = RedisLockKey.NEGOTIATE_REPAYMENT.getCode() + orderNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,orderNo:{}", orderNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "操作过于频繁，请稍后重试！");
        }
        try {
            this.checkBeforeNegotiateRepayment(req);
            this.submitNegotiateRepayment(req, userModel);
            return CommonResultUtil.success();
        } catch (CjjClientException e) {
            log.warn("warn,orderNo:{}", orderNo, e);
            throw e;
        } catch (Exception e) {
            log.error("error,orderNo:{}", orderNo, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "操作失败，请稍后重试！");
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 协商还款-申请提交校验
     *
     * @param req req
     */
    public void checkBeforeNegotiateRepayment(NegotiateRepaymentSubmitReq req) {
        // 过滤不支持协商还款的订单
        String caseNumber = req.getCaseNumber();
        String orderNo = req.getOrderNo();
        boolean isNotOverdueOrder = plcLoanInfoMapper.countOverdueOrderNoByCaseNumberAndOrderNo(caseNumber, orderNo) == 0;
        if (isNotOverdueOrder) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此订单非入逾订单，请勿发起！");
        }
        if (!this.isNegotiateRepaymentOrder(orderNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此订单非协商还款订单，请勿发起！");
        }
        // 过滤协商还款中的订单
        Condition<PlcNegotiateRepayment> negotiateRepaymentCondition = new Condition<>(PlcNegotiateRepayment.class);
        negotiateRepaymentCondition.and().andEqual(PlcNegotiateRepayment::getOrderNo, orderNo).andIn(PlcNegotiateRepayment::getStatus, NEGOTIATE_LIMIT_STATUS);
        long count = plcNegotiateRepaymentMapper.countByCondition(negotiateRepaymentCondition);
        if (count > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此订单协商还款中或已发起过，请勿重复发起！");
        }
        if (req.getNotaryChooseFlag()) {
            // 过滤不支持赋强公证的订单
            if (!notaryService.isNotaryOrder(orderNo)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此订单非赋强公证订单，请勿发起！");
            }
            // 过滤赋强公证中的订单
            List<String> notaryOrderNoList = notaryRepository.selectInNotaryOrderNoList(Collections.singletonList(orderNo));
            if (CollectionUtils.isNotEmpty(notaryOrderNoList)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此订单赋强公证中或已发起过，请勿重复发起！");
            }
        }
        // 文件Id校验
        List<Long> fileIdList = req.getFileIds();
        if (CollectionUtils.isNotEmpty(fileIdList)) {
            Condition<PlcCollectionFileInfo> fileInfoCondition = new Condition<>(PlcCollectionFileInfo.class);
            fileInfoCondition.and().andIn(PlcCollectionFileInfo::getId, fileIdList).andEqual(PlcCollectionFileInfo::getCategory, FileCategoryEnum.NEGOTIATE_REPAYMENT.getCode()).andIsNull(PlcCollectionFileInfo::getUnionId);
            count = plcCollectionFileInfoMapper.countByCondition(fileInfoCondition);
            if (count != fileIdList.size()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "上传附件异常，请全部删除后重新上传！");
            }
        }
    }

    /**
     * 协商还款-申请提交
     *
     * @param req       req
     * @param userModel userModel
     */
    public void submitNegotiateRepayment(NegotiateRepaymentSubmitReq req, UserModel userModel) {
        // do
        String caseNumber = req.getCaseNumber();
        List<Long> fileIdList = req.getFileIds();
        List<NegotiateRepaymentOrderPlanReq> orderPlans = req.getOrderPlans();
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        UserScene userScene = UserScene.getUserScene(userModel.getDepartmentType());
        if (userScene == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前用户催收场景不支持协商还款！");
        }
        // assemble
        PlcNegotiateRepayment plcNegotiateRepayment = this.assembleNegotiateRepayment(req, caseInfo, userModel);
        String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
        List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList = this.assembleNegotiateRepaymentPlan(negotiateNo, orderPlans);
        String userUid = userRepository.getInternalUserUid(userModel);
        // ao apply
        OrderComponentsInfo orderComponentsInfo = this.negotiateRepaymentApply(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, userModel.getUserId(), userUid);
        try {
            // 组装订单成分
            this.assembleOrderAmountComponent(plcNegotiateRepayment, orderComponentsInfo);
            // save db
            negotiateRepaymentRepository.saveNegotiateRepayment(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, fileIdList);
            // by scene approval
            switch (userScene) {
                case INNER:
                    // bpm approval
                    log.info("negotiate startBpmProcess-start,negotiateNo:{}", negotiateNo);
                    String bpmNo = negotiateRepaymentApprovalService.startBpmProcess(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, userModel.getRealName(), userUid);
                    negotiateRepaymentRepository.saveWhenBpmAudit(negotiateNo, userScene, bpmNo);
                    log.info("negotiate startBpmProcess-end,negotiateNo:{}", negotiateNo);
                    break;
                case OUTER:
                    // approval
                    log.info("negotiate startApproval-start,negotiateNo:{}", negotiateNo);
                    ApprovalResultResp approvalResultResp = negotiateRepaymentApprovalService.startApproval(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, userModel);
                    String approvalStatus = ApplyStatus.PASS.name().equals(approvalResultResp.getApplyStatus()) ? NegotiateRepaymentApprovalStatus.SUCCESS.getCode() : null;
                    negotiateRepaymentRepository.saveWhenAresApprovalAudit(negotiateNo, userScene, approvalResultResp.getApplyNo(), approvalStatus);
                    // auto approval pass
                    this.tryAfterApproval(approvalResultResp);
                    log.info("negotiate startApproval-end,negotiateNo:{}", negotiateNo);
                    break;
                default:
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前用户催收场景不支持协商还款！");
            }
        } catch (Exception e) {
            this.tryNegotiateRepaymentCancel(negotiateNo);
            throw e;
        }
    }

    /**
     * 提交AO协商还款
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @param userId                        userId
     * @param userUid                       userUid
     * @return OrderComponentsInfo 调整订单成分
     */
    private OrderComponentsInfo negotiateRepaymentApply(PlcNegotiateRepayment plcNegotiateRepayment, List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList, Long userId, String userUid) {
        BigDecimal leftAmount = plcNegotiateRepayment.getLeftAmount();
        String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
        String orderNo = plcNegotiateRepayment.getOrderNo();
        // 分期
        List<NegotiateRepayTrialDto.NegotiateStagePlanInfo> negotiateStagePlanList = plcNegotiateRepaymentPlanList.stream().map(orderPlan -> {
            NegotiateRepayTrialDto.NegotiateStagePlanInfo negotiateStagePlan = new NegotiateRepayTrialDto.NegotiateStagePlanInfo();
            negotiateStagePlan.setStageNo(orderPlan.getStageNo());
            negotiateStagePlan.setTotalAmount(PriceFormatUtils.getIntegerFormatValue(orderPlan.getTotalAmount()));
            negotiateStagePlan.setRepaymentDate(orderPlan.getRepaymentDate());
            return negotiateStagePlan;
        }).collect(Collectors.toList());
        // 申请
        NegotiateRepayApplyReq negotiateRepayApplyReq = new NegotiateRepayApplyReq();
        negotiateRepayApplyReq.setUid(plcNegotiateRepayment.getUid());
        negotiateRepayApplyReq.setOrderNo(orderNo);
        negotiateRepayApplyReq.setNegotiateAmount(PriceFormatUtils.getIntegerFormatValue(plcNegotiateRepayment.getNegotiateAmount()));
        negotiateRepayApplyReq.setNegotiateStage(plcNegotiateRepayment.getStageNo());
        negotiateRepayApplyReq.setFirstRepaymentDate(plcNegotiateRepayment.getFirstRepaymentDate());
        negotiateRepayApplyReq.setBizSerial(negotiateNo);
        negotiateRepayApplyReq.setHandleId(userId);
        negotiateRepayApplyReq.setInternalHandleId(userUid);
        negotiateRepayApplyReq.setLeftAmount(PriceFormatUtils.getIntegerFormatValue(leftAmount));
        negotiateRepayApplyReq.setNegotiateStagePlan(negotiateStagePlanList);
        log.info("negotiate apply start,negotiateNo:{},req:{}", negotiateNo, JsonUtil.writeValueAsString(negotiateRepayApplyReq));
        NegotiateRepayApplyResp negotiateRepayApplyResp = retryService.retryCallWhenFeignTimeOut(() -> negotiateRepaymentFeignClient.negotiateRepayApply(negotiateRepayApplyReq), this.getRetryTimes());
        log.info("negotiate apply end,negotiateNo:{},resp:{}", negotiateNo, JsonUtil.writeValueAsString(negotiateRepayApplyResp));
        // 响应是否成功
        if (negotiateRepayApplyResp == null) {
            // cancel
            this.tryNegotiateRepaymentCancel(negotiateNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "发起协商还款申请请求超时，请稍后重试！");
        }
        String code = negotiateRepayApplyResp.getCode();
        if (!NegotiateRepaymentResultEnum.SUCCESS.getCode().equals(code)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, negotiateRepayApplyResp.getMsg());
        }
        // 响应数据是否完整
        List<OrderComponentsInfo> orderComponentsInfos = negotiateRepayApplyResp.getOrderComponentsInfos();
        if (CollectionUtils.isEmpty(orderComponentsInfos)) {
            // cancel
            this.tryNegotiateRepaymentCancel(negotiateNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "金额成分数据缺失，请稍后重试！");
        }
        Optional<OrderComponentsInfo> orderComponentsInfoOptional = orderComponentsInfos.stream()
                .filter(orderComponentsInfo -> orderNo.equals(orderComponentsInfo.getOrderNo())).findFirst();
        if (!orderComponentsInfoOptional.isPresent()) {
            // cancel
            this.tryNegotiateRepaymentCancel(negotiateNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "金额成分数据缺失，请稍后重试！");
        }
        OrderComponentsInfo orderComponentsInfo = orderComponentsInfoOptional.get();
        if (CollectionUtils.isEmpty(orderComponentsInfo.getAdjustComponentInfos())) {
            // cancel
            this.tryNegotiateRepaymentCancel(negotiateNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "金额成分数据缺失，请稍后重试！");
        }
        log.info("negotiate apply,negotiateNo:{},req:{},resp:{}", negotiateNo, JsonUtil.writeValueAsString(negotiateRepayApplyReq), negotiateRepayApplyResp);
        return orderComponentsInfo;
    }

    /**
     * 协商还款-审批后
     *
     * @param resp resp
     */
    public void tryAfterApproval(ApprovalResultResp resp) {
        String applyCategory = resp.getApplyCategory();
        if (!ApplyCategory.NEGOTIATE_REPAYMENT.name().equals(applyCategory)) {
            log.error("not negotiate case,resp:{}", resp);
            return;
        }
        String applyStatus = resp.getApplyStatus();
        if (ApplyStatus.PENDING.name().equals(applyStatus)) {
            log.info("approval pending,resp:{}", resp);
            return;
        }
        String applyNo = resp.getApplyNo();
        ApprovalDetailResp approvalDetailResp = approval.getApproval(applyNo);
        if (approvalDetailResp == null) {
            log.error("resp is null,resp:{}", resp);
            return;
        }
        String data = approvalDetailResp.getData();
        NegotiateRepaymentApprovalBO negotiateRepaymentApprovalBO = JsonUtil.readValue(data, new TypeReference<NegotiateRepaymentApprovalBO>() {
        });
        if (negotiateRepaymentApprovalBO == null) {
            log.error("data is null,resp:{},data:{}", resp, data);
            return;
        }
        String negotiateNo = negotiateRepaymentApprovalBO.getNegotiateNo();
        String key = RedisLockKey.NEGOTIATE_REPAYMENT_BPM.getCode() + negotiateNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,applyNo:{},negotiateNo:{}", applyNo, negotiateNo);
            return;
        }
        try {
            // 幂等
            Condition<PlcNegotiateRepayment> plcNegotiateRepaymentCondition = new Condition<>(PlcNegotiateRepayment.class);
            plcNegotiateRepaymentCondition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo).andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.ARES_APPLY.getCode());
            long row = plcNegotiateRepaymentMapper.countByCondition(plcNegotiateRepaymentCondition);
            if (row == 0) {
                return;
            }
            // 更新协商还款状态
            if (ApplyStatus.REJECT.name().equals(applyStatus) || ApplyStatus.OVERDUE.name().equals(applyStatus)) {
                negotiateRepaymentRepository.updateApprovalStatus(negotiateNo, NegotiateRepaymentStatus.ARES_APPLY_FAIL.getCode(), NegotiateRepaymentApprovalStatus.FAIL.getCode(), "审批失败");
                this.tryNegotiateRepaymentCancel(negotiateNo);
                return;
            }
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                // bpm approval
                Long applyUserId = approvalDetailResp.getApplyUserId();
                PlcUser plcUser = plcUserMapper.getLeaderByUserId(applyUserId);
                if (plcUser == null) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "leader user is null");
                }
                PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
                List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList = plcNegotiateRepaymentPlanMapper.selectByNegotiateNo(negotiateNo);
                String bpmNo = negotiateRepaymentApprovalService.startBpmProcess(plcNegotiateRepayment, plcNegotiateRepaymentPlanList, plcUser.getRealName(), plcUser.getUserUid());
                negotiateRepaymentRepository.updateBpmNoWhenApprovalSuccess(negotiateNo, bpmNo);
            }
        } catch (CjjClientException e) {
            log.warn("check fail,applyNo:{},negotiateNo:{}", applyNo, negotiateNo, e);
            throw e;
        } catch (Exception e) {
            log.error("error,applyNo:{},negotiateNo:{}", applyNo, negotiateNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 协商还款-Bpm审批后
     *
     * @param bpmNo  bpmNo
     * @param status status
     */
    public void tryBpmAfterApproval(String bpmNo, String status) {
        NegotiateRepaymentApprovalStatus negotiateRepaymentApprovalStatus = NegotiateRepaymentApprovalStatus.getByBpmStatus(status);
        if (negotiateRepaymentApprovalStatus == null) {
            log.warn("status unKnow,bpmNo:{},status:{}", bpmNo, status);
            return;
        }
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = plcNegotiateRepaymentAuditMapper.selectByBpmNo(bpmNo);
        if (plcNegotiateRepaymentAudit == null) {
            log.warn("plcNegotiateRepaymentAudit is null,bpmNo:{},status:{}", bpmNo, status);
            return;
        }
        String negotiateNo = plcNegotiateRepaymentAudit.getNegotiateNo();
        if (NegotiateRepaymentApprovalStatus.FAIL.equals(negotiateRepaymentApprovalStatus)) {
            int row = negotiateRepaymentRepository.updateBpmStatus(negotiateNo, NegotiateRepaymentStatus.BPM_FAIL.getCode(), negotiateRepaymentApprovalStatus.getCode(), "审批失败");
            if (row == 0) {
                return;
            }
            this.tryNegotiateRepaymentCancel(negotiateNo);
            return;
        }
        if (NegotiateRepaymentApprovalStatus.SUCCESS.equals(negotiateRepaymentApprovalStatus)) {
            int row = negotiateRepaymentRepository.updateBpmStatus(negotiateNo, NegotiateRepaymentStatus.SMS_PUSH.getCode(), negotiateRepaymentApprovalStatus.getCode(), null);
            if (row == 0) {
                return;
            }
            // 发送协商还款协议签署短信
            try {
                negotiateRepaymentSmsService.sendContractSignSms(negotiateNo);
            } catch (Exception e) {
                log.error("send sms fail,negotiateNo:{}", negotiateNo, e);
            }
        }
    }

    /**
     * 协议签署后-尝试发起赋强公证
     *
     * @param contractCreatedRespV2 协议签署结果
     */
    public void tryNotaryAfterContractSign(ContractCreatedRespV2 contractCreatedRespV2) {
        Boolean block = contractCreatedRespV2.getBlock();
        // 是否阻塞：true 阻塞，即还未签署成功 false 不阻塞，即签署成功或协议默认成功，无需阻塞用户
        if (block == null || block) {
            log.info("contract not sign,resp:{}", contractCreatedRespV2);
            return;
        }
        List<ContractCreatedRespV2.SnapshotResp> snapshotRespList = contractCreatedRespV2.getSnapshotRespList();
        if (CollectionUtils.isEmpty(snapshotRespList)) {
            log.info("contract snapshotRespList is null,resp:{}", contractCreatedRespV2);
            return;
        }
        List<String> bizSerial = snapshotRespList.stream().map(ContractCreatedRespV2.SnapshotResp::getBizSerial).distinct().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bizSerial)) {
            log.info("contract bizSerial is null,resp:{}", contractCreatedRespV2);
            return;
        }
        List<PlcNegotiateRepayment> plcNegotiateRepaymentList = plcNegotiateRepaymentMapper.selectByNegotiateNos(bizSerial);
        if (CollectionUtils.isEmpty(plcNegotiateRepaymentList)) {
            log.info("not negotiate,bizSerial:{}", bizSerial);
            return;
        }
        plcNegotiateRepaymentList.forEach(plcNegotiateRepayment -> {
            String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
            try {
                Integer notaryFlag = plcNegotiateRepayment.getNotaryFlag();
                // 无赋强公证
                if (NotaryFlag.NO_NOTARY.getCode().equals(notaryFlag)) {
                    // 更新协议签署成功
                    int row = negotiateRepaymentRepository.updateNegotiateRepaymentStatus(plcNegotiateRepayment.getId(), NegotiateRepaymentStatus.SMS_PUSH.getCode(), NegotiateRepaymentStatus.CONTRACT_SIGN.getCode());
                    log.info("negotiate contract sign suc,negotiateNo:{},row:{}", negotiateNo, row);
                    if (row == 0) {
                        return;
                    }
                    // 直接发起AO确认
                    this.negotiateRepayConfirm(plcNegotiateRepayment);
                    return;
                }
                // 需赋强公证
                if (NotaryFlag.WAIT.getCode().equals(notaryFlag)) {
                    // 更新状态
                    Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
                    condition.and().andEqual(PlcNegotiateRepayment::getId, plcNegotiateRepayment.getId()).andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.SMS_PUSH.getCode());
                    PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
                    updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NOTARY_APPLY.getCode());
                    updatePlcNegotiateRepayment.setNotaryFlag(NotaryFlag.NOTARY_ING.getCode());
                    int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
                    log.info("negotiate contract signed,negotiateNo:{},row:{}", negotiateNo, row);
                    if (row == 0) {
                        return;
                    }
                    // 发起赋强公证
                    String applyName = plcNegotiateRepayment.getApplyName();
                    PlcUser plcUser = plcUserMapper.findByRealName(applyName);
                    NotaryApplyEvent notaryApplyEvent = new NotaryApplyEvent();
                    notaryApplyEvent.setBizSerialNo(IdGenerator.randomUUID());
                    notaryApplyEvent.setNegotiateNo(negotiateNo);
                    notaryApplyEvent.setUserId(plcUser.getId());
                    asyncEventBus.post(notaryApplyEvent);
                    log.info("negotiate notary apply,negotiateNo:{},event:{}", negotiateNo, notaryApplyEvent);
                }
            } catch (Exception e) {
                log.error("contract error,negotiateNo:{}", negotiateNo, e);
            }
        });
    }

    /**
     * 赋强公证申请结果
     *
     * @param event event
     */
    public void notaryApplyResult(NotaryApplyResultEvent event) {
        String status = event.getStatus();
        String notaryNegotiateNo = event.getNotaryNegotiateNo();
        String negotiateNo = event.getNegotiateNo();
        String description = event.getDescription();
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo).andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.NOTARY_APPLY.getCode());
        PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
        if (Constants.SUCCESS.equals(status)) {
            updatePlcNegotiateRepayment.setNotaryNegotiateNo(notaryNegotiateNo);
            int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
            log.info("negotiate apply result,negotiateNo:{},row:{}", negotiateNo, row);
            return;
        }
        updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode());
        updatePlcNegotiateRepayment.setNotaryFlag(NotaryFlag.FAIL.getCode());
        updatePlcNegotiateRepayment.setFailReason(description);
        int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
        log.info("negotiate apply result,negotiateNo:{},row:{}", negotiateNo, row);
    }

    /**
     * 赋强公证CallBack
     *
     * @param event event
     */
    public void notaryCallBack(NotaryCallBackEvent event) {
        String status = event.getStatus();
        String notaryNegotiateNo = event.getNotaryNegotiateNo();
        String description = event.getDescription();
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNotaryNegotiateNo(notaryNegotiateNo);
        if (plcNegotiateRepayment == null) {
            log.error("plcNegotiateRepayment is null,notaryNegotiateNo:{}", notaryNegotiateNo);
            return;
        }
        String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getId, plcNegotiateRepayment.getId()).andIn(PlcNegotiateRepayment::getStatus, Arrays.asList(NegotiateRepaymentStatus.NOTARY_APPLY.getCode(), NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode()));
        PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
        if (Constants.SUCCESS.equals(status)) {
            updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NOTARY_SUCCESS.getCode());
            updatePlcNegotiateRepayment.setNotaryFlag(NotaryFlag.SIGN.getCode());
            int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
            log.info("negotiate notary suc,negotiateNo:{},row:{}", negotiateNo, row);
            if (row == 0) {
                log.error("negotiate notary suc but update fail,negotiateNo:{},row:{}", negotiateNo, row);
                return;
            }
            // 协商还款确认
            this.negotiateRepayConfirm(plcNegotiateRepayment);
            return;
        }
        updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode());
        updatePlcNegotiateRepayment.setNotaryFlag(NotaryFlag.FAIL.getCode());
        updatePlcNegotiateRepayment.setFailReason(description);
        int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
        log.info("negotiate notary fail,negotiateNo:{},row:{}", negotiateNo, row);
        if (row == 0) {
            log.error("negotiate notary suc but update fail,negotiateNo:{},row:{}", negotiateNo, row);
        }
    }

    /**
     * 协商还款确认
     *
     * @param plcNegotiateRepayment 协商还款申请
     */
    private void negotiateRepayConfirm(PlcNegotiateRepayment plcNegotiateRepayment) {
        String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
        NegotiateRepayConfirmReq negotiateRepayConfirmReq = new NegotiateRepayConfirmReq();
        negotiateRepayConfirmReq.setBizSerial(negotiateNo);
        String status;
        String msg = null;
        NegotiateRepayConfirmResp negotiateRepayConfirmResp;
        try {
            negotiateRepayConfirmResp = retryService.retryCallWhenFeignTimeOut(() -> negotiateRepaymentFeignClient.negotiateRepayConfirm(negotiateRepayConfirmReq), this.getRetryTimes());
            if (negotiateRepayConfirmResp == null) {
                msg = "发起协商还款确认请求超时";
                status = NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode();
                log.info("negotiate confirmResp is null,negotiateNo:{}", negotiateNo);
            } else {
                String code = negotiateRepayConfirmResp.getCode();
                if (NegotiateRepaymentResultEnum.SUCCESS.getCode().equals(code)) {
                    status = NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode();
                } else {
                    status = NegotiateRepaymentStatus.NEGOTIATE_FAIL.getCode();
                    msg = negotiateRepayConfirmResp.getMsg();
                }
            }
        } catch (Exception e) {
            log.error("negotiate confirm error,negotiateNo:{}", negotiateNo, e);
            msg = "发起协商还款确认请求异常";
            status = NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode();
        }
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getId, plcNegotiateRepayment.getId()).andIn(PlcNegotiateRepayment::getStatus, Arrays.asList(NegotiateRepaymentStatus.CONTRACT_SIGN.getCode(), NegotiateRepaymentStatus.NOTARY_SUCCESS.getCode()));
        PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
        updatePlcNegotiateRepayment.setStatus(status);
        if (msg != null) {
            updatePlcNegotiateRepayment.setFailReason(msg);
        }
        int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
        log.info("negotiate confirm,negotiateNo:{},row:{}", negotiateNo, row);
        // 发送协商还款成功短信
        if (row > 0 && NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode().equals(status)) {
            negotiateRepaymentSmsService.trySendNegotiateConfirmSucMsg(plcNegotiateRepayment);
        }
    }

    /**
     * 协商还款-确认结果
     *
     * @param negotiateNo  negotiateNo
     * @param targetStatus targetStatus
     * @param desc         desc
     */
    public void tryAfterNegotiateConfirm(String negotiateNo, String targetStatus, String desc) {
        NegotiateStatus negotiateStatus = NegotiateStatus.getByCode(targetStatus);
        if (negotiateStatus == null) {
            log.error("negotiate confirm result unKnow targetStatus,negotiateNo:{}", negotiateNo);
            // 日志告警
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("negotiateNo", negotiateNo);
            jsonMap.put("targetStatus", targetStatus);
            MetricsLogger.logJson(Constants.ARESPLUS_NEGOTIATE_STATUS_ERROR_KEY, jsonMap);
            return;
        }
        PlcNegotiateRepayment updatePlcNegotiateRepayment;
        String sourceStatus;
        switch (negotiateStatus) {
            case C:
                sourceStatus = NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode();
                updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
                updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.OVERTIME.getCode());
                if (StringUtils.isNotBlank(desc)) {
                    updatePlcNegotiateRepayment.setFailReason(desc);
                }
                break;
            case F:
                sourceStatus = NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode();
                updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
                updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NEGOTIATE_FAIL.getCode());
                if (StringUtils.isNotBlank(desc)) {
                    updatePlcNegotiateRepayment.setFailReason(desc);
                }
                break;
            case S:
                sourceStatus = NegotiateRepaymentStatus.NEGOTIATE_APPLY.getCode();
                updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
                updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode());
                break;
            case R:
                sourceStatus = NegotiateRepaymentStatus.NEGOTIATE_SUCCESS.getCode();
                updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
                updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.REVOKE.getCode());
                break;
            default:
                log.error("negotiate confirm result unknow targetStatus,negotiateNo:{}", negotiateNo);
                // 日志告警
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("negotiateNo", negotiateNo);
                jsonMap.put("targetStatus", targetStatus);
                MetricsLogger.logJson(Constants.ARESPLUS_NEGOTIATE_STATUS_ERROR_KEY, jsonMap);
                return;
        }
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, sourceStatus);
        int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
        if (row > 0) {
            log.info("negotiate confirm result,negotiateNo:{},row:{}", negotiateNo, row);
            return;
        }
        log.error("negotiate confirm result,negotiateNo:{},row:{}", negotiateNo, row);
        // 日志告警
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("negotiateNo", negotiateNo);
        jsonMap.put("sourceStatus", sourceStatus);
        jsonMap.put("targetStatus", targetStatus);
        MetricsLogger.logJson(Constants.ARESPLUS_NEGOTIATE_STATUS_ERROR_KEY, jsonMap);
    }

    /**
     * 协商还款批量取消&发送短信
     *
     * @param req req
     */
    @Async("taskExecutor")
    public void tryBatchCancelAndSendSmsAsync(NegotiateRepaymentCancelReq req) {
        List<String> negotiateNoList = req.getNegotiateNoList();
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        Integer cancelBatchSize = negotiateConfig.getCancelBatchSize();
        Iterables.partition(negotiateNoList, cancelBatchSize).forEach(item -> {
            // 协商还款批量取消
            this.tryNegotiateRepaymentCancel(item);
            // 发送协商还款撤销短信
            List<PlcNegotiateRepayment> plcNegotiateRepaymentList = plcNegotiateRepaymentMapper.selectByNegotiateNos(negotiateNoList);
            plcNegotiateRepaymentList.forEach(negotiateRepaymentSmsService::trySendNegotiateCancelMsg);
        });
    }

    /**
     * 协商还款批量取消
     *
     * @param req req
     */
    @Async("taskExecutor")
    public void tryNegotiateRepaymentCancelAsync(NegotiateRepaymentCancelReq req) {
        List<String> negotiateNoList = req.getNegotiateNoList();
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        Integer cancelBatchSize = negotiateConfig.getCancelBatchSize();
        // 协商还款批量取消
        Iterables.partition(negotiateNoList, cancelBatchSize).forEach(this::tryNegotiateRepaymentCancel);
    }

    /**
     * 协商还款批量取消
     *
     * @param negotiateNoList 协商还款编号
     */
    private void tryNegotiateRepaymentCancel(List<String> negotiateNoList) {
        NegotiateRepayBatchCancelReq negotiateRepayBatchCancelReq = new NegotiateRepayBatchCancelReq();
        negotiateRepayBatchCancelReq.setBizSerials(negotiateNoList);
        NegotiateRepayBatchCancelResp negotiateRepayBatchCancelResp;
        try {
            negotiateRepayBatchCancelResp = negotiateRepaymentFeignClient.negotiateRepayBatchCancel(negotiateRepayBatchCancelReq);
        } catch (Exception e) {
            log.error("negotiate batch cancel error,negotiateNoList:{}", negotiateNoList, e);
            return;
        }
        log.info("negotiate batch cancel,negotiateNoList:{},resp:{}", negotiateNoList, negotiateRepayBatchCancelResp);
    }

    /**
     * 协商还款取消
     *
     * @param negotiateNo 协商还款编号
     */
    private void tryNegotiateRepaymentCancel(String negotiateNo) {
        NegotiateRepayCancelReq negotiateRepayCancelReq = new NegotiateRepayCancelReq();
        negotiateRepayCancelReq.setBizSerial(negotiateNo);
        NegotiateRepayCancelResp negotiateRepayCancelResp;
        try {
            negotiateRepayCancelResp = negotiateRepaymentFeignClient.negotiateRepayCancel(negotiateRepayCancelReq);
        } catch (Exception e) {
            log.error("negotiate cancel error,negotiateNo:{}", negotiateNo, e);
            return;
        }
        log.info("negotiate cancel,negotiateNo:{},resp:{}", negotiateNo, negotiateRepayCancelResp);
    }

    /**
     * 协商还款-申请补发短信
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    public CommonResult<?> sendContractSignSms(NegotiateRepaymentSmsSendReq req, UserModel userModel) {
        // req
        String negotiateNo = req.getNegotiateNo();
        // do
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo).andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.SMS_PUSH.getCode());
        long row = plcNegotiateRepaymentMapper.countByCondition(condition);
        if (row == 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前协商还款状态已变化，请刷新后重试！");
        }
        negotiateRepaymentSmsService.trySendContractSignSms(negotiateNo);
        // resp
        return CommonResultUtil.success();
    }

    /**
     * 协商还款-申请重试赋强公证
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    public CommonResult<?> retryNegotiateRepaymentNotary(NegotiateRepaymentNotaryRetryReq req, UserModel userModel) {
        // req
        String negotiateNo = req.getNegotiateNo();
        String type = req.getType();
        // do
        if (NegotiateRepaymentNotaryRetryType.RETRY.getCode().equals(type)) {
            // 更新
            Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
            condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo).andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode());
            PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
            updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NOTARY_APPLY.getCode());
            updatePlcNegotiateRepayment.setNotaryFlag(NotaryFlag.NOTARY_ING.getCode());
            updatePlcNegotiateRepayment.setFailReason(StringUtils.EMPTY);
            updatePlcNegotiateRepayment.setOperatorId(userModel.getUserId());
            int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
            if (row == 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前协商还款状态已变化，请刷新后重试！");
            }
            log.info("negotiate retry notary,negotiateNo:{},row:{}", negotiateNo, row);
            // retry
            NotaryApplyEvent notaryApplyEvent = new NotaryApplyEvent();
            notaryApplyEvent.setNegotiateNo(negotiateNo);
            notaryService.apply(notaryApplyEvent, userModel);
            return CommonResultUtil.success();
        }
        if (NegotiateRepaymentNotaryRetryType.SET_FAIL.getCode().equals(type)) {
            Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
            condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo).andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.NOTARY_EXCEPTION.getCode());
            PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
            updatePlcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.NEGOTIATE_FAIL.getCode());
            updatePlcNegotiateRepayment.setNotaryFlag(NotaryFlag.FAIL.getCode());
            updatePlcNegotiateRepayment.setOperatorId(userModel.getUserId());
            int row = plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
            log.info("negotiate retry set fail,negotiateNo:{},row:{}", negotiateNo, row);
            if (row == 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前协商还款状态已变化，请刷新后重试！");
            }
            // cancel
            this.tryNegotiateRepaymentCancel(negotiateNo);
            return CommonResultUtil.success();
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前操作类型不支持！");
    }

    /**
     * 协商还款-申请查询
     *
     * @param req       req
     * @param userModel userModel
     * @return PageResponse<NegotiateRepaymentListResp>
     */
    public PageResponse<NegotiateRepaymentListResp> getNegotiateRepaymentList(NegotiateRepaymentListReq req, UserModel userModel) {
        Condition<PlcNegotiateRepayment> condition = this.assembleNegotiateRepaymentCondition(req, userModel);
        if (condition == null) {
            return PageResponse.empty();
        }
        List<PlcNegotiateRepayment> list;
        PageResponse<NegotiateRepaymentListResp> pageResponse;
        try (Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            list = plcNegotiateRepaymentMapper.findAllByConditionHints(condition, new Hints<>().addSort("apply_time", Direction.DESC));
            if (CollectionUtils.isEmpty(list)) {
                return PageResponse.empty();
            }
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        List<PlcNegotiateRepaymentAudit> auditList = plcNegotiateRepaymentAuditMapper.selectSimpleByNegotiateNos(list.stream().map(PlcNegotiateRepayment::getNegotiateNo).collect(Collectors.toList()));
        Map<String, String> negotiateNoAndBpmNoMap = auditList.stream().collect(Collectors.toMap(PlcNegotiateRepaymentAudit::getNegotiateNo, PlcNegotiateRepaymentAudit::getBpmNo, (k1, k2) -> k2));
        List<NegotiateRepaymentListResp> respList = list.stream().map(item -> {
            NegotiateRepaymentListResp resp = negotiateRepaymentConverter.toNegotiateRepaymentListResp(item);
            resp.setBpmNo(negotiateNoAndBpmNoMap.get(item.getNegotiateNo()));
            return resp;
        }).collect(Collectors.toList());
        pageResponse.setContent(respList);
        return pageResponse;
    }

    /**
     * 协商还款-申请详情
     *
     * @param req       req
     * @param userModel userModel
     * @return NegotiateRepaymentDetailResp
     */
    public NegotiateRepaymentDetailResp getNegotiateRepaymentDetail(NegotiateRepaymentDetailReq req, UserModel userModel) {
        // req
        String negotiateNo = req.getNegotiateNo();
        // do
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        String orderNo = plcNegotiateRepayment.getOrderNo();
        // resp
        NegotiateRepaymentDetailResp resp = new NegotiateRepaymentDetailResp();
        resp.setRepaymentPlans(this.getNegotiateRepaymentOrderPlanVO(orderNo, userModel));
        return resp;
    }

    /**
     * 协商还款-获取协商还款信息
     *
     * @param req req
     * @return NegotiateInfoResp
     */
    public NegotiateRepaymentSignInfoResp getNegotiateRepaymentSignInfo(NegotiateRepaymentSignInfoReq req) {
        // req
        String negotiateNo = req.getNegotiateNo();
        String uid = req.getUid();
        // do
        PlcNegotiateRepayment plcNegotiateRepayment = plcNegotiateRepaymentMapper.selectByNegotiateNo(negotiateNo);
        if (plcNegotiateRepayment == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        boolean isExpired = NegotiateRepaymentStatus.OVERTIME.getCode().equals(plcNegotiateRepayment.getStatus());
        boolean isSelf = uid.equals(plcNegotiateRepayment.getUid());
        if (!isSelf) {
            NegotiateRepaymentSignInfoResp negotiateInfoResp = new NegotiateRepaymentSignInfoResp();
            negotiateInfoResp.setIsExpired(isExpired);
            negotiateInfoResp.setIsSelf(false);
            return negotiateInfoResp;
        }
        NegotiateInfoVO negotiateInfo = negotiateRepaymentConverter.toNegotiateInfoVO(plcNegotiateRepayment);
        List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList = plcNegotiateRepaymentPlanMapper.selectByNegotiateNo(negotiateNo);
        if (CollectionUtils.isEmpty(plcNegotiateRepaymentPlanList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该协商还款编号不存在！");
        }
        List<NegotiatePlanInfoVO> negotiateStagePlan = negotiateRepaymentConverter.toNegotiatePlanInfoVOList(plcNegotiateRepaymentPlanList);
        negotiateInfo.setNegotiateStagePlan(negotiateStagePlan);
        // resp
        NegotiateRepaymentSignInfoResp negotiateInfoResp = new NegotiateRepaymentSignInfoResp();
        negotiateInfoResp.setIsExpired(isExpired);
        negotiateInfoResp.setIsSelf(true);
        negotiateInfoResp.setIsSign(negotiateRepaymentContractService.isContractSignSuc(uid, negotiateNo));
        negotiateInfoResp.setNotaryFlag(plcNegotiateRepayment.getNotaryFlag());
        negotiateInfoResp.setNegotiateInfo(negotiateInfo);
        negotiateInfoResp.setBankCard(this.getDefaultCard(uid));
        return negotiateInfoResp;
    }

    /**
     * 获取协商还款-分期详情
     *
     * @param orderNo   订单号
     * @param userModel 用户
     * @return List<NegotiateRepaymentOrderPlanVO>
     */
    private List<NegotiateRepaymentOrderPlanVO> getNegotiateRepaymentOrderPlanVO(String orderNo, UserModel userModel) {
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = loanService.getLoanInfoNewItemFeignV2(orderNo);
        List<LoanTermNegotiateItemFeign> negotiateStagePlans = loanInfoNewItemFeignV2.getNegotiateStagePlanList();
        if (CollectionUtils.isEmpty(negotiateStagePlans)) {
            return Collections.emptyList();
        }
        return negotiateStagePlans.stream().map(negotiateStagePlan -> {
            NegotiateRepaymentOrderPlanVO negotiateRepaymentOrderPlanVO = new NegotiateRepaymentOrderPlanVO();
            negotiateRepaymentOrderPlanVO.setStageNo(negotiateStagePlan.getTermNo());
            String termStatus = negotiateStagePlan.getTermStatus();
            negotiateRepaymentOrderPlanVO.setStatus(termStatus);
            negotiateRepaymentOrderPlanVO.setStatusDesc(NegotiateRepaymentPlanStatus.getDescByCode(termStatus));
            negotiateRepaymentOrderPlanVO.setTotalAmount(PriceFormatUtils.transformRmb(negotiateStagePlan.getSchdTotalAmt()));
            negotiateRepaymentOrderPlanVO.setRepaidAmount(PriceFormatUtils.transformRmb(negotiateStagePlan.getPaidAmt()));
            negotiateRepaymentOrderPlanVO.setLeftAmount(PriceFormatUtils.transformRmb(negotiateStagePlan.getUnPaidAmt()));
            negotiateRepaymentOrderPlanVO.setRepaymentDate(negotiateStagePlan.getPmtDueDate());
            return negotiateRepaymentOrderPlanVO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取默认银行卡
     *
     * @param uid uid
     * @return NegotiateBankCardVO
     */
    private NegotiateBankCardVO getDefaultCard(String uid) {
        CardVO cardVo = cardService.getDefaultCardByUid(uid);
        NegotiateBankCardVO negotiateBankCardVO = new NegotiateBankCardVO();
        negotiateBankCardVO.setBankName(cardVo.getBankName());
        negotiateBankCardVO.setCardNo(PrivacyUtil.encryptBankAcct(cardVo.getCardNo()));
        return negotiateBankCardVO;
    }

    /**
     * 此订单是否支持协商还款
     *
     * @param orderNo 订单号
     * @return boolean true 是 false 否
     */
    private boolean isNegotiateRepaymentOrder(String orderNo) {
        NegotiateConfig negotiateConfig = configs.getNegotiateConfig();
        String key = negotiateConfig.getNegotiateFeatureKey();
        if (StringUtils.isBlank(key)) {
            return false;
        }
        // 获取输入项值
        Map<String, String> result = featureStoreService.fetchFeatureValues(Collections.singletonList(key),
                orderNo,
                FeatureIdTypeEnum.STG_ORD_NO.name());
        if (result == null) {
            return false;
        }
        String value = result.get(key);
        // 是否支持
        return CommonFlag.YES.getCode().equals(value);
    }

    /**
     * 获取接口重试次数
     *
     * @return int 重试次数
     */
    private int getRetryTimes() {
        String paramValue = systemParamRepository.findParamValueByParamCode(Constants.NEGOTIATE_RETRY_TIMES);
        return StringUtils.isBlank(paramValue) ? Constants.DEFAULT_RETRY_TIMES : Integer.parseInt(paramValue);
    }

    /**
     * 组装协商还款列表查询条件
     *
     * @param req       req
     * @param userModel userModel
     * @return Condition<PlcNegotiateRepayment>
     */
    private Condition<PlcNegotiateRepayment> assembleNegotiateRepaymentCondition(NegotiateRepaymentListReq req, UserModel userModel) {
        // req
        List<String> applyNames = req.getApplyNames();
        List<String> caseNumbers = req.getCaseNumbers();
        String name = req.getName();
        String orderNo = req.getOrderNo();
        String bpmNo = req.getBpmNo();
        Date applyStartTime = req.getApplyStartTime();
        Date applyEndTime = req.getApplyEndTime();
        String status = req.getStatus();
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        if (StringUtils.isNotBlank(bpmNo)) {
            PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = plcNegotiateRepaymentAuditMapper.selectByBpmNo(bpmNo);
            if (plcNegotiateRepaymentAudit == null) {
                return null;
            }
            condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, plcNegotiateRepaymentAudit.getNegotiateNo());
        }
        if (StringUtils.isNotBlank(orderNo)) {
            condition.and().andEqual(PlcNegotiateRepayment::getOrderNo, orderNo);
        }
        if (CollectionUtils.isNotEmpty(caseNumbers)) {
            condition.and().andIn(PlcNegotiateRepayment::getCaseNumber, caseNumbers);
        }
        if (StringUtils.isNotBlank(name)) {
            condition.and().andEqual(PlcNegotiateRepayment::getName, name);
        }
        if (StringUtils.isNotBlank(status)) {
            condition.and().andIn(PlcNegotiateRepayment::getStatus, status.split(Constants.COMMA_EN));
        }
        if (applyStartTime != null) {
            condition.and().andGreaterThanEqual(PlcNegotiateRepayment::getApplyTime, applyStartTime);
        }
        if (applyEndTime != null) {
            condition.and().andLessThanEqual(PlcNegotiateRepayment::getApplyTime, applyEndTime);
        }
        if (userRoleDataAuthService.isDataAuthAll(userModel)) {
            if (CollectionUtils.isNotEmpty(applyNames)) {
                condition.and().andIn(PlcNegotiateRepayment::getApplyName, applyNames);
            }
        } else {
            List<String> realNameListByDataAuth = userRoleDataAuthService.getLimitRealNameByDataAuth(userModel);
            if (CollectionUtils.isEmpty(applyNames)) {
                condition.and().andIn(PlcNegotiateRepayment::getApplyName, realNameListByDataAuth);
            } else {
                applyNames.retainAll(realNameListByDataAuth);
                if (CollectionUtils.isEmpty(applyNames)) {
                    return null;
                }
                condition.and().andIn(PlcNegotiateRepayment::getApplyName, applyNames);
            }
        }
        // 租户
        condition.and().andEqual(PlcNegotiateRepayment::getTenantCode, Tenant.SHUHE.getCode());
        return condition;
    }

    /**
     * 保存协商还款申请
     *
     * @param req       req
     * @param caseInfo  caseInfo
     * @param userModel userModel
     * @return PlcNegotiateRepayment
     */
    private PlcNegotiateRepayment assembleNegotiateRepayment(NegotiateRepaymentSubmitReq req, CaseInfo caseInfo, UserModel userModel) {
        String negotiateNo = IdGenerator.getSnowflakeNextIdStr(Constants.NEGOTIATE_NO_PREFIX);
        // 申请
        PlcNegotiateRepayment plcNegotiateRepayment = negotiateRepaymentConverter.toPlcNegotiateRepayment(req);
        plcNegotiateRepayment.setNegotiateNo(negotiateNo);
        plcNegotiateRepayment.setUid(caseInfo.getUid());
        plcNegotiateRepayment.setName(caseInfo.getCustomerName());
        plcNegotiateRepayment.setNotaryFlag(req.getNotaryChooseFlag() ? NotaryFlag.WAIT.getCode() : NotaryFlag.NO_NOTARY.getCode());
        plcNegotiateRepayment.setApplyName(userModel.getRealName());
        plcNegotiateRepayment.setApplyTime(new Date());
        plcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.INIT.getCode());
        plcNegotiateRepayment.setOperatorId(userModel.getUserId());
        plcNegotiateRepayment.setTenantCode(userModel.getSelectTenantCode());
        return plcNegotiateRepayment;
    }

    /**
     * 保存协商还款申请分期
     *
     * @param negotiateNo negotiateNo
     * @param orderPlans  orderPlans
     * @return List<PlcNegotiateRepaymentPlan>
     */
    private List<PlcNegotiateRepaymentPlan> assembleNegotiateRepaymentPlan(String negotiateNo, List<NegotiateRepaymentOrderPlanReq> orderPlans) {
        return orderPlans.stream().map(orderPlan -> {
            PlcNegotiateRepaymentPlan plcNegotiateRepaymentPlan = negotiateRepaymentConverter.toPlcNegotiateRepaymentPlan(orderPlan);
            plcNegotiateRepaymentPlan.setNegotiateNo(negotiateNo);
            return plcNegotiateRepaymentPlan;
        }).collect(Collectors.toList());
    }

    /**
     * 组装订单成分
     *
     * @param plcNegotiateRepayment 协商还款申请
     * @param orderComponentsInfo   调整订单成分
     */
    private void assembleOrderAmountComponent(PlcNegotiateRepayment plcNegotiateRepayment, OrderComponentsInfo orderComponentsInfo) {
        AtomicInteger otherFee = new AtomicInteger(0);
        List<OrderComponentsInfo.AdjustComponentInfo> adjustComponentInfos = orderComponentsInfo.getAdjustComponentInfos();
        adjustComponentInfos.forEach(adjustComponentInfo -> {
            switch (adjustComponentInfo.getComponents()) {
                case PRINCIPAL:
                    plcNegotiateRepayment.setPrincipal(PriceFormatUtils.transformRmb(adjustComponentInfo.getAfterLeftAmount()));
                    break;
                case INTEREST:
                    plcNegotiateRepayment.setInterest(PriceFormatUtils.transformRmb(adjustComponentInfo.getAfterLeftAmount()));
                    break;
                case FEE:
                    plcNegotiateRepayment.setFee(PriceFormatUtils.transformRmb(adjustComponentInfo.getAfterLeftAmount()));
                    break;
                case LATE_FEE:
                    plcNegotiateRepayment.setLateFee(PriceFormatUtils.transformRmb(adjustComponentInfo.getAfterLeftAmount()));
                    break;
                case WARRANTY_FEE:
                    plcNegotiateRepayment.setWarrantyFee(PriceFormatUtils.transformRmb(adjustComponentInfo.getAfterLeftAmount()));
                    break;
                case EARLY_SETTLE_FEE:
                    plcNegotiateRepayment.setEarlySettleFee(PriceFormatUtils.transformRmb(adjustComponentInfo.getAfterLeftAmount()));
                    break;
                default:
                    Integer afterLeftAmount = adjustComponentInfo.getAfterLeftAmount();
                    if (afterLeftAmount != null) {
                        otherFee.addAndGet(afterLeftAmount);
                    }
                    break;
            }
            plcNegotiateRepayment.setOtherFee(PriceFormatUtils.transformRmb(otherFee.get()));
        });
    }

}
