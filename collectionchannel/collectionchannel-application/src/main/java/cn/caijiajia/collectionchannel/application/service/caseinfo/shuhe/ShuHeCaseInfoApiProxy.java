package cn.caijiajia.collectionchannel.application.service.caseinfo.shuhe;

import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.CollectionFeignClient;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp.UserExtendInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.dto.OrderTagTypeFilterConfig;
import cn.caijiajia.collectionchannel.infrastructure.enums.shuhe.OverDueStatus;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.tradeorder.common.resp.view.QueryHeavyExceedInfoResp;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import cn.hutool.core.date.DateUtil;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.SocketTimeoutException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ShuHeCaseInfoApiProxy
 *
 * @author shijianpeng
 */
@Service
public class ShuHeCaseInfoApiProxy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private TradeViewFeignClient tradeViewFeignClient;
    @Resource
    private CollectionFeignClient collectionFeignClient;
    @Resource
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Resource
    private TnqBillClientV2 tnqBillClientV2;
    @Resource
    private Configs configs;
    /**
     * 贷后计算订单金额成分
     */
    public static final Set<String> BNP_TYPE = new HashSet<>(Arrays.asList(BnpTypeEnum.PENALTY.getBnpType(),
            BnpTypeEnum.PRINCIPAL.getBnpType(),
            BnpTypeEnum.GUARANTEE_FEE.getBnpType(),
            BnpTypeEnum.INTEREST.getBnpType(),
            BnpTypeEnum.LATE_FEE.getBnpType(),
            BnpTypeEnum.ADV_SETTLE_FEE.getBnpType(),
            BnpTypeEnum.COMPOUND.getBnpType(),
            BnpTypeEnum.AMC_FEE.getBnpType()
    ));

    /**
     * 获取重资产信息
     *
     * @param caseInfoResp resp
     * @param uid          uid
     */
    @HttpClientApiConfig(key = HttpClientApiKey.QUERY_HEAVY_EXCEED_INFO)
    public void getHeavyExceedInfo(CaseInfoResp caseInfoResp, String uid) {
        QueryHeavyExceedInfoResp queryHeavyExceedInfoResp = null;
        try {
            queryHeavyExceedInfoResp = tradeViewFeignClient.queryHeavyExceedInfo(uid);
        } catch (CjjException | HttpClientException e) {
            if (e.getCause() != null && e.getCause() instanceof SocketTimeoutException) {
                logger.warn("timeout", e);
            } else {
                logger.error("error,uid:{}", uid, e);
            }
        } catch (Exception e) {
            logger.error("error,uid:{}", uid, e);
        }
        if (queryHeavyExceedInfoResp != null) {
            caseInfoResp.setLastPublicTransferTime(queryHeavyExceedInfoResp.getLastPublicTransferTime());
            caseInfoResp.setSurplusPublicTransferAmount(BigDecimalUtils.transformRmb(queryHeavyExceedInfoResp.getSurplusPublicTransferAmount()));
            caseInfoResp.setOfflineIncomingAmount(BigDecimalUtils.transformRmb(queryHeavyExceedInfoResp.getOfflineIncomingAmount()));
        }
    }

    /**
     * 获取用户扩展信息
     *
     * @param caseInfoResp resp
     * @param uid          uid
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_BLOCK_CODE)
    public void getBlockCode(CaseInfoResp caseInfoResp, String uid) {
        UserExtendInfoResp userExtendInfoResp = null;
        try {
            userExtendInfoResp = collectionFeignClient.getBlockCode(uid);
        } catch (CjjException | HttpClientException e) {
            if (e.getCause() != null && e.getCause() instanceof SocketTimeoutException) {
                logger.warn("timeout", e);
            } else {
                logger.error("error,uid:{}", uid, e);
            }
        } catch (Exception e) {
            logger.error("error,uid:{}", uid, e);
        }
        if (userExtendInfoResp != null) {
            caseInfoResp.setBlockCode(userExtendInfoResp.getBlockCode());
        }
    }

    /**
     * 获取用户信息
     *
     * @param caseInfoResp resp
     * @param uid          uid
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_USER_APPLY_INFO)
    public void getUserApplyInfo(CaseInfoResp caseInfoResp, String uid) {
        List<UserApplyInfoResp> userApplyInfoRespList = null;
        try {
            userApplyInfoRespList = customerFeignClientProxy.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
        } catch (CjjException | HttpClientException e) {
            if (e.getCause() != null && e.getCause() instanceof SocketTimeoutException) {
                logger.warn("timeout", e);
            } else {
                logger.error("error,uid:{}", uid, e);
            }
        } catch (Exception e) {
            logger.error("error,uid:{}", uid, e);
        }
        if (CollectionUtils.isNotEmpty(userApplyInfoRespList)) {
            UserApplyInfoResp userApplyInfoResp = userApplyInfoRespList.get(0);
            String sex = userApplyInfoResp.getSex();
            caseInfoResp.setSex(sex);
        }
    }

    /**
     * 计算金额
     *
     * @param caseInfoResp  resp
     * @param loanNoList    loanNoList
     * @param uid           uid
     * @param filterTagType the filter tag type
     */
    @HttpClientApiConfig(key = HttpClientApiKey.TNQ_BILL_V2)
    public void getTnqBillV2ByLoanList(CaseInfoResp caseInfoResp, List<String> loanNoList, String uid, Boolean filterTagType) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList(LoanStatusEnum.N.getLoanStatus(), LoanStatusEnum.O.getLoanStatus(),
                LoanStatusEnum.T.getLoanStatus()));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        } catch (CjjException | HttpClientException e) {
            if (e.getCause() != null && e.getCause() instanceof SocketTimeoutException) {
                logger.warn("timeout", e);
            } else {
                logger.error("error,uid:{}", uid, e);
            }
        } catch (Exception e) {
            logger.error("error,uid:{}", uid, e);
        }
        if (tnqBillRespFeignV2 == null) {
            logger.info("tnqBillRespFeignV2 is null,uid:{}", uid);
            return;
        }
        List<LoanInfoNewItemFeignV2> loanInfoNewItemFeignV2List = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanInfoNewItemFeignV2List)) {
            logger.info("loanInfoNewItemFeignV2List is empty,uid:{}", uid);
            return;
        }
        // 过程、处置标签
        OrderTagTypeFilterConfig tagTypeConfig = configs.getTagTypeConfig();
        Set<String> processTagType = tagTypeConfig.getProcessTagTypeBlackList();
        Set<String> handleTagType = tagTypeConfig.getHandleTagTypeBlackList();
        // 欠款总金额
        AtomicInteger totalUnpaidAmount = new AtomicInteger(0);
        // 欠款总本金
        AtomicInteger totalUnpaidPrincipal = new AtomicInteger(0);
        // 逾期总金额
        AtomicInteger totalOverdueAmount = new AtomicInteger(0);
        // -7天内到期金额
        AtomicInteger amountDueWithInSevDaysUnpaidAmount = new AtomicInteger(0);
        // 在库订单
        Set<String> loanNoSet = CollectionUtils.isEmpty(loanNoList) ? new HashSet<>() : new HashSet<>(loanNoList);
        // 今日
        long now = DateUtil.beginOfDay(new Date()).getTime();
        // 7天后
        long sevenDaysAfter = DateUtil.offsetDay(new Date(), 7).getTime();
        // 遍历订单
        loanInfoNewItemFeignV2List.forEach(loanInfoNewItemFeignV2 -> {
            // 分期
            List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
            if (CollectionUtils.isEmpty(termList)) {
                return;
            }
            // 遍历分期
            termList.forEach(term -> {
                // 成分
                List<LoanBnpNewItemFeignV2> bnpList = term.getBnpList();
                if (CollectionUtils.isEmpty(bnpList)) {
                    return;
                }
                // 到期还款日
                Date pmtDueDate = term.getPmtDueDate();
                // 期供状态
                TermStatus termStatus = term.getTermStatus();
                // 逾期状态
                String exceedStatus = term.getExceedStatus();
                // 是否-7天内到期
                boolean isInSevDaysOverdue = pmtDueDate != null
                        // 未到期
                        && TermStatus.U.equals(termStatus)
                        // 逾期M0
                        && OverDueStatus.M0.name().equals(exceedStatus)
                        // 到期还款日在今日～7天后到期
                        && now <= pmtDueDate.getTime()
                        && pmtDueDate.getTime() < sevenDaysAfter;
                // 遍历成分
                bnpList.stream()
                        // 过滤指定成份
                        .filter(bnp -> BNP_TYPE.contains(bnp.getBnpType()))
                        .forEach(bnp -> {
                            // 逾期总金额：在库订单&过滤掉资处类标签&逾期部分
                            // 在库订单
                            boolean isCollectionOrder = loanNoSet.contains(loanInfoNewItemFeignV2.getBillNo());
                            // 是否逾期
                            boolean isOverdue = !OverDueStatus.M0.name().equals(term.getExceedStatus());
                            if (isOverdue && isCollectionOrder) {
                                // 过滤掉资处类订单
                                if (filterTagType) {
                                    // 过滤掉包含配置的过程、处置标的订单
                                    boolean isIncludeTagType = processTagType.contains(loanInfoNewItemFeignV2.getProcessTagType())
                                            || handleTagType.contains(loanInfoNewItemFeignV2.getHandleTagType());
                                    if (!isIncludeTagType) {
                                        totalOverdueAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                    }
                                } else {
                                    totalOverdueAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                }
                            }
                            // 欠款总本金：基于Uid所有未还订单
                            if (BnpTypeEnum.PRINCIPAL.getBnpType().equals(bnp.getBnpType())) {
                                totalUnpaidPrincipal.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }
                            // 欠款总额：基于Uid所有未还订单
                            totalUnpaidAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            // -7天内到期金额
                            if (isInSevDaysOverdue) {
                                amountDueWithInSevDaysUnpaidAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                            }
                        });
            });
        });
        // 欠款总额
        caseInfoResp.setTotalUnpaidAmount(BigDecimalUtils.transformRmb(totalUnpaidAmount.get()));
        // 欠款总本金
        caseInfoResp.setTotalUnpaidPrincipal(BigDecimalUtils.transformRmb(totalUnpaidPrincipal.get()));
        // 逾期总金额
        caseInfoResp.setTotalOverdueAmount(BigDecimalUtils.transformRmb(totalOverdueAmount.get()));
        // -7天内到期金额
        caseInfoResp.setAmountDueWithInSevDays(BigDecimalUtils.transformRmb(amountDueWithInSevDaysUnpaidAmount.get()));
    }

}
