package cn.caijiajia.collectionmeasure.controller.fees;

import cn.caijiajia.collectionmeasure.application.service.fees.StatementAccountService;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author wangdayong
 */
@RestController
@Api(value = "对账单管理")
@RequestMapping("/fee/statementAccount")
@Slf4j
public class StatementAccountController {

    @Resource
    private StatementAccountService statementAccountService;

    /**
     * addOrUpdate
     * @param req StatementAccountAddReq
     * @return CommonResult
     */
    @PostMapping("/addOrUpdate")
    @ApiOperation(value = "手动新增账单")
    public CommonResult addOrUpdate(@RequestBody@Validated StatementAccountAddReq req){
        statementAccountService.addOrUpdate(req);
        return CommonResult.ok("对账单正在生成中，请关注列表数据");
    }

    /**
     * 分页查询
     * @param req StatementAccountPageReq
     * @return CommonResult
     */
    @PostMapping("/page")
    @ApiOperation(value = "分页查询对账单信息")
    public CommonResult page(@RequestBody@Validated StatementAccountPageReq req){
        PageResponse<StatementAccountPageResp> res = statementAccountService.page(req);
        return CommonResult.ok(res);
    }

    /**
     * 对账单反显
     * @param statementAccountCode statementAccountCode
     * @return CommonResult
     */
    @GetMapping("/{statementAccountCode}")
    @ApiOperation(value = "对账单反显接口")
    public CommonResult getStatementAccount(@PathVariable String statementAccountCode){
        StatementAccountInfoResp res =statementAccountService.getStatementAccount(statementAccountCode);
        return CommonResult.ok(res);
    }

    /**
     * 对账单计提
     * @param req AccrualReq
     * @return CommonResult
     */
    @PostMapping("/accrual")
    @ApiOperation(value = "对账单计提")
    public CommonResult accrual(@RequestBody@Validated AccrualReq req){
        statementAccountService.accrual(req);
        return CommonResult.ok();
    }

    /**
     * 对账单对账详情
     * @param statementAccountCode statementAccountCode
     * @return CommonResult
     */
    @GetMapping("/reconciliation/detail/{statementAccountCode}")
    @ApiOperation(value = "对账单对账详情")
    public CommonResult<ReconciliationDetailResp> reconciliationDetail(@PathVariable String statementAccountCode){
        ReconciliationDetailResp res=statementAccountService.reconciliationDetail(statementAccountCode);
        return CommonResult.ok(res);
    }

    /**
     * 对账单对账详情
     * @param req AccrualsReq
     * @return CommonResult
     */
    @PostMapping("/accruals")
    @ApiOperation(value = "对账单多条计提")
    public CommonResult accruals(@RequestBody@Validated AccrualsReq req){
        statementAccountService.accruals(req);
        return CommonResult.ok();
    }

    /**
     * 作废
     * @param req FeeStatementAccountInfoCancelReq
     * @return CommonResult
     */
    @PostMapping("/cancel")
    @ApiOperation(value = "对账单作废")
    public CommonResult cancel(@RequestBody@Validated FeeStatementAccountInfoCancelReq req){
        statementAccountService.cancel(req.getStatementAccountCode());
        return CommonResult.ok();
    }

    /**
     * 差异率高光阈值
     * @return CommonResult
     */
    @GetMapping("/highLight")
    @ApiOperation(value = "差异率高光阈值")
    public CommonResult highLight(){
        return CommonResult.ok(statementAccountService.highLight());
    }

    /**
     * 多条对账
     * @param req ReconciliationsReq
     * @return CommonResult
     */
    @PostMapping("/reconciliations")
    @ApiOperation(value = "多条对账单对账")
    public CommonResult reconciliations(@RequestBody@Validated ReconciliationsReq req){
        statementAccountService.reconciliations(req);
        return CommonResult.ok();
    }

    /**
     * 手动触发跑批任务
     * @param req RunJobReq
     * @return CommonResult
     */
    @PostMapping("/runJob")
    @ApiOperation(value = "手动触发跑批任务")
    public CommonResult runJob(@RequestBody@Validated RunJobReq req){
        statementAccountService.runJob(req);
        return CommonResult.ok();
    }

    /**
     * 分页查询对账单信息并且额外再查询结算单下的对账单
     * @param req StatementAccountPageReq
     * @return CommonResult
     */
    @PostMapping("/page/settleAccountCode")
    @ApiOperation(value = "分页查询对账单信息并且额外再查询结算单下的对账单")
    public CommonResult<PageResponse<StatementAccountPageResp>> pageAddSettleAccountCode(@RequestBody@Validated StatementAccountPageReq req){
        PageResponse<StatementAccountPageResp> res = statementAccountService.pageAddSettleAccountCode(req);
        return CommonResult.ok(res);
    }
}
