package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.service.fees.FeeFinalStatementInfoService;
import cn.caijiajia.collectionmeasure.dto.req.FinalStatementInfoAddReq;
import cn.caijiajia.collectionmeasure.dto.req.FinalStatementInfoReq;
import cn.caijiajia.collectionmeasure.dto.req.FinalStatementPageReq;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@Api(value = "结算单管理")
@RequestMapping("/fee/finalStatement")
public class FeeFinalStatementInfoController {

    @Resource
    private FeeFinalStatementInfoService statementInfoService;

    @PostMapping("/add")
    @ApiOperation(value = "新增结算单")
    public CommonResult add(@RequestBody@Valid FinalStatementInfoAddReq req){
        statementInfoService.add(req);
        return CommonResult.ok();
    }

    @PostMapping("/page")
    @ApiOperation(value = "结算单列表")
    public CommonResult page(@RequestBody@Valid FinalStatementPageReq req){
        PageResponse<FinalStatementPageResp> res= statementInfoService.page(req);
        return CommonResult.ok(res);
    }

    @GetMapping("/{settleAccountCode}")
    public CommonResult statementInfo(@PathVariable String settleAccountCode){
        StatementInfoResp res=statementInfoService.statementInfo(settleAccountCode);
        return CommonResult.ok(res);
    }

    /**
     * 多条结算
     * @param req FinalStatementInfoReq
     * @return CommonResult
     */
    @PostMapping("/settleAccounts")
    @ApiOperation(value = "多条结算")
    public CommonResult settleAccounts(@RequestBody@Valid FinalStatementInfoReq req){
        statementInfoService.statementInfos(req);
        return CommonResult.ok();
    }
}
