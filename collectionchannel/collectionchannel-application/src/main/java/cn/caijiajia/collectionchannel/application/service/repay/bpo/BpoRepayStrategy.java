package cn.caijiajia.collectionchannel.application.service.repay.bpo;

import cn.caijiajia.collectionchannel.application.service.repay.RepayStrategy;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import org.springframework.stereotype.Service;


/**
 * 还款-Bpo模式
 *
 * @author duanchengmin
 */
@Service
public class BpoRepayStrategy extends RepayStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.BPO;
    }

    @Override
    public RepayPageResp getRepayList(RepayPageReq repayPageReq) {
        //你我贷没有还款信息
        RepayPageResp repayPageResp = new RepayPageResp();
        repayPageResp.initEmptyPage();
        return repayPageResp;
    }

    @Override
    public DeductBillResp getDeductBill(DeductBillReq deductBillReq) {
        DeductBillResp deductBillResp = new DeductBillResp();
        deductBillResp.initEmptyPage();
        return deductBillResp;
    }
}
