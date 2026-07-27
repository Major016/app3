package cn.fintecher.fplms.service.feign;

import cn.fintecher.fplms.common.model.request.LoanBillRequest;
import cn.fintecher.fplms.common.model.response.LoanBillResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 还款核心
 */
@FeignClient(name = "loancore", url = "${shuhe.loancore}")
public interface LoanCoreFeignClient {

    @PostMapping("/loancore/tnqBill")
    LoanBillResponse queryLoanInfo(@RequestBody LoanBillRequest request);
}
