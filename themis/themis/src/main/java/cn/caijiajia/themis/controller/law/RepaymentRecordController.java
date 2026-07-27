package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.law.RepaymentRecordService;
import cn.caijiajia.themis.dto.req.law.RepaymentRecordCheckReq;
import cn.caijiajia.themis.dto.req.law.RepaymentRecordEditReq;
import cn.caijiajia.themis.dto.req.law.RepaymentRecordPageReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.RepaymentRecordPageResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;


/**
 * The type Repayment record controller.
 *
 * @author andone1024
 */
@Slf4j
@RestController
@RequestMapping("/repayment")
@Api(value = "还款流水相关接口")
public class RepaymentRecordController {

    @Resource
    private RepaymentRecordService repaymentRecordService;

    /**
     * List common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 863)
    @PostMapping("/list")
    @ApiOperation(value = "还款流水列表", notes = "列表查询")
    public CommonResp<PageResp<RepaymentRecordPageResp>> list(@Valid @RequestBody RepaymentRecordPageReq req) {
        PageResp<RepaymentRecordPageResp> pageResp = repaymentRecordService.list(req);
        return CommonResp.ok(pageResp);
    }

    /**
     * Check common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 865)
    @PostMapping("/check")
    @ApiOperation(value = "还款流水核对", notes = "核对")
    public CommonResp check(@Valid @RequestBody RepaymentRecordCheckReq req) {
        repaymentRecordService.check(req);
        return CommonResp.ok();
    }

    /**
     * Edit common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 866)
    @PostMapping("/edit")
    @ApiOperation(value = "还款流水修改", notes = "修改")
    public CommonResp edit(@Valid @RequestBody RepaymentRecordEditReq req) {
        repaymentRecordService.edit(req);
        return CommonResp.ok();
    }

    /**
     * Delete common resp.
     *
     * @param repayNo the repay no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 867)
    @PostMapping("/delete/{repayNo}")
    @ApiOperation(value = "还款流水删除", notes = "删除")
    public CommonResp delete(@PathVariable("repayNo") String repayNo) {
        repaymentRecordService.deleteByRepayNo(repayNo);
        return CommonResp.ok();
    }

    /**
     * 还款流水-导出
     *
     * @param response response
     * @param req      req
     */
    @ResourceAuth(resourceId = 1108)
    @PostMapping("/export")
    @ApiOperation(value = "还款流水-导出", notes = "还款流水-导出")
    public void exportCsvAll(HttpServletResponse response, @RequestBody RepaymentRecordPageReq req) {
        repaymentRecordService.exportCsv(response, req);
    }

}
