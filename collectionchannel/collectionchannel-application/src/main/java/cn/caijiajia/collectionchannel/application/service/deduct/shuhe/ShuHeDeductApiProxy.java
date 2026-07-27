package cn.caijiajia.collectionchannel.application.service.deduct.shuhe;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresHisQueryReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresSubmitResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresTrailResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionHisQueryResp;
import cn.caijiajia.accountingoperation.feignclient.ManualDeductFeignClient;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiKey;
import cn.caijiajia.collectionchannel.application.util.ExceptionUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ShuHeDeductApiProxy
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ShuHeDeductApiProxy {
    @Resource
    private ManualDeductFeignClient manualDeductFeignClient;

    /**
     * manualDeductAresTrail
     *
     * @param manualDeductionAresTrailReq req
     * @return ManualDeductionAresTrailResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.MANUAL_DEDUCT_ARES_TRAIL)
    public ManualDeductionAresTrailResp manualDeductAresTrail(ManualDeductionAresTrailReq manualDeductionAresTrailReq) {
        ManualDeductionAresTrailResp resp;
        try {
            resp = manualDeductFeignClient.manualDeductAresTrail(manualDeductionAresTrailReq);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        }
        return resp;
    }

    /**
     * manualDeductAresSubmit
     *
     * @param manualDeductionAresSubmitReq req
     * @return ManualDeductionAresSubmitResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.MANUAL_DEDUCT_ARES_SUBMIT)
    public ManualDeductionAresSubmitResp manualDeductAresSubmit(ManualDeductionAresSubmitReq manualDeductionAresSubmitReq) {
        return manualDeductFeignClient.manualDeductAresSubmit(manualDeductionAresSubmitReq);
    }

    /**
     * manualDeductAresHistory
     *
     * @param manualDeductionAresHisQueryReq req
     * @return ManualDeductionHisQueryResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.MANUAL_DEDUCT_ARES_HISTORY)
    public ManualDeductionHisQueryResp manualDeductAresHistory(ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq) {
        ManualDeductionHisQueryResp resp;
        try {
            resp = manualDeductFeignClient.manualDeductAresHistory(manualDeductionAresHisQueryReq);
        } catch (CjjException | HttpClientException e) {
            ExceptionUtil.dealTimeOutException(e);
            throw e;
        }
        return resp;
    }
}
