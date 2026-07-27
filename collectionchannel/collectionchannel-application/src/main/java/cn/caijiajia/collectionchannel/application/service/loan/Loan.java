package cn.caijiajia.collectionchannel.application.service.loan;

import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;

/**
 * 订单
 *
 * @author shijianpeng
 */
public interface Loan {

    /**
     * 获取订单List
     *
     * @param loanReq req
     * @return LoanResp resp
     */
    LoanResp getLoanList(LoanReq loanReq);

    /**
     * 获取订单List
     *
     * @param req req
     * @return LoanPageResp loan list page
     */
    LoanPageResp getLoanListPage(LoanPageReq req);

    /**
     * 获取订单明细List
     *
     * @param req req
     * @return LoanResp resp
     */
    LoanResp getLoanDetailList(LoanDetailReq req);

    /**
     * 获取订单分期
     *
     * @param loanStageReq req
     * @return LoanStageResp resp
     */
    LoanStageResp getLoanStage(LoanStageReq loanStageReq);

    /**
     * 获取订单详情
     *
     * @param billInfoReq the bill info req
     * @return bill info
     */
    TnqBillRespFeignV2 getBillInfo(BillInfoReq billInfoReq);

    /**
     * 获取订单详情
     *
     * @param billInfoByConditionReq the bill info by condition req
     * @return bill info by condition
     */
    TnqBillRespFeignV2 getBillInfoByCondition(BillInfoByConditionReq billInfoByConditionReq);
}
