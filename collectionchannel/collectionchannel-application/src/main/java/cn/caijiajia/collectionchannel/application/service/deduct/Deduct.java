package cn.caijiajia.collectionchannel.application.service.deduct;

import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.deduct.*;

/**
 * 扣款
 *
 * @author shijianpeng
 */
public interface Deduct {

    /**
     * 人工单个用户扣款-前置数据查询
     *
     * @param req req
     * @return DeductSingleManualFrontDataResp resp
     */
    DeductSingleManualFrontDataResp getDeductManualSingleFrontData(DeductSingleManualFrontDataReq req);

    /**
     * 人工单个用户扣款-扣款试算
     *
     * @param req req
     * @return DeductSingleManualTrialResp resp
     */
    DeductSingleManualTrialResp deductTrialBySingleManual(DeductSingleManualTrialReq req);

    /**
     * 人工单个用户扣款-扣款提交
     *
     * @param req req
     * @return DeductSingleManualResp resp
     */
    DeductSingleManualResp deductBySingleManual(DeductSingleManualReq req);

    /**
     * 扣款查询列表
     *
     * @param req req
     * @return DeductRecordListResp resp
     */
    DeductRecordListResp getDeductRecordList(DeductRecordListReq req);

    /**
     * 扣款结果查询
     *
     * @param req req
     * @return DeductRecordListResp resp
     */
    DeductResultResp getDeductResult(DeductResultReq req);

}
