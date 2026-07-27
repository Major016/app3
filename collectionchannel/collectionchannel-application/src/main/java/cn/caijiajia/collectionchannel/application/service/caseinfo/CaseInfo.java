package cn.caijiajia.collectionchannel.application.service.caseinfo;

import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseLabelInfoReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseLabelInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;

/**
 * 案件信息
 *
 * @author shijianpeng
 */
public interface CaseInfo {

    /**
     * 获取案件信息
     *
     * @param caseInfoReq req
     * @return CaseInfoResp resp
     */
    CaseInfoResp getCaseInfo(CaseInfoReq caseInfoReq);

    /**
     * 获取案件信息
     *
     * @param caseInfoReq req
     * @return CaseInfoResp resp
     */
    PlcOutsourceCustomerInfoResp getCaseInfoForOutsource(CaseInfoReq caseInfoReq);

    /**
     * 获取案件标签信息
     *
     * @param req req
     * @return CaseLabelInfoResp resp
     */
    CaseLabelInfoResp getCaseLabel(CaseLabelInfoReq req);

}
