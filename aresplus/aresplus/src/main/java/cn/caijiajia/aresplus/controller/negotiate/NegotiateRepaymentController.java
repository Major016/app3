package cn.caijiajia.aresplus.controller.negotiate;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentContractService;
import cn.caijiajia.aresplus.application.service.negotiate.NegotiateRepaymentService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.negotiate.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.negotiate.*;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 协商还款
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/negotiate")
public class NegotiateRepaymentController {
    @Resource
    private NegotiateRepaymentService negotiateRepaymentService;
    @Resource
    private NegotiateRepaymentContractService negotiateRepaymentContractService;

    @ApiOperation("协商还款-申请展示")
    @PostMapping("/repayment/apply/view")
    public NegotiateRepaymentApplyViewResp viewNegotiateRepaymentApply(@Valid @RequestBody NegotiateRepaymentApplyViewReq req,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.viewNegotiateRepaymentApply(req, userModel);
    }

    @ApiOperation("协商还款-试算订单")
    @PostMapping("/repayment/trial/order")
    public NegotiateRepaymentTrailOrderResp trialNegotiateRepaymentOrder(@Valid @RequestBody NegotiateRepaymentTrailOrderReq req,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.trialNegotiateRepaymentOrder(req, userModel);
    }

    @ApiOperation("协商还款-试算分期")
    @PostMapping("/repayment/trial/plan")
    public NegotiateRepaymentTrailOrderPlanResp trialNegotiateRepaymentPlan(@Valid @RequestBody NegotiateRepaymentTrailOrderPlanReq req,
                                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.trialNegotiateRepaymentPlan(req, userModel);
    }

    @ApiOperation("协商还款-申请文件上传")
    @PostMapping("/repayment/upload")
    public NegotiateRepaymentUploadResp uploadNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentUploadReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.uploadNegotiateRepayment(req, userModel);
    }

    @ApiOperation("协商还款-申请提交")
    @PostMapping("/repayment/submit")
    public CommonResult<?> submitNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentSubmitReq req,
                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.trySubmitNegotiateRepayment(req, userModel);
    }

    @ApiOperation("协商还款-批量取消并且发送短信")
    @PostMapping("/repayment/batch/cancel/send")
    public void batchCancelAndSendSms(@Valid @RequestBody NegotiateRepaymentCancelReq req) {
        negotiateRepaymentService.tryBatchCancelAndSendSmsAsync(req);
    }

    @ApiOperation("协商还款-批量取消")
    @PostMapping("/repayment/batch/cancel")
    public void cancelNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentCancelReq req) {
        negotiateRepaymentService.tryNegotiateRepaymentCancelAsync(req);
    }

    @ApiOperation("协商还款-申请补发短信")
    @PostMapping("/repayment/sms/send")
    public CommonResult<?> sendNegotiateRepaymentSms(@Valid @RequestBody NegotiateRepaymentSmsSendReq req,
                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.sendContractSignSms(req, userModel);
    }

    @ApiOperation("协商还款-申请重试赋强公证")
    @PostMapping("/repayment/notary/retry")
    public CommonResult<?> retryNegotiateRepaymentNotary(@Valid @RequestBody NegotiateRepaymentNotaryRetryReq req,
                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.retryNegotiateRepaymentNotary(req, userModel);
    }

    @ApiOperation("协商还款-申请查询")
    @PostMapping("/repayment/list")
    public PageResponse<NegotiateRepaymentListResp> getNegotiateRepaymentList(@Valid @RequestBody NegotiateRepaymentListReq req,
                                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.getNegotiateRepaymentList(req, userModel);
    }

    @ApiOperation("协商还款-申请详情")
    @PostMapping("/repayment/detail")
    public NegotiateRepaymentDetailResp getNegotiateRepaymentDetail(@Valid @RequestBody NegotiateRepaymentDetailReq req,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentService.getNegotiateRepaymentDetail(req, userModel);
    }

    @ApiOperation("协商还款-获取签署信息")
    @PostMapping("/repayment/sign/info")
    public NegotiateRepaymentSignInfoResp getNegotiateRepaymentSignInfo(@Valid @RequestBody NegotiateRepaymentSignInfoReq req) {
        return negotiateRepaymentService.getNegotiateRepaymentSignInfo(req);
    }

    @ApiOperation("协商还款-获取协议目录")
    @PostMapping("/repayment/contract/list")
    public NegotiateRepaymentContractListResp getNegotiateRepaymentContractList(@Valid @RequestBody NegotiateRepaymentContractListReq req) {
        return negotiateRepaymentContractService.getNegotiateRepaymentContractList(req);
    }

    @ApiOperation("协商还款-获取协议信息")
    @PostMapping("/repayment/contract/info")
    public NegotiateRepaymentContractInfoResp getNegotiateRepaymentContractInfo(@Valid @RequestBody NegotiateRepaymentContractInfoReq req) {
        return negotiateRepaymentContractService.getNegotiateRepaymentContractInfo(req);
    }

    @ApiOperation("协商还款-签署协议")
    @PostMapping("/repayment/contract/sign")
    public void signNegotiateRepaymentContract(@Valid @RequestBody NegotiateRepaymentContractSignReq req) {
        negotiateRepaymentContractService.signNegotiateRepaymentContract(req);
    }

    @ApiOperation("协商还款-协议签署状态")
    @PostMapping("/repayment/contract/status")
    public NegotiateRepaymentContractStatusResp getNegotiateRepaymentContractStatus(@Valid @RequestBody NegotiateRepaymentContractStatusReq req) {
        return negotiateRepaymentContractService.getNegotiateRepaymentContractStatus(req);
    }

}
