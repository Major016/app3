package cn.caijiajia.collectionchannel.application.service.caseinfo.shuhe;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.collectionchannel.application.service.caseinfo.CaseInfoStrategy;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.OutsourceFtpOrderInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.configuration.SwitchConfigs;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.NegotiateStatusEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 案件信息-数禾
 *
 * @author shijianpeng
 */
@Service
public class ShuHeCaseInfoStrategy extends CaseInfoStrategy {
    @Resource
    private TnqBillClientV2 tnqBillClientV2;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Resource
    private ShuHeCaseInfoApiProxy shuHeCaseInfoApiProxy;
    @Resource
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Resource
    private Configs configs;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }

    @Override
    public CaseInfoResp getCaseInfo(CaseInfoReq caseInfoReq) {
        String uid = caseInfoReq.getUid();
        List<String> loanNoList = caseInfoReq.getLoanNoList();
        CaseInfoResp caseInfoResp = CaseInfoResp.success(new CaseInfoResp());
        Boolean filterTagType = caseInfoReq.getFilterTagType();
        CompletableFuture.allOf(CompletableFuture.runAsync(() -> shuHeCaseInfoApiProxy.getHeavyExceedInfo(caseInfoResp, uid)),
                CompletableFuture.runAsync(() -> shuHeCaseInfoApiProxy.getBlockCode(caseInfoResp, uid)),
                CompletableFuture.runAsync(() -> shuHeCaseInfoApiProxy.getUserApplyInfo(caseInfoResp, uid)),
                CompletableFuture.runAsync(() -> shuHeCaseInfoApiProxy.getTnqBillV2ByLoanList(caseInfoResp, loanNoList, uid, filterTagType))
        ).join();
        return caseInfoResp;
    }

    @Override
    public PlcOutsourceCustomerInfoResp getCaseInfoForOutsource(CaseInfoReq caseInfoReq) {
        PlcOutsourceCustomerInfoResp info =
                PlcOutsourceCustomerInfoResp.success(PlcOutsourceCustomerInfoResp.builder().build());
        String channelFlag = "N";
        String exceedStatus = "M0";
        //查询用户基本信息
        List<UserApplyInfoResp> userInfoList = customerFeignClientProxy.getUserApplyInfo(UserApplyInfoReq.builder().uid(caseInfoReq.getUid()).build());
        if (CollectionUtils.isNotEmpty(userInfoList)) {
            UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
            info.setName(userApplyInfoResp.getName()); // 客户姓名
            info.setMobile(userApplyInfoResp.getMobile()); // 手机号
            info.setIdentificationNo(userApplyInfoResp.getIdentificationNo()); // 身份证号
            // 3手需要字段
            info.setCompanyName(userApplyInfoResp.getCompanyName()); // 公司名称
            info.setIdentAddress(userApplyInfoResp.getIdentAddress()); // 身份证地址
        }
        //信用额度
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimits(caseInfoReq.getUid(), Lists.newArrayList("HB_LV0"), false);
        if (CollectionUtils.isNotEmpty(limitRespList)) {
            info.setCreditLimit(limitRespList.get(0).getRiskCreditAcl()); // 信用额度
        }
        //信用卡
        Function[] functions = {Function.BALANCE_TRANSFER};
        CardType[] cardTypes = {CardType.CREDIT};
        CardsWrapper cardsWrapper;
        // 客户中心灰度开关
        if (switchConfigs.getAresPersonsSdkSwitch().equals(cn.caijiajia.collectionbase.enums.CommonFlag.YES.getCodeIntValue())) {
            // new sdk
            cardsWrapper = customerCardFeignClientProxy.getCards(caseInfoReq.getUid(), functions, cardTypes, Boolean.FALSE, Boolean.FALSE);
        } else {
            // old sdk
            cardsWrapper = cardFeignClient.getCards(caseInfoReq.getUid(), functions, cardTypes, null, null);
        }
        String creditCardNo = null;
        if (cardsWrapper != null && org.apache.commons.collections.CollectionUtils.isNotEmpty(cardsWrapper.getCards())) {
            List<String> cardNoList = cardsWrapper.getCards().stream().map(CardVo::getCardNo).collect(Collectors.toList());
            creditCardNo = Joiner.on(";").skipNulls().join(cardNoList);
        }
        info.setCreditCardNo(creditCardNo);
        List<OutsourceFtpOrderInfoResp> orderInfoList = new ArrayList<>();
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(caseInfoReq.getUid());
        req.setRange("T");
        List<String> statusList = Arrays.asList("N", "O", "T");
        req.setStatuses(statusList);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(req);
        if (tnqBillRespFeignV2 != null && !CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
            // 特殊资方
            Map<String, String> collectionSpecialFundOrderFilter = configs.getCollectionSpecialFundOrderFilter();
            List<LoanInfoNewItemFeignV2> orderList = loanList.stream()
                    .filter(loan -> this.isOrderCanOut(loan, collectionSpecialFundOrderFilter))
                    .collect(Collectors.toList());
            //处理逾期订单
            List<LoanInfoNewItemFeignV2> exceedLoanList = orderList.stream().filter(a -> StringUtils.equalsIgnoreCase(a.getLendStatus(), "EXCEED"))
                    .collect(Collectors.toList());
            info.setExceedQuantity(exceedLoanList.size());//逾期笔数
            if (!CollectionUtils.isEmpty(exceedLoanList)) {
                List<LoanInfoNewItemFeignV2> sorted = exceedLoanList.stream().sorted(Comparator.comparing(LoanInfoNewItemFeignV2::getCreatedAt)).collect(Collectors.toList());
                info.setFirstLoanAt(sorted.get(0).getCreatedAt());//首次借款时间
            }
            //贷款总金额
            int amount = orderList.stream().filter(a -> a.getWithdrawAmt() != null).mapToInt(a -> a.getWithdrawAmt()).sum();
            info.setAmount(amount);
            //逾期及未来金额
            int allExceedAmount = orderList.stream().filter(a -> a.getUnpaidAmt() != null).mapToInt(a -> a.getUnpaidAmt()).sum();
            info.setAllExceedAmount(allExceedAmount);
            //放款本金
            int principal = orderList.stream().filter(a -> a.getLoanPrin() != null).mapToInt(a -> a.getLoanPrin()).sum();
            info.setPrincipal(principal);

            for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : orderList) {
                //订单初始
                OutsourceFtpOrderInfoResp outSourceOrderInfo = new OutsourceFtpOrderInfoResp();
                outSourceOrderInfo.setOrderNo(loanInfoNewItemFeignV2.getBillNo());
                //贷款总金额
                outSourceOrderInfo.setAmount(loanInfoNewItemFeignV2.getWithdrawAmt());
                //逾期及未来金额
                outSourceOrderInfo.setAllExceedAmount(loanInfoNewItemFeignV2.getUnpaidAmt());
                //当前逾期状态
                outSourceOrderInfo.setExceedStatus(loanInfoNewItemFeignV2.getExceedStatus());
                Integer overDuePrin = getOverdueLoanLeftAmt(BnpTypeEnum.PRINCIPAL, loanInfoNewItemFeignV2);//逾期本金
                Integer overDueGuarantee = getOverdueLoanLeftAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfoNewItemFeignV2);//逾期担保费
                Integer overDueLateFee = getOverdueLoanLeftAmt(BnpTypeEnum.LATE_FEE, loanInfoNewItemFeignV2);//逾期滞纳金
                // 资产管理咨询费
                Integer overDueAmcFee = getOverdueLoanLeftAmt(BnpTypeEnum.AMC_FEE, loanInfoNewItemFeignV2);
                Integer interest = getOverdueLoanLeftAmt(BnpTypeEnum.INTEREST, loanInfoNewItemFeignV2);//逾期利息，业务描述手续费
                Integer penalty = getOverdueLoanLeftAmt(BnpTypeEnum.PENALTY, loanInfoNewItemFeignV2);//逾期罚息
                //逾期金额
                outSourceOrderInfo.setExceedAmount(overDuePrin + overDueGuarantee + overDueLateFee + overDueAmcFee + interest + penalty);
                //放款本金
                outSourceOrderInfo.setPrincipal(loanInfoNewItemFeignV2.getLoanPrin());
                //逾期天数
                outSourceOrderInfo.setOverDueDays(loanInfoNewItemFeignV2.getOverDueDays() != null ? loanInfoNewItemFeignV2.getOverDueDays() : 0);
                //分期数
                outSourceOrderInfo.setLoanListLoanTerm(loanInfoNewItemFeignV2.getTermNo());
                //起息日
                outSourceOrderInfo.setLoanListWithdrawDate(loanInfoNewItemFeignV2.getWithdrawDate());
                //资方
                outSourceOrderInfo.setLoanListBank(loanInfoNewItemFeignV2.getBank());
                //渠道
                outSourceOrderInfo.setChannel(loanInfoNewItemFeignV2.getChannel());
                Integer overDuePrinTotal = getLoanLeftAmt(BnpTypeEnum.PRINCIPAL, loanInfoNewItemFeignV2);
                Integer overDueGuaranteeTotal = getLoanLeftAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfoNewItemFeignV2);//担保费
                Integer overDueLateFeeTotal = getLoanLeftAmt(BnpTypeEnum.LATE_FEE, loanInfoNewItemFeignV2);
                // 资产管理咨询费
                Integer amcFeeTotal = getLoanLeftAmt(BnpTypeEnum.AMC_FEE, loanInfoNewItemFeignV2);
                Integer interestTotal = getLoanLeftAmt(BnpTypeEnum.INTEREST, loanInfoNewItemFeignV2);//利息，业务描述手续费
                Integer penaltyTotal = getLoanLeftAmt(BnpTypeEnum.PENALTY, loanInfoNewItemFeignV2);//逾期利息
                //剩余本金
                outSourceOrderInfo.setOverDuePrin(overDuePrinTotal);
                //逾期利息
                outSourceOrderInfo.setOverDueInt(penaltyTotal);
                //剩余滞纳金
                outSourceOrderInfo.setOverDueLateFee(overDueLateFeeTotal);
                // 资产管理咨询费
                outSourceOrderInfo.setAmcFee(amcFeeTotal);
                //剩余利息
                outSourceOrderInfo.setInterest(interestTotal);
                //剩余担保费
                outSourceOrderInfo.setGuaranteeFee(overDueGuaranteeTotal);
                if (StringUtils.equalsIgnoreCase("API_ASSET_SELF", loanInfoNewItemFeignV2.getProductCd())) {
                    channelFlag = "Y";
                }
                if (loanInfoNewItemFeignV2.getExceedStatus().startsWith("M") && loanInfoNewItemFeignV2.getExceedStatus().length() > 1) {
                    exceedStatus = (Integer.parseInt(loanInfoNewItemFeignV2.getExceedStatus().substring(1)) > Integer.parseInt(exceedStatus.substring(1)))
                            ? loanInfoNewItemFeignV2.getExceedStatus() : exceedStatus;
                }
                Integer normalPrin = getNormalLoanLeftAmt(BnpTypeEnum.PRINCIPAL, loanInfoNewItemFeignV2);
                Integer normalGuarantee = getNormalLoanLeftAmt(BnpTypeEnum.GUARANTEE_FEE, loanInfoNewItemFeignV2);//担保费
                Integer normalLateFee = getNormalLoanLeftAmt(BnpTypeEnum.LATE_FEE, loanInfoNewItemFeignV2);
                // 资产管理咨询费
                Integer normalAmcFee = getNormalLoanLeftAmt(BnpTypeEnum.AMC_FEE, loanInfoNewItemFeignV2);
                Integer normalInterest = getNormalLoanLeftAmt(BnpTypeEnum.INTEREST, loanInfoNewItemFeignV2);//利息，业务描述手续费
                Integer normalPenalty = getNormalLoanLeftAmt(BnpTypeEnum.PENALTY, loanInfoNewItemFeignV2);//逾期利息
                //未到期金额
                int unpaidOrderAmount = normalPrin + normalGuarantee + normalLateFee + normalAmcFee + normalInterest + normalPenalty;
                //逾期本金
                outSourceOrderInfo.setExceedPrincipal(overDuePrin);
                //未到期金额
                outSourceOrderInfo.setUnpaidAmount(unpaidOrderAmount);
                orderInfoList.add(outSourceOrderInfo);
            }

            if (!CollectionUtils.isEmpty(orderInfoList)) {
                info.setOrderInfoList(orderInfoList);
                List<OutsourceFtpOrderInfoResp> collect = orderInfoList.stream().sorted(Comparator.comparing(OutsourceFtpOrderInfoResp::getOverDueDays).reversed()).collect(Collectors.toList());
                info.setExceedDay(collect.get(0).getOverDueDays());
                //逾期金额
                info.setExceedAmount(orderInfoList.stream()
                        .filter(a -> a.getExceedAmount() != null)
                        .mapToInt(term -> term.getExceedAmount())
                        .sum());
                //逾期本金
                info.setExceedPrincipal(orderInfoList.stream()
                        .filter(a -> a.getExceedPrincipal() != null)
                        .mapToInt(term -> term.getExceedPrincipal())
                        .sum());
                //未到期金额
                info.setUnpaidAmount(orderInfoList.stream()
                        .filter(a -> a.getUnpaidAmount() != null)
                        .mapToInt(term -> term.getUnpaidAmount())
                        .sum());
            } else {
                //逾期金额
                info.setExceedAmount(0);
                //逾期本金
                info.setExceedPrincipal(0);
                //未到期金额
                info.setUnpaidAmount(0);
            }
            //当前逾期状态
            info.setExceedStatus(exceedStatus);
            //api客户标识
            info.setCustomerIdentification(channelFlag);
        }

        return info;
    }

    /**
     * 订单是否可以委外
     *
     * @param loan                             loan
     * @param collectionSpecialFundOrderFilter collectionSpecialFundOrderFilter
     * @return boolean true 是 false 否
     */
    private boolean isOrderCanOut(LoanInfoNewItemFeignV2 loan, Map<String, String> collectionSpecialFundOrderFilter) {
        // 过滤特殊资方
        boolean isSpecialFundOrder = collectionSpecialFundOrderFilter.containsKey(loan.getBank())
                && StringUtils.equalsIgnoreCase(collectionSpecialFundOrderFilter.get(loan.getBank()), loan.getAssetId());
        if (isSpecialFundOrder) {
            return false;
        }
        // 过滤“协商还款成功”及“协商还款撤销”状态订单
        boolean isNegotiateFilterOrder = loan.getNegotiateStatus() != null
                && NegotiateStatusEnum.S.name().equals(loan.getNegotiateStatus());
        if (isNegotiateFilterOrder) {
            return false;
        }
        return true;
    }

    //剩余成分
    private Integer getLoanLeftAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> getBnpLeftAmt(bnpType, term))
                .sum();
    }

    //逾期状态剩余成分
    private Integer getOverdueLoanLeftAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .filter(term -> !StringUtils.equalsIgnoreCase("M0", term.getExceedStatus()))
                .mapToInt(term -> getBnpLeftAmt(bnpType, term))
                .sum();
    }

    //非逾期状态剩余成分
    private Integer getNormalLoanLeftAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .filter(term -> StringUtils.equalsIgnoreCase("M0", term.getExceedStatus()))
                .mapToInt(term -> getBnpLeftAmt(bnpType, term))
                .sum();
    }

    private Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getUnpaidAmt)
                .orElse(0);
    }

    private LoanBnpNewItemFeignV2 getBnp(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }
}
