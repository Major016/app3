package cn.caijiajia.collection.delegator;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepaymentTrialReq;
import cn.caijiajia.accountingoperation.common.resp.BaseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "accountingoperation", path = "/accountingoperation")
public interface AccountingoperationFeignDelegator {

    @PostMapping("/manual_deduction/trial")
    BaseResponse repaymentTrial(@RequestBody RepaymentTrialReq repaymentTrialReq);


}
