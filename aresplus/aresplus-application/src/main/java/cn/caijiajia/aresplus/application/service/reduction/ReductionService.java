package cn.caijiajia.aresplus.application.service.reduction;

import cn.caijiajia.accountingoperation.common.bo.OrderComponentsInfo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AjustOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.CustomerTrialReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.QueryCustomerOrderInfoReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonGroupGetReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryCustomerOrderInfoResp;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.StartWorkOrderResp;
import cn.caijiajia.accountingoperation.feignclient.AccountAdjustConfigFeignClient;
import cn.caijiajia.accountingoperation.feignclient.AccountAdjustFeignClient;
import cn.caijiajia.accountingoperation.feignclient.CustomerAccountAdjustFeignClient;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.converter.reduction.ReductionConverter;
import cn.caijiajia.aresplus.application.repository.notary.NotaryRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.service.esign.EsignService;
import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.aresplus.application.utils.*;
import cn.caijiajia.aresplus.domain.bo.config.ReductionConfig;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.aresplus.dto.common.ReductionTimeWinDTO;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.NotaryBusinessModeEnum;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.ReductionStatusEnum;
import cn.caijiajia.aresplus.dto.enums.notary.NotaryFlagEnum;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.model.event.ReductionNotaryApplyEvent;
import cn.caijiajia.aresplus.dto.model.event.ReductionNotaryApplyOrderResultEvent;
import cn.caijiajia.aresplus.dto.model.event.ReductionNotaryApplyResultEvent;
import cn.caijiajia.aresplus.dto.req.reduction.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import cn.caijiajia.aresplus.dto.resp.reduction.*;
import cn.caijiajia.aresplus.dto.vo.contract.ContractVO;
import cn.caijiajia.aresplus.dto.vo.contract.ReductionContractInfoVO;
import cn.caijiajia.aresplus.dto.vo.reduction.ReductionNotaryOrderResultVO;
import cn.caijiajia.aresplus.dto.vo.reduction.ReductionNotaryResultVO;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collection.common.req.ReductionStrategyReq;
import cn.caijiajia.collection.common.resp.ReductionStrategyResp;
import cn.caijiajia.collectionbase.encrypt.EncryptUtil;
import cn.caijiajia.collectionbase.enums.AdjustType;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.collectionbase.enums.EncryptArithmetic;
import cn.caijiajia.contract.common.req.ContractStaticReq;
import cn.caijiajia.contract.common.resp.ContractStaticResp;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.util.IdUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.eventbus.AsyncEventBus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_CODE;
import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_MSG;

/**
 * 减免
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class ReductionService {
    @Resource
    private AccountAdjustFeignClient accountAdjustFeignClient;
    @Resource
    private CustomerAccountAdjustFeignClient customerAccountAdjustFeignClient;
    @Resource
    private AccountAdjustConfigFeignClient accountAdjustConfigFeignClient;
    @Resource
    private NotaryService notaryService;
    @Resource
    private ReductionSmsService reductionSmsService;
    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private EsignService esignService;
    @Resource
    private ReductionStrategyRuleService reductionStrategyRuleService;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcReductionApplyMapper plcReductionApplyMapper;
    @Resource
    private Configs configs;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private UserRepository userRepository;
    @Resource
    private NotaryRepository notaryRepository;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcReductionOrderMapper plcReductionOrderMapper;
    @Resource
    private PlcHandleMapper plcHandleMapper;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private DistributedLock distributedLock;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;
    @Resource
    private ReductionConverter reductionConverter;
    /**
     * 减免发起时，限制历史数据状态，避免同时发起
     */
    public static final List<String> REDUCTION_APPLY_LIMIT = Lists.newArrayList(
            ReductionStatusEnum.ARES_PENDING.getCode(),
            ReductionStatusEnum.APPLIED.getCode(),
            ReductionStatusEnum.BPM_APPROVED_WAIT.getCode(),
            ReductionStatusEnum.NOTARY_WAIT.getCode(),
            ReductionStatusEnum.NOTARY_APPLY.getCode(),
            ReductionStatusEnum.NOTARY_SUCCESS.getCode()
    );
    /**
     * 小程序状态判断
     */
    public static final List<String> notaryFlag = Arrays.asList(ReductionStatusEnum.NOTARY_SUCCESS.getCode(),
            ReductionStatusEnum.SUCCESS.getCode(),
            ReductionStatusEnum.PART_SUCCESS.getCode(),
            ReductionStatusEnum.FAIL.getCode());

    /**
     * 获取减免额度
     */
    public GetAmountRes getAmount(GetAmountReq req, UserModel userModel) {
        // 查询客户信息
        String uid = req.getUid();
        CaseInfo caseInfo = plcCaseInfoMapper.findByUid(uid);
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_CUSTOMER_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_CUSTOMER_IS_NOT_EXISTS_MSG);
        }
        // 获取内部用户UID
        String userUid = userRepository.getInternalUserUid(userModel);
        if (StringUtils.isBlank(userUid)) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_MSG);
        }
        // 查询调整信息
        String adjustExceed = req.getAdjustExceed();
        String adjustType = req.getAdjustType();
        if (StringUtils.isBlank(adjustType)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "无减免分类权限，请联系管理员！");
        }
        // 组装返回
        GetAmountRes res = new GetAmountRes();
        res.setUid(uid);
        res.setCustomerName(caseInfo.getCustomerName());
        // 客户维度：
        try {
            Integer aoUidMaxAdjustAmount = null;
            // 只有普通减免、特殊减免，可以获取ao侧额度信息
            boolean canGetAoCustomer = AdjustType.NORMAL.getDesc().equals(adjustType) || AdjustType.SPECIAL.getDesc().equals(adjustType);
            if (canGetAoCustomer) {
                // 查询AO侧客户额度信息
                QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = this.queryAmountLimit(userUid, uid, adjustExceed, adjustType);
                // 校验返回
                if (queryCustomerOrderInfoResp == null) {
                    throw new CjjClientException(ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_CODE, ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_MSG);
                }
                // 校验：AO侧客户最大可减免金额
                aoUidMaxAdjustAmount = queryCustomerOrderInfoResp.getUidMaxAdjustAmount();
                if (aoUidMaxAdjustAmount == null) {
                    throw new CjjClientException(ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_CODE, ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_MSG);
                }
                // 约定期内（天）未还款自动调增
                res.setExpireDayAutoAdjust(queryCustomerOrderInfoResp.getExpireDayAutoAdjust());
            }

            // 贷后策略客户最高可减免金额
            // 构建请求
            ReductionStrategyReq reductionStrategyReq = new ReductionStrategyReq();
            // 客户信息
            reductionStrategyReq.setUid(uid);
            reductionStrategyReq.setAdjustType(adjustType);
            reductionStrategyReq.setAdjustExceed(adjustExceed);
            reductionStrategyReq.setAoUidMaxAdjustAmount(aoUidMaxAdjustAmount);
            // 经办信息
            Long userId = userModel.getUserId();
            reductionStrategyReq.setHandlerId(userId);
            // 调用策略
            ReductionStrategyResp reductionStrategyResp = reductionStrategyRuleService.executeAmtStrategy(reductionStrategyReq);
            if (reductionStrategyResp == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.REDUCTION_STRATEGY_AMOUNT_ERROR_MSG);
            }
            // 最高可减免额度
            Integer largestReductionAmount = reductionStrategyResp.getLargestReductionAmount();
            res.setReductionMaxAmount(PriceFormatUtils.getStringFormatValue(largestReductionAmount));
            // 经办最大可减免金额
            Integer userLargestReductionAmount = reductionStrategyResp.getUserLargestReductionAmount();
            res.setUserLargestReductionAmount(PriceFormatUtils.getStringFormatValue(userLargestReductionAmount));
            // 客户最大可减免金额
            Integer customerLargestReductionAmount = reductionStrategyResp.getCustomerLargestReductionAmount();
            res.setCustomerLargestReductionAmount(PriceFormatUtils.getStringFormatValue(customerLargestReductionAmount));
            // 理由
            res.setReason(reductionStrategyResp.getReason());
        } catch (ExecutionException | InterruptedException e) {
            log.warn("获取额度数据异常 uid:{} ,", uid, e);
            String message = ExceptionUtil.getMessageFromException((Exception) e.getCause());
            res.setMessage((StringUtils.isBlank(res.getMessage()) ? StringUtils.EMPTY : res.getMessage() + Constants.SEMICOLON_EN) + message);
        } catch (Exception e) {
            log.warn("获取额度数据异常 uid:{} ,", uid, e);
            String message = ExceptionUtil.getMessageFromException(e);
            res.setMessage((StringUtils.isBlank(res.getMessage()) ? StringUtils.EMPTY : res.getMessage() + Constants.SEMICOLON_EN) + message);
        }
        return res;
    }

    /**
     * 试算
     *
     * @param req       请求
     * @param userModel 当前用户
     * @return List<TrialRes> 试算结果
     * @throws Exception e
     */
    public List<TrialRes> trial(TrialReq req, UserModel userModel) throws Exception {
        // 获取客户订单信息
        String uid = req.getUid();
        String adjustExceed = req.getAdjustExceed();
        String adjustType = req.getAdjustType();
        String userUid = userRepository.getInternalUserUid(userModel);
        QueryCustomerOrderInfoResp repayOrderInfo = this.queryAmountLimit(userUid, uid, adjustExceed, adjustType);
        // 试算
        CustomerTrialReq customerTrialReq = this.buildCustomerTrialReq(repayOrderInfo, userModel.getUserId(),
                req.getAdjustExceed(), PriceFormatUtils.getIntegerFormatValue(req.getAvailableAdjustAmount(), false),
                req.getAdjustType(), req.getAdjustTotalAmount().multiply(new BigDecimal(Constants.HUNDRED)).intValue());
        QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = ThreadLocalUtil.wrapperUserUid(() -> customerAccountAdjustFeignClient.customerTrial(customerTrialReq), userUid);
        List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoList = queryCustomerOrderInfoResp.getOrderInfoList();
        if (CollectionUtils.isEmpty(orderInfoList)) {
            return Collections.emptyList();
        }
        // 查询赋强公证中的订单
        List<String> orderNoList = orderInfoList.stream().map(QueryCustomerOrderInfoResp.OrderInfoResp::getOrderNo).collect(Collectors.toList());
        List<String> inNotaryOrderNoList = notaryRepository.selectInNotaryOrderNoList(orderNoList);
        // 组装返回
        return orderInfoList.parallelStream().map(orderInfo -> {
            // 查询赋强公证标识
            String orderNo = orderInfo.getOrderNo();
            boolean isNotaryOrder = notaryService.isNotaryOrderUseLoaningOrderLabel(orderNo);
            return TrialRes.builder()
                    .orderNo(orderNo)
                    .bankName(orderInfo.getBankName())
                    .assetId(orderInfo.getAssetId())
                    .orderOverDueStatus(orderInfo.getOrderOverDueStatus())
                    .totalLeftPrincipal(PriceFormatUtils.getStringFormatValue(orderInfo.getTotalLeftPrincipal()))
                    .adjustAmount(PriceFormatUtils.getStringFormatValue(orderInfo.getAdjustAmount()))
                    .maxAdjustAmount(PriceFormatUtils.getStringFormatValue(orderInfo.getMaxAdjustAmount()))
                    .feeTotal(PriceFormatUtils.getStringFormatValue(orderInfo.getFeeTotal()))
                    .supportNotary(isNotaryOrder ? CommonFlag.YES.name() : CommonFlag.NO.name())
                    .inNotary(inNotaryOrderNoList.contains(orderNo) ? CommonFlag.YES.name() : CommonFlag.NO.name())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 发起减免申请-check
     *
     * @param req       req
     * @param userModel userModel
     */
    public void checkBeforeApply(ApplyReq req, UserModel userModel) {
        // 校验Xss
        String description = req.getDescription();
        if (StringUtils.isNotBlank(description)) {
            List<String> xssFilterKeyList = configs.getXssFilterKey();
            if (xssFilterKeyList.stream().anyMatch(description::contains)) {
                throw new CjjClientException(ErrorResponseConstant.REDUCTION_DESC_XSS_CODE,
                        ErrorResponseConstant.REDUCTION_DESC_XSS_MSG);
            }
        }
        // 校验是否时间窗口限制
        if (this.checkTimeInLimit()) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_WIN_NULL_CODE,
                    ErrorResponseConstant.REUDCT_WIN_NULL_MSG);
        }
        // 检验是否存在申请中的数据
        if (this.checkApplyIng(req.getUid())) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_CUSTOMER_IS_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_CUSTOMER_IS_EXISTS_MSG);
        }
        String adjustType = req.getAdjustType();
        // 特殊减免
        if (StringUtils.equals(AdjustType.SPECIAL.getDesc(), adjustType)) {
            List<String> fileIdList = req.getFileIdList();
            // 文件必传
            if (CollectionUtils.isEmpty(fileIdList)) {
                throw new CjjClientException(ErrorResponseConstant.REUDCT_SPECIAL_ADJUEST_FILE_IS_NULL_CODE,
                        ErrorResponseConstant.REUDCT_SPECIAL_ADJUEST_FILE_IS_NULL_MSG);
            }
            // 文件id校验
            this.decryptFileIdEn(fileIdList);
        }
        DepartmentType departmentType = userModel.getDepartmentType();
        // 普通减免
        boolean isNeedCheckRuleCode = AdjustType.NORMAL.getDesc().equals(adjustType) &&
                // 电催｜综合
                (DepartmentType.TEL.equals(departmentType)
                        || DepartmentType.UNIVERSAL.equals(departmentType));
        // 是否要校验案件规则码
        if (isNeedCheckRuleCode) {
            String uid = req.getUid();
            // 查询客户
            CaseInfo caseInfo = plcCaseInfoMapper.findByUid(uid);
            if (Objects.isNull(caseInfo)) {
                throw new CjjClientException(ErrorResponseConstant.REUDCT_CUSTOMER_IS_NOT_EXISTS_CODE,
                        ErrorResponseConstant.REUDCT_CUSTOMER_IS_NOT_EXISTS_MSG);
            }
            // 查询经办规则码
            Long userId = userModel.getUserId();
            List<String> ruleCodeList = plcHandleMapper.selectAllRuleCodeByUserId(userId);
            // 经办规则码是否为空
            if (CollectionUtils.isEmpty(ruleCodeList)) {
                throw new CjjClientException(ErrorResponseConstant.REUDCT_USER_RULE_IS_NULL_CODE,
                        ErrorResponseConstant.REUDCT_USER_RULE_IS_NULL_MSG);
            }
            String caseInfoRuleCode = caseInfo.getRuleCode();
            if (!ruleCodeList.contains(caseInfoRuleCode)) {
                throw new CjjClientException(ErrorResponseConstant.REDUCTION_RULE_CODE_ERROR_CODE,
                        ErrorResponseConstant.REDUCTION_RULE_CODE_ERROR_MSG);
            }
        }
    }

    /**
     * 发起减免申请
     *
     * @param req       req
     * @param userModel 当前用户
     * @return CommonResult<?>
     */
    public CommonResult<?> apply(ApplyReq req, UserModel userModel) {
        // 经办信息
        String userUid = userRepository.getInternalUserUid(userModel);
        // 获取经办可用额度+客户最大减免额度
        QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = this.tryQueryAmountLimit(userUid, req);
        // AO侧客户最大可减免金额
        Integer aoUidMaxAdjustAmount = queryCustomerOrderInfoResp.getUidMaxAdjustAmount();
        // 额度校验
        this.checkAmtBeforeApply(req, aoUidMaxAdjustAmount, userModel);
        // 组装
        PlcReductionApply plcReductionApply = PlcReductionApply.builder()
                .applyNo(IdUtil.fastSimpleUUID())
                .uid(req.getUid())
                .customerName(req.getCustomerName())
                .userType(userModel.getDepartmentType().name())
                .status(ReductionStatusEnum.APPLIED.getCode())
                .adjustExceed(req.getAdjustExceed())
                .adjustType(req.getAdjustType())
                .adjustReason(req.getAdjustReason())
                .adjustTotalAmount(req.getAdjustTotalAmount().multiply(new BigDecimal(Constants.HUNDRED)).intValue())
                .uidMaxAdjustAmount(PriceFormatUtils.getIntegerFormatValue(req.getUidMaxAdjustAmount(), false))
                .description(req.getDescription())
                .operator(userModel.getUserId())
                .needNotary(req.getNeedNotary())
                .build();
        plcReductionApplyMapper.insertSelective(plcReductionApply);
        // 关联文件
        if (CollectionUtils.isNotEmpty(req.getFileIdList())) {
            List<String> fileIdEnList = req.getFileIdList();
            List<Long> fileIdList = this.decryptFileIdEn(fileIdEnList);
            plcCollectionFileInfoMapper.updateUnionIdByIdList(plcReductionApply.getId(), fileIdList);
        }
        // 发起AO减免
        this.tryStartWorkOrder(plcReductionApply, queryCustomerOrderInfoResp, userUid);
        // 返回
        return CommonResultUtil.success();
    }

    /**
     * 调用AO发起减免
     *
     * @param plcReductionApply   减免申请
     * @param repayOrderInfo      订单
     * @param userUid             userUid
     */
    private void tryStartWorkOrder(PlcReductionApply plcReductionApply, QueryCustomerOrderInfoResp repayOrderInfo,
                                   String userUid) {
        StartWorkOrderResp startWorkOrderResp;
        List<PlcReductionOrder> plcReductionOrderList;
        try {
            // 试算
            CustomerTrialReq customerTrialReq = this.buildCustomerTrialReq(repayOrderInfo, plcReductionApply.getOperator(),
                    plcReductionApply.getAdjustExceed(), null,
                    plcReductionApply.getAdjustType(), plcReductionApply.getAdjustTotalAmount());
            QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = ThreadLocalUtil.wrapperUserUid(() -> customerAccountAdjustFeignClient.customerTrial(customerTrialReq), userUid);
            List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoList = queryCustomerOrderInfoResp.getOrderInfoList();
            // 构建订单
            plcReductionOrderList = this.buildReductionOrder(orderInfoList, plcReductionApply.getNeedNotary(), plcReductionApply.getId());
            // 发起申请
            StartWorkOrderReq startWorkOrderReq = this.buildStartWorkOrderReq(queryCustomerOrderInfoResp, plcReductionApply, plcReductionOrderList);
            startWorkOrderResp = ThreadLocalUtil.wrapperUserUidAndTimeOut(() -> customerAccountAdjustFeignClient.startWorkOrder(startWorkOrderReq), userUid, configs.getReductionLaunchTimeout());
        } catch (Exception e) {
            // 尝试解析错误信息
            String message = ExceptionUtil.getMessageFromException(e);
            if (StringUtils.isBlank(message)) {
                // 默认错误原因
                message = ErrorResponseConstant.REUDCT_APPLY_ERROR_MSG;
            }
            // 更新减免申请为失败
            this.updateReductionFail(plcReductionApply.getId(), message);
            log.warn("减免发起失败，uid:{}", plcReductionApply.getUid(), e);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_APPLY_ERROR_CODE, message);
        }
        if (Objects.isNull(startWorkOrderResp) || StringUtils.isBlank(startWorkOrderResp.getBpmNo())) {
            // 更新减免申请为失败
            this.updateReductionFail(plcReductionApply.getId(), ErrorResponseConstant.REUDCT_APPLY_ERROR_MSG);
            log.error("减免发起失败，AO返回结果为空:{}", startWorkOrderResp);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_APPLY_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_APPLY_ERROR_MSG);
        }
        // 填充成分
        this.assembleOrderAmountComponent(plcReductionOrderList, startWorkOrderResp.getOrderComponentsInfos());
        // 保存订单
        plcReductionOrderMapper.batchSave(plcReductionOrderList);
        // 更新减免申请为成功
        this.updateReductionSuc(plcReductionApply.getId(), startWorkOrderResp);
    }

    /**
     * 更新减免申请为成功
     *
     * @param id                 减免申请Id
     * @param startWorkOrderResp 成功响应
     */
    private void updateReductionSuc(Long id, StartWorkOrderResp startWorkOrderResp) {
        PlcReductionApply updatePlcReductionApply = new PlcReductionApply();
        updatePlcReductionApply.setId(id);
        updatePlcReductionApply.setWorkOrderNo(startWorkOrderResp.getWorkOrderNo());
        updatePlcReductionApply.setAccountBpmNo(startWorkOrderResp.getBpmNo());
        plcReductionApplyMapper.updateByPrimaryKeySelective(updatePlcReductionApply);
    }

    /**
     * 更新减免申请为失败
     *
     * @param id      减免申请Id
     * @param message 原因
     */
    private void updateReductionFail(Long id, String message) {
        // 条件
        Condition<PlcReductionApply> condition = new Condition<>(PlcReductionApply.class);
        condition.and().andEqual(PlcReductionApply::getId, id)
                .andNotIn(PlcReductionApply::getStatus, Arrays.asList(ReductionStatusEnum.SUCCESS.getCode(),
                        ReductionStatusEnum.FAIL.getCode(),
                        ReductionStatusEnum.PART_SUCCESS.getCode()));
        // 更新
        PlcReductionApply updatePlcReductionApply = new PlcReductionApply();
        updatePlcReductionApply.setStatus(ReductionStatusEnum.APPLIED_FAIL.getCode());
        // 保留错误原因最大值
        updatePlcReductionApply.setFailReason(this.assembleFailMessage(message));
        plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 查询额度信息
     *
     * @param userUid  userUid
     * @param req      请求
     * @return QueryCustomerOrderInfoResp
     */
    private QueryCustomerOrderInfoResp tryQueryAmountLimit(String userUid, ApplyReq req) {
        String uid = req.getUid();
        String adjustExceed = req.getAdjustExceed();
        String adjustType = req.getAdjustType();
        try {
            QueryCustomerOrderInfoResp queryCustomerOrderInfoResp = this.queryAmountLimit(userUid, uid, adjustExceed, adjustType);
            // 校验返回
            if (queryCustomerOrderInfoResp == null) {
                throw new CjjClientException(ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_CODE, ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_MSG);
            }
            return queryCustomerOrderInfoResp;
        } catch (CjjClientException e) {
            log.warn("获取额度数据异常 uid:{}", uid, e);
            throw e;
        } catch (Exception e) {
            log.warn("获取额度数据异常 uid:{}", uid, e);
            String message = ExceptionUtil.getMessageFromException(e);
            message = StringUtils.isBlank(message) ? ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_MSG : message;
            throw new CjjClientException(ErrorResponseConstant.REUDCT_AMOUNT_INFO_ERROR_CODE, message);
        }
    }

    /**
     * 查询额度信息
     *
     * @param userUid      userUid
     * @param uid          uid
     * @param adjustExceed 调整范围
     * @param adjustType   调整分类
     * @return Pair<QueryAdjustInfoResp, QueryCustomerOrderInfoResp>
     */
    private QueryCustomerOrderInfoResp queryAmountLimit(String userUid, String uid, String adjustExceed, String adjustType) throws Exception {
        // 查询客户最大可减免金额
        QueryCustomerOrderInfoReq queryCustomerOrderInfoReq = this.buildQueryCustomerOrderInfoReq(uid, adjustExceed, adjustType);
        // 组装返回
        return ThreadLocalUtil.wrapperUserUid(() -> customerAccountAdjustFeignClient.queryCustomerOrderInfo(queryCustomerOrderInfoReq), userUid);
    }

    /**
     * 减免申请查询
     */
    public PageInfo<ReductionRecordResponse> getApplyRecord(ApplyRecordReq req, UserModel userModel) {
        Condition<PlcReductionApply> reductionApplyCondition = new Condition<>(PlcReductionApply.class);
        if (StringUtils.isNotBlank(req.getUid())) {
            reductionApplyCondition.and().andEqual(PlcReductionApply::getUid, req.getUid());
        }
        if (StringUtils.isNotBlank(req.getAdjustmentRange())) {
            reductionApplyCondition.and().andEqual(PlcReductionApply::getAdjustExceed, req.getAdjustmentRange());
        }
        if (StringUtils.isNotBlank(req.getAdjustmentCategory())) {
            reductionApplyCondition.and().andEqual(PlcReductionApply::getAdjustType, req.getAdjustmentCategory());
        }
        if (StringUtils.isNotBlank(req.getBpmNo())) {
            reductionApplyCondition.and().andEqual(PlcReductionApply::getAccountBpmNo, req.getBpmNo());
        }
        if (Objects.nonNull(req.getAdjustmentAmountMin())) {
            reductionApplyCondition.and().andGreaterThanEqual(PlcReductionApply::getAdjustTotalAmount, PriceFormatUtils.getIntegerFormatValue(req.getAdjustmentAmountMin()));
        }
        if (Objects.nonNull(req.getAdjustmentAmountMax())) {
            reductionApplyCondition.and().andLessThanEqual(PlcReductionApply::getAdjustTotalAmount, PriceFormatUtils.getIntegerFormatValue(req.getAdjustmentAmountMax()));
        }
        if (CollectionUtils.isNotEmpty(req.getStatus())) {
            reductionApplyCondition.and().andIn(PlcReductionApply::getStatus, req.getStatus());
        }
        if (Objects.nonNull(req.getCreatedAtStart())) {
            reductionApplyCondition.and().andGreaterThanEqual(PlcReductionApply::getCreatedAt, req.getCreatedAtStart());
        }
        if (Objects.nonNull(req.getCreatedAtEnd())) {
            reductionApplyCondition.and().andLessThanEqual(PlcReductionApply::getCreatedAt, req.getCreatedAtEnd());
        }
        if (StringUtils.isNotBlank(req.getOperatorName())) {
            PlcUser user = plcUserMapper.findByRealName(req.getOperatorName());
            if (Objects.isNull(user)) {
                return PageInfo.of(Lists.newArrayList());
            }
            reductionApplyCondition.and().andEqual(PlcReductionApply::getOperator, user.getId());
        }
        //数据权限
        List<Long> userIdList = switchConfigs.getAresReductionDataAuthSwitch() == 1 ?
                userRoleDataAuthService.getLimitUserIdByDataAuth(userModel) : userModel.getDeptAllUserId();
        if (CollectionUtils.isNotEmpty(userIdList)) {
            reductionApplyCondition.and().andIn(PlcReductionApply::getOperator, userIdList);
        }
        try (Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            List<PlcReductionApply> reductionApplyList = plcReductionApplyMapper.findAllByConditionHints(reductionApplyCondition,
                    new Hints<>().addSort("created_at", Direction.DESC).ignoreNullValue(false));
            if (CollectionUtils.isEmpty(reductionApplyList)) {
                return PageInfo.of(Lists.newArrayList());
            }
            List<ReductionRecordResponse> responses = buildReductionRecordResponse(reductionApplyList);
            PageInfo<ReductionRecordResponse> pageInfo = new PageInfo<>(responses);
            pageInfo.setTotal(page.getTotal());
            pageInfo.setPageSize(page.getPageSize());
            pageInfo.setPages(page.getPages());
            pageInfo.setPageNum(page.getPageNum());
            return pageInfo;
        }
    }

    /**
     * 获取减免申请详情
     *
     * @param req       req
     * @param userModel userModel
     * @return ApplyDetailResp
     */
    public ApplyDetailResp getApplyDetail(ReductionReq req, UserModel userModel) {
        String applyNo = req.getApplyNo();
        PlcReductionApply plcReductionApply = plcReductionApplyMapper.findByApplyNo(applyNo);
        if (plcReductionApply == null) {
            log.info("plcReductionApply is null,applyNo:{}", applyNo);
            return null;
        }
        ApplyDetailResp applyDetailResp = reductionConverter.toApplyDetailResp(plcReductionApply);
        List<PlcCollectionFileInfo> fileInfoList = plcCollectionFileInfoMapper.findByUnionIdAndCategory(plcReductionApply.getId(), FileCategoryEnum.REDUCTION.getCode());
        if (CollectionUtils.isNotEmpty(fileInfoList)) {
            String commonAesKey = configs.getCommonAesKey();
            List<FileResp> fileRespList = fileInfoList.stream().
                    map(plcCollectionFileInfo -> {
                        String fileIdEn = EncryptUtil.encryptAndBase64Encode(EncryptArithmetic.AES, String.valueOf(plcCollectionFileInfo.getId()), commonAesKey);
                        FileResp resp = new FileResp();
                        resp.setFileIdEn(fileIdEn);
                        resp.setFileName(plcCollectionFileInfo.getFileName());
                        return resp;
                    })
                    .collect(Collectors.toList());
            applyDetailResp.setReductionFiles(fileRespList);
        }
        return applyDetailResp;
    }

    private List<ReductionRecordResponse> buildReductionRecordResponse(List<PlcReductionApply> reductionApplyList) {
        List<Long> idList = reductionApplyList.stream().map(PlcReductionApply::getOperator).distinct().collect(Collectors.toList());
        List<PlcUser> userList = plcUserMapper.findByIds(idList);
        Map<Long, String> realNameMap = userList.stream().collect(Collectors.toMap(PlcUser::getId, PlcUser::getRealName, (v1, v2) -> v1));
        List<ReductionRecordResponse> reductionRecordResponseList = Lists.newArrayList();
        reductionApplyList.forEach(v -> {
            ReductionRecordResponse reductionRecordResponse = new ReductionRecordResponse();
            reductionRecordResponse.setApplyNo(v.getApplyNo());
            reductionRecordResponse.setBpmNo(v.getAccountBpmNo());
            reductionRecordResponse.setUid(v.getUid());
            reductionRecordResponse.setStatus(v.getStatus());
            reductionRecordResponse.setAdjustmentRange(v.getAdjustExceed());
            reductionRecordResponse.setAdjustmentCategory(v.getAdjustType());
            reductionRecordResponse.setAdjustmentAmount(PriceFormatUtils.getStringFormatValue(v.getAdjustTotalAmount()));
            reductionRecordResponse.setCreatedAt(v.getCreatedAt());
            reductionRecordResponse.setOperatorName(realNameMap.get(v.getOperator()));
            reductionRecordResponse.setFailReason(v.getFailReason());
            reductionRecordResponseList.add(reductionRecordResponse);
        });
        return reductionRecordResponseList;
    }

    /**
     * 获取减免申请记录枚举
     *
     * @return List<ApplyRecordRes>
     */
    public List<ApplyRecordRes> getEnumConfig() {
        // 查询
        ReserveReasonGroupGetReq reasonGroupGetReq = new ReserveReasonGroupGetReq();
        reasonGroupGetReq.setType("Y");
        List<RepayReverseAdjustReasonGroupBo> reasonGroupBos = accountAdjustConfigFeignClient.queryAdjustGroup(reasonGroupGetReq);
        if (CollectionUtils.isEmpty(reasonGroupBos)) {
            return Collections.emptyList();
        }
        // 组装数据
        Type type = new TypeToken<List<ApplyRecordRes>>() {
        }.getType();
        List<ApplyRecordRes> applyRecordResList = modelMapper.map(reasonGroupBos, type);
        // 账损减免
        ApplyRecordRes accountLossApplyRecord = new ApplyRecordRes();
        accountLossApplyRecord.setAdjustGroupCode(AdjustType.ACCOUNT_LOSS.getDesc());
        accountLossApplyRecord.setAdjustGroupName(AdjustType.ACCOUNT_LOSS.getDesc());
        accountLossApplyRecord.setReasonBoList(Collections.emptyList());
        applyRecordResList.add(accountLossApplyRecord);
        return applyRecordResList;
    }

    public UploadFileResponse uploadFile(MultipartFile file, String fileSource) {
        // 校验文件来源
        List<String> fileSourceList = configs.getFileSourceList();
        if (!fileSourceList.contains(fileSource)) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_SOURCE_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_FILE_SOURCE_ERROR_MSG);
        }
        // 校验文件后缀
        String fileName = file.getOriginalFilename();
        if (StringUtils.isBlank(fileName)) {
            throw new CjjServerException(ErrorResponseConstant.REUDCT_FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_FILE_UPLOAD_ERROR_MSG);
        }
        ReductionConfig reductionConfig = configs.getReductionConfig();
        Set<String> allowFileTypeSet = reductionConfig.getAllowFileTypeSet();
        String suffix = fileName.lastIndexOf(Constants.POINT) == -1 ? fileName : fileName.substring(fileName.lastIndexOf(Constants.POINT));
        if (!allowFileTypeSet.contains(suffix.toLowerCase())) {
            throw new CjjServerException(ErrorResponseConstant.REUDCT_FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_FILE_UPLOAD_ERROR_MSG);
        }
        try {
            String aoFilePath = accountAdjustFeignClient.uploadFile(file);
            PlcCollectionFileInfo plcCollectionFileInfo = PlcCollectionFileInfo.builder()
                    .category(FileCategoryEnum.REDUCTION.getCode())
                    .fileName(fileName)
                    .filePath(aoFilePath)
                    .bucketName(null)
                    .fileSource(fileSource)
                    .build();
            plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
            Long fileId = plcCollectionFileInfo.getId();
            String commonAesKey = configs.getCommonAesKey();
            String fileIdEn = EncryptUtil.encryptAndBase64Encode(EncryptArithmetic.AES, String.valueOf(fileId), commonAesKey);
            return UploadFileResponse.builder()
                    .fileIdEn(fileIdEn)
                    .build();
        } catch (Exception e) {
            log.error("{}文件上传失败", fileName, e);
            throw new CjjServerException(ErrorResponseConstant.REUDCT_FILE_UPLOAD_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_FILE_UPLOAD_ERROR_MSG);
        }
    }

    /**
     * 根据文件IdEn下载
     *
     * @param fileIdEn 文件IdEn
     * @param response 响应
     */
    public void downloadFileByFileIdEn(String fileIdEn, HttpServletResponse response) {
        String commonAesKey = configs.getCommonAesKey();
        String idStr;
        try {
            idStr = EncryptUtil.base64DecodeAndDecrypt(EncryptArithmetic.AES, fileIdEn, commonAesKey);
        } catch (Exception e) {
            log.error("decrypt error,fileIdEn:{}", fileIdEn, e);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        Long id = Long.parseLong(idStr);
        this.downloadFile(id, response);
    }

    public void downloadFile(Long id, HttpServletResponse response) {
        PlcCollectionFileInfo fileInfo = plcCollectionFileInfoMapper.findByIdAndCategory(id, FileCategoryEnum.REDUCTION.getCode());
        if (Objects.isNull(fileInfo)) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                    ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
        }
        List<String> strings = customerAccountAdjustFeignClient.downFiles(Lists.newArrayList(fileInfo.getFilePath()));
        String base64 = strings.get(0);
        String fileBase64 = base64.substring(base64.indexOf(",") + 1);
        byte[] bytes = Base64Decoder.decode(fileBase64);
        try {
            OutputStream out = response.getOutputStream();
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileInfo.getFileName(), "utf-8"));
            out.write(bytes);
            out.flush();
            out.close();
        } catch (IOException e) {
            log.error("文件下载失败：", e);
            throw new CjjServerException(ErrorResponseConstant.REUDCT_FILE_DOWNLOAD_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_FILE_DOWNLOAD_ERROR_MSG);
        }
    }

    /**
     * 处理AO告知的Bpm审核结果
     *
     * @param applyNo             applyNo
     * @param workOrderStatusEnum workOrderStatusEnum
     */
    public void reductionBpmResult(String applyNo, WorkOrderStatusEnum workOrderStatusEnum) {
        PlcReductionApply plcReductionApply = plcReductionApplyMapper.findByApplyNo(applyNo);
        if (Objects.isNull(plcReductionApply)) {
            log.info("plcReductionApply unKnow,applyNo:{},status：{}", applyNo, workOrderStatusEnum.getBizName());
            return;
        }
        // 状态校验
        String status = plcReductionApply.getStatus();
        List<String> allowStatusList = Arrays.asList(ReductionStatusEnum.APPLIED.getCode(), ReductionStatusEnum.APPLIED_FAIL.getCode());
        if (!allowStatusList.contains(status)) {
            log.info("status not support,applyNo:{},status:{}", applyNo, status);
            return;
        }
        // 更新申请记录
        Condition<PlcReductionApply> condition = new Condition<>(PlcReductionApply.class);
        condition.and().andEqual(PlcReductionApply::getId, plcReductionApply.getId())
                .andIn(PlcReductionApply::getStatus, allowStatusList);
        PlcReductionApply updatePlcReductionApply = new PlcReductionApply();
        int row;
        // BPM审核状态
        switch (workOrderStatusEnum) {
            case EXPIRED:
                // 过期多备注下原因
                updatePlcReductionApply.setFailReason(Constants.BPM_OVERDUE);
            case REJECTED:
                updatePlcReductionApply.setStatus(ReductionStatusEnum.BPM_APPROVAL_FAIL.getCode());
                row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
                log.info("bpm reject,applyNo:{},row:{}", applyNo, row);
                break;
            case SUCCESS:
                // AO侧Bpm审批通过后，需赋强公证时，对客发送短信
                boolean isNeedNotary = this.isNeedNotary(plcReductionApply);
                if (isNeedNotary) {
                    updatePlcReductionApply.setStatus(ReductionStatusEnum.NOTARY_WAIT.getCode());
                    row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
                    log.info("bpm pass,applyNo:{},row:{}", applyNo, row);
                    if (row > 0) {
                        // 发送短信
                        try {
                            reductionSmsService.sendContractSignSms(applyNo);
                        } catch (Exception e) {
                            log.error("send sms fail,applyNo:{}", applyNo, e);
                        }
                    }
                    break;
                }
                updatePlcReductionApply.setStatus(ReductionStatusEnum.BPM_APPROVED_WAIT.getCode());
                row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
                log.info("bpm pass,applyNo:{},row:{}", applyNo, row);
                break;
            default:
                log.error("status error,applyNo:{},status:{}", applyNo, workOrderStatusEnum.getBizName());
                break;
        }
    }

    /**
     * 赋强公证申请结果
     *
     * @param event event
     * @return PlcReductionApply
     */
    @Transactional(rollbackFor = Exception.class)
    public PlcReductionApply notaryApplyResultCallBack(ReductionNotaryApplyResultEvent event) {
        String applyNo = event.getReductionNo();
        String status = event.getStatus();
        String description = event.getDescription();
        PlcReductionApply plcReductionApply = plcReductionApplyMapper.findByApplyNo(applyNo);
        if (Objects.isNull(plcReductionApply)) {
            log.info("plcReductionApply unKnow,event:{}", event);
            return null;
        }
        // 状态校验
        if (!ReductionStatusEnum.NOTARY_WAIT.getCode().equals(plcReductionApply.getStatus())
                && !ReductionStatusEnum.NOTARY_APPLY.getCode().equals(plcReductionApply.getStatus())) {
            log.info("status not support,applyNo:{},status:{}", applyNo, plcReductionApply.getStatus());
            return null;
        }
        Condition<PlcReductionApply> condition = new Condition<>(PlcReductionApply.class);
        condition.and().andEqual(PlcReductionApply::getId, plcReductionApply.getId())
                .andIn(PlcReductionApply::getStatus, Arrays.asList(ReductionStatusEnum.NOTARY_WAIT.getCode(),
                        ReductionStatusEnum.NOTARY_APPLY.getCode()));
        PlcReductionApply updatePlcReductionApply = new PlcReductionApply();
        // 处理状态
        if (Constants.SUCCESS.equals(status)) {
            updatePlcReductionApply.setStatus(ReductionStatusEnum.NOTARY_SUCCESS.getCode());
        } else {
            updatePlcReductionApply.setStatus(ReductionStatusEnum.NOTARY_EXCEPTION.getCode());
            updatePlcReductionApply.setFailReason(this.assembleFailMessage(description));
        }
        int row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
        if (row == 0) {
            log.info("status not support,applyNo:{},row:{}", applyNo, row);
            return null;
        }
        // 更新订单
        List<ReductionNotaryApplyOrderResultEvent> orders = event.getOrders();
        if (CollectionUtils.isEmpty(orders)) {
            return plcReductionApply;
        }
        orders.stream()
                .filter(order -> StringUtils.isNotBlank(order.getNotaryNo()))
                .forEach(order -> {
                    String orderNo = order.getOrderNo();
                    String notaryNo = order.getNotaryNo();
                    String orderDescription = order.getDescription();
                    plcReductionOrderMapper.updateNotaryNo(plcReductionApply.getId(),
                            orderNo,
                            notaryNo,
                            orderDescription);
                });
        return plcReductionApply;
    }

    /**
     * 减免调账结果
     *
     * @param applyNo             applyNo
     * @param workOrderStatusEnum workOrderStatusEnum
     */
    public void reductionResultCallBack(String applyNo, WorkOrderStatusEnum workOrderStatusEnum) {
        PlcReductionApply plcReductionApply = plcReductionApplyMapper.findByApplyNo(applyNo);
        if (Objects.isNull(plcReductionApply)) {
            log.info("plcReductionApply unKnow,applyNo:{},status:{}", applyNo, workOrderStatusEnum.getBizName());
            return;
        }
        Condition<PlcReductionApply> condition = new Condition<>(PlcReductionApply.class);
        condition.and().andEqual(PlcReductionApply::getId, plcReductionApply.getId());
        PlcReductionApply updatePlcReductionApply = new PlcReductionApply();
        int row;
        switch (workOrderStatusEnum) {
            case FINISHED:
                updatePlcReductionApply.setStatus(ReductionStatusEnum.SUCCESS.getCode());
                row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
                log.info("reduction result,applyNo:{},row:{}", applyNo, row);
                if (row > 0) {
                    // 需要赋强公证场景，发送成功短信
                    boolean isNeedNotary = this.isNeedNotary(plcReductionApply);
                    if (isNeedNotary) {
                        reductionSmsService.trySendReductionSucSms(plcReductionApply);
                    }
                }
                break;
            case PART_FINISHED:
                updatePlcReductionApply.setStatus(ReductionStatusEnum.PART_SUCCESS.getCode());
                row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
                log.info("reduction result,applyNo:{},row:{}", applyNo, row);
                if (row > 0) {
                    // 需要赋强公证场景，发送成功短信
                    boolean isNeedNotary = this.isNeedNotary(plcReductionApply);
                    if (isNeedNotary) {
                        reductionSmsService.trySendReductionSucSms(plcReductionApply);
                    }
                }
                break;
            case EXCEPTION:
                updatePlcReductionApply.setStatus(ReductionStatusEnum.FAIL.getCode());
                row = plcReductionApplyMapper.updateByHints(updatePlcReductionApply, condition, new Hints<>().ignoreNullValue(true));
                log.info("reduction result,applyNo:{},row:{}", applyNo, row);
                break;
            default:
                log.error("status error,applyNo:{},status:{}", applyNo, workOrderStatusEnum.getBizName());
                break;
        }
    }

    /**
     * Job同步减免状态
     *
     * @param applyNo 申请号
     * @param status  状态
     */
    public void syncReductionStatus(String applyNo, String status) {
        WorkOrderStatusEnum workOrderStatusEnum = WorkOrderStatusEnum.getEnumByBizName(status);
        if (workOrderStatusEnum == null) {
            log.error("status error,applyNo:{},status:{}", applyNo, status);
            return;
        }
        switch (workOrderStatusEnum) {
            // BPM状态处理
            case EXPIRED:
            case REJECTED:
            case SUCCESS:
                this.reductionBpmResult(applyNo, workOrderStatusEnum);
                break;
            // 减免调整结果状态
            case FINISHED:
            case PART_FINISHED:
            case EXCEPTION:
                this.reductionResultCallBack(applyNo, workOrderStatusEnum);
                break;
            default:
                log.info("status error,applyNo:{},status:{}", applyNo, status);
                break;
        }
    }

    /**
     * 减免过期后处理
     *
     * @param req req
     */
    @Async("reductionExecutor")
    public void afterOverdueReduction(OverdueReq req) {
        List<Long> idList = req.getIdList();
        // 需要赋强公证场景, 做后续逻辑
        Condition<PlcReductionApply> condition = new Condition<>(PlcReductionApply.class);
        condition.and().andIn(PlcReductionApply::getId, idList)
                .andEqual(PlcReductionApply::getStatus, ReductionStatusEnum.FAIL.getCode())
                .andEqual(PlcReductionApply::getFailReason, Constants.OVERDUE)
                .andEqual(PlcReductionApply::getNeedNotary, CommonFlag.YES.name());
        List<PlcReductionApply> plcReductionApplyList = plcReductionApplyMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(plcReductionApplyList)) {
            log.info("overdue reduction empty,idList:{}", idList);
            return;
        }
        plcReductionApplyList.forEach(plcReductionApply -> {
            try {
                // 且订单上也需要赋强公证
                boolean isNeedNotary = this.isNeedNotary(plcReductionApply);
                if (isNeedNotary) {
                    // 发送赋强公证结果
                    this.sendNotaryResultMsg(plcReductionApply, Constants.FAIL);
                    // 发送减免失效短信
                    reductionSmsService.trySendOverdueSms(plcReductionApply);
                }
            } catch (Exception e) {
                log.error("send reduction notary result fail,applyNo:{}", plcReductionApply.getApplyNo(), e);
            }
        });
    }

    /**
     * 发送赋强公证结果消息
     *
     * @param plcReductionApply 减免
     * @param status            状态
     */
    public void sendNotaryResultMsg(PlcReductionApply plcReductionApply, String status) {
        String workOrderNo = plcReductionApply.getWorkOrderNo();
        if (StringUtils.isBlank(workOrderNo)) {
            log.info("workOrderNo is null,applyNo:{}", plcReductionApply.getApplyNo());
            return;
        }
        ReductionNotaryResultVO reductionNotaryResultVO = new ReductionNotaryResultVO();
        reductionNotaryResultVO.setUid(plcReductionApply.getUid());
        reductionNotaryResultVO.setWorkOrderNo(workOrderNo);
        reductionNotaryResultVO.setSignStatus(status);
        String now = DateUtils.convert2Str(new Date(), DateUtils.YMD2);
        List<String> orderNoList = plcReductionOrderMapper.selectOrderNoByApplyId(plcReductionApply.getId());
        reductionNotaryResultVO.setOrderInfos(orderNoList.stream()
                .map(orderNo -> {
                    ReductionNotaryOrderResultVO reductionNotaryOrderResultVO = new ReductionNotaryOrderResultVO();
                    reductionNotaryOrderResultVO.setOrderNo(orderNo);
                    reductionNotaryOrderResultVO.setSignDate(now);
                    return reductionNotaryOrderResultVO;
                })
                .collect(Collectors.toList()));
        log.info("send reduction notary result start,msg:{}", reductionNotaryResultVO);
        rabbitTemplate.convertAndSend(RabbitConstants.REDUCTION_NOTARY_EXCHANGE, null, reductionNotaryResultVO);
        log.info("send reduction notary result end,msg:{}", reductionNotaryResultVO);
    }

    /**
     * 是否需要赋强公证
     *
     * @param plcReductionApply plcReductionApply
     * @return boolean true 是 false 否
     */
    private boolean isNeedNotary(PlcReductionApply plcReductionApply) {
        String needNotary = plcReductionApply.getNeedNotary();
        if (!CommonFlag.YES.name().equals(needNotary)) {
            log.info("no need notary,applyNo:{}", plcReductionApply.getApplyNo());
            return false;
        }
        Condition<PlcReductionOrder> orderCondition = new Condition<>(PlcReductionOrder.class);
        orderCondition.and().andEqual(PlcReductionOrder::getApplyId, plcReductionApply.getId())
                .andEqual(PlcReductionOrder::getIsNotary, CommonFlag.YES.name());
        long count = plcReductionOrderMapper.countByCondition(orderCondition);
        if (count == 0) {
            log.info("no need notary,applyNo:{}", plcReductionApply.getApplyNo());
            return false;
        }
        return true;
    }

    /**
     * 检验是否存在申请中的数据
     *
     * @param uid uid
     * @return boolean true 是 false 否
     */
    private boolean checkApplyIng(String uid) {
        Condition<PlcReductionApply> condition = new Condition<>(PlcReductionApply.class);
        condition.and().andEqual(PlcReductionApply::getUid, uid)
                .andIn(PlcReductionApply::getStatus, REDUCTION_APPLY_LIMIT)
                .andGreaterThanEqual(PlcReductionApply::getCreatedAt, DateUtils.getCurrentDate());
        long count = plcReductionApplyMapper.countByCondition(condition);
        return count > 0;
    }

    /**
     * 校验是否时间窗口限制
     *
     * @return boolean true 在 false 否
     */
    private boolean checkTimeInLimit() {
        ReductionTimeWinDTO reductionTimeWin = configs.getReductionTimeWin();
        if (Objects.isNull(reductionTimeWin)) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_TIME_WIN_IS_NULL_CODE,
                    ErrorResponseConstant.REUDCT_TIME_WIN_IS_NULL_MSG);
        }
        try {
            LocalTime start = LocalTime.parse(reductionTimeWin.getStartTime());
            LocalTime end = LocalTime.parse(reductionTimeWin.getEndTime());
            LocalTime now = LocalTime.now();
            return now.isBefore(start) || now.isAfter(end);
        } catch (Exception e) {
            log.error("减免时间窗口格式错误,reductionTimeWin:{}", reductionTimeWin, e);
            throw new CjjClientException(ErrorResponseConstant.REUDCT_TIME_WIN_FMORT_ERROR_CODE,
                    ErrorResponseConstant.REUDCT_TIME_WIN_FMORT_ERROR_MSG);
        }
    }

    /**
     * 客户维度最高可减免金额请求对象
     *
     * @param uid          uid
     * @param adjustExceed 调整范围
     * @param adjustType   调整分类
     * @return QueryCustomerOrderInfoReq
     */
    private QueryCustomerOrderInfoReq buildQueryCustomerOrderInfoReq(String uid, String adjustExceed, String adjustType) {
        QueryCustomerOrderInfoReq queryCustomerOrderInfoReq = new QueryCustomerOrderInfoReq();
        queryCustomerOrderInfoReq.setRequestType(RequestTypeEnum.RD);
        queryCustomerOrderInfoReq.setUid(uid);
        queryCustomerOrderInfoReq.setAdjustExceed(AdjustExceedEnum.valueOf(adjustExceed));
        queryCustomerOrderInfoReq.setOrderType(AjustOrderTypeEnum.ALL);
        queryCustomerOrderInfoReq.setAdjustType(adjustType);
        queryCustomerOrderInfoReq.setAdjustDirection(DirectionEnum.DOWN);
        return queryCustomerOrderInfoReq;
    }

    /**
     * 试算请求对象
     *
     * @param repayOrderInfo        repayOrderInfo
     * @param userId                userId
     * @param adjustExceed          调整范围
     * @param availableAdjustAmount availableAdjustAmount
     * @param adjustType            调整分类
     * @param adjustTotalAmount     adjustTotalAmount
     * @return CustomerTrialReq
     */
    private CustomerTrialReq buildCustomerTrialReq(QueryCustomerOrderInfoResp repayOrderInfo,
                                                   Long userId,
                                                   String adjustExceed,
                                                   Integer availableAdjustAmount,
                                                   String adjustType,
                                                   Integer adjustTotalAmount) {
        CustomerTrialReq customerTrialReq = new CustomerTrialReq();
        customerTrialReq.setRequestType(RequestTypeEnum.RD);
        customerTrialReq.setOrderType(AjustOrderTypeEnum.ALL);
        customerTrialReq.setAdjustDirection(DirectionEnum.DOWN);
        customerTrialReq.setAdjustExceed(AdjustExceedEnum.valueOf(adjustExceed));
        customerTrialReq.setHandledId(userId);
        customerTrialReq.setAvailableAdjustAmount(availableAdjustAmount);
        customerTrialReq.setAdjustType(adjustType);
        customerTrialReq.setAdjustTotalAmount(adjustTotalAmount);
        List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoList = repayOrderInfo.getOrderInfoList();
        List<CustomerTrialReq.AdjustOrderTrialReq> adjustOrderTrialList = orderInfoList.stream().map(orderInfo -> {
            List<QueryCustomerOrderInfoResp.StagePlanInfoResp> stagePlanInfoList = orderInfo.getStagePlanInfoList();
            List<String> stagePlanNoList = stagePlanInfoList.stream()
                    .map(QueryCustomerOrderInfoResp.StagePlanInfoResp::getStagePlanNo)
                    .collect(Collectors.toList());
            CustomerTrialReq.AdjustOrderTrialReq trialReq = new CustomerTrialReq.AdjustOrderTrialReq();
            trialReq.setOrderNo(orderInfo.getOrderNo());
            trialReq.setStagePlanInfoList(stagePlanNoList);
            return trialReq;
        }).collect(Collectors.toList());
        customerTrialReq.setOrderInfoList(adjustOrderTrialList);
        return customerTrialReq;
    }

    /**
     * 保存减免订单信息
     *
     * @param orderInfoList 订单
     * @param needNotary    是否需要赋强公证
     * @param applyId       减免申请Id
     * @return List<PlcReductionOrder>
     */
    private List<PlcReductionOrder> buildReductionOrder(List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoList, String needNotary, Long applyId) {
        boolean isNeedNotary = CommonFlag.YES.name().equals(needNotary);
        List<PlcReductionOrder> reductionOrderList = Lists.newArrayList();
        // 查询赋强公证中的订单
        List<String> orderNoList = orderInfoList.stream().map(QueryCustomerOrderInfoResp.OrderInfoResp::getOrderNo).collect(Collectors.toList());
        List<String> inNotaryOrderNoList = notaryRepository.selectInNotaryOrderNoList(orderNoList);
        for (QueryCustomerOrderInfoResp.OrderInfoResp orderInfo : orderInfoList) {
            String orderNo = orderInfo.getOrderNo();
            // 赋强公证标识
            boolean isNotaryOrder = notaryService.isNotaryOrderUseLoaningOrderLabel(orderNo);
            PlcReductionOrder reductionOrder = PlcReductionOrder.builder()
                    .applyId(applyId)
                    .orderNo(orderNo)
                    .bankName(orderInfo.getBankName())
                    .assetId(orderInfo.getAssetId())
                    .overdueStatus(orderInfo.getOrderOverDueStatus())
                    .totalLeftFee(orderInfo.getFeeTotal())
                    .adjustAmount(orderInfo.getAdjustAmount())
                    .isNotary(isNeedNotary && isNotaryOrder && !inNotaryOrderNoList.contains(orderNo) ? CommonFlag.YES.name() : CommonFlag.NO.name())
                    .totalLeftPrincipal(orderInfo.getTotalLeftPrincipal())
                    .build();
            reductionOrderList.add(reductionOrder);
        }
        return reductionOrderList;
    }

    /**
     * 减免发起接口请求对象
     *
     * @param queryCustomerOrderInfoResp 客户订单信息
     * @param plcReductionApply          减免申请
     * @param plcReductionOrderList      减免订单
     * @return StartWorkOrderReq
     */
    private StartWorkOrderReq buildStartWorkOrderReq(QueryCustomerOrderInfoResp queryCustomerOrderInfoResp,
                                                     PlcReductionApply plcReductionApply,
                                                     List<PlcReductionOrder> plcReductionOrderList) {
        // 需要赋强公证的订单
        List<String> needNotaryOrderNoList = plcReductionOrderList.stream()
                .filter(plcReductionOrder -> CommonFlag.YES.name().equals(plcReductionOrder.getIsNotary()))
                .map(PlcReductionOrder::getOrderNo).collect(Collectors.toList());
        // 订单信息
        List<QueryCustomerOrderInfoResp.OrderInfoResp> orderInfoList = queryCustomerOrderInfoResp.getOrderInfoList();
        List<StartWorkOrderReq.AccountAdjustTrial> accountAdjustTrialList = orderInfoList.stream()
                .map(orderInfo -> this.buildAccountAdjustTrial(orderInfo, needNotaryOrderNoList)).collect(Collectors.toList());
        // 附件
        List<String> filePathList = null;
        String fileSource = null;
        List<PlcCollectionFileInfo> fileInfoList = plcCollectionFileInfoMapper.findByUnionIdAndCategory(plcReductionApply.getId(), FileCategoryEnum.REDUCTION.getCode());
        if (CollectionUtils.isNotEmpty(fileInfoList)) {
            filePathList = fileInfoList.stream().map(PlcCollectionFileInfo::getFilePath).collect(Collectors.toList());
            fileSource = fileInfoList.get(Constants.ZERO).getFileSource();
        }
        // 发起人
        String realOperator;
        String operator;
        if (StringUtils.equals(plcReductionApply.getUserType(), DepartmentType.OUTER.name())) {
            // 委外查询机构负责人
            realOperator = plcUserMapper.getRealNameByid(plcReductionApply.getOperator());
            operator = plcDepartmentMapper.getOwnerRealNameByUserId(plcReductionApply.getOperator());
        } else {
            realOperator = plcUserMapper.getRealNameByid(plcReductionApply.getOperator());
            operator = realOperator;
        }
        return StartWorkOrderReq.builder()
                .requestType(RequestTypeEnum.RD)
                .handledId(plcReductionApply.getOperator())
                .realOperator(realOperator)
                .operator(operator)
                .orderMaxAdjustAmount(queryCustomerOrderInfoResp.getOrderMaxAdjustAmount())
                .uidMaxAdjustAmount(queryCustomerOrderInfoResp.getUidMaxAdjustAmount())
                .riskAmountRate(queryCustomerOrderInfoResp.getRiskAmountRate())
                .adjustExceed(AdjustExceedEnum.valueOf(plcReductionApply.getAdjustExceed()))
                .riskExceedAmount(Objects.nonNull(queryCustomerOrderInfoResp.getRiskExceedAmount()) ?
                        queryCustomerOrderInfoResp.getRiskExceedAmount() : Constants.ZERO)
                .adjustDirection(DirectionEnum.DOWN)
                .adjustType(plcReductionApply.getAdjustType())
                .adjustReason(plcReductionApply.getAdjustReason())
                .adjustTotalAmount(plcReductionApply.getAdjustTotalAmount())
                .description(plcReductionApply.getDescription())
                .annexPaths(filePathList)
                .annexSource(fileSource)
                .expireDayAutoAdjust(queryCustomerOrderInfoResp.getExpireDayAutoAdjust())
                .orderInfoList(accountAdjustTrialList)
                .bizSerial(plcReductionApply.getApplyNo())
                .build();
    }

    /**
     * 减免发起接口请求-构建试算分期信息
     *
     * @param orderInfo             订单
     * @param needNotaryOrderNoList 需要赋强公证的订单
     * @return StartWorkOrderReq.AccountAdjustTrial
     */
    private StartWorkOrderReq.AccountAdjustTrial buildAccountAdjustTrial(QueryCustomerOrderInfoResp.OrderInfoResp orderInfo,
                                                                         List<String> needNotaryOrderNoList) {
        // 分期
        List<QueryCustomerOrderInfoResp.StagePlanInfoResp> stagePlanInfoList = orderInfo.getStagePlanInfoList();
        List<StartWorkOrderReq.AccountAdjustTrial.PlanInfos> planInfos = stagePlanInfoList.stream().map(stagePlanInfo -> {
            StartWorkOrderReq.AccountAdjustTrial.PlanInfos infos = new StartWorkOrderReq.AccountAdjustTrial.PlanInfos();
            infos.setExceedStatus(stagePlanInfo.getExceedStatus());
            infos.setStagePlanNo(stagePlanInfo.getStagePlanNo());
            infos.setObtainedLabel(stagePlanInfo.getObtainedLabel());
            // 本次调整成分
            List<QueryCustomerOrderInfoResp.AdjustComponentInfo> adjustComponentInfos = stagePlanInfo.getAdjustComponentInfos();
            Map<String, Integer> adjustComponentInfoMap = adjustComponentInfos.stream()
                    .collect(Collectors.toMap(key -> key.getComponents().getFullQualifiedName(),
                            QueryCustomerOrderInfoResp.AdjustComponentInfo::getAmount,
                            (v1, v2) -> v1));
            // 调整前成分
            List<QueryCustomerOrderInfoResp.PreAdjustComponentInfo> preAdjustComponentInfos = stagePlanInfo.getPreAdjustComponentInfos();
            List<StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> adjustComponentInfoList = preAdjustComponentInfos.stream()
                    .filter(preAdjustComponentInfo -> !StringUtils.equals(ComponentsEnum.PRINCIPAL.getFullQualifiedName(),
                            preAdjustComponentInfo.getComponents().getFullQualifiedName()))
                    .map(preAdjustComponentInfo -> {
                        // 分期计划不传本金，本次成分未调整传0
                        Integer amount = adjustComponentInfoMap.get(preAdjustComponentInfo.getComponents().getFullQualifiedName());
                        StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo info = new StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo();
                        info.setAmount(Objects.nonNull(amount) ? amount : 0);
                        info.setComponents(preAdjustComponentInfo.getComponents());
                        info.setLeftAmount(preAdjustComponentInfo.getLeftAmount());
                        return info;
                    }).collect(Collectors.toList());
            infos.setAdjustComponentInfos(adjustComponentInfoList);
            return infos;
        }).collect(Collectors.toList());
        // 组装
        StartWorkOrderReq.AccountAdjustTrial adjustTrial = reductionConverter.toAccountAdjustTrial(orderInfo);
        adjustTrial.setStagePlanInfoList(planInfos);
        // 赋强公证标识
        String orderNo = orderInfo.getOrderNo();
        if (needNotaryOrderNoList.contains(orderNo)) {
            adjustTrial.setConfirmScence(ConfirmScenceEnum.FPN_CONFIRM);
        }
        return adjustTrial;
    }

    /**
     * 组装订单成分
     *
     * @param plcReductionOrderList 减免订单
     * @param orderComponentsInfos  减免订单成分
     */
    private void assembleOrderAmountComponent(List<PlcReductionOrder> plcReductionOrderList, List<OrderComponentsInfo> orderComponentsInfos) {
        if (CollectionUtils.isEmpty(plcReductionOrderList)) {
            log.info("order is empty,orderComponentsInfos:{}", orderComponentsInfos);
            return;
        }
        if (CollectionUtils.isEmpty(orderComponentsInfos)) {
            log.info("components is empty,plcReductionOrderList:{}", plcReductionOrderList);
            return;
        }
        Map<String, List<OrderComponentsInfo.AdjustComponentInfo>> orderNoAndAdjustComponentInfoList = orderComponentsInfos.stream()
                .collect(Collectors.toMap(OrderComponentsInfo::getOrderNo, OrderComponentsInfo::getAdjustComponentInfos,
                        (k1, k2) -> k2));
        plcReductionOrderList.forEach(plcReductionOrder -> {
            String orderNo = plcReductionOrder.getOrderNo();
            List<OrderComponentsInfo.AdjustComponentInfo> adjustComponentInfoList = orderNoAndAdjustComponentInfoList.get(orderNo);
            if (CollectionUtils.isNotEmpty(adjustComponentInfoList)) {
                this.assembleOrderAmountComponent(plcReductionOrder, adjustComponentInfoList);
            }
        });
    }

    /**
     * 组装订单成分
     *
     * @param plcReductionOrder       减免订单
     * @param adjustComponentInfoList 订单成分
     */
    private void assembleOrderAmountComponent(PlcReductionOrder plcReductionOrder, List<OrderComponentsInfo.AdjustComponentInfo> adjustComponentInfoList) {
        AtomicInteger otherFee = new AtomicInteger(0);
        adjustComponentInfoList.forEach(adjustComponentInfo -> {
            switch (adjustComponentInfo.getComponents()) {
                case PRINCIPAL:
                    Optional.ofNullable(adjustComponentInfo.getAfterLeftAmount()).ifPresent(amt -> plcReductionOrder.setPrincipal(new BigDecimal(amt)));
                    break;
                case INTEREST:
                    Optional.ofNullable(adjustComponentInfo.getAfterLeftAmount()).ifPresent(amt -> plcReductionOrder.setInterest(new BigDecimal(amt)));
                    break;
                case FEE:
                    Optional.ofNullable(adjustComponentInfo.getAfterLeftAmount()).ifPresent(amt -> plcReductionOrder.setFee(new BigDecimal(amt)));
                    break;
                case LATE_FEE:
                    Optional.ofNullable(adjustComponentInfo.getAfterLeftAmount()).ifPresent(amt -> plcReductionOrder.setLateFee(new BigDecimal(amt)));
                    break;
                case WARRANTY_FEE:
                    Optional.ofNullable(adjustComponentInfo.getAfterLeftAmount()).ifPresent(amt -> plcReductionOrder.setWarrantyFee(new BigDecimal(amt)));
                    break;
                case EARLY_SETTLE_FEE:
                    Optional.ofNullable(adjustComponentInfo.getAfterLeftAmount()).ifPresent(amt -> plcReductionOrder.setEarlySettleFee(new BigDecimal(amt)));
                    break;
                default:
                    Integer afterLeftAmount = adjustComponentInfo.getAfterLeftAmount();
                    if (afterLeftAmount != null) {
                        otherFee.addAndGet(afterLeftAmount);
                    }
                    break;
            }
            plcReductionOrder.setOtherFee(new BigDecimal(otherFee.get()));
        });
        BigDecimal unpaidAmount = PriceFormatUtils.sum(plcReductionOrder.getPrincipal(),
                plcReductionOrder.getInterest(),
                plcReductionOrder.getFee(),
                plcReductionOrder.getLateFee(),
                plcReductionOrder.getWarrantyFee(),
                plcReductionOrder.getEarlySettleFee(),
                plcReductionOrder.getOtherFee());
        plcReductionOrder.setUnpaidAmount(unpaidAmount);
    }

    public ReductionSignInfoResp reductionSignInfo(ReductionSignInfoReq req) {
        String uid = req.getUid();
        String reductionNo = req.getReductionNo();
        ReductionSignInfoResp res = new ReductionSignInfoResp();
        PlcReductionApply reductionApply = queryReductionApply(reductionNo);
        if (Objects.isNull(reductionApply)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该减免编号不存在！");
        }
        //是否过期
        boolean isExpired = Constants.OVERDUE.equals(reductionApply.getFailReason());
        //是否本人
        boolean isSelf = uid.equals(reductionApply.getUid());
        if (!isSelf) {
            res.setIsSelf(false);
            res.setIsExpired(isExpired);
            return res;
        }
        List<PlcReductionOrder> reductionOrders = queryOrders(reductionNo);
        if (CollectionUtils.isEmpty(reductionOrders)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该减免订单不存在！");
        }
        res.setIsExpired(isExpired);
        res.setIsSelf(true);
        res.setNotaryFlag(getNotaryFlag(reductionApply.getStatus()));
        res.setOrderNos(reductionOrders.stream().map(PlcReductionOrder::getOrderNo).collect(Collectors.toList()));
        ReductionConfig reductionConfig = configs.getReductionConfig();
        List<ContractVO> contractVOS = esignService.queryTemplatesByStaticMappingRule(reductionConfig.getContractSceneCode(), reductionConfig.getContractScenePeriod());
        res.setContracts(contractVOS);
        return res;
    }

    public PlcReductionApply queryReductionApply(String reductionNo) {
        return plcReductionApplyMapper.findByApplyNo(reductionNo);
    }

    public ReductionContractInfoResp reductionContractInfo(ReductionContractInfoReq req) {
        //减免单号
        String reductionNo = req.getReductionNo();
        String orderNo = req.getOrderNo();
        PlcReductionApply reductionApply = queryReductionApply(reductionNo);
        if (Objects.isNull(reductionApply)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该减免编号不存在！");
        }
        //订单号
        Condition<PlcReductionOrder> orderCondition = new Condition<>(PlcReductionOrder.class);
        orderCondition.and().andEqual(PlcReductionOrder::getApplyId, reductionApply.getId()).andEqual(PlcReductionOrder::getOrderNo, orderNo);
        List<PlcReductionOrder> reductionOrders = plcReductionOrderMapper.findAllByCondition(orderCondition);
        if (CollectionUtils.isEmpty(reductionOrders)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该减免订单不存在！");
        }
        ReductionContractInfoResp resp = new ReductionContractInfoResp();
        List<ReductionContractInfoVO> contractInfos = new ArrayList<>();
        req.getContractCode().forEach(contractCode -> {
            Map<String, Object> contracgettParamMap = this.getContracgettParamMap(contractCode, orderNo);
            // 根据动态参数，填充静态协议
            ContractStaticReq contractStaticReq = new ContractStaticReq();
            contractStaticReq.setTemplateCode(contractCode);
            contractStaticReq.setNewParams(contracgettParamMap);
            contractStaticReq.setUid(reductionApply.getUid());
            ContractStaticResp contractStaticResp = esignService.getStaticContractContent(contractStaticReq);
            if (contractStaticResp == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
            }
            String context = contractStaticResp.getContext();
            if (StringUtils.isBlank(context)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取协议失败，请稍后重试！");
            }
            ReductionContractInfoVO reductionContractInfoVO = new ReductionContractInfoVO();
            reductionContractInfoVO.setContractCode(contractCode);
            reductionContractInfoVO.setContractContent(contractStaticResp.getContext());
            contractInfos.add(reductionContractInfoVO);
        });
        resp.setContractInfos(contractInfos);
        return resp;
    }

    /**
     * 组装协议-动态参数
     *
     * @param contractCode 协议Code
     * @return Map<String, Object>
     */
    private Map<String, Object> getContracgettParamMap(String contractCode, String orderNo) {
        ReductionConfig reductionConfig = configs.getReductionConfig();
        //赋强公证程序文件
        if (reductionConfig.getNotaryContractCode().equals(contractCode)) {
            return this.getPlanContractParam(orderNo);
        }
        //赋强公证承诺书
        if (reductionConfig.getNotaryPromiseContractCode().equals(contractCode)) {
            return this.getNotaryPromiseContractCode(orderNo);
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不支持的协议！");
    }

    private Map<String, Object> getNotaryPromiseContractCode(String orderNo) {
        //订单是否可以进行赋强公证
        Map<String, Object> paramMap = this.getFeaturehubValue(orderNo);
        log.info("orderNo:{}, paramMap:{}", orderNo, paramMap);
        if (Objects.isNull(paramMap)) {
            throw new CjjClientException(NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_CODE,
                    NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_MSG);
        }
        paramMap.put("signDay", new Date());
        return paramMap;
    }

    private Map<String, Object> getPlanContractParam(String orderNo) {
        //订单是否可以进行赋强公证
        Map<String, Object> paramMap = this.getFeaturehubValue(orderNo);
        log.info("orderNo:{}, paramMap:{}", orderNo, paramMap);
        if (Objects.isNull(paramMap)) {
            throw new CjjClientException(NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_CODE,
                    NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_MSG);
        }
        return paramMap;
    }

    public Integer getNotaryFlag(String status) {
        if (ReductionStatusEnum.NOTARY_WAIT.getCode().equals(status)) {
            return NotaryFlagEnum.NOTARY_WAIT.getCode();
        }
        if (notaryFlag.contains(status)) {
            return NotaryFlagEnum.SUCCESS.getCode();
        }
        if (ReductionStatusEnum.NOTARY_APPLY.getCode().equals(status)) {
            return NotaryFlagEnum.NOTARY_APPLY.getCode();
        }
        if (ReductionStatusEnum.NOTARY_EXCEPTION.getCode().equals(status)) {
            return NotaryFlagEnum.NOTARY_EXCEPTION.getCode();
        }
        return NotaryFlagEnum.NOTARY_WAIT.getCode();
    }

    public void reductionContractSign(ReductionSignInfoReq req) {
        distributedLock.lock(RedisLockKey.REDUCTION_CONTRACT_SIGN.getCode() + req.getReductionNo());
        try {
            //是否有赋强的单子
            ReductionNotaryApplyResultEvent notaryApplyResultEvent = new ReductionNotaryApplyResultEvent();
            List<PlcReductionOrder> plcReductionOrders = queryOrders(req.getReductionNo());
            if (CollectionUtils.isEmpty(plcReductionOrders)) {
                return;
            }
            //校验是否有赋强中的订单
            List<String> orderNoList = notaryRepository.selectInNotaryOrderNoList(plcReductionOrders.stream().map(PlcReductionOrder::getOrderNo).collect(Collectors.toList()));

            if (orderNoList.size() > 0) {
                notaryApplyResultEvent.setReductionNo(req.getReductionNo());
                notaryApplyResultEvent.setStatus(Constants.FAIL);
                notaryApplyResultEvent.setBizSerialNo(IdGenerator.randomUUID());
                notaryApplyResultEvent.setDescription(Constants.ReductionNotaryApplyResultEvent.ORDER_RUNNING);
                asyncEventBus.post(notaryApplyResultEvent);
                log.info("reduction notary applyresult,reductionNo:{},event:{}", req.getReductionNo(), notaryApplyResultEvent);
                return;
            }
            PlcReductionApply reductionApply = queryReductionApply(req.getReductionNo());
            if (!reductionApply.getStatus().equals(ReductionStatusEnum.NOTARY_WAIT.getCode())) {
                log.warn("减免状态不是待签署");
                return;
            }
            reductionApply.setStatus(ReductionStatusEnum.NOTARY_APPLY.getCode());
            plcReductionApplyMapper.updateByPrimaryKeySelective(reductionApply);
            //异步发起赋强
            Long operator = reductionApply.getOperator();
            ReductionNotaryApplyEvent notaryApplyEvent = new ReductionNotaryApplyEvent();
            notaryApplyEvent.setBizSerialNo(IdGenerator.randomUUID());
            notaryApplyEvent.setReductionNo(reductionApply.getApplyNo());
            notaryApplyEvent.setUserId(operator);
            notaryApplyEvent.setOrderNo(plcReductionOrders.stream().map(PlcReductionOrder::getOrderNo).collect(Collectors.toList()));
            asyncEventBus.post(notaryApplyEvent);
            log.info("reduction notary apply,reductionNo:{},event:{}", reductionApply.getApplyNo(), notaryApplyEvent);
        } finally {
            distributedLock.unlock(RedisLockKey.REDUCTION_CONTRACT_SIGN.getCode() + req.getReductionNo());
        }
    }

    public List<PlcReductionOrder> queryOrders(String reductionNo) {
        PlcReductionApply applyNo = plcReductionApplyMapper.findByApplyNo(reductionNo);
        Condition<PlcReductionOrder> orderCondition = new Condition<>(PlcReductionOrder.class);
        orderCondition.and().andEqual(PlcReductionOrder::getApplyId, applyNo.getId()).andEqual(PlcReductionOrder::getIsNotary, CommonFlag.YES.name());
        return plcReductionOrderMapper.findAllByCondition(orderCondition);
    }

    public Map<String, Object> getFeaturehubValue(String orderNo) {
        String featureValue = notaryService.getNotaryLoaningOrderNoLabelValue(orderNo);
        Map<String, Object> param = new HashMap<>(4);
        //订单是否可以进行赋强公证
        log.info("orderNo:{}, featureValue:{}", orderNo, featureValue);
        if (StringUtils.isBlank(featureValue)) {
            return param;
        }
        param.put("documentNo", orderNo);
        if (NotaryBusinessModeEnum.LOAN.getFeatureValue().equals(featureValue)) {
            param.put("creditor", configs.getNotaryConfigInfo().getLoanName());
            param.put("documentName", configs.getNotaryConfigInfo().getLoanContractName());
        } else if (NotaryBusinessModeEnum.GUARANTEE.getFeatureValue().equals(featureValue)) {
            param.put("creditor", configs.getNotaryConfigInfo().getGuaranteeName());
            param.put("documentName", configs.getNotaryConfigInfo().getGuaranteeContractName());
        }
        return param;
    }

    /**
     * 解密文件IdEn
     *
     * @param fileIdEnList fileIdEnList
     * @return List<Long>
     */
    private List<Long> decryptFileIdEn(List<String> fileIdEnList) {
        String commonAesKey = configs.getCommonAesKey();
        return fileIdEnList.stream()
                .map(fileIdEn -> {
                    String idStr;
                    try {
                        idStr = EncryptUtil.base64DecodeAndDecrypt(EncryptArithmetic.AES, fileIdEn, commonAesKey);
                    } catch (Exception e) {
                        log.error("decrypt error,fileIdEn:{}", fileIdEn, e);
                        throw new CjjClientException(ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_CODE,
                                ErrorResponseConstant.REUDCT_FILE_IS_NOT_EXISTS_MSG);
                    }
                    return Long.parseLong(idStr);
                })
                .collect(Collectors.toList());
    }

    /**
     * 构建失败原因
     *
     * @param message message
     * @return String
     */
    private String assembleFailMessage(String message) {
        return message.length() > Constants.MAX_LENGTH_500 ? message.substring(0, Constants.MAX_LENGTH_500) : message;
    }

    /**
     * 校验减免额度是否允许发起减免
     *
     * @param req                  req
     * @param aoUidMaxAdjustAmount AO侧客户最大可减免金额
     * @param userModel            用户
     */
    private void checkAmtBeforeApply(ApplyReq req, Integer aoUidMaxAdjustAmount, UserModel userModel) {
        // 获取策略额度
        Integer strategyAmount = this.getStrategyAmount(req, aoUidMaxAdjustAmount, userModel);
        if (strategyAmount == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.REDUCTION_STRATEGY_AMOUNT_ERROR_MSG);
        }
        // 本次调整的减免金额
        Integer adjustTotalAmount = PriceFormatUtils.getIntegerFormatValue(req.getAdjustTotalAmount());
        // 是否可减免：本次调整的减免金额 <= 策略额度
        boolean isCanReduction = adjustTotalAmount <= strategyAmount;
        if (!isCanReduction) {
            throw new CjjClientException(ErrorResponseConstant.REUDCT_AMOUNT_ERROR_CODE, ErrorResponseConstant.REUDCT_AMOUNT_ERROR_MSG);
        }
    }

    /**
     * 获取策略额度金额
     *
     * @param req                  req
     * @param aoUidMaxAdjustAmount AO侧客户最大可减免金额
     * @param userModel            用户
     * @return Integer
     */
    private Integer getStrategyAmount(ApplyReq req, Integer aoUidMaxAdjustAmount, UserModel userModel) {
        // 策略入参
        ReductionStrategyReq reductionStrategyReq = new ReductionStrategyReq();
        // 客户信息
        reductionStrategyReq.setUid(req.getUid());
        reductionStrategyReq.setAdjustType(req.getAdjustType());
        reductionStrategyReq.setAdjustExceed(req.getAdjustExceed());
        reductionStrategyReq.setAoUidMaxAdjustAmount(aoUidMaxAdjustAmount);
        // 经办信息
        reductionStrategyReq.setHandlerId(userModel.getUserId());
        return reductionStrategyRuleService.getStrategyAmount(reductionStrategyReq);
    }

}
