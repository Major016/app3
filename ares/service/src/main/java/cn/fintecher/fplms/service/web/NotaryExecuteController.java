package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.notary.NotaryExecuteApiReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryOverdueAmountResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 *公证-申请
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/notary/execute")
@Api(value = "公证-执行")
public class NotaryExecuteController {

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    @ApiOperation(value = "获取本金余额", notes = "获取本金余额")
    @GetMapping(value = "/queryOverdueAmount")
    public NotaryOverdueAmountResponse queryOverdueAmount(@RequestParam(value = "businessNo", required = true) String businessNo,@RequestParam(value = "isExecute",required = false) String isExecute){
        return aresPlusFeignClient.queryOverdueAmount(businessNo,isExecute);
    }

    @ApiOperation(value = "诉讼执行", notes = "诉讼执行")
    @PostMapping(value = "/execute")
    public CommonResult execute(@RequestBody NotaryExecuteApiReq notaryExecuteApiReq,@ApiIgnore @CurrentOperator UserModel userModel){
        notaryExecuteApiReq.setOperId(userModel.getUserId());
        CommonResult commonResult = aresPlusFeignClient.execute(notaryExecuteApiReq);
        if(!commonResult.isSuccess()){
            throw new CjjClientException(commonResult.getCode(),commonResult.getMsg());
        }
        return commonResult;
    }



}
