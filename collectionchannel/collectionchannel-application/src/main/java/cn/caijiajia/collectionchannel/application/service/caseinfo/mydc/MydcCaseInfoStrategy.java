package cn.caijiajia.collectionchannel.application.service.caseinfo.mydc;

import cn.caijiajia.channelcore.feignclient.ChannelQuerGuaranteePlansFeignClient;
import cn.caijiajia.channelcore.req.GetGuaranteePlansRequest;
import cn.caijiajia.channelcore.resp.GetGuaranteePlansResponse;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.caseinfo.shuhe.ShuHeCaseInfoStrategy;
import cn.caijiajia.collectionchannel.application.util.MydcUtil;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.shuhe.OverDueStatus;
import cn.caijiajia.collectionchannel.infrastructure.po.*;
import cn.caijiajia.collectionchannel.infrastructure.util.BigDecimalUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 案件信息-蚂蚁贷超
 *
 */
@Service
public class MydcCaseInfoStrategy extends ShuHeCaseInfoStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ChannelQuerGuaranteePlansFeignClient channelQuerGuaranteePlansFeignClient;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.MYDC;
    }

    @HttpClientApiConfig(key = HttpClientApiKey.MYDC_GUARANTEE_PLANS)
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
        String channelUid = tenantPersonalDAO.selectChannelUidByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(channelUid)) {
            logger.info("channelUid is blank,uid:{}", uid);
            return caseInfoResp;
        }

        // 获取所有订单信息
        GetGuaranteePlansRequest getGuaranteePlansRequest = new GetGuaranteePlansRequest();
        getGuaranteePlansRequest.setUid(channelUid);
        getGuaranteePlansRequest.setChannel(MydcUtil.ZHX_CHANNEL);

        GetGuaranteePlansResponse getGuaranteePlansResponse = getGuaranteePlans(getGuaranteePlansRequest, uid);
        if (getGuaranteePlansResponse == null) {
            logger.info("getGuaranteePlansResponse is null,uid:{}", uid);
        } else {
            assembleOrderAmt(getGuaranteePlansResponse.getLoanPlans(), caseInfoResp);
            assembleOverdue(getGuaranteePlansResponse.getLoanPlans(), new HashSet<>(caseInfoReq.getLoanNoList()), caseInfoResp);
        }

        return caseInfoResp;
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

    /**
     * 组装在贷欠款金额
     *
     * @param loanPlanInfoList   loanPlanInfoList
     * @param caseInfoResp caseInfoResp
     */
    private void assembleOrderAmt(List<GetGuaranteePlansResponse.LoanPlanInfo> loanPlanInfoList, CaseInfoResp caseInfoResp) {
        Optional.ofNullable(loanPlanInfoList)
                .ifPresent(loanPlanInfoList1 -> {
                    // 本金
                    AtomicInteger principalUnpaidAmt = new AtomicInteger();
                    // all
                    AtomicInteger unpaidAmt = new AtomicInteger();

                    loanPlanInfoList1.stream().filter(loanPlanInfo -> MydcUtil.isActiveLoanPlan(loanPlanInfo.getOrderStatus()))
                            .forEach(loanPlanInfo -> {
                                Optional.ofNullable(loanPlanInfo.getStagePlanList()).ifPresent(stagePlanInfoList -> stagePlanInfoList
                                        .forEach(stagePlanInfo -> {
                                            unpaidAmt.addAndGet(stagePlanInfo.getUnpaidAmount());
                                            principalUnpaidAmt.addAndGet(stagePlanInfo.getUnpaidPrincipal());
                                        }));
                            });
                    // 在贷欠款总本金
                    caseInfoResp.setTotalUnpaidPrincipal(BigDecimalUtils.transformRmb(principalUnpaidAmt.get()));
                    // 在贷欠款总金额
                    caseInfoResp.setTotalUnpaidAmount(BigDecimalUtils.transformRmb(unpaidAmt.get()));
                });
    }

    /**
     * 组装逾期总金额, 逾期天数
     *
     * @param loanPlanInfoList   loanPlanInfoList
     * @param caseInfoResp caseInfoResp
     */
    private void assembleOverdue(List<GetGuaranteePlansResponse.LoanPlanInfo> loanPlanInfoList, Set<String> inLoanNoSet, CaseInfoResp caseInfoResp) {
        Optional.ofNullable(loanPlanInfoList)
                .ifPresent(loanPlanInfoList1 -> {
            // 逾期天数
            AtomicInteger overdueDays = new AtomicInteger();
            // 逾期总金额
            AtomicInteger arrears = new AtomicInteger();

            loanPlanInfoList1.stream().filter(loanPlanInfo -> inLoanNoSet.contains(loanPlanInfo.getOrderNo()))
                .forEach(loanPlanInfo -> {
                    overdueDays.updateAndGet(current -> current < loanPlanInfo.getOverDueDays() ? loanPlanInfo.getOverDueDays() : current);
                    Optional.ofNullable(loanPlanInfo.getStagePlanList()).ifPresent(stagePlanInfoList -> stagePlanInfoList
                            .stream().filter(stagePlanInfo -> MydcUtil.isExceedLoanPlan(loanPlanInfo.getOrderStatus()) && stagePlanInfo.getOverdueDays() > 0)
                            .forEach(stagePlanInfo -> arrears.addAndGet(stagePlanInfo.getUnpaidAmount())));
                });
            // 逾期总金额
            caseInfoResp.setTotalOverdueAmount(BigDecimalUtils.transformRmb(arrears.get()));
            // 逾期天数
            caseInfoResp.setOverdueDays(overdueDays.get());
            caseInfoResp.setOverdueStatus(OverDueStatus.getOverdueStatus(overdueDays.get()));
        });
    }
}