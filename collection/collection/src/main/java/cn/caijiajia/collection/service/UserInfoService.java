package cn.caijiajia.collection.service;

import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.collection.bo.CardBindDateBo;
import cn.caijiajia.collection.bo.CardBindRecordBo;
import cn.caijiajia.collection.bo.colcrm.BindingCardVo;
import cn.caijiajia.collection.bo.colcrm.Page;
import cn.caijiajia.collection.common.vo.AccountDetailInfoVo;
import cn.caijiajia.collection.common.vo.CustomerInfoVo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.CustomerFeignDelegator;
import cn.caijiajia.collection.dto.OrderAmountDTO;
import cn.caijiajia.collection.util.PriceFormatUtils;
import cn.caijiajia.collectionbase.util.PrivacyUtil;
import cn.caijiajia.customersystem.common.constant.Constants;
import cn.caijiajia.customersystem.common.constant.enums.BindingChannel;
import cn.caijiajia.customersystem.common.constant.enums.CardType;
import cn.caijiajia.customersystem.common.resp.MessageRecordVo;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserInfoService {

    @Autowired
    private Configs configs;

    @Autowired
    private CardFeignProxyService cardFeignDelegator;
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;
    @Autowired
    private CardFeignProxyService cardFeginDelegator;
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private CustomerFeignDelegator customerFeignDelegator;
    @Autowired
    private TradeService tradeService;

    /**
     * 根据卡id获得卡信息
     *
     * @param lendCardId 卡id
     * @return 卡信息
     */
    public CardVo getCardsByCardId(String lendCardId) {
        CardWrapper cardWrapper = cardFeignDelegator.getCardByCardId(lendCardId);
        return cardWrapper != null ? cardWrapper.getCard() : null;
    }

    /**
     * 获得客户层账户信息
     *
     * @param uid 客户id
     * @return 客户信息
     */
    public CustomerInfoVo getCustomerInfo(String uid) {
        CustomerResp resp = loanCustomerFeignClientProxy.getCustomerByUid(uid);
        if (resp == null) {
            return new CustomerInfoVo();
        }
        List<String> status = Lists.newArrayList();
        status.add("EXCEED");
        status.add("LENDING");
        StageOrdersReq orderRequest = StageOrdersReq
                .builder()
                .statuses(status)
                .uid(uid)
                .build();

        List<OrdersInfo> ordersInfo = tradeService.getOrdersInfo(orderRequest);

        int lendOrderSize = 0;
        if (CollectionUtils.isNotEmpty(ordersInfo)) {
            lendOrderSize = ordersInfo.size();
        }

        return CustomerInfoVo.builder()
                .customerNo(resp.getCustomerNo())
                .creditLimit(PriceFormatUtils.getStringFormatValue(resp.getCreditLimit(), true))
                .availableLimit(PriceFormatUtils.getStringFormatValue(resp.getAvailableLimit(), true))
                .lendOrderSize(lendOrderSize)
                .build();
    }

    /**
     * 客户账户信息栏目-账户信息
     *
     * @param uid 客户id
     * @return 账户信息
     */
    public List<AccountDetailInfoVo> getAccountDetailInfo(String uid) {

        List<GetLimitResp> accountList = creditAccountFeignClient.listLimits(uid, null, false);
        if (CollectionUtils.isEmpty(accountList)) {
            return Lists.newArrayList();
        }

        List<AccountDetailInfoVo> voList = accountList.stream()
                .map(resp -> {
                    String accountType = null;
                    Map<String, String> accountTypeMap = configs.getAccountTypeMapping();
                    if (MapUtils.isNotEmpty(accountTypeMap)) {
                        accountType = accountTypeMap.get(resp.getBusinessType());
                    }

                    StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                            .businessTypes(Lists.newArrayList(resp.getBusinessType()))
                            .uid(uid)
                            .statuses(configs.getOrderArrearsStatus())
                            .includePlan(true)
                            .build();

                    OrderAmountDTO orderAmountDTO = this.getAllKindOfAmount(stageOrdersReq);

                    return AccountDetailInfoVo.builder()
                            .businessType(StringUtils.isNotBlank(accountType) ? accountType : resp.getBusinessType())
                            .accountNo(resp.getAccountNo())
                            .creditLimit(PriceFormatUtils.getStringFormatValue(resp.getLimit(), true))
                            .availableLimit(PriceFormatUtils.getStringFormatValue(resp.getAvailableLimit(), true))
                            .totalArrears(PriceFormatUtils.getStringFormatValue(orderAmountDTO.getOrderLeftAmount(), true))
                            .principalArrears(PriceFormatUtils.getStringFormatValue(orderAmountDTO.getOrderLeftPrincipal(), true))
                            .feeArrears(PriceFormatUtils.getStringFormatValue(orderAmountDTO.getOrderLeftFee(), true))
                            .guaranteedArrears(PriceFormatUtils.getStringFormatValue(orderAmountDTO.getOrderLeftWarrantyFee(), true))
                            .liquidatedArrears(PriceFormatUtils.getStringFormatValue(orderAmountDTO.getOrderLeftLateFee(), true))
                            .fineArrears(PriceFormatUtils.getStringFormatValue(orderAmountDTO.getOrderLeftInterest(), true))
                            .createdAt(resp.getCreatedDate() != null ? resp.getCreatedDate().getTime() : null)
                            .lendOrderSize(orderAmountDTO.getLendOrderSize())
                            .build();
                })
                .collect(Collectors.toList());
        return voList;
    }

    /**
     * 获得查询订单中所有种类费用总和
     *
     * @param stageOrdersReq 订单请求参数
     * @return 订单
     */
    private OrderAmountDTO getAllKindOfAmount(StageOrdersReq stageOrdersReq) {
        List<OrdersInfo> ordersInfoList = tradeService.getOrdersInfo(stageOrdersReq);

        if (CollectionUtils.isEmpty(ordersInfoList)) {
            return new OrderAmountDTO();
        }

        Integer principal = null; // 本金
        Integer orderAmount = null; // 总应还金额
        Integer orderFee = null; // 总应还手续费
        Integer orderInterest = null; // 总应还罚息
        Integer orderWarrantyFee = null; // 总应还担保费
        Integer orderLateFee = null; // 总应还滞纳金
        Integer orderLeftPrincipal = null; // 总未还本金
        Integer orderLeftAmount = null; // 总未还金额
        Integer orderLeftFee = null; // 总未还手续费
        Integer orderLeftInterest = null; // 总未还罚息
        Integer orderLeftWarrantyFee = null; // 总未还担保费
        Integer orderLeftLateFee = null; // 总未还滞纳金
        int lendOrderSize = 0; // 在借订单数量

        List<String> status = Lists.newArrayList();
        status.add("EXCEED");
        status.add("LENDING");

        for (OrdersInfo ordersInfo : ordersInfoList) {
            principal = PriceFormatUtils.add(principal, ordersInfo.getPrincipal());
            orderAmount = PriceFormatUtils.add(orderAmount, ordersInfo.getOrderAmount());
            orderFee = PriceFormatUtils.add(orderFee, ordersInfo.getOrderFee());
            orderInterest = PriceFormatUtils.add(orderInterest, ordersInfo.getOrderInterest());
            orderWarrantyFee = PriceFormatUtils.add(orderWarrantyFee, ordersInfo.getOrderWarrantyFee());
            orderLateFee = PriceFormatUtils.add(orderLateFee, ordersInfo.getOrderLateFee());
            orderLeftPrincipal = PriceFormatUtils.add(orderLeftPrincipal, ordersInfo.getOrderLeftPrincipal());
            orderLeftAmount = PriceFormatUtils.add(orderLeftAmount, ordersInfo.getOrderLeftAmount());
            orderLeftFee = PriceFormatUtils.add(orderLeftFee, ordersInfo.getOrderLeftFee());
            orderLeftInterest = PriceFormatUtils.add(orderLeftInterest, ordersInfo.getOrderLeftInterest());
            orderLeftWarrantyFee = PriceFormatUtils.add(orderLeftWarrantyFee, ordersInfo.getOrderLeftWarrantyFee());
            orderLeftLateFee = PriceFormatUtils.add(orderLeftLateFee, ordersInfo.getOrderLeftLateFee());
            if (status.contains(ordersInfo.getLendStatus())) {
                lendOrderSize++;
            }

        }

        return OrderAmountDTO.builder()
                .principal(principal)
                .orderAmount(orderAmount)
                .orderFee(orderFee)
                .orderInterest(orderInterest)
                .orderWarrantyFee(orderWarrantyFee)
                .orderLateFee(orderLateFee)
                .orderLeftPrincipal(orderLeftPrincipal)
                .orderLeftAmount(orderLeftAmount)
                .orderLeftFee(orderLeftFee)
                .orderLeftInterest(orderLeftInterest)
                .orderLeftWarrantyFee(orderLeftWarrantyFee)
                .orderLeftLateFee(orderLeftLateFee)
                .lendOrderSize(lendOrderSize)
                .build();
    }

    /**
     * 获得客户绑卡信息
     *
     * @param uid      客户id
     * @param platform 平台
     * @return 客户默认绑卡信息
     */
    public List<BindingCardVo> getBindingCardInfo(String uid, String platform) {
        CardBriefsResp cardBriefsResp = cardFeginDelegator.getCardBinds(uid);
        if (cardBriefsResp == null) {
            return Lists.newArrayList();
        }

        List<CardBriefsResp.CardBrief> cardBriefs = cardBriefsResp.getCardBriefs();
        if (CollectionUtils.isEmpty(cardBriefs)) {
            return Lists.newArrayList();
        }

        Map<String, List<DefaultDebitCardResp>> defaultCardMap = this.getDefaultDebitCard(uid, platform);
        CustomerResp customerResp = loanCustomerFeignClientProxy.getCustomerByUid(uid);

        List<CardBindRecordBo> bindOrUnbindInfo = cardFeginDelegator.getBindOrUnbindInfo(uid);
        Map<String, CardBindDateBo> cardBindDateBoMap = Maps.newHashMap();
        for (CardBindRecordBo cardBindRecordBo : bindOrUnbindInfo) {
            CardBindDateBo cardBindDateBo = cardBindDateBoMap.get(cardBindRecordBo.getCardNo());

            if (cardBindDateBo == null) {
                cardBindDateBo =
                        CardBindDateBo.builder()
                                .cardNo(cardBindRecordBo.getCardNo())
                                .build();
            }

            // 绑卡：BIND和ADD_FUNCTION
//                解绑：REMOVE_FUNCTION，UNBIND
            if ("BIND".equals(cardBindRecordBo.getTransType().name())
                    || "ADD_FUNCTION".equals(cardBindRecordBo.getTransType().name())) {
                cardBindDateBo.setBindAt(cardBindRecordBo.getCreatedAt());
            } else if ("REMOVE_FUNCTION".equals(cardBindRecordBo.getTransType().name())
                    || "UNBIND".equals(cardBindRecordBo.getTransType().name())) {
                cardBindDateBo.setUnbindAt(cardBindRecordBo.getCreatedAt());
            }

            cardBindDateBoMap.put(cardBindRecordBo.getCardNo(), cardBindDateBo);

        }

        Map<String, Map<String, Boolean>> assetBankMap = configs.getAssetBankConfig().get("assetBankOptionMap");
        List<BindingCardVo> voList = cardBriefs.stream()
                .map(object -> {
//                    JSONObject card = JSON.parseObject(object.toString());

//                    String cardNo = card.getString("cardNo");
                    String defaultChannel = this.getDefaultDebitChannel(defaultCardMap, assetBankMap, object.getCardNo());
//                    String cardId = card.getString("cardId");
//                    String cardType = card.getString("cardType");
                    String isDefault = this.getDefaultCardResult(customerResp, object.getCardId(), object.getCardType().name());
                    CardBindDateBo cardBindDateBo = cardBindDateBoMap.get(object.getCardNo());

                    return BindingCardVo.builder()
                            .cardId(object.getCardId())
                            .cardNo(object.getCardNo())
                            .cardType(CardType.getLabel(object.getCardType().name()))
                            .bankName(object.getBankName())
                            .status(object.getBindStatus())
                            .bindingChannel(BindingChannel.getLabel(object.getFromAppName()))
                            .isDefault(isDefault)
                            .defaultBingingChannel(defaultChannel)
                            .updatedAt((object.getUpdatedAt().getTime()))
                            .bindAt(cardBindDateBo != null ? cardBindDateBo.getBindAt() : null)
                            .unbindAt(cardBindDateBo != null ? cardBindDateBo.getUnbindAt() : null)
                            .build();
                })
                .collect(Collectors.toList());

        return voList;
    }

    /**
     * 获得默认扣款卡绑定渠道
     *
     * @param uid      客户id
     * @param platform 平台
     * @return 默认扣款卡绑定渠道Map
     */
    private Map<String, List<DefaultDebitCardResp>> getDefaultDebitCard(String uid, String platform) {
        StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                .uid(uid)
                .statuses(configs.getOrderArrearsStatus())
                .build();
        List<OrdersInfo> ordersInfoList = tradeService.getOrdersInfo(stageOrdersReq);

        Set<String> assetSet = CollectionUtils.isEmpty(ordersInfoList) ? Sets.newHashSet() : ordersInfoList.stream()
                .filter(order -> StringUtils.isNotBlank(order.getBank()))
                .map(OrdersInfo::getBank)
                .collect(Collectors.toSet());

        BizTypeCode bizTypeCode;
        SystemNoCode systemNoCode;
        if (Constants.JXD.equals(platform)) {
            bizTypeCode = BizTypeCode.JXD;
            systemNoCode = SystemNoCode.LANSHAN;
        } else {
            bizTypeCode = BizTypeCode.BALANCE_TRANSFER;
            systemNoCode = SystemNoCode.HB;
        }

        return assetSet.stream()
                .map(assetBank -> {
                    BankEnum bankEnum = EnumUtils.getEnum(BankEnum.class, assetBank);
                    DefaultDebitCardResp bindingCardInfo = new DefaultDebitCardResp();
                    Map<String, String> param = Maps.newHashMap();
                    param.put("systemNo", systemNoCode.name());
                    param.put("bizType", bizTypeCode.name());
                    param.put("assetBank", bankEnum.name());
                    param.put("assetProductId", null);
                    param.put("uid", uid);
                    param.put("requestSource", "riskoperation");
                    try {
                        bindingCardInfo = signDebitCardFeignClient.fetchDefaultDebitCard(param);
                    } catch (Exception e) {
                    }

                    if (bindingCardInfo == null) {
                        bindingCardInfo = new DefaultDebitCardResp();
                    }

                    return bindingCardInfo;
                })
                .filter(resp -> StringUtils.isNotBlank(resp.getCardNo()))
                .collect(Collectors.groupingBy(DefaultDebitCardResp::getCardNo));
    }

    /**
     * 获得默认扣款卡绑定渠道
     *
     * @param defaultCardMap 默认扣款卡渠道分类Map
     * @param assetBankMap   资方扣款卡配置
     * @param cardNo         卡号
     * @return 默认扣款卡绑定渠道
     */
    private String getDefaultDebitChannel(Map<String, List<DefaultDebitCardResp>> defaultCardMap, Map<String, Map<String, Boolean>> assetBankMap, String cardNo) {
        List<DefaultDebitCardResp> list = defaultCardMap.get(cardNo);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        Set<String> set = Sets.newHashSet();
        for (DefaultDebitCardResp resp : list) {

            BankEnum assetBank = resp.getAssetBank();
            if (assetBank == null) {
                set.add("还呗");
                continue;
            }

            Map<String, Boolean> booleanMap = assetBankMap.get(assetBank.name());
            if (MapUtils.isNotEmpty(booleanMap)
                    && booleanMap.get("dockingDefaultCardSupported")) {
//                同时具有bankCode-assetId才可从资金配置中心取到相关方资方信息
                FundsPartner fundsPartner = configs.getFundsPartner().get(assetBank.name() + "-" + resp.getAssetProductId());
                String bankNameV2 = fundsPartner != null ? fundsPartner.getAssetName() : null;
                set.add(StringUtils.isNotBlank(bankNameV2) ? bankNameV2
                        : StringUtils.isNotBlank(configs.getAssetBankMapping().get(assetBank.name())) ? configs.getAssetBankMapping().get(assetBank.name()) : assetBank.getBankName());
            } else {
                set.add("还呗");
            }
        }

        return Joiner.on(",").join(set);
    }

    /**
     * @param customerResp 客户信息
     * @param cardId       卡id
     * @param cardType     卡类型
     * @return 返回是否默认
     */
    private String getDefaultCardResult(CustomerResp customerResp, String cardId, String cardType) {

        String isDefault = "否";
        if (customerResp == null) {
            return isDefault;
        }

        if (StringUtils.isBlank(cardId)) {
            return isDefault;
        }

        switch (cardType) {
            case "CREDIT":
                if (cardId.equals(customerResp.getDefaultCreditCard())) {
                    isDefault = "是";
                }
                break;
            case "DEBIT":
                if (cardId.equals(customerResp.getDefaultDebitCard())) {
                    isDefault = "是";
                }
                break;
            default:
                break;
        }
        return isDefault;
    }

    /**
     * 获取短信信息
     *
     * @param uid       用户标识，用于确定查询的用户。
     * @param startTime 查询的开始时间，用于限定查询范围。
     * @param endTime   查询的结束时间，用于限定查询范围。
     * @param pageNo    页码，指定要查询的页。
     * @param pageSize  页面大小，指定每页包含的记录数。
     * @return Page<MessageRecordVo>
     */
    public Page<MessageRecordVo> getSmsRecordPaging(String uid, Long startTime, Long endTime, Integer pageNo, Integer pageSize) {
        // 获取短信记录
        Page<MessageRecordVo> pages = customerFeignDelegator.getSmsRecordPaging(uid, startTime, endTime, pageNo, pageSize);
        if (pages == null) {
            return null;
        }
        // 脱敏
        List<MessageRecordVo> messageRecordVoList = pages.getList();
        if (CollectionUtils.isEmpty(messageRecordVoList)) {
            return pages;
        }
        messageRecordVoList.forEach(messageRecordVo -> {
            messageRecordVo.setContent(PrivacyUtil.encryptShortUrl(messageRecordVo.getContent()));
        });
        return pages;
    }

}