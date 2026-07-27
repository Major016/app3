package cn.caijiajia.collection.service;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.collection.bo.LendOrderVo;
import cn.caijiajia.collection.bo.LoanCountBo;
import cn.caijiajia.collection.bo.Page;
import cn.caijiajia.collection.common.req.LendingsReq;
import cn.caijiajia.collection.common.resp.DictEntryResp;
import cn.caijiajia.collection.common.vo.LendStagePlanVo;
import cn.caijiajia.collection.common.vo.RepayTradeInfoVo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.LoanProductTypeEnum;
import cn.caijiajia.collection.constant.StageOrderStatusEnum;
import cn.caijiajia.collection.delegator.LendengineFeignDelegator;
import cn.caijiajia.collection.delegator.RepayengineFeignDelegator;
import cn.caijiajia.collection.dto.OrderDetailDTO;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.PriceFormatUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.common.bo.LendFailReasonBo;
import cn.caijiajia.lendengine.common.req.QueryLendFailReasonReq;
import cn.caijiajia.lendengine.common.resp.LendFailReasonResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.req.QueryRepayApplyReq;
import cn.caijiajia.repayengine.common.resp.QueryRepayApplyResp;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.google.common.math.IntMath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 从riskoperation迁移
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class TradeService {
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private LendengineFeignDelegator lendengineFeignDelegator;

    @Autowired
    private RepayengineFeignDelegator repayengineFeignDelegator;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private Configs configs;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Autowired
    private UserInfoService userInfoService;

    // 局部缓存
    private static Cache<String, CardVo> cardInfoCache;

    static {
        cardInfoCache = CacheBuilder.newBuilder()
                .maximumSize(10000)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .initialCapacity(1000)
                .build();
    }

    public List<LendOrderVo> getDataPage_LendingOrder(LendingsReq lendingsReq) {
        ArrayList<Predicate<OrderDetailDTO>> conditions = this.getPredicates(lendingsReq);
        List<String> orderStatusList = lendingsReq.getOrderStatus();
        // 构造查询请求
        StageOrdersReq orderRequest = StageOrdersReq.builder().uid(lendingsReq.getUid()).includePlan(true).build();
        if (CollectionUtils.isNotEmpty(orderStatusList)) {
            orderRequest.setStatuses(orderStatusList);
        }

        try {
            // 发送查询请求
            List<OrderDetailDTO> boList = this.getDataList_LendOrderDto(orderRequest);
            Preconditions.checkState(boList != null, "查询放款订单返回为null");
            String samplingKey = "[样例数据]tradeService.getDataList_LendOrderDto";
            if (isEnabled(samplingKey)) {
                if (!boList.isEmpty()) {
                    log.info("根据条件查询放款交易数据 - " + samplingKey, boList.get(0));
                }
            }

            Predicate<OrderDetailDTO> criteria = bo -> true;
            for (Predicate<OrderDetailDTO> each : conditions) {
                criteria = criteria.and(each);
            }

            // 转换BO为VO
            List<LendOrderVo> voList = boList.stream()
                    .filter(criteria)
                    .map(this::transformBo2Vo_LendOrder)
                    .collect(Collectors.toList()); // 查询订单信息

            if (CollectionUtils.isNotEmpty(voList)) {
                voList.sort((c1, c2) -> CommonUtils.timeSortDesc(c1.getCreatedAt(), c2.getCreatedAt()));
            }
            //过滤借款失败的金额
            voList.stream().forEach(a -> {
                if (StringUtils.equalsIgnoreCase(a.getStatus(), "借款失败")) {
                    a.setPaidPrincipal(0);
                }

            });
            return voList; // 返回订单VO数据
        } catch (Exception e) {
            throw new CjjClientException(1, "根据条件查询放款交易数据 - 异常 - " + e.getMessage(), JSONObject.toJSONString(orderRequest), e);
        }
    }

    /**
     * 获得订单数据过滤条件集合
     *
     * @param lendingsReq 放款交易查询参数
     * @return 过滤条件集合
     */
    public ArrayList<Predicate<OrderDetailDTO>> getPredicates(LendingsReq lendingsReq) {
        ArrayList<Predicate<OrderDetailDTO>> conditions = Lists.newArrayList();
        try {
            // 获取用户平台
//            String companyBody = ParameterThreadLocal.getEnterprise();
//            // 客户平台清单
//            ArrayList<String> companyBodies = Lists.newArrayList("zhihe", "shuhe");
            Preconditions.checkArgument(StringUtils.isNotBlank(lendingsReq.getUid()), "“客户uid不能为空");
//            Preconditions.checkArgument(companyBodies.contains(companyBody), "非法的客户平台");

            // 产品类型要合法
            LoanProductTypeEnum productTypeEnum = EnumUtils.getEnum(LoanProductTypeEnum.class, lendingsReq.getProductType());
            if (StringUtils.isNotBlank(lendingsReq.getProductType())) {
                Preconditions.checkArgument(productTypeEnum != null, "非法的产品类型");

                if (!"NULL".equals(productTypeEnum.getProduct())) {
                    Predicate<OrderDetailDTO> conditionProductType = bo -> StringUtils.isNotBlank(bo.getProduct()) && bo.getProduct().equals(productTypeEnum.getProduct());
                    conditions.add(conditionProductType);
                } else {
                    Predicate<OrderDetailDTO> conditionBusinessType = bo -> StringUtils.isNotBlank(bo.getBusinessType()) && bo.getBusinessType().equals(productTypeEnum.getBusinessType());
                    conditions.add(conditionBusinessType);

                    Predicate<OrderDetailDTO> conditionProductType = bo -> StringUtils.isBlank(bo.getProduct());
                    conditions.add(conditionProductType);
                }

            }

            // 放款机构要合法
            if (StringUtils.isNotBlank(lendingsReq.getBank())) {
                Predicate<OrderDetailDTO> conditionBank = bo -> StringUtils.isNotBlank(bo.getBank())
                        && StringUtils.isNotBlank(bo.getAssetId())
                        && (bo.getBank() + "-" + bo.getAssetId()).equals(lendingsReq.getBank());
                conditions.add(conditionBank);
            }

            // 放款机构要合法
            if (CollectionUtils.isNotEmpty(lendingsReq.getBankList())) {
                Predicate<OrderDetailDTO> conditionBankList = bo -> StringUtils.isNotBlank(bo.getBank())
                        && StringUtils.isNotBlank(bo.getAssetId())
                        && lendingsReq.getBankList().contains(bo.getBank() + "-" + bo.getAssetId());
                conditions.add(conditionBankList);
            }

            // 订单状态要合法
            List<String> orderStatusList = lendingsReq.getOrderStatus();
            if (CollectionUtils.isNotEmpty(orderStatusList)) {
                for (String orderStatus : orderStatusList) {
                    Preconditions.checkArgument(EnumUtils.getEnum(StageOrderStatusEnum.class, orderStatus) != null, "非法的订单状态：" + orderStatus);
                }
            }

            // -时间范围要合法：起始顺序要合法、起始不能太早，截止不能超出现在；否则修正对应值
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime beginDate = lendingsReq.getBeginTimestamp() != null ? LocalDateTime.fromDateFields(new Date(lendingsReq.getBeginTimestamp())) : now.minusYears(25);
            LocalDateTime endDate = lendingsReq.getEndTimestamp() != null ? LocalDateTime.fromDateFields(new Date(lendingsReq.getEndTimestamp())) : now;

            Preconditions.checkArgument(endDate.isAfter(beginDate) && beginDate.plusHours(1).isBefore(endDate), "非法的查询时间范围");
            Preconditions.checkState(!beginDate.isBefore(now.minusYears(25)), "查询起始时间须在最近25年内");
            if (endDate.isAfter(now)) {
                log.info("查询截止时间须在当前时间之前, 修正该时间为当前时间");
                endDate = now;
            }

            final Date _beginDate = beginDate.toDate();
            final Date _endDate = endDate.toDate();
            Predicate<OrderDetailDTO> conditionDateRange = bo -> _beginDate.before(bo.getCreatedAt()) && _endDate.after(bo.getCreatedAt());
            conditions.add(conditionDateRange);

            // 排除某些交易类型
            List<String> businessTypes = configs.getBusinessTypesFilter();
            if (CollectionUtils.isNotEmpty(businessTypes)) {
                Predicate<OrderDetailDTO> filter = bo -> !businessTypes.contains(bo.getBusinessType());
                conditions.add(filter);
            }

            // 新增资产类型过滤
            String assetType = lendingsReq.getAssetType();
            if (StringUtils.isNotBlank(assetType)) {
                Preconditions.checkArgument(!AssetAttributeEnum.UNKNOWN.equals(AssetAttributeEnum.getAssetAttributeEnumByCode(assetType)), "非法的资产类型：" + assetType);

                Predicate<OrderDetailDTO> filter = bo -> assetType.equals(bo.getAssetAttribute());
                conditions.add(filter);
            }
        } catch (Exception e) {
            throw new CjjClientException(400, "根据条件查询放款交易数据 - 异常 - " + e.getMessage(), e);
        }

        return conditions;
    }

    /**
     * 针对放款交易订单进行Bo2Vo转换
     *
     * @param dto
     * @return
     */
    private LendOrderVo transformBo2Vo_LendOrder(OrderDetailDTO dto) {
        // 填入订单主体信息
        String yearRatio = null;
        if (dto.getAnnualFeeRate() != null) {
            yearRatio = dto.getAnnualFeeRate().setScale(2, BigDecimal.ROUND_HALF_UP) + "%";
        }

        LoanProductTypeEnum productTypeEnum = LoanProductTypeEnum.getTypeEnum(dto.getBusinessType(), dto.getProduct());

        // bankName从资金配置中心获取
        String bankKey = dto.getBank() + "-" + dto.getAssetId();
        String bankName = configs.getFundsPartner().get(bankKey) != null
                ? configs.getFundsPartner().get(bankKey).getAssetName()
                : configs.getAssetBankMapping().get(dto.getBank());
        LendOrderVo vo = LendOrderVo.builder()
                .accountNo(dto.getAccountNo())
                .orderNo(dto.getOrderNo())
                .product(productTypeEnum != null ? productTypeEnum.getLabel() : dto.getProduct())
                .yearRatio(yearRatio)
                .cardId(dto.getLendCardId())
                .principal(dto.getPrincipal())//借款金额脱敏成0
                .createdAt(dto.getCreatedAt() != null ? dto.getCreatedAt().getTime() : null)
                .status(StageOrderStatusEnum.fromValue(dto.getStatus()) != null ? StageOrderStatusEnum.getTransLabel(dto.getStatus(), dto.getExceedDay()) : dto.getStatus())
                .bank(dto.getBank())
                .bankName(bankName)
                .stage(dto.getStage())
                .soldTo(dto.getSoldTo())
                .source(dto.getChannel())
                .overDueStatus(dto.getOverDueStatus())
                .allFee(dto.getAllFee())
                .allWarrantyFee(dto.getAllWarrantyFee())
                .allAmcFee(dto.getAllAmcFee())
                .leftAmount(dto.getLeftAmount())
                .leftCompoundInterest(dto.getLeftCompoundInterest())
                .leftFee(dto.getLeftFee())
                .leftInterest(dto.getLeftInterest())
                .leftLateFee(dto.getLeftLateFee())
                .leftAmcFee(dto.getLeftAmcFee())
                .leftPrincipal(dto.getLeftPrincipal())
                .leftWarrantyFee(dto.getLeftWarrantyFee())
                .leftPrepaymentFee(dto.getLeftPrepaymentFee())
                .paidAmount(dto.getPaidAmount())
                .paidCompoundInterest(dto.getPaidCompoundInterest())
                .paidFee(dto.getPaidFee())
                .paidInterest(dto.getPaidInterest())
                .paidLateFee(dto.getPaidLateFee())
                .paidAmcFee(dto.getPaidAmcFee())
                .paidPrincipal(dto.getPaidPrincipal())
                .paidWarrentyFee(dto.getPaidWarrentyFee())
                .schdTotRebatePrinAmtTotal(dto.getSchdTotRebatePrinAmt())
                .leftRebatePrinAmtTotal(dto.getLeftRebatePrinAmt())
                .rebatedPrinAmtTotal(dto.getRebatedPrinAmt())
                .build();

        // 获取订单扩展信息
        // -借款卡信息
        if (StringUtils.isNotBlank(dto.getLendCardId())) {
            String lendCardId = dto.getLendCardId();
            CardVo cardVo = cardInfoCache.getIfPresent(lendCardId);
            if (cardVo == null) {
                cardVo = userInfoService.getCardsByCardId(lendCardId);
            }

            if (cardVo != null) {
                cardInfoCache.put(lendCardId, cardVo);
                vo.setCardBank(cardVo.getBankName());
                vo.setCardType(CardType.CREDIT.equals(cardVo.getCardType()) ? "信用卡" : "借记卡");
                vo.setCardNo(cardVo.getCardNo());
            } else {
                vo.setCardBank("#NOT_EXIST#");
                vo.setCardType("#NOT_EXIST#");
                vo.setCardNo("#NOT_EXIST#");
            }
        } else {
            vo.setCardBank("#ERROR#");
            vo.setCardType("#ERROR#");
            vo.setCardNo("#ERROR#");
        }

        ArrayList<String> searchOrderNoList = Lists.newArrayList(dto.getOrderNo());

        // -第三方交易信息
        List<LendFailReasonBo> reasons = this.getTransResult_ThirdParty(searchOrderNoList);
        if (CollectionUtils.isNotEmpty(reasons)) {
            try {
                Preconditions.checkState(reasons.size() > 0, "逻辑分支错误 - 请检查代码");
                if (reasons.size() > 1) {
                    log.warn("第三方交易信息 - 存在多条记录 - 请校验业务");
                }
                String reasonStr = reasons.stream()
                        .map(LendFailReasonBo::getFailedReason)
                        .collect(Collectors.joining(";<br />"));
                vo.setTransResultThirdParty("[综合]" + reasonStr);
            } catch (Exception e) {
                log.warn("第三方交易信息 - 发生异常 - {}", e.getMessage(), e);
                vo.setTransResultThirdParty("#ERROR#");
            }
        }

        if (StageOrderStatusEnum.LEND_FAIL.getValue().equals(dto.getStatus())) {
            vo.setTransResultFirstParty("由于银行系统原因借款失败，请重新提交");
        } else if (StageOrderStatusEnum.LOAN_DENIED.getValue().equals(dto.getStatus())) {
            vo.setTransResultFirstParty("综合评分不足");
        } else {
            log.warn("sonar fix");
        }

        if (isEnabled("[样例数据]tradeService.getDataList_LendOrderDto:NA.log")) {
            String json = JSONObject.toJSONString(vo);
            if (StringUtils.contains(json, "N/A")) {
                log.info("数据缺损", json);
            }
        }

        return vo;
    }

    /**
     * 判断是否需要采样
     *
     * @param samplingKey
     * @return
     */
    public boolean isEnabled(String samplingKey) {

        if (configs.getToggleMapping() == null) {
            log.info("customersystem_toggle_mapping - 系统功能开关控制集 - 不存在", samplingKey);
            return false;
        }

        return configs.getToggleMapping().containsKey(samplingKey) && configs.getToggleMapping().get(samplingKey) == 1;
    }

    public List<OrderDetailDTO> getDataList_LendOrderDto(StageOrdersReq orderRequest) {
        return this.getOrdersInfo(orderRequest).stream()
                .map(this::getOrderDetail)
                .collect(Collectors.toList());
    }

    public List<OrdersInfo> getOrdersInfo(StageOrdersReq orderRequest) {
        StageOrdersResp ordersResponse = loanFeignClientProxy.getOrdersInfo(orderRequest.getUid(),
                orderRequest.getBusinessTypes(), orderRequest.getOrderNo(), orderRequest.getStatuses(),
                orderRequest.getIncludePlan(), orderRequest.getQueryArchivedData());
        try {
            Preconditions.checkState(ordersResponse != null, "请求失败");
            Preconditions.checkState(ordersResponse.getOrdersInfoList() != null, "订单清单为null");
        } catch (Exception e) {
            throw new CjjClientException(900, "获得放款订单信息 - " + e.getMessage());
        }
        return ordersResponse.getOrdersInfoList();
    }

    public List<LendFailReasonBo> getTransResult_ThirdParty(ArrayList<String> searchOrderNoList) {
        Preconditions.checkArgument(searchOrderNoList != null, "获取第三方交易信息 - 订单列表为 null");
        QueryLendFailReasonReq reasonReq = QueryLendFailReasonReq.builder().orderNos(searchOrderNoList).build();
        LendFailReasonResp lendFailReasonResp = lendengineFeignDelegator.queryLendFailReasons(reasonReq);
        if (lendFailReasonResp == null) {
            log.info("请求结果为null", reasonReq);
            return Lists.newArrayList();
        }

        return lendFailReasonResp.getLendFailReasons();
    }

    /**
     * @return 资产类型列表
     */
    public List<DictEntryResp> getAssetTypes() {
        return configs.getAssetTypeList();
    }

    /**
     * 获得还款交易信息
     *
     * @param uid         客户id
     * @param repayStatus 还款结果
     * @param repayType   还款方式
     * @param startTime   起始时间
     * @param endTime     结束时间
     * @param pageNo      页码
     * @param pageSize    页面大小
     * @return 还款交易信息
     */
    public Page<RepayTradeInfoVo> getRepayInfo(
            String uid, String stageOrderNo
            , String repayStatus
            , RepayType repayType
            , Long startTime, Long endTime
            , Integer pageNo, Integer pageSize) {

        QueryRepayApplyReq req = new QueryRepayApplyReq();
        RepayStatus status = EnumUtils.getEnum(RepayStatus.class, repayStatus);
        req.setUid(uid);
        req.setRepayType(repayType);
        req.setRepayStatus(status);
        req.setTimeStart(DateUtils.longConvertDate(startTime));
        req.setTimeEnd(DateUtils.longConvertDate(endTime));
        req.setPageNum(pageNo);
        req.setPageSize(pageSize);
        req.setStageOrderNo(stageOrderNo);

        QueryRepayApplyResp resp = repayengineFeignDelegator.queryRepayApply(req);
        List<RepayApplyVo> repayApplyVoList = resp.getRepayApplyVoList();
        if (CollectionUtils.isEmpty(repayApplyVoList)) {
            return new Page<>(0, Lists.newArrayList());
        }

        List<RepayTradeInfoVo> infoVoList = repayApplyVoList.stream()
                .map(vo -> RepayTradeInfoVo.builder()
                        .repayApplyNo(vo.getRepayApplyNo())
                        .repayAmount(PriceFormatUtils.getStringFormatValue(vo.getRepayAmount(), true))
                        .repaySuccessAmount(PriceFormatUtils.getStringFormatValue(vo.getRepaySuccessAmount(), true))
                        .repaidTime(vo.getCreateAt() != null ? vo.getCreateAt().getTime() : null)
                        .repayCompletionTime(vo.getUpdateAt() != null ? vo.getUpdateAt().getTime() : null)
                        .repayStatus(vo.getStatusDesc())
                        .repayType(vo.getRepayWay() != null ? vo.getRepayWay().getCaption() : null)
                        .build())
                .collect(Collectors.toList());
        return new Page<>(resp.getRecordCount(), infoVoList);
    }

    public LoanCountBo getLoanCount(String uid) {

        LoanCountBo loanCountBo = new LoanCountBo();

        List<String> banks = Lists.newArrayList();
        Map<String, FundsPartner> fundsPartner = configs.getFundsPartner();
        Iterator<Map.Entry<String, FundsPartner>> iterator = fundsPartner.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, FundsPartner> entry = iterator.next();
            FundsPartner temp = entry.getValue();
            if ("heavyAsset".equals(temp.getAssetsAttribute())) {
                banks.add(temp.getBankCode());
            }
        }

        List<String> status = Lists.newArrayList();
        status.add("EXCEED");
        status.add("LENDING");
        status.add("PAY_OFF");

        StageOrdersResp ordersResponse = loanFeignClientProxy.getOrdersInfo(uid,
                null, null, status,
                true, false);

        if (ordersResponse != null) {
            List<OrdersInfo> ordersInfoList = ordersResponse.getOrdersInfoList();
            for (OrdersInfo ordersInfo : ordersInfoList) {
                if (banks.contains(ordersInfo.getBank())) {
                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                        // 借款总额
                        loanCountBo.setTotalAmount(capFee(loanCountBo.getTotalAmount()
                                , planInfo.getAmount()));

                        if ("LENDING".equals(planInfo.getLendStatus())
                                && "M0".equals(planInfo.getExceedStatus())) {
                            // 未到期计划的未还本金之和
                            loanCountBo.setAlreadyInPrincipal(capFee(loanCountBo.getAlreadyInPrincipal()
                                    , planInfo.getPrincipal()));
                            // 未到期计划的未还手续费之和
                            loanCountBo.setAlreadyInFee(capFee(loanCountBo.getAlreadyInFee()
                                    , planInfo.getFee()));
                            // 未到期计划的未还担保费之和
                            loanCountBo.setAlreadyInWarrantyFee(capFee(loanCountBo.getAlreadyInWarrantyFee()
                                    , planInfo.getWarrantyFee()));
                        }

                        if (!"M0".equals(planInfo.getExceedStatus())) {
                            // 已到期计划的未还本金之和
                            loanCountBo.setAlreadyOutPrincipal(capFee(loanCountBo.getAlreadyOutPrincipal()
                                    , planInfo.getLeftPrincipal()));
                            // 已到期计划的未还手续费之和
                            loanCountBo.setAlreadyOutFee(capFee(loanCountBo.getAlreadyOutFee()
                                    , planInfo.getLeftFee()));
                            // 已到期计划的未还担保费之和
                            loanCountBo.setAlreadyOutWarrantyFee(capFee(loanCountBo.getAlreadyOutWarrantyFee()
                                    , planInfo.getLeftWarrantyFee()));
                        }
                    }
                }

            }
        }

        return loanCountBo;
    }

    private Integer capFee(Integer fee1, Integer fee2) {
        if (fee1 == null) {
            fee1 = 0;
        }
        if (fee2 == null) {
            fee2 = 0;
        }

        return fee1 + fee2;
    }

    /**
     * 获得轻资产放款订单信息
     *
     * @param req 请求参数
     * @return 轻资产放款订单信息
     */
    public BankStageOrderBo getLightAssetStageOrder(GetStageOrderReq req) {
        return bankGatewayProxyService.getStageOrder(req);
    }


    /**
     * 计算订单金额详情
     */
    public OrderDetailDTO getOrderDetail(OrdersInfo bo) {
        OrderDetailDTO.OrderDetailDTOBuilder builder = OrderDetailDTO.builder()
                .accountNo(bo.getAccountNo())
                .annualFeeRate(bo.getAnnualFeeRate())
                .businessType(bo.getBusinessType())
                .product(bo.getProduct())
                .bank(bo.getBank())
                .assetId(bo.getAssetId())
                .orderNo(bo.getOrderNo())
                .lendCardId(bo.getLendCardId())
                .stage(bo.getStage())
                .channel(bo.getChannel())
                .soldTo(bo.getSoldTo())
                .createdAt(bo.getCreatedAt());

        AssetAttributeEnum assetAttributeEnum = fundsPartnerServiceUtil.getAssetAttributeEnumByBank(bo.getBank());
        // 判断是否轻资产
        if (AssetAttributeEnum.HEAVY_ASSET.equals(assetAttributeEnum)) {

            builder.assetAttribute(AssetAttributeEnum.HEAVY_ASSET.getCode())
                    .status(bo.getLendStatus())
                    .exceedDay(bo.getExceedDay())
                    .principal(bo.getPrincipal())
                    .allFee(bo.getOrderFee())
                    .allWarrantyFee(bo.getOrderWarrantyFee())
                    .allAmcFee(bo.getOrderAmcFee())
                    .leftPrincipal(bo.getOrderLeftPrincipal())
                    .leftFee(bo.getOrderLeftFee())
                    .leftWarrantyFee(bo.getOrderLeftWarrantyFee())
                    .leftLateFee(bo.getOrderLeftLateFee())
                    .leftAmcFee(bo.getOrderLeftAmcFee())
                    .leftInterest(bo.getOrderLeftInterest())
                    .leftAmount(bo.getOrderLeftAmount())
                    .paidPrincipal(this.safeSubtract(bo.getPrincipal(), bo.getOrderLeftPrincipal()))
                    .paidFee(this.safeSubtract(bo.getOrderFee(), bo.getOrderLeftFee()))
                    .paidWarrentyFee(this.safeSubtract(bo.getOrderWarrantyFee(), bo.getOrderLeftWarrantyFee()))
                    .paidLateFee(this.safeSubtract(bo.getOrderLateFee(), bo.getOrderLeftLateFee()))
                    .paidAmcFee(this.safeSubtract(bo.getOrderAmcFee(), bo.getOrderLeftAmcFee()))
                    .paidInterest(this.safeSubtract(bo.getOrderInterest(), bo.getOrderLeftInterest()))
                    .paidAmount(this.safeSubtract(bo.getOrderAmount(), bo.getOrderLeftAmount()));

            Integer leftCompoundInterest = 0;
            Integer paidCompoundInterest = 0;
            Integer leftPrepaymentFee = 0;
            // 应返现总金额
            Integer schdTotRebatePrinAmtTotal = 0;
            // 已返现总金额
            Integer rebatedPrinAmtTotal = 0;
            // 未返现总金额
            Integer leftRebatePrinAmtTotal = 0;

            List<OrdersInfo.PlanInfo> planInfoList = bo.getPlanInfoList();
            // 最大逾期状态
            String maxExceedStatus = null;
            for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                leftCompoundInterest = safeAddition(leftCompoundInterest, planInfo.getLeftCompoundInterest());
                paidCompoundInterest = safeAddition(paidCompoundInterest, planInfo.getPaidCompound());
                leftPrepaymentFee = safeAddition(leftPrepaymentFee, planInfo.getLeftPrepaymentFee());
                schdTotRebatePrinAmtTotal = safeAddition(schdTotRebatePrinAmtTotal, planInfo.getSchdTotRebateAmt());
                rebatedPrinAmtTotal = safeAddition(rebatedPrinAmtTotal, planInfo.getRebatedAmt());
                leftRebatePrinAmtTotal = safeAddition(leftRebatePrinAmtTotal, planInfo.getLeftRebateAmt());
                if (StringUtils.isBlank(maxExceedStatus)) {
                    maxExceedStatus = planInfo.getExceedStatus();
                } else {
                    if (StringUtils.isNotBlank(planInfo.getExceedStatus()) && maxExceedStatus.compareTo(planInfo.getExceedStatus()) < 0) {
                        maxExceedStatus = planInfo.getExceedStatus();
                    }
                }
            }
            builder.overDueStatus(maxExceedStatus)
                    .leftCompoundInterest(leftCompoundInterest)
                    .paidCompoundInterest(paidCompoundInterest)
                    .leftPrepaymentFee(leftPrepaymentFee)
                    .schdTotRebatePrinAmt(schdTotRebatePrinAmtTotal)
                    .rebatedPrinAmt(rebatedPrinAmtTotal)
                    .leftRebatePrinAmt(leftRebatePrinAmtTotal);

            // 轻资产处理逻辑
        } else {
            builder.assetAttribute(AssetAttributeEnum.LIGNT_ASSET.getCode());

            BankStageOrderBo lightStageOrder;
            try {
                lightStageOrder = Preconditions.checkNotNull(this.getLightAssetStageOrder(GetStageOrderReq.builder()
                        .orderNo(bo.getOrderNo())
                        .uid(bo.getUid())
                        .bank(bo.getBank())
                        .assetId(bo.getAssetId())
                        .build()
                ), "返回数据为 null");
            } catch (Exception e) {
                log.warn("[BankgatewayOrder]获取数据异常(orderNo={},bank={},assetId={}): {}", bo.getOrderNo(), bo.getBank(), bo.getAssetId(), e.getMessage(), e);
                lightStageOrder = null;
            }

            if (lightStageOrder != null) {
                List<BankStagePlanBo> preOrder2StageList = lightStageOrder.getStagePlans();

                preOrder2StageList = CollectionUtils.isEmpty(preOrder2StageList) ? Lists.newArrayList() : preOrder2StageList;
                // 应还还各项总费用
                Map<String, Integer> sumMap = preOrder2StageList.stream()
                        .filter(item -> CollectionUtils.isNotEmpty(item.getComponents()))
                        .flatMap(each -> each.getComponents().stream())
                        .collect(Collectors.groupingBy(BankStagePlanBo.BalanceItem::getType, Collectors.summingInt(BankStagePlanBo.BalanceItem::getAmount)));
                // 已还各项总费用
                Map<String, Integer> repaidSumMap = preOrder2StageList.stream()
                        .filter(item -> CollectionUtils.isNotEmpty(item.getRealComponents()))
                        .flatMap(each -> each.getRealComponents().stream())
                        .collect(Collectors.groupingBy(BankStagePlanBo.BalanceItem::getType, Collectors.summingInt(BankStagePlanBo.BalanceItem::getAmount)));
                Map<String, Integer> leftSumMap = this.getRestMap(sumMap, repaidSumMap);

                Integer leftPrincipalByOrder = lightStageOrder.getPrincipal() == null ? leftSumMap.get(BalanceComponentEnum.PRINCIPAL.getCode()) : this.safeSubtract(lightStageOrder.getPrincipal(), repaidSumMap.get(BalanceComponentEnum.PRINCIPAL.getCode()));
                Integer leftFeeByOrder = lightStageOrder.getInterest() == null ? leftSumMap.get(BalanceComponentEnum.FEE.getCode()) : this.safeSubtract(lightStageOrder.getInterest(), repaidSumMap.get(BalanceComponentEnum.FEE.getCode()));
                Integer leftPrepaymentFee = lightStageOrder.getEarlySettleFee() == null ? leftSumMap.get(BalanceComponentEnum.PREPAYMENT_FEE.getCode()) : this.safeSubtract(lightStageOrder.getEarlySettleFee(), repaidSumMap.get(BalanceComponentEnum.PREPAYMENT_FEE.getCode()));
                // 最大逾期天数
                Integer maxExceedDay = preOrder2StageList.stream()
                        .filter(item -> item.getExceedDays() != null)
                        .map(BankStagePlanBo::getExceedDays)
                        .max(Integer::compareTo).orElse(null);
                builder.status(lightStageOrder.getHbStatus())
                        .overDueStatus(this.getExceedStatusByExceedDay(maxExceedDay))
                        .principal(lightStageOrder.getPrincipal())
                        .allFee(lightStageOrder.getInterest() == null ? sumMap.get(BalanceComponentEnum.FEE.getCode()) : lightStageOrder.getInterest())
                        .allWarrantyFee(sumMap.get(BalanceComponentEnum.WARRANTY_FEE.getCode()))
                        .leftPrincipal(leftPrincipalByOrder)
                        .leftFee(leftFeeByOrder)
                        .leftWarrantyFee(leftSumMap.get(BalanceComponentEnum.WARRANTY_FEE.getCode()))
                        .leftLateFee(leftSumMap.get(BalanceComponentEnum.LATE_FEE.getCode()))
                        .leftInterest(leftSumMap.get(BalanceComponentEnum.INTEREST.getCode()))
                        .leftCompoundInterest(leftSumMap.get(BalanceComponentEnum.COMPOUND_INTEREST.getCode()))
                        .leftPrepaymentFee(leftPrepaymentFee)
                        .leftAmount(this.safeSubtract(lightStageOrder.getAmount(), lightStageOrder.getRealRepayAmount()))
                        .paidPrincipal(repaidSumMap.get(BalanceComponentEnum.PRINCIPAL.getCode()))
                        .paidFee(repaidSumMap.get(BalanceComponentEnum.FEE.getCode()))
                        .paidWarrentyFee(repaidSumMap.get(BalanceComponentEnum.WARRANTY_FEE.getCode()))
                        .paidLateFee(repaidSumMap.get(BalanceComponentEnum.LATE_FEE.getCode()))
                        .paidInterest(repaidSumMap.get(BalanceComponentEnum.INTEREST.getCode()))
                        .paidCompoundInterest(repaidSumMap.get(BalanceComponentEnum.COMPOUND_INTEREST.getCode()))
                        .paidAmount(lightStageOrder.getRealRepayAmount());
            }
        }

        return builder.build();
    }


    public List<LendStagePlanVo> getLendStagePlanDetail(OrdersInfo bo) {

        AssetAttributeEnum assetAttributeEnum = fundsPartnerServiceUtil.getAssetAttributeEnumByBank(bo.getBank());
        // 判断是否轻资产
        if (AssetAttributeEnum.HEAVY_ASSET.equals(assetAttributeEnum)) {

            return bo.getPlanInfoList().stream()
                    .map(preOrderStage -> LendStagePlanVo.builder()
                            .stageNo(preOrderStage.getStageNo().toString())
                            .stagePlanNo(preOrderStage.getStagePlanNo())
                            .yearRatio("N/A")
                            .repaymentDate(preOrderStage.getRepaymentDate() != null ? preOrderStage.getRepaymentDate().getTime() : null)
                            // 应还成分
                            .requireAmount(preOrderStage.getAmount() != null ? preOrderStage.getAmount() + "" : null)
                            .principal(preOrderStage.getPrincipal() != null ? preOrderStage.getPrincipal() + "" : null)
                            .fee(preOrderStage.getInterest() != null ? preOrderStage.getInterest() + "" : null)
                            .warrentyFee(preOrderStage.getWarrantyFee() != null ? preOrderStage.getWarrantyFee() + "" : null)
                            .lateFee(preOrderStage.getLateFee() != null ? preOrderStage.getLateFee() + "" : null)
                            // 资产管理咨询费
                            .amcFee(preOrderStage.getAmcFee() != null ? preOrderStage.getAmcFee().toString() : null)
                            .interest(preOrderStage.getFee() != null ? preOrderStage.getFee() + "" : null)
                            .prepaymentFee(preOrderStage.getPrepaymentFee() != null ? preOrderStage.getPrepaymentFee() + "" : null)
                            .compoundInterest(preOrderStage.getCompoundInterest() != null ? preOrderStage.getCompoundInterest() + "" : null)
                            // 已还成分
                            .repaidAt(preOrderStage.getRepaidAt() != null ? preOrderStage.getRepaidAt().getTime() : null)
                            .repaidAmount(this.safeSubtract(preOrderStage.getAmount(), preOrderStage.getLeftAmount()) + "")
                            .repaidPrincipal(this.safeSubtract(preOrderStage.getPrincipal(), preOrderStage.getLeftPrincipal()) + "")
                            .repaidFee(this.safeSubtract(preOrderStage.getInterest(), preOrderStage.getLeftInterest()) + "")
                            .repaidWarrentyFee(this.safeSubtract(preOrderStage.getWarrantyFee(), preOrderStage.getLeftWarrantyFee()) + "")
                            .repaidLateFee(this.safeSubtract(preOrderStage.getLateFee(), preOrderStage.getLeftLateFee()) + "")
                            // 已还资产管理咨询费
                            .repaidAmcFee(this.safeSubtract(preOrderStage.getAmcFee(), preOrderStage.getLeftAmcFee()) + "")
                            .repaidInterest(this.safeSubtract(preOrderStage.getFee(), preOrderStage.getLeftFee()) + "")
                            .repaidCompoundInterest(this.safeSubtract(preOrderStage.getCompoundInterest(), preOrderStage.getLeftCompoundInterest()) + "")
                            .repaidPrepaymentFee(this.safeSubtract(preOrderStage.getPrepaymentFee(), preOrderStage.getLeftPrepaymentFee()) + "")
                            // 分期状态
                            .overDueStatus(preOrderStage.getExceedStatus())
                            .repaymentStatus(StageOrderStatusEnum.getTransLabel(preOrderStage.getLendStatus(), null)) // 分期状态
                            .repaymentWay(preOrderStage.getDeductType()) // 还款方式
                            .handleTagType(preOrderStage.getHandleTagType())
                            .schdTotRebatePrinAmt(preOrderStage.getSchdTotRebateAmt())
                            .leftRebatePrinAmt(preOrderStage.getLeftRebateAmt())
                            .rebatedPrinAmt(preOrderStage.getRebatedAmt())
                            .build()
                    ).collect(Collectors.toList());

        } else {
            BankStageOrderBo lightStageOrder;
            try {
                lightStageOrder = Preconditions.checkNotNull(this.getLightAssetStageOrder(GetStageOrderReq.builder()
                                .orderNo(bo.getOrderNo())
                                .bank(bo.getBank())
                                .assetId(bo.getAssetId())
                                .build()
                ), "返回数据为 null");
            } catch (Exception e) {
                log.warn("[BankgatewayOrder]获取数据异常(orderNo={},bank={},assetId={}): {}", bo.getOrderNo(), bo.getBank(), bo.getAssetId(), e.getMessage(), e);
                lightStageOrder = null;
            }

            if (lightStageOrder != null) {
                return lightStageOrder.getStagePlans().stream()
                        .map(preOrder2Stage -> {
                            Map<String, Integer> map = Stream.of(preOrder2Stage.getComponents())
                                    .filter(CollectionUtils::isNotEmpty)
                                    .flatMap(Collection::stream)
                                    .collect(Collectors.groupingBy(BankStagePlanBo.BalanceItem::getType, Collectors.summingInt(BankStagePlanBo.BalanceItem::getAmount))); // 应还还各项总费用
                            Map<String, Integer> repaidMap = Stream.of(preOrder2Stage.getRealComponents())
                                    .filter(CollectionUtils::isNotEmpty)
                                    .flatMap(Collection::stream)
                                    .collect(Collectors.groupingBy(BankStagePlanBo.BalanceItem::getType, Collectors.summingInt(BankStagePlanBo.BalanceItem::getAmount))); // 已还各项总费用

                            return LendStagePlanVo.builder()
                                    .stageNo(preOrder2Stage.getStageNo().toString())
                                    .stagePlanNo(preOrder2Stage.getStagePlanNo())
                                    .repaymentDate(preOrder2Stage.getRepayDate() != null ? preOrder2Stage.getRepayDate().getTime() : null)
                                    .overDueStatus(this.getExceedStatusByExceedDay(preOrder2Stage.getExceedDays()))
                                    .repaymentStatus(StageOrderStatusEnum.getTransLabel(preOrder2Stage.getHbStatus(), preOrder2Stage.getExceedDays())) // 分期状态
                                    .repaymentWay("资方扣款")
                                    // 应还成分
                                    .requireAmount(preOrder2Stage.getTotalAmount() != null ? preOrder2Stage.getTotalAmount() + "" : null)
                                    .principal(preOrder2Stage.getPrincipal() == null ? map.getOrDefault(BalanceComponentEnum.PRINCIPAL.getCode(), 0) + "" : preOrder2Stage.getPrincipal() + "")
                                    .fee(preOrder2Stage.getInterest() == null ? map.getOrDefault(BalanceComponentEnum.FEE.getCode(), 0) + "" : preOrder2Stage.getInterest() + "")
                                    .warrentyFee(map.getOrDefault(BalanceComponentEnum.WARRANTY_FEE.getCode(), 0) + "")
                                    .lateFee(preOrder2Stage.getDamageFee() == null ? map.getOrDefault(BalanceComponentEnum.LATE_FEE.getCode(), 0) + "" : preOrder2Stage.getDamageFee() + "")
                                    .interest(map.getOrDefault(BalanceComponentEnum.INTEREST.getCode(), 0) + "")
                                    .prepaymentFee(map.getOrDefault(BalanceComponentEnum.PREPAYMENT_FEE.getCode(), 0) + "")
                                    .compoundInterest(map.getOrDefault(BalanceComponentEnum.COMPOUND_INTEREST.getCode(), 0) + "")
                                    // 已还成分
                                    .repaidAt(preOrder2Stage.getRealRepayDate() != null ? preOrder2Stage.getRealRepayDate().getTime() : null)
                                    .repaidAmount(preOrder2Stage.getRealRepayAmount() != null ? preOrder2Stage.getRealRepayAmount() + "" : null)
                                    .repaidPrincipal(repaidMap.getOrDefault(BalanceComponentEnum.PRINCIPAL.getCode(), 0) + "")
                                    .repaidFee(repaidMap.getOrDefault(BalanceComponentEnum.FEE.getCode(), 0) + "")
                                    .repaidWarrentyFee(repaidMap.getOrDefault(BalanceComponentEnum.WARRANTY_FEE.getCode(), 0) + "")
                                    .repaidLateFee(repaidMap.getOrDefault(BalanceComponentEnum.LATE_FEE.getCode(), 0) + "")
                                    .repaidInterest(repaidMap.getOrDefault(BalanceComponentEnum.INTEREST.getCode(), 0) + "")
                                    .repaidPrepaymentFee(repaidMap.getOrDefault(BalanceComponentEnum.PREPAYMENT_FEE.getCode(), 0) + "")
                                    .repaidCompoundInterest(repaidMap.getOrDefault(BalanceComponentEnum.COMPOUND_INTEREST.getCode(), 0) + "")
                                    .build();
                        }).collect(Collectors.toList());
            }
            return Lists.newArrayList();
        }
    }

    /**
     * 安全减法
     *
     * @param x the first value
     * @param y the second value to subtract from the first
     * @return the result
     */
    public Integer safeSubtract(Integer x, Integer y) {
        int a = x != null ? x : 0;
        int b = y != null ? y : 0;

        return a - b;
    }

    /**
     * 安全加法
     *
     * @param x the first value
     * @param y the second value to addition from the first
     * @return the result
     */
    public Integer safeAddition(Integer x, Integer y) {
        int a = x != null ? x : 0;
        int b = y != null ? y : 0;

        return a + b;
    }

    /**
     * 获取金额剩余成分
     *
     * @param sumMap 总成分
     * @param map    已知成分
     * @return
     */
    public Map<String, Integer> getRestMap(Map<String, Integer> sumMap, Map<String, Integer> map) {
        Map<String, Integer> restMap = new HashMap<>();
        Arrays.stream(BalanceComponentEnum.values()).forEach(item -> {
            String key = item.getCode();
            restMap.put(key, safeSubtract(sumMap.get(key), map.get(key)));
        });

        return restMap;
    }

    /**
     * 通过逾期天数计算逾期状态
     *
     * @param exceedDay
     * @return
     */
    private String getExceedStatusByExceedDay(Integer exceedDay) {
        if (exceedDay == null) {
            return null;
        }
        if (exceedDay <= 0) {
            return "M0";
        }
        return String.format("M%d", Math.min(IntMath.divide(exceedDay, 30, RoundingMode.CEILING), 7));
    }

}
