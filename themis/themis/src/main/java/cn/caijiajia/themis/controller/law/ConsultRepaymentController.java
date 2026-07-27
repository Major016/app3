package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.law.ConsultRepaymentService;
import cn.caijiajia.themis.dto.req.law.ConsultLoanInfoQueryReq;
import cn.caijiajia.themis.dto.req.law.ConsultRepaymentAddReq;
import cn.caijiajia.themis.dto.req.law.ConsultRepaymentDetailUpdateReq;
import cn.caijiajia.themis.dto.req.law.ConsultRepaymentPageReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentAutoCalculateResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentPageResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;


/**
 * The type Consult repayment controller.
 *
 * @author andone1024
 */
@Slf4j
@RestController
@RequestMapping("/consult")
@Api(value = "案件协商相关接口")
public class ConsultRepaymentController {

    @Resource
    private ConsultRepaymentService consultRepaymentService;

    /**
     * Add common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 859)
    @PostMapping("/add")
    @ApiOperation(value = "协商还款", notes = "新增")
    public CommonResp<?> add(@Valid @RequestBody ConsultRepaymentAddReq req) {
        consultRepaymentService.add(req);
        return CommonResp.ok();
    }

    /**
     * Edit common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 870)
    @PostMapping("/edit")
    @ApiOperation(value = "协商还款", notes = "编辑")
    public CommonResp<?> edit(@Valid @RequestBody ConsultRepaymentDetailUpdateReq req) {
        consultRepaymentService.edit(req);
        return CommonResp.ok();
    }

    /**
     * List common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 868)
    @PostMapping("/list")
    @ApiOperation(value = "协商还款", notes = "列表查询")
    public CommonResp<PageResp<ConsultRepaymentPageResp>> list(@Valid @RequestBody ConsultRepaymentPageReq req) {
        PageResp<ConsultRepaymentPageResp> pageResp = consultRepaymentService.list(req);
        return CommonResp.ok(pageResp);
    }


    /**
     * Detail common resp.
     *
     * @param id the id
     * @return the common resp
     */
    @ResourceAuth(resourceId = 869)
    @GetMapping("/detail/{id}")
    @ApiOperation(value = "协商还款", notes = "详情")
    public CommonResp<ConsultRepaymentResp> detail(@PathVariable("id") Long id) {
        return CommonResp.ok(consultRepaymentService.detail(id));
    }

    /**
     * Gets loan info.
     *
     * @param req the req
     * @return the loan info
     */
    @PostMapping("/autoCalculate")
    @ApiOperation(value = "协商还款自动计算信息查询接口", notes = "协商还款自动计算信息查询接口")
    public CommonResp<ConsultRepaymentAutoCalculateResp> getLoanInfo(@Valid @RequestBody ConsultLoanInfoQueryReq req) {
        return CommonResp.ok(consultRepaymentService.getLoanInfo(req));
    }

    /**
     * 协商还款-导出
     *
     * @param response the response
     * @param req      the req
     */
    @ResourceAuth(resourceId = 1107)
    @PostMapping("/export")
    @ApiOperation(value = "协商还款-导出", notes = "协商还款-导出")
    public void exportCsvAll(HttpServletResponse response, @RequestBody ConsultRepaymentPageReq req) {
        consultRepaymentService.exportCsvAll(response, req);
    }

}
