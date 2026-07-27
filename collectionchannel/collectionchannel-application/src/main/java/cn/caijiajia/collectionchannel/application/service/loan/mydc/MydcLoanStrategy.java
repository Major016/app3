package cn.caijiajia.collectionchannel.application.service.loan.mydc;

import cn.caijiajia.channelcore.feignclient.ChannelQuerGuaranteePlansFeignClient;
import cn.caijiajia.channelcore.req.GetGuaranteePlansRequest;
import cn.caijiajia.channelcore.resp.GetGuaranteePlansResponse;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.loan.LoanStrategy;
import cn.caijiajia.collectionchannel.application.util.INameConvertEnumUtils;
import cn.caijiajia.collectionchannel.application.util.MydcUtil;
import cn.caijiajia.collectionchannel.dto.constant.loan.LoanSort;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.mydc.StagePlanStatus;
import cn.caijiajia.collectionchannel.infrastructure.enums.shuhe.OverDueStatus;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Iterables;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 订单-蚂蚁贷超
 *
 * @author shijianpeng
 */
@Service
public class MydcLoanStrategy extends LoanStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ChannelQuerGuaranteePlansFeignClient channelQuerGuaranteePlansFeignClient;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.MYDC;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_GUARANTEE_PLANS)
    @Override
    public LoanResp getLoanList(LoanReq loanReq) {
        String uid = loanReq.getUid();
        List<String> loanNoList = loanReq.getLoanNoList();

        String channelUid = tenantPersonalDAO.selectChannelUidByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelUid)) {
            logger.info("channelUid is blank,uid:{}", uid);
            return null;
        }

        GetGuaranteePlansRequest getGuaranteePlansRequest = new GetGuaranteePlansRequest();
        getGuaranteePlansRequest.setUid(channelUid);
        getGuaranteePlansRequest.setChannel(MydcUtil.ZHX_CHANNEL);
        getGuaranteePlansRequest.setOrderNo(loanNoList);

        GetGuaranteePlansResponse getGuaranteePlansResponse;
        getGuaranteePlansResponse = getGuaranteePlans(getGuaranteePlansRequest, uid);
        if (getGuaranteePlansResponse == null) {
            logger.info("getGuaranteePlansResponse is null, uid:{}", uid);
            return null;
        }

        List<GetGuaranteePlansResponse.LoanPlanInfo> loanPlanInfoList = getGuaranteePlansResponse.getLoanPlans();
        if (CollectionUtils.isEmpty(loanPlanInfoList)) {
            logger.info("loanPlanInfoList is empty,loanNoList:{}", loanNoList);
            return null;
        }
        List<LoanVO> loanVOList = this.getTargetLoanVoList(loanNoList, loanPlanInfoList);
        LoanResp loanResp = LoanResp.success(new LoanResp());
        loanResp.setLoanVOList(loanVOList);
        return loanResp;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_GUARANTEE_PLANS)
    @Override
    public LoanPageResp getLoanListPage(LoanPageReq req) {
        String uid = req.getUid();

        String channelUid = tenantPersonalDAO.selectChannelUidByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelUid)) {
            logger.info("channelUid is blank,uid:{}", uid);
            return null;
        }

        GetGuaranteePlansRequest getGuaranteePlansRequest = new GetGuaranteePlansRequest();
        getGuaranteePlansRequest.setUid(channelUid);
        getGuaranteePlansRequest.setChannel(MydcUtil.ZHX_CHANNEL);

        GetGuaranteePlansResponse getGuaranteePlansResponse;
        getGuaranteePlansResponse = getGuaranteePlans(getGuaranteePlansRequest, uid);
        if (getGuaranteePlansResponse == null || CollectionUtils.isEmpty(getGuaranteePlansResponse.getLoanPlans())) {
            logger.info("getGuaranteePlansResponse is null,uid:{}", uid);
            return null;
        }

        LoanPageResp resp = LoanPageResp.success(new LoanPageResp());
        List<GetGuaranteePlansResponse.LoanPlanInfo> loanPlanInfoList = getGuaranteePlansResponse.getLoanPlans();
        // sort
        if (LoanSort.overdueStatus.getCode().equals(req.getSortField())) {
            loanPlanInfoList.sort(getStageOrderStatusComparator("DESC".equalsIgnoreCase(req.getSortOrder())));
        }
        // page
        List<List<GetGuaranteePlansResponse.LoanPlanInfo>> pageList = IterableUtils.toList(Iterables.partition(loanPlanInfoList, req.getPageSize()));
        Integer pageNum = req.getPageNum();
        if (pageList.size() < pageNum) {
            return resp;
        }
        List<GetGuaranteePlansResponse.LoanPlanInfo> page = pageList.get(pageNum - 1);
        resp.setData(page.stream().map(this::getLoanVO).collect(Collectors.toList()));
        resp.setTotal((long) loanPlanInfoList.size());
        return resp;
    }

    private static Comparator<GetGuaranteePlansResponse.LoanPlanInfo> getStageOrderStatusComparator(boolean desc) {
        return Comparator.comparing(
                loanPlanInfo -> {
                    StageOrderStatus stageOrderStatus = INameConvertEnumUtils.convertToEnum(StageOrderStatus.class, loanPlanInfo.getOrderStatus());
                    if (stageOrderStatus == null) {
                        return desc ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                    }
                    try {
                        return stageOrderStatus.ordinal();
                    } catch (IllegalArgumentException e) {
                        return desc ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                    }
                },
                (int1, int2) ->
                    desc? Integer.compare(int2, int1): Integer.compare(int1, int2)
        );
    }

    @Override
    public LoanResp getLoanDetailList(LoanDetailReq req) {
        return null;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_GUARANTEE_PLANS)
    @Override
    public LoanStageResp getLoanStage(LoanStageReq loanStageReq) {
        String uid = loanStageReq.getUid();
        String loanNo = loanStageReq.getLoanNo();

        String channelUid = tenantPersonalDAO.selectChannelUidByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelUid)) {
            logger.info("channelUid is blank,uid:{}", uid);
            return null;
        }
        GetGuaranteePlansRequest getGuaranteePlansRequest = new GetGuaranteePlansRequest();
        getGuaranteePlansRequest.setUid(channelUid);
        getGuaranteePlansRequest.setChannel(MydcUtil.ZHX_CHANNEL);
        getGuaranteePlansRequest.setOrderNo(Collections.singletonList(loanNo));

        GetGuaranteePlansResponse getGuaranteePlansResponse = getGuaranteePlans(getGuaranteePlansRequest, uid);
        if (getGuaranteePlansResponse == null) {
            logger.info("getGuaranteePlansResponse is null,uid:{}", uid);
            return null;
        }

        List<GetGuaranteePlansResponse.LoanPlanInfo> loanPlanInfoList = getGuaranteePlansResponse.getLoanPlans();
        if (CollectionUtils.isEmpty(loanPlanInfoList)) {
            logger.info("loanPlanInfoList is empty,loanNo:{}", loanNo);
            return null;
        }
        List<LoanStageVO> loanStageVOList = loanPlanInfoList.stream()
                .filter(loanPlanInfo -> StringUtils.equals(loanPlanInfo.getOrderNo(), loanNo))
                .map(loanPlanInfo -> this.assembleLoanStage(loanNo, loanPlanInfo))
                .findFirst().orElse(new ArrayList<>());
        LoanStageResp loanStageResp = LoanStageResp.success(new LoanStageResp());
        loanStageResp.setLoanStageVOList(loanStageVOList);
        return loanStageResp;
    }

    private GetGuaranteePlansResponse getGuaranteePlans(GetGuaranteePlansRequest getGuaranteePlansRequest, String uid) {
        GetGuaranteePlansResponse getGuaranteePlansResponse = null;
        try {
            getGuaranteePlansResponse = channelQuerGuaranteePlansFeignClient.getGuaranteePlans(getGuaranteePlansRequest);
        } catch (Exception e) {
            logger.error("error, uid:{}", uid, e);
        }
        return getGuaranteePlansResponse;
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
     * @param loanNoList       订单号
     * @param loanPlanInfoList loanPlanInfoList
     * @return List<LoanVO>
     */
    private List<LoanVO> getTargetLoanVoList(List<String> loanNoList, List<GetGuaranteePlansResponse.LoanPlanInfo> loanPlanInfoList) {
        Map<String, GetGuaranteePlansResponse.LoanPlanInfo> loanPlanMap =
                loanPlanInfoList.stream()
                        .filter(loanPlanInfo -> loanPlanInfo != null && loanPlanInfo.getOrderNo() != null)
                        .collect(Collectors.toMap(
                                GetGuaranteePlansResponse.LoanPlanInfo::getOrderNo,
                                loanPlanInfo -> loanPlanInfo
                        ));

        return loanNoList.stream().map(loanNo -> {
            GetGuaranteePlansResponse.LoanPlanInfo loanPlanInfo = loanPlanMap.get(loanNo);
            if (loanPlanInfo == null) {
                logger.info("loanPlanInfo is null,loanNo:{}", loanNo);
                return new LoanVO();
            }

            return getLoanVO(loanPlanInfo);
        }).collect(Collectors.toList());
    }

    private LoanVO getLoanVO(GetGuaranteePlansResponse.LoanPlanInfo loanPlanInfo) {
        LoanVO loanVO = new LoanVO();
        loanVO.setLoanNo(loanPlanInfo.getOrderNo());
        loanVO.setFundChannel("蚂蚁贷超");

        loanVO.setOrderAmount(BigDecimalUtils.transformRmb(loanPlanInfo.getLendAmount()));
        loanVO.setOrderStatus(loanPlanInfo.getOrderStatus());
        StageOrderStatus stageOrderStatus = INameConvertEnumUtils.convertToEnum(StageOrderStatus.class, loanPlanInfo.getOrderStatus());
        if (stageOrderStatus != null) {
            loanVO.setOrderStatusDesc(StageOrderStatus.EXCEED.equals(stageOrderStatus) ? "逾期" : stageOrderStatus.getDescribe());
        }
        loanVO.setOverdueDays(loanPlanInfo.getOverDueDays());
        Optional.ofNullable(loanPlanInfo.getOverDueDays()).ifPresent(value -> loanVO.setOverdueStatus(OverDueStatus.getOverdueStatusEnum(value).name()));
        loanVO.setTotalStage(loanPlanInfo.getTotalStage());
        this.assembleOrderAmt(loanPlanInfo, loanVO);
        return loanVO;
    }

    /**
     * 组装订单金额
     *
     * @param loanPlanInfo   loan
     * @param loanVO loanVO
     */
    private void assembleOrderAmt(GetGuaranteePlansResponse.LoanPlanInfo loanPlanInfo, LoanVO loanVO) {
        Optional.ofNullable(loanPlanInfo.getStagePlanList()).ifPresent(stagePlanInfoList -> {
            // 本金
            AtomicInteger principalSchdTotAmt = new AtomicInteger(), principalUnpaidAmt = new AtomicInteger(), principalOverdueAmt = new AtomicInteger();
            // 罚息
            AtomicInteger feeSchdTotAmt = new AtomicInteger(), feeUnpaidAmt = new AtomicInteger(), feeOverdueAmt = new AtomicInteger();
            // 利息
            AtomicInteger interestSchdTotAmt = new AtomicInteger(), interestUnpaidAmt = new AtomicInteger(), interestOverdueAmt = new AtomicInteger();
            // 违约金
            AtomicInteger lateFeeSchdTotAmt = new AtomicInteger(), lateFeeUnpaidAmt = new AtomicInteger(), lateFeeOverdueAmt = new AtomicInteger();
            // 担保费
            AtomicInteger warrantySchdTotAmt = new AtomicInteger(), warrantyUnpaidAmt = new AtomicInteger(), warrantyOverdueAmt = new AtomicInteger();
            // all
            AtomicInteger schdTotAmt = new AtomicInteger(), unpaidAmt = new AtomicInteger(), arrears = new AtomicInteger();
            // 入逾期数
            AtomicInteger minOverdueStage = new AtomicInteger();

            stagePlanInfoList.forEach(stagePlanInfo -> {
                schdTotAmt.addAndGet(stagePlanInfo.getAmount());
                principalSchdTotAmt.addAndGet(stagePlanInfo.getPrincipal());
                feeSchdTotAmt.addAndGet(stagePlanInfo.getPen());
                interestSchdTotAmt.addAndGet(stagePlanInfo.getInterest());
                warrantySchdTotAmt.addAndGet(stagePlanInfo.getGuaranteeFee());

                unpaidAmt.addAndGet(stagePlanInfo.getUnpaidAmount());
                principalUnpaidAmt.addAndGet(stagePlanInfo.getUnpaidPrincipal());
                feeUnpaidAmt.addAndGet(stagePlanInfo.getUnpaidPen());
                interestUnpaidAmt.addAndGet(stagePlanInfo.getUnpaidInterest());
                warrantyUnpaidAmt.addAndGet(stagePlanInfo.getUnpaidGuaranteeFee());

                if (stagePlanInfo.getOverdueDays() > 0) {
                    arrears.addAndGet(stagePlanInfo.getUnpaidAmount());
                    principalOverdueAmt.addAndGet(stagePlanInfo.getUnpaidPrincipal());
                    feeOverdueAmt.addAndGet(stagePlanInfo.getUnpaidPen());
                    interestOverdueAmt.addAndGet(stagePlanInfo.getUnpaidInterest());
                    warrantyOverdueAmt.addAndGet(stagePlanInfo.getUnpaidGuaranteeFee());
                    minOverdueStage.updateAndGet(current -> current == 0 || current > stagePlanInfo.getStageNo() ? stagePlanInfo.getStageNo() : current);
                }
            });
            // 本金
            loanVO.setPrincipalSchdTotAmt(BigDecimalUtils.transformRmb(principalSchdTotAmt.get()));
            loanVO.setPrincipalUnpaidAmt(BigDecimalUtils.transformRmb(principalUnpaidAmt.get()));
            loanVO.setPrincipal(BigDecimalUtils.transformRmb(principalOverdueAmt.get()));
            // 罚息
            loanVO.setFeeSchdTotAmt(BigDecimalUtils.transformRmb(feeSchdTotAmt.get()));
            loanVO.setFeeUnpaidAmt(BigDecimalUtils.transformRmb(feeUnpaidAmt.get()));
            loanVO.setFee(BigDecimalUtils.transformRmb(feeOverdueAmt.get()));
            // 利息
            loanVO.setInterestSchdTotAmt(BigDecimalUtils.transformRmb(interestSchdTotAmt.get()));
            loanVO.setInterestUnpaidAmt(BigDecimalUtils.transformRmb(interestUnpaidAmt.get()));
            loanVO.setInterest(BigDecimalUtils.transformRmb(interestOverdueAmt.get()));
            // 违约金
            loanVO.setLateFeeSchdTotAmt(BigDecimalUtils.transformRmb(lateFeeSchdTotAmt.get()));
            loanVO.setLateFeeUnpaidAmt(BigDecimalUtils.transformRmb(lateFeeUnpaidAmt.get()));
            loanVO.setLateFee(BigDecimalUtils.transformRmb(lateFeeOverdueAmt.get()));
            // 担保费
            loanVO.setWarrantySchdTotAmt(BigDecimalUtils.transformRmb(warrantySchdTotAmt.get()));
            loanVO.setWarrantyUnpaidAmt(BigDecimalUtils.transformRmb(warrantyUnpaidAmt.get()));
            loanVO.setWarrentyFee(BigDecimalUtils.transformRmb(warrantyOverdueAmt.get()));
            // all
            loanVO.setSchdTotAmt(BigDecimalUtils.transformRmb(schdTotAmt.get()));
            loanVO.setLeftAmount(BigDecimalUtils.transformRmb(unpaidAmt.get()));
            loanVO.setArrears(BigDecimalUtils.transformRmb(arrears.get()));
            // 入逾期数
            loanVO.setMinOverdueStage(minOverdueStage.get());
        });
    }

    /**
     * 组装订单分期
     *
     * @param loanNo       订单号
     * @param loanPlanInfo loanPlanInfo
     * @return LoanStageVO
     */
    private List<LoanStageVO> assembleLoanStage(String loanNo, GetGuaranteePlansResponse.LoanPlanInfo loanPlanInfo) {
        List<LoanStageVO> loanStageVOs = new ArrayList<>();
        for (GetGuaranteePlansResponse.StagePlanInfo stagePlanInfo : loanPlanInfo.getStagePlanList()) {
            LoanStageVO vo = new LoanStageVO();
            vo.setOrderNo(loanNo);
            vo.setStageNo(String.valueOf(stagePlanInfo.getStageNo()));
            vo.setRepaymentDate(stagePlanInfo.getOrderEndDate() != null
                    ? Date.from(stagePlanInfo.getOrderEndDate().atStartOfDay(ZoneId.systemDefault()).toInstant())
                    : null);
            vo.setRequireAmount(BigDecimalUtils.transformRmbStr(stagePlanInfo.getAmount()));
            vo.setPrincipal(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPrincipal()));
            vo.setInterest(BigDecimalUtils.transformRmbStr(stagePlanInfo.getInterest()));
            vo.setWarrentyFee(BigDecimalUtils.transformRmbStr(stagePlanInfo.getGuaranteeFee()));
            vo.setLateFee("0"); // MYDC没有违约金，这一项记作0
            vo.setFee(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPen()));
            vo.setPrepaymentFee(String.valueOf(stagePlanInfo.getPreFee()));
            vo.setRepaidAt(stagePlanInfo.getRepaymentDate() != null
                    ? Date.from(stagePlanInfo.getRepaymentDate().atStartOfDay(ZoneId.systemDefault()).toInstant())
                    : null);
            vo.setRepaidPrincipal(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPaidPrincipal()));
            vo.setRepaidAmount(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPaidAmount()));
            vo.setRepaidInterest(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPaidInterest()));
            vo.setRepaidWarrentyFee(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPaidGuaranteeFee()));
            vo.setRepaidLateFee("0"); // MYDC没有违约金，这一项记作0
            vo.setRepaidFee(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPaidPen()));
            vo.setRepaidPrepaymentFee(BigDecimalUtils.transformRmbStr(stagePlanInfo.getPaidPreFee()));
            StagePlanStatus stagePlanStatus = INameConvertEnumUtils.convertToEnum(StagePlanStatus.class, stagePlanInfo.getPlanStatus());
            if (stagePlanStatus != null) {
                vo.setRepaymentStatus(stagePlanStatus.getDescribe());
            }
            Optional.ofNullable(stagePlanInfo.getOverdueDays()).ifPresent(value -> vo.setOverDueStatus(OverDueStatus.getOverdueStatusEnum(value).name()));
            loanStageVOs.add(vo);
        }
        return loanStageVOs;
    }
}
