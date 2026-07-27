package cn.fintecher.fplms.service.feign;

import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.fintecher.fplms.common.model.request.FundCoreStageOrderReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "fundcore", path = "/fundcore")
public interface FundCoreFeignClient {

    @PostMapping("/getStageOrder")
    BankStageOrderBo getStageOrder(@RequestBody FundCoreStageOrderReq fundCoreStageOrderReq);
}
