package cn.caijiajia.collectionchannel.application.service.deduct.zhongxin;

import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.util.ExceptionUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.guaranteefront.common.dto.card.Card;
import cn.caijiajia.guaranteefront.common.dto.repay.RepayResult;
import cn.caijiajia.guaranteefront.common.dto.repay.TrialInfo;
import cn.caijiajia.guaranteefront.common.req.QueryLoanInfoReq;
import cn.caijiajia.guaranteefront.common.req.RepayTrialReq;
import cn.caijiajia.guaranteefront.common.req.WithholdReq;
import cn.caijiajia.guaranteefront.common.resp.GuaranteeFrontCommonResp;
import cn.caijiajia.guaranteefront.common.resp.QueryLoanInfoResp;
import cn.caijiajia.guaranteefront.feignclient.GuaranteefrontViewFeign;
import cn.caijiajia.guaranteefront.feignclient.wytbfront.WytbFrontCardFeign;
import cn.caijiajia.guaranteefront.feignclient.wytbfront.WytbFrontRepayFeign;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * ZhongxinApiProxy
 *
 * @author shijianpeng
 */
@Service
public class ZhongxinApiProxy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private GuaranteefrontViewFeign guaranteefrontViewFeign;
    @Resource
    private WytbFrontRepayFeign wytbFrontRepayFeign;
    @Resource
    private WytbFrontCardFeign wytbFrontCardFeign;

    /**
     * repayTrialReq
     *
     * @param repayTrialReq repayTrialReq
     * @return GuaranteeFrontCommonResp<TrialInfo>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.REPAY_TRIAL)
    public GuaranteeFrontCommonResp<TrialInfo> repayTrial(RepayTrialReq repayTrialReq) {
        GuaranteeFrontCommonResp<TrialInfo> resp = null;
        try {
            resp = wytbFrontRepayFeign.repayTrial(repayTrialReq);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        } catch (Exception e) {
            logger.error("error", e);
        }
        return resp;
    }

    /**
     * queryLoanInfo
     *
     * @param queryLoanInfoReq queryLoanInfoReq
     * @return QueryLoanInfoResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.QUERY_LOAN_INFO)
    public QueryLoanInfoResp queryLoanInfo(QueryLoanInfoReq queryLoanInfoReq) {
        QueryLoanInfoResp resp = null;
        try {
            resp = guaranteefrontViewFeign.queryLoanInfo(queryLoanInfoReq);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        } catch (Exception e) {
            logger.error("error", e);
        }
        return resp;
    }

    /**
     * queryCardList
     *
     * @param bizSerial     bizSerial
     * @param partnerOrg    partnerOrg
     * @param channelCustNo channelCustNo
     * @return GuaranteeFrontCommonResp<List < Card>>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.QUERY_CARD_LIST)
    public GuaranteeFrontCommonResp<List<Card>> queryCardList(String bizSerial, String partnerOrg, String channelCustNo) {
        GuaranteeFrontCommonResp<List<Card>> resp = null;
        try {
            resp = wytbFrontCardFeign.queryCardList(bizSerial, new Date(), partnerOrg, channelCustNo);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        } catch (Exception e) {
            logger.error("error", e);
        }
        return resp;
    }

    /**
     * repayWithhold
     *
     * @param withholdReq withholdReq
     * @return GuaranteeFrontCommonResp<RepayResult>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.REPAY_WITHHOLD)
    public GuaranteeFrontCommonResp<RepayResult> repayWithhold(WithholdReq withholdReq) {
        GuaranteeFrontCommonResp<RepayResult> resp = null;
        try {
            resp = wytbFrontRepayFeign.repayWithhold(withholdReq);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        } catch (Exception e) {
            logger.error("error", e);
        }
        return resp;
    }

    /**
     * repayStatusQry
     *
     * @param bizSerial  bizSerial
     * @param partnerOrg partnerOrg
     * @param deductNo   deductNo
     * @param loanNo     loanNo
     * @return GuaranteeFrontCommonResp<RepayResult>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.STATUS_QRY)
    public GuaranteeFrontCommonResp<RepayResult> statusQry(String bizSerial, String partnerOrg, String deductNo, String loanNo) {
        GuaranteeFrontCommonResp<RepayResult> resp = null;
        try {
            resp = wytbFrontRepayFeign.repayStatusQry(bizSerial, new Date(), partnerOrg, deductNo, loanNo);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        } catch (Exception e) {
            logger.error("error", e);
        }
        return resp;
    }

}
