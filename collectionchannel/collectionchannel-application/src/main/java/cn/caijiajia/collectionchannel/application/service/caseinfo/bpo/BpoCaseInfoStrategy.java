package cn.caijiajia.collectionchannel.application.service.caseinfo.bpo;

import cn.caijiajia.collectionchannel.application.service.caseinfo.CaseInfoStrategy;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.OutsourceFtpOrderInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushTobCustomerInfoDfDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushTobOrderInfoDfDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.*;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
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
 * 案件信息-Bpo模式
 *
 * @author
 */
@Service
public class BpoCaseInfoStrategy extends CaseInfoStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;
    @Resource
    private AdsAppCollectPushTobCustomerInfoDfDAO adsAppCollectPushTobCustomerInfoDfDAO;

    @Resource
    private AdsAppCollectPushTobOrderInfoDfDAO adsAppCollectPushTobOrderInfoDfDAO;
    @Resource
    private AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.BPO;
    }

    @Override
    public CaseInfoResp getCaseInfo(CaseInfoReq caseInfoReq) {
        CaseInfoResp caseInfoResp=new CaseInfoResp();
        caseInfoResp.setResponseCode(BaseResp.ResponseCode.OK.getCode());
        String uid = caseInfoReq.getUid();
        AdsAppCollectPushTobCustomerInfoDfExample adsAppCollectPushTobCustomerInfoDfExample=new AdsAppCollectPushTobCustomerInfoDfExample();
        adsAppCollectPushTobCustomerInfoDfExample.createCriteria().andCuidEqualTo(uid).andTenantCodeEqualTo(super.getTenantCode());
        List<AdsAppCollectPushTobCustomerInfoDf> adsAppCollectPushTobCustomerInfoDfs=adsAppCollectPushTobCustomerInfoDfMapper.selectByExample(adsAppCollectPushTobCustomerInfoDfExample);
        if(CollectionUtils.isNotEmpty(adsAppCollectPushTobCustomerInfoDfs)){
            caseInfoResp.setTotalUnpaidAmount(BigDecimalUtils.transformRmb(adsAppCollectPushTobCustomerInfoDfs.get(0).getTotalUnpaidAmount().intValue()));
            caseInfoResp.setTotalUnpaidPrincipal(BigDecimalUtils.transformRmb(adsAppCollectPushTobCustomerInfoDfs.get(0).getTotalUnpaidPrincipal().intValue()));
            caseInfoResp.setTotalOverdueAmount(BigDecimalUtils.transformRmb(adsAppCollectPushTobCustomerInfoDfs.get(0).getTotalOverdueAmount().intValue()));
        }
        // 外部客户号
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            return caseInfoResp;
        }
        caseInfoResp.setExternalCaseNumber(channelCustNo);
        return caseInfoResp;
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
        PlcOutsourceCustomerInfoResp info = new PlcOutsourceCustomerInfoResp();
        info.setCompanyName(tenantCaseExtInfo.getCompanyName());//公司名称
        info.setCreditCardNo(tenantCaseExtInfo.getDefaultDeductCardNo());//卡
        info.setIdentAddress(tenantCaseExtInfo.getIdAddress());//身份证地址
        AtomicInteger overdueOrderSum = new AtomicInteger();//逾期笔数
        List<OutsourceFtpOrderInfoResp> orderInfoList = new ArrayList<>();
        //离线客户数据
        AdsAppCollectPushTobCustomerInfoDfExample customerExample = new AdsAppCollectPushTobCustomerInfoDfExample();
        customerExample.createCriteria().andCuidEqualTo(uid).andTenantCodeEqualTo(super.getTenantCode());
        List<AdsAppCollectPushTobCustomerInfoDf> adsAppCollectPushTobCustomerInfoDfs = adsAppCollectPushTobCustomerInfoDfDAO.selectByExample(customerExample);
        if (CollectionUtils.isNotEmpty(adsAppCollectPushTobCustomerInfoDfs)) {
            AdsAppCollectPushTobCustomerInfoDf adsAppCollectPushTobCustomerInfoDf = adsAppCollectPushTobCustomerInfoDfs.get(0);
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
            // 额度
            BigDecimal totalLimit = adsAppCollectPushTobCustomerInfoDf.getTotalLimit();
            if (totalLimit != null) {
                info.setCreditLimit(totalLimit.intValue());
            }
            if (StringUtils.isBlank(info.getExceedStatus())) {
                //实时未获取到时，离线兜底
                info.setExceedStatus("M" + adsAppCollectPushTobCustomerInfoDf.getOverdueStatus());//逾期状态
            }
        }


        return info;
    }

}