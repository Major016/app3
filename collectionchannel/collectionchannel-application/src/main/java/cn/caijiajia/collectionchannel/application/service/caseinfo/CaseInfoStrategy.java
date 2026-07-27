package cn.caijiajia.collectionchannel.application.service.caseinfo;

import cn.caijiajia.collectionchannel.application.service.AbstractChannelStrategy;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseLabelInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseLabelInfoResp;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushTobCustomerLabelDfDAO;

import javax.annotation.Resource;

/**
 * 案件信息
 *
 * @author shijianpeng
 */
public abstract class CaseInfoStrategy extends AbstractChannelStrategy implements CaseInfo {
    @Resource
    protected AdsAppCollectPushTobCustomerLabelDfDAO adsAppCollectPushTobCustomerLabelDfDAO;

    @Override
    public CaseLabelInfoResp getCaseLabel(CaseLabelInfoReq req) {
        String uid = req.getUid();
        String key = req.getKey();
        String tenantCode = req.getTenantCode();
        String value = adsAppCollectPushTobCustomerLabelDfDAO.selectValueByUidAndKey(uid, key, tenantCode);
        CaseLabelInfoResp resp = new CaseLabelInfoResp();
        resp.setValue(value);
        return resp;
    }

}
