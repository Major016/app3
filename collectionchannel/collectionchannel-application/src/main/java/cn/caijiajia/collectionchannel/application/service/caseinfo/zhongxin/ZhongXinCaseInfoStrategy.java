package cn.caijiajia.collectionchannel.application.service.caseinfo.zhongxin;

import cn.caijiajia.collectionchannel.application.service.caseinfo.CaseInfoStrategy;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.shuhe.OverDueStatus;
import cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin.RepayStatus;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.OutsourceFtpOrderInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushTobCustomerInfoDfDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushTobOrderInfoDfDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.po.*;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import cn.caijiajia.guaranteefront.common.dto.*;
import cn.caijiajia.guaranteefront.common.req.QueryCaseInfoReq;
import cn.caijiajia.guaranteefront.common.req.QueryLoanInfoReq;
import cn.caijiajia.guaranteefront.common.req.QueryRepayPlanInfoReq;
import cn.caijiajia.guaranteefront.common.resp.QueryCaseInfoResp;
import cn.caijiajia.guaranteefront.common.resp.QueryLoanInfoResp;
import cn.caijiajia.guaranteefront.common.resp.QueryRepayPlanInfoResp;
import cn.caijiajia.guaranteefront.feignclient.GuaranteefrontViewFeign;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 案件信息-中信
 *
 * @author shijianpeng
 */
@Service
public class ZhongXinCaseInfoStrategy extends CaseInfoStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private GuaranteefrontViewFeign guaranteefrontViewFeign;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;
    @Resource
    private AdsAppCollectPushTobCustomerInfoDfDAO adsAppCollectPushTobCustomerInfoDfDAO;

    @Resource
    private AdsAppCollectPushTobOrderInfoDfDAO adsAppCollectPushTobOrderInfoDfDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.ZHONG_XIN;
    }

    @Override
    public CaseInfoResp getCaseInfo(CaseInfoReq caseInfoReq) {
        String uid = caseInfoReq.getUid();
        TenantCaseExtInfo tenantCaseExtInfo = tenantCaseExtInfoDAO.selectByTenantCodeAndUid(super.getTenantCode(), uid);
        if (tenantCaseExtInfo == null) {
            logger.info("tenantCaseExtInfo is null,uid:{}", uid);
            return null;
        }
        CaseInfoResp caseInfoResp = CaseInfoResp.success(new CaseInfoResp());
        caseInfoResp.setSex(tenantCaseExtInfo.getCustomerSex());
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            return caseInfoResp;
        }
        caseInfoResp.setExternalCaseNumber(channelCustNo);
        String specialCode = tenantCaseExtInfo.getSpecialCode();
        if (StringUtils.isBlank(specialCode)) {
            logger.info("specialCode is blank,uid:{}", uid);
            return caseInfoResp;
        }
        QueryCaseInfoReq queryCaseInfoReq = new QueryCaseInfoReq();
        queryCaseInfoReq.setBizSerial(UUID.randomUUID().toString());
        queryCaseInfoReq.setRequestDate(new Date());
        queryCaseInfoReq.setUid(channelCustNo);
        queryCaseInfoReq.setSpecialChannel(tenantCaseExtInfo.getSpecialCode());
        queryCaseInfoReq.setPartnerOrg(super.getPartnerOrg());
        QueryCaseInfoResp queryCaseInfoResp = null;
        try {
            queryCaseInfoResp = guaranteefrontViewFeign.queryCaseInfo(queryCaseInfoReq);
        } catch (Exception e) {
            logger.error("error,uid:{}", uid, e);
        }
        if (queryCaseInfoResp == null) {
            logger.info("queryCaseInfoResp is null,uid:{}", uid);
            return caseInfoResp;
        }
        CaseInfoDto caseInfoDto = queryCaseInfoResp.getCaseInfo();
        if (caseInfoDto == null) {
            logger.info("caseInfoDto is null,uid:{}", uid);
            return caseInfoResp;
        }
        Optional.ofNullable(caseInfoReq.getLoanNoList())
                .ifPresent(loanNoList -> caseInfoResp.setCurrentScheduleTotalAmount(this.getCurrentScheduleTotalAmount(loanNoList, channelCustNo, specialCode)));
        Integer overDueDays = caseInfoDto.getOverDueDays();
        caseInfoResp.setOverdueDays(overDueDays);
        Optional.ofNullable(overDueDays).ifPresent(value -> caseInfoResp.setOverdueStatus(OverDueStatus.getOverdueStatus(value)));
        caseInfoResp.setLastRepaymentTime(caseInfoDto.getLastRepayDay());
        caseInfoResp.setLastPublicTransferTime(caseInfoDto.getOfflineRepayDate());
        caseInfoResp.setSurplusPublicTransferAmount(BigDecimalUtils.transformRmb(caseInfoDto.getOfflineRepayAmt()));
        caseInfoResp.setOfflineIncomingAmount(BigDecimalUtils.transformRmb(caseInfoDto.getOfflineIncomingAmount()));
        caseInfoResp.setBlockCode(caseInfoDto.getControlCode());
        caseInfoResp.setTotalUnpaidAmount(BigDecimalUtils.transformRmb(caseInfoDto.getUnpaidAmt()));
        caseInfoResp.setTotalUnpaidPrincipal(BigDecimalUtils.transformRmb(caseInfoDto.getUnpaidPrincipal()));
        caseInfoResp.setTotalOverdueAmount(BigDecimalUtils.transformRmb(caseInfoDto.getOverDueAmt()));
        return caseInfoResp;
    }

    /**
     * 获取当期应还金额
     *
     * @param loanNoList    loanNoList
     * @param channelCustNo channelCustNo
     * @param specialCode   specialCode
     * @return BigDecimal
     */
    private BigDecimal getCurrentScheduleTotalAmount(List<String> loanNoList, String channelCustNo, String specialCode) {
        boolean isOverDue = loanNoList.stream().anyMatch(loanNo -> isOverdueLoan(loanNo, channelCustNo, specialCode));
        int currentScheduleTotalAmount = loanNoList.stream().mapToInt(loanNo -> this.calculateAmountByLoanNo(loanNo,
                channelCustNo, specialCode, isOverDue)).sum();
        return BigDecimalUtils.transformRmb(currentScheduleTotalAmount);
    }

    /**
     * 是否是逾期订单
     *
     * @param loanNo        订单号
     * @param channelCustNo channelCustNo
     * @param specialCode   specialCode
     * @return boolean true 是否逾期
     */
    private boolean isOverdueLoan(String loanNo, String channelCustNo, String specialCode) {
        QueryLoanInfoReq queryLoanInfoReq = new QueryLoanInfoReq();
        queryLoanInfoReq.setBizSerial(UUID.randomUUID().toString());
        queryLoanInfoReq.setRequestDate(new Date());
        queryLoanInfoReq.setUid(channelCustNo);
        queryLoanInfoReq.setSpecialChannel(specialCode);
        queryLoanInfoReq.setPartnerOrg(super.getPartnerOrg());
        queryLoanInfoReq.setOrderNo(loanNo);
        QueryLoanInfoResp queryLoanInfoResp = guaranteefrontViewFeign.queryLoanInfo(queryLoanInfoReq);
        if (queryLoanInfoResp == null) {
            logger.info("queryLoanInfoResp is null,loanNo:{}", loanNo);
            return false;
        }
        LoanInfoDto loanInfoDto = queryLoanInfoResp.getLoanInfo();
        if (loanInfoDto == null) {
            logger.info("loanInfoDto is null,loanNo:{}", loanNo);
            return false;
        }
        Integer overDueDays = loanInfoDto.getOverDueDays();
        if (overDueDays == null) {
            logger.info("overDueDays is null,loanNo:{}", loanNo);
            return false;
        }
        return overDueDays > 0;
    }

    /**
     * 计算金额
     *
     * @param loanNo        订单号
     * @param channelCustNo channelCustNo
     * @param specialCode   specialCode
     * @param isOverDue   是否逾期
     * @return int
     */
    private int calculateAmountByLoanNo(String loanNo, String channelCustNo, String specialCode, boolean isOverDue) {
        QueryRepayPlanInfoReq queryRepayPlanInfoReq = new QueryRepayPlanInfoReq();
        queryRepayPlanInfoReq.setBizSerial(UUID.randomUUID().toString());
        queryRepayPlanInfoReq.setRequestDate(new Date());
        queryRepayPlanInfoReq.setUid(channelCustNo);
        queryRepayPlanInfoReq.setSpecialChannel(specialCode);
        queryRepayPlanInfoReq.setPartnerOrg(super.getPartnerOrg());
        queryRepayPlanInfoReq.setOrderNo(loanNo);
        QueryRepayPlanInfoResp queryRepayPlanInfoResp = guaranteefrontViewFeign.queryRepayPlanInfo(queryRepayPlanInfoReq);
        if (queryRepayPlanInfoResp == null) {
            logger.info("queryRepayPlanInfoResp is null,loanNo:{}", loanNo);
            return 0;
        }
        RepayPlanInfoDto repayPlanInfo = queryRepayPlanInfoResp.getRepayPlanInfo();
        if (repayPlanInfo == null) {
            logger.info("repayPlanInfo is null,loanNo:{}", loanNo);
            return 0;
        }
        List<PlanInfoView> repayPlanList = repayPlanInfo.getRepayPlanList();
        if (CollectionUtils.isEmpty(repayPlanList)) {
            logger.info("repayPlanList is empty,loanNo:{}", loanNo);
            return 0;
        }
        // 逾期
        if (isOverDue) {
            AtomicInteger ans = new AtomicInteger();
            repayPlanList.forEach(planInfoView -> {
                String repayStatus = planInfoView.getRepayStatus();
                if (RepayStatus.OVERDUE.getCode().equals(repayStatus)) {
                    AmountComp schdAmountComp = planInfoView.getSchdAmountComp();
                    if (schdAmountComp != null) {
                        Integer totalAmount = schdAmountComp.getTotalAmount();
                        if (totalAmount != null) {
                            ans.addAndGet(totalAmount);
                        }
                    }
                }
            });
            return ans.get();
        }
        // 非逾期
        Date now = new Date();
        repayPlanList.sort(Comparator.comparing(PlanInfoView::getRepayDate, Comparator.nullsLast(Date::compareTo)));
        Optional<Integer> ans = repayPlanList.stream().filter(planInfoView -> {
                    String repayStatus = planInfoView.getRepayStatus();
                    Date repayDate = planInfoView.getRepayDate();
                    return RepayStatus.OUTSTANDING.getCode().equals(repayStatus) && (repayDate == null || now.before(repayDate));
                }).map(planInfoView -> {
                    AmountComp schdAmountComp = planInfoView.getSchdAmountComp();
                    if (schdAmountComp == null) {
                        return 0;
                    }
                    return Optional.ofNullable(schdAmountComp.getTotalAmount()).orElse(0);
                })
                .findFirst();
        return ans.orElse(0);
    }

    @Override
    public PlcOutsourceCustomerInfoResp getCaseInfoForOutsource(CaseInfoReq caseInfoReq) {
        String uid = caseInfoReq.getUid();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            throw new CjjClientException(1, "缺失channelCustNo，uid为{}" + uid);
        }
        TenantCaseExtInfo tenantCaseExtInfo = tenantCaseExtInfoDAO.selectByTenantCodeAndUid(super.getTenantCode(), uid);
        if (tenantCaseExtInfo == null) {
            logger.info("tenantCaseExtInfo is null,uid:{}", uid);
            throw new CjjClientException(1, "缺失扩展信息，channelCustNo为{}" + channelCustNo);
        }
        String specialCode = tenantCaseExtInfo.getSpecialCode();
        if (StringUtils.isBlank(specialCode)) {
            logger.info("specialCode is blank,uid:{}", uid);
            throw new CjjClientException(1, "缺失specialCode，channelCustNo为{}" + channelCustNo);
        }
        PlcOutsourceCustomerInfoResp info = new PlcOutsourceCustomerInfoResp();
        info.setCompanyName(tenantCaseExtInfo.getCompanyName());//公司名称
        info.setCreditCardNo(tenantCaseExtInfo.getDefaultDeductCardNo());//卡
        info.setIdentAddress(tenantCaseExtInfo.getIdAddress());//身份证地址
        //调用前置获取客户案件信息
        QueryCaseInfoReq queryCaseInfoReq = new QueryCaseInfoReq();
        queryCaseInfoReq.setBizSerial(UUID.randomUUID().toString());
        queryCaseInfoReq.setRequestDate(new Date());
        queryCaseInfoReq.setUid(channelCustNo);
        queryCaseInfoReq.setSpecialChannel(tenantCaseExtInfo.getSpecialCode());
        queryCaseInfoReq.setPartnerOrg(super.getPartnerOrg());
        QueryCaseInfoResp queryCaseInfoResp = null;
        try {
            queryCaseInfoResp = guaranteefrontViewFeign.queryCaseInfo(queryCaseInfoReq);
        } catch (Exception e) {
            logger.error("调用前置服务获取客户实时接口信息异常，channelCustNo{}", channelCustNo, e);
        }
        if (queryCaseInfoResp != null && queryCaseInfoResp.getCaseInfo() != null) {
            //实时接口获取到数据
            CaseInfoDto caseInfodto = queryCaseInfoResp.getCaseInfo();
            info.setExceedPrincipal(caseInfodto.getOverDuePrincipal());//逾期本金
            //未到期金额、api标识不需要
            info.setExceedAmount(caseInfodto.getOverDueAmt());//逾期金额
            info.setAllExceedAmount(caseInfodto.getUnpaidAmt());//逾期及未来金额
            info.setExceedDay(caseInfodto.getOverDueDays());//逾期天数
        } else {
            logger.info("调用前置服务未获取到客户实时接口信息,channelCustNo为{}", channelCustNo);
        }


        AtomicInteger overdueOrderSum = new AtomicInteger();//逾期笔数
        List<OutsourceFtpOrderInfoResp> orderInfoList = new ArrayList<>();
        //离线客户数据
        AdsAppCollectPushTobCustomerInfoDfExample customerExample = new AdsAppCollectPushTobCustomerInfoDfExample();
        customerExample.createCriteria().andCuidEqualTo(uid).andTenantCodeEqualTo(super.getTenantCode());
        List<AdsAppCollectPushTobCustomerInfoDf> adsAppCollectPushTobCustomerInfoDfs = adsAppCollectPushTobCustomerInfoDfDAO.selectByExample(customerExample);
        if (CollectionUtils.isNotEmpty(adsAppCollectPushTobCustomerInfoDfs)) {
            AdsAppCollectPushTobCustomerInfoDf adsAppCollectPushTobCustomerInfoDf = adsAppCollectPushTobCustomerInfoDfs.get(0);
            if (queryCaseInfoResp == null) {
                //通过离线数据补充
                info.setExceedPrincipal(adsAppCollectPushTobCustomerInfoDf.getTotalOverduePrincipal().intValue());//逾期本金
                //未到期金额、api标识不需要
                info.setExceedAmount(adsAppCollectPushTobCustomerInfoDf.getTotalOverdueAmount().intValue());//逾期金额
                info.setAllExceedAmount(adsAppCollectPushTobCustomerInfoDf.getTotalUnpaidAmount().intValue());//逾期及未来金额
                info.setExceedDay(adsAppCollectPushTobCustomerInfoDf.getOverdueDays().intValue());//逾期天数
            }
            AtomicReference<String> exceedFlag = new AtomicReference<>("N");
            //离线订单数据
            AdsAppCollectPushTobOrderInfoDfExample orderExample = new AdsAppCollectPushTobOrderInfoDfExample();
            List<String> statusList = Arrays.asList("未结清", "已逾期");
            orderExample.createCriteria().andCuidEqualTo(uid).andOrderStatusIn(statusList).andTenantCodeEqualTo(super.getTenantCode());
            List<AdsAppCollectPushTobOrderInfoDf> adsAppCollectPushTobOrderInfoDfs = adsAppCollectPushTobOrderInfoDfDAO.selectByExample(orderExample);
            if (CollectionUtils.isNotEmpty(adsAppCollectPushTobOrderInfoDfs)) {
                //首次借款时间离线数据
                List<AdsAppCollectPushTobOrderInfoDf> crtTimeList = adsAppCollectPushTobOrderInfoDfs.stream().sorted(Comparator.comparing(AdsAppCollectPushTobOrderInfoDf::getCrtTime)).collect(Collectors.toList());
                AdsAppCollectPushTobOrderInfoDf adsAppCollectPushTobOrderInfoDf = crtTimeList.get(0);
                info.setFirstLoanAt(adsAppCollectPushTobOrderInfoDf.getCrtTime());
                //贷款总金额
                Optional<BigDecimal> reduce = adsAppCollectPushTobOrderInfoDfs.stream().map(AdsAppCollectPushTobOrderInfoDf::getTotalOrderAmount).reduce(BigDecimal::add);
                int orderSum = reduce.isPresent() ? reduce.get().intValue() : 0;
                info.setAmount(orderSum);
                info.setPrincipal(orderSum);
                //按照离线订单表查询订单信息
                adsAppCollectPushTobOrderInfoDfs.forEach(offOrder -> {
                            OutsourceFtpOrderInfoResp order = new OutsourceFtpOrderInfoResp();
                            order.setUid(uid);
                            order.setCustomerNo(adsAppCollectPushTobCustomerInfoDf.getCaseNo());
                            order.setOrderNo(offOrder.getOrderNo());
                            order.setAmount(offOrder.getTotalOrderAmount().intValue());//贷款总金额
                            order.setPrincipal(offOrder.getTotalOrderAmount().intValue());//放款本金
                            int unpaidAmount = 0;//未还总金额
                            int unpaidPrin = 0;//剩余本金
                            int unpaidInterest = 0;//剩余利息
                            int overdueAmount = 0;//逾期总金额
                            int overdueLateFee = 0;//滞纳金
                            int overduePenalty = 0;//罚息
                            int unpaidWarrantyFee = 0;//担保费
                            int overduePrin = 0;//逾期本金
                            QueryLoanInfoReq queryLoanInfoReq = new QueryLoanInfoReq();
                            queryLoanInfoReq.setBizSerial(UUID.randomUUID().toString());
                            queryLoanInfoReq.setRequestDate(new Date());
                            queryLoanInfoReq.setUid(channelCustNo);
                            queryLoanInfoReq.setSpecialChannel(specialCode);
                            queryLoanInfoReq.setPartnerOrg(super.getPartnerOrg());
                            queryLoanInfoReq.setOrderNo(offOrder.getOrderNo());
                            QueryLoanInfoResp queryLoanInfoResp = null;
                            try {
                                queryLoanInfoResp = guaranteefrontViewFeign.queryLoanInfo(queryLoanInfoReq);
                            } catch (Exception e) {
                                logger.error("调用前置服务获取客户订单实时接口信息异常,channelCustNo{},订单号{}", channelCustNo, offOrder.getOrderNo(), e);
                            }
                            if (queryLoanInfoResp != null && queryLoanInfoResp.getLoanInfo() != null) {
                                LoanInfoDto loanInfo = queryLoanInfoResp.getLoanInfo();
                                AmountComp unpaidAmountComp = loanInfo.getUnpaidAmountComp();
                                if (unpaidAmountComp != null) {
                                    unpaidAmount = unpaidAmountComp.getTotalAmount();
                                    unpaidPrin = unpaidAmountComp.getPrincipal();
                                    unpaidInterest = unpaidAmountComp.getInterest();
                                    unpaidWarrantyFee = unpaidAmountComp.getWarrantyFee();
                                }
                                AmountComp overDueAmountComp = loanInfo.getOverDueAmountComp();
                                if (overDueAmountComp != null) {
                                    overdueAmount = overDueAmountComp.getTotalAmount();
                                    overdueLateFee = overDueAmountComp.getDamageFee();
                                    overduePenalty = overDueAmountComp.getPenalty();
                                    overduePrin = overDueAmountComp.getPrincipal();
                                }
                                if (StringUtils.equalsIgnoreCase("2", loanInfo.getOrderStatus())) {
                                    overdueOrderSum.set(overdueOrderSum.get() + 1);
                                }
                                String exceedStatus = loanInfo.getExceedStatus();
                                order.setAllExceedAmount(unpaidAmount + overdueAmount);//逾期及未来金额
                                order.setExceedStatus(exceedStatus);//订单逾期状态
                                order.setLoanListLoanTerm(loanInfo.getTotalStage());//分期数
                                order.setLoanListWithdrawDate(loanInfo.getOverDueStartDate());//起息日
                                order.setOverDueDays(loanInfo.getOverDueDays());//逾期天数
                                if (StringUtils.isNotBlank(exceedStatus)) {
                                    // 订单逾期阶段: M3
                                    order.setExceedStage(Integer.valueOf(exceedStatus.replace(BaseConstants.M, StringUtils.EMPTY)));
                                }
                            } else {
                                //离线数据
                                overduePrin = offOrder.getOverduePrincipal().intValue();//逾期本金
                                unpaidWarrantyFee = offOrder.getUnpaidGuranteeAmount().intValue();//剩余担保费
                                overduePenalty = offOrder.getOverdueUnpaidPenalty().intValue();//罚息
                                overdueLateFee = offOrder.getOverdueUnpaidLateFee().intValue();//违约金
                                unpaidInterest = offOrder.getUnpaidInterest().intValue();//剩余利息
                                unpaidPrin = offOrder.getUnpaidPrincipal().intValue();//剩余本金
                                overdueAmount = offOrder.getOverdueAmount().intValue(); //逾期总额
                                order.setAllExceedAmount(offOrder.getUnpaidAmount().intValue()); //逾期及未来总额
                                if (StringUtils.equalsIgnoreCase("已逾期", offOrder.getOrderStatus())) {
                                    overdueOrderSum.set(overdueOrderSum.get() + 1);
                                }
                                order.setOverDueDays(offOrder.getOverdueDays().intValue());//逾期天数
                                order.setLoanListWithdrawDate(DateUtils.getExecuteDate(offOrder.getDueDate(), DateUtils.YMD_FORMATTER2));//起息日
                                order.setExceedStatus("M" + offOrder.getOverdueStatus());//订单逾期状态
                                order.setLoanListLoanTerm(offOrder.getTotalStage().intValue());//分期数
                                order.setExceedStage(Integer.valueOf(offOrder.getOverdueStatus()));//订单逾期阶段

                            }
                            order.setExceedPrincipal(overduePrin);//逾期本金
                            order.setExceedAmount(overdueAmount);//逾期金额
                            order.setOverDuePrin(unpaidPrin);//剩余本金
                            order.setInterest(unpaidInterest);//剩余利息
                            order.setOverDueLateFee(overdueLateFee);//违约金
                            order.setOverDueInt(overduePenalty);//罚息
                            order.setGuaranteeFee(unpaidWarrantyFee);//剩余担保费
                            order.setOverDuePrin(overduePrin);//逾期本金
                            order.setLoanListBank("CITICCFC");//资方
                            orderInfoList.add(order);
                        }

                );

                List<OutsourceFtpOrderInfoResp> collect = orderInfoList.stream().sorted(Comparator.comparing(OutsourceFtpOrderInfoResp::getExceedStage).reversed()).collect(Collectors.toList());
                info.setExceedStatus("M" + collect.get(0).getExceedStage());//当前逾期状态
                info.setExceedQuantity(overdueOrderSum.get());//逾期笔数
                info.setOrderInfoList(orderInfoList);
            }


            info.setName(adsAppCollectPushTobCustomerInfoDf.getCustomerName());//姓名
            info.setIdentificationNo(adsAppCollectPushTobCustomerInfoDf.getIdNumber());//身份证
            info.setCreditLimit(adsAppCollectPushTobCustomerInfoDf.getTotalLimit().intValue());//额度
            if (StringUtils.isBlank(info.getExceedStatus())) {
                //实时未获取到时，离线兜底
                info.setExceedStatus("M" + adsAppCollectPushTobCustomerInfoDf.getOverdueStatus());//逾期状态
            }
        }


        return info;
    }

}