package cn.caijiajia.aresplus.application.service.workbench;

import cn.caijiajia.aresplus.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiKey;
import cn.caijiajia.riskdealcenter.common.req.AdjustLimitQueryReq;
import cn.caijiajia.riskdealcenter.common.resp.AdjustLimitRecordResp;
import cn.caijiajia.riskdealcenter.common.resp.RiskDealPage;
import cn.caijiajia.riskdealcenter.feignclient.RiskDealFeignClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * riskDealFeignClientProxy
 *
 * @author shijianpeng
 */
@Service
public class RiskDealFeignClientProxy {
    @Resource
    private RiskDealFeignClient riskDealFeignClient;

    /**
     * 风险调额信息数据获取
     *
     * @param req req
     * @return RiskDealPage<AdjustLimitRecordResp>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.QUERY_ADJUST_LIMIT_RECORDS)
    public RiskDealPage<AdjustLimitRecordResp> queryAdjustLimitRecords(AdjustLimitQueryReq req) {
        return riskDealFeignClient.queryAdjustLimitRecords(req);
    }

}
