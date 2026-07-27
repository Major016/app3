package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.resp.notary.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.notary.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import java.util.List;
import cn.fintecher.fplms.common.annotation.CurrentOperator;

import static cn.fintecher.fplms.common.constant.ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG;

/**
 *公证-申请
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/notary/apply")
@Api(value = "公证-申请")
public class NotaryApplyController {
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    @ApiOperation(value = "查询可以发起诉讼的订单", notes = "查询可以发起诉讼的订单")
    @GetMapping(value = "/queryOrderInfoByCaseNumber")
    public List<NotaryOrderInfoResponse> queryNotaryByCaseNumber(@RequestParam(value = "caseNumber", required = true) String caseNumber,@ApiIgnore @CurrentOperator UserModel userModel){
        log.info("userModel:{}",userModel);
        List<NotaryOrderInfoResponse> list = aresPlusFeignClient.queryNotaryByCaseNumber(caseNumber);
        return list;

    }


    @ApiOperation(value = "根据订单查询协议", notes = "根据订单查询协议")
    @GetMapping(value = "/queryContractByOrderNo")
    public List<NotaryContractResponse> queryContractByOrderNo(@RequestParam(value = "orderNo", required = true) String orderNo, @RequestParam(value = "uid", required = true) String uid,@RequestParam(value = "businessMode",required = true) String businessMode){
        List<NotaryContractResponse> list = aresPlusFeignClient.queryContractByOrderNo(orderNo,uid,businessMode);
        return list;

    }

    @ApiOperation(value = "根据协议号对账", notes = "根据协议号对账")
    @PostMapping(value = "/reconContract")
    public ReconContractResponse reconContract(@RequestBody ReconContractRequest reconContractRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        reconContractRequest.setOperator(userModel.getUserId().toString());
        return aresPlusFeignClient.reconContract(reconContractRequest);
    }

    @ApiOperation(value = "生成还款计划", notes = "生成还款计划")
    @PostMapping(value = "/createRepayPlant")
    public List<RepayPlantResponse> createRepayPlant(@RequestBody RepayPlantRequest repayPlantRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        repayPlantRequest.setTenantCode(userModel.getSelectTenantCode());
        return aresPlusFeignClient.createRepayPlant(repayPlantRequest);
    }

    @ApiOperation(value = "诉讼申请", notes = "诉讼申请")
    @PostMapping(value = "/apply")
    public CommonResult apply(@RequestBody NotaryApplyRequest notaryApplyRequest ,@ApiIgnore @CurrentOperator UserModel userModel){
        notaryApplyRequest.setOperId(userModel.getUserId());
        CommonResult commonResult = aresPlusFeignClient.apply(notaryApplyRequest);
        if(!commonResult.isSuccess()){
            throw new CjjClientException(commonResult.getCode(),commonResult.getMsg());

        }
        return commonResult;
    }
}
