package cn.caijiajia.collectionchannel.application.service.loan.zhongxin;

import cn.caijiajia.collectionchannel.application.service.loan.LoanStrategy;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin.RepayStatus;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.guaranteefront.common.dto.AmountComp;
import cn.caijiajia.guaranteefront.common.dto.LoanInfoDto;
import cn.caijiajia.guaranteefront.common.dto.PlanInfoView;
import cn.caijiajia.guaranteefront.common.dto.RepayPlanInfoDto;
import cn.caijiajia.guaranteefront.common.req.QueryLoanInfoReq;
import cn.caijiajia.guaranteefront.common.req.QueryRepayPlanInfoReq;
import cn.caijiajia.guaranteefront.common.resp.QueryLoanInfoResp;
import cn.caijiajia.guaranteefront.common.resp.QueryRepayPlanInfoResp;
import cn.caijiajia.guaranteefront.feignclient.GuaranteefrontViewFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单-中信
 *
 * @author shijianpeng
 */
@Service
public class ZhongXinLoanStrategy extends LoanStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private GuaranteefrontViewFeign guaranteefrontViewFeign;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.ZHONG_XIN;
    }

    @Override
    public LoanResp getLoanList(LoanReq loanReq) {
        String uid = loanReq.getUid();
        List<String> loanNoList = loanReq.getLoanNoList();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
        }
        String specialCode = tenantCaseExtInfoDAO.selectSpecialCodeByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(specialCode)) {
            logger.info("specialCode is blank,uid:{}", uid);
        }
        List<LoanVO> loanVOList = loanNoList.stream()
                .map(loanNo -> this.getLoanVo(loanNo, channelCustNo, specialCode))
                .collect(Collectors.toList());
        LoanResp loanResp = LoanResp.success(new LoanResp());
        loanResp.setLoanVOList(loanVOList);
        return loanResp;
    }

    @Override
    public LoanPageResp getLoanListPage(LoanPageReq req) {
        return null;
    }

    @Override
    public LoanResp getLoanDetailList(LoanDetailReq req) {
        return null;
    }

    @Override
    public LoanStageResp getLoanStage(LoanStageReq loanStageReq) {
        String uid = loanStageReq.getUid();
        String loanNo = loanStageReq.getLoanNo();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            return null;
        }
        String specialCode = tenantCaseExtInfoDAO.selectSpecialCodeByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(specialCode)) {
            logger.info("specialCode is blank,uid:{}", uid);
            return null;
        }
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
            return null;
        }
        RepayPlanInfoDto repayPlanInfo = queryRepayPlanInfoResp.getRepayPlanInfo();
        if (repayPlanInfo == null) {
            logger.info("repayPlanInfo is null,loanNo:{}", loanNo);
            return null;
        }
        List<PlanInfoView> repayPlanList = repayPlanInfo.getRepayPlanList();
        if (CollectionUtils.isEmpty(repayPlanList)) {
            logger.info("repayPlanList is empty,loanNo:{}", loanNo);
            return null;
        }
        List<LoanStageVO> loanStageVOList = repayPlanList.stream()
                .map(planInfoView -> this.assembleLoanStage(loanNo, planInfoView))
                .collect(Collectors.toList());
        LoanStageResp loanStageResp = LoanStageResp.success(new LoanStageResp());
        loanStageResp.setLoanStageVOList(loanStageVOList);
        return loanStageResp;
    }

    @Override
    public TnqBillRespFeignV2 getBillInfo(BillInfoReq billInfoReq) {
        return null;
    }

    @Override
    public TnqBillRespFeignV2 getBillInfoByCondition(BillInfoByConditionReq billInfoByConditionReq) {
        return null;
    }

    /**
     * 获取订单
     *
     * @param loanNo        订单号
     * @param channelCustNo 渠道CustNo
     * @param specialCode   数禾归因
     * @return LoanVO
     */
    private LoanVO getLoanVo(String loanNo, String channelCustNo, String specialCode) {
        QueryLoanInfoResp queryLoanInfoResp = null;
        if (StringUtils.isNotBlank(channelCustNo) && StringUtils.isNotBlank(specialCode)) {
            QueryLoanInfoReq queryLoanInfoReq = new QueryLoanInfoReq();
            queryLoanInfoReq.setBizSerial(UUID.randomUUID().toString());
            queryLoanInfoReq.setRequestDate(new Date());
            queryLoanInfoReq.setUid(channelCustNo);
            queryLoanInfoReq.setSpecialChannel(specialCode);
            queryLoanInfoReq.setPartnerOrg(super.getPartnerOrg());
            queryLoanInfoReq.setOrderNo(loanNo);
            queryLoanInfoResp = guaranteefrontViewFeign.queryLoanInfo(queryLoanInfoReq);
        }
        LoanVO loanVO = new LoanVO();
        loanVO.setLoanNo(loanNo);
        loanVO.setFundChannel("中信银行");
        if (queryLoanInfoResp != null && queryLoanInfoResp.getLoanInfo() != null) {
            LoanInfoDto loanInfoDto = queryLoanInfoResp.getLoanInfo();
            loanVO.setLastRepaymentTime(loanInfoDto.getLastRepayDay());
            Optional.ofNullable(loanInfoDto.getExceedStatus())
                    .ifPresent(exceedStatus -> {
                        if (!exceedStatus.startsWith(BaseConstants.M)) {
                            exceedStatus = BaseConstants.M + exceedStatus;
                        }
                        loanVO.setOverdueStatus(exceedStatus);
                    });
            loanVO.setOverdueDays(loanInfoDto.getOverDueDays());
            AmountComp unpaidAmountComp = loanInfoDto.getUnpaidAmountComp();
            if (unpaidAmountComp != null) {
                loanVO.setLeftAmount(BigDecimalUtils.transformRmb(unpaidAmountComp.getTotalAmount()));
            }
            AmountComp overDueAmountComp = loanInfoDto.getOverDueAmountComp();
            if (overDueAmountComp != null) {
                loanVO.setArrears(BigDecimalUtils.transformRmb(overDueAmountComp.getTotalAmount()));
                loanVO.setPrincipal(BigDecimalUtils.transformRmb(overDueAmountComp.getPrincipal()));
                loanVO.setFee(BigDecimalUtils.transformRmb(overDueAmountComp.getPenalty()));
                loanVO.setInterest(BigDecimalUtils.transformRmb(overDueAmountComp.getInterest()));
                loanVO.setLateFee(BigDecimalUtils.transformRmb(overDueAmountComp.getDamageFee()));
                loanVO.setWarrentyFee(BigDecimalUtils.transformRmb(overDueAmountComp.getWarrantyFee()));
            }
        }
        return loanVO;
    }

    /**
     * 组装订单分期
     *
     * @param loanNo       订单号
     * @param planInfoView planInfoView
     * @return LoanStageVO
     */
    private LoanStageVO assembleLoanStage(String loanNo, PlanInfoView planInfoView) {
        LoanStageVO loanStageVO = new LoanStageVO();
        loanStageVO.setOrderNo(loanNo);
        String stageNo = Optional.ofNullable(planInfoView.getStageNo()).flatMap(value -> Optional.of(value.toString())).orElse(StringUtils.EMPTY);
        loanStageVO.setStageNo(stageNo);
        loanStageVO.setStagePlanNo(loanNo + stageNo);
        loanStageVO.setRepaymentDate(planInfoView.getRepayDate());
        AmountComp schdAmountComp = planInfoView.getSchdAmountComp();
        if (schdAmountComp != null) {
            loanStageVO.setRequireAmount(BigDecimalUtils.transformRmbStr(schdAmountComp.getTotalAmount()));
            loanStageVO.setPrincipal(BigDecimalUtils.transformRmbStr(schdAmountComp.getPrincipal()));
            loanStageVO.setInterest(BigDecimalUtils.transformRmbStr(schdAmountComp.getInterest()));
            loanStageVO.setWarrentyFee(BigDecimalUtils.transformRmbStr(schdAmountComp.getWarrantyFee()));
            loanStageVO.setLateFee(BigDecimalUtils.transformRmbStr(schdAmountComp.getDamageFee()));
            loanStageVO.setFee(BigDecimalUtils.transformRmbStr(schdAmountComp.getPenalty()));
        }
        loanStageVO.setPrepaymentFee(BigDecimalUtils.transformRmbStr(planInfoView.getAdvSetlFee()));
        loanStageVO.setRepaidAt(planInfoView.getRealRepayDate());
        AmountComp paidAmountComp = planInfoView.getPaidAmountComp();
        if (paidAmountComp != null) {
            loanStageVO.setRepaidPrincipal(BigDecimalUtils.transformRmbStr(paidAmountComp.getPrincipal()));
            loanStageVO.setRepaidAmount(BigDecimalUtils.transformRmbStr(paidAmountComp.getTotalAmount()));
            loanStageVO.setRepaidInterest(BigDecimalUtils.transformRmbStr(paidAmountComp.getInterest()));
            loanStageVO.setRepaidWarrentyFee(BigDecimalUtils.transformRmbStr(paidAmountComp.getWarrantyFee()));
            loanStageVO.setRepaidLateFee(BigDecimalUtils.transformRmbStr(paidAmountComp.getDamageFee()));
            loanStageVO.setRepaidFee(BigDecimalUtils.transformRmbStr(paidAmountComp.getPenalty()));
        }
        loanStageVO.setRepaidPrepaymentFee(BigDecimalUtils.transformRmbStr(planInfoView.getPaidAdvSetlFee()));
        loanStageVO.setRepaymentWay(planInfoView.getRepayMode());
        loanStageVO.setRepaymentStatus(RepayStatus.getDesc(planInfoView.getRepayStatus()));
        Optional.ofNullable(planInfoView.getExceedStatus())
                .ifPresent(exceedStatus -> {
                    if (!exceedStatus.startsWith(BaseConstants.M)) {
                        exceedStatus = BaseConstants.M + exceedStatus;
                    }
                    loanStageVO.setOverDueStatus(exceedStatus);
                });
        return loanStageVO;
    }
}
