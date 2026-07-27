package cn.caijiajia.aresplus.application.service.loan;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * fundcore走网关
 */
@Slf4j
@Service
public class FundCoreService {
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;


    /**
     * 根据传入的基金核心阶段订单请求参数，获取阶段订单信息。
     *
     * @param getStageOrderReq 包含基金阶段订单请求信息的对象。
     * @return 返回一个银行阶段订单业务对象，包含了基金阶段订单的详细信息。
     */
    public BankStageOrderBo getStageOrder(GetStageOrderReq getStageOrderReq){
        return bankGatewayProxyService.getStageOrder(getStageOrderReq);

    }


}
