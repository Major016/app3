package cn.caijiajia.aresplus.controller.notary;

import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.aresplus.dto.req.notary.NotaryExecuteApiReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryOverdueAmountResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    private NotaryService notaryService;

    @ApiOperation(value = "获取本金余额", notes = "获取本金余额")
    @GetMapping(value = "/queryOverdueAmount")
    public NotaryOverdueAmountResponse queryOverdueAmount(@RequestParam(value = "businessNo", required = true) String businessNo,@RequestParam(value = "isExecute", required = false) String isExecute){


        return notaryService.queryOverdueAmount(businessNo,isExecute);
    }


    @ApiOperation(value = "诉讼执行", notes = "诉讼执行")
    @PostMapping(value = "/execute")
    public CommonResult execute(@RequestBody NotaryExecuteApiReq notaryExecuteApiReq){

        return notaryService.execute(notaryExecuteApiReq);
    }





}
