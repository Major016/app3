package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.loan.LoanRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.vo.loan.LoanVO;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * LoanController
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/loan")
public class LoanController {
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    @ApiOperation(value = "订单-入催", notes = "订单-入催")
    @PostMapping("/in/list")
    public CommonResult<PageResponse<LoanVO>> getInLoanList(@Valid @RequestBody LoanRequest req,
                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.getInLoanList(req, userModel.getToken());
    }

    @ApiOperation(value = "订单-全部", notes = "订单-全部")
    @PostMapping("/all/list")
    public CommonResult<PageResponse<LoanVO>> getAllLoanList(@Valid @RequestBody LoanRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.getAllLoanList(req, userModel.getToken());
    }

}
