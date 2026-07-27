package cn.caijiajia.collectionchannel.application.service.repay;

import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;

/**
 * 还款
 *
 * @author shijianpeng
 */
public interface Repay {

    /**
     * 还款交易查询
     *
     * @param repayPageReq req
     * @return RepayPageResp resp
     */
    RepayPageResp getRepayList(RepayPageReq repayPageReq);

    /**
     * 还款交易明细查询
     *
     * @param deductBillReq req
     * @return DeductBillResp resp
     */
    DeductBillResp getDeductBill(DeductBillReq deductBillReq);
}
