package cn.caijiajia.aresplus.application.feignclient;
import cn.caijiajia.aresplus.dto.req.loancore.LoanBillRequest;
import cn.caijiajia.aresplus.dto.resp.loancore.LoanBillResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 还款核心
 */
@FeignClient(name = "loancore")
public interface LoanCoreFeignClient {
    /**
     * 根据请求查询贷款信息。
     *
     * @param request 包含查询贷款信息所需全部参数的请求体，类型为LoanBillRequest。
     * @return 返回一个LoanBillResponse对象，其中包含查询到的贷款信息。
     */
    @PostMapping("/loancore/tnqBill")
    LoanBillResponse queryLoanInfo(@RequestBody LoanBillRequest request);
}
