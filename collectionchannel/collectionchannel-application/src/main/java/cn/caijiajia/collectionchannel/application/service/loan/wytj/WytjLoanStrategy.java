package cn.caijiajia.collectionchannel.application.service.loan.wytj;

import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.service.loan.shuhe.ShuHeLoanStrategy;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoByConditionReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanPageReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanStageReq;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 订单-万音调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WytjLoanStrategy extends ShuHeLoanStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.WYTJ;
    }

    @Override
    public LoanResp getLoanList(LoanReq loanReq) {
        // 渠道客户唯一标识
        String channelCustNo = loanReq.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", loanReq);
            return null;
        }
        // 替换Uid
        loanReq.setUid(channelCustNo);
        return super.getLoanList(loanReq);
    }

    @HttpClientApiConfig(key = HttpClientApiKey.GET_LOAN_LIST_PAGE)
    @Override
    public LoanPageResp getLoanListPage(LoanPageReq req) {
        // 渠道客户唯一标识
        String channelCustNo = req.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", req);
            return null;
        }
        // 替换Uid
        req.setUid(channelCustNo);
        return super.getLoanListPage(req);
    }

    @Override
    public LoanStageResp getLoanStage(LoanStageReq req) {
        // 渠道客户唯一标识
        String channelCustNo = req.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", req);
            return null;
        }
        // 替换Uid
        req.setUid(channelCustNo);
        return super.getLoanStage(req);
    }

    @Override
    public TnqBillRespFeignV2 getBillInfoByCondition(BillInfoByConditionReq req) {
        // 渠道客户唯一标识
        String channelCustNo = req.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", req);
            return null;
        }
        // 替换Uid
        req.setUid(channelCustNo);
        return super.getBillInfoByCondition(req);
    }

}
