package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.negotiate.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.negotiate.*;
import cn.caijiajia.aresplus.feignclient.NegotiateRepaymentFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;

/**
 * 协商还款
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/negotiate")
public class NegotiateRepaymentController {

    @Resource
    private NegotiateRepaymentFeignClient negotiateRepaymentFeignClient;

    @ApiOperation("协商还款-申请展示")
    @GetMapping("/repayment/apply/view")
    public NegotiateRepaymentApplyViewResp viewNegotiateRepaymentApply(@Valid NegotiateRepaymentApplyViewReq req,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.viewNegotiateRepaymentApply(req, userModel.getToken());
    }

    @ApiOperation("协商还款-试算订单")
    @PostMapping("/repayment/trial/order")
    public NegotiateRepaymentTrailOrderResp trialNegotiateRepaymentOrder(@Valid @RequestBody NegotiateRepaymentTrailOrderReq req,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.trialNegotiateRepaymentOrder(req, userModel.getToken());
    }

    @ApiOperation("协商还款-试算分期")
    @PostMapping("/repayment/trial/plan")
    public NegotiateRepaymentTrailOrderPlanResp trialNegotiateRepaymentPlan(@Valid @RequestBody NegotiateRepaymentTrailOrderPlanReq req,
                                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.trialNegotiateRepaymentPlan(req, userModel.getToken());
    }

    @ApiOperation("协商还款-申请文件上传")
    @PostMapping("/repayment/upload")
    public NegotiateRepaymentUploadResp uploadNegotiateRepayment(@RequestParam("file") MultipartFile file,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel) throws IOException {

        NegotiateRepaymentUploadReq req = new NegotiateRepaymentUploadReq();
        req.setFile(file.getBytes());
        req.setFileName(file.getOriginalFilename());
        req.setFileContentType(file.getContentType());
        return negotiateRepaymentFeignClient.uploadNegotiateRepayment(req, userModel.getToken());
    }

    @ApiOperation("协商还款-申请提交")
    @PostMapping("/repayment/submit")
    public CommonResult<?> submitNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentSubmitReq req,
                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.submitNegotiateRepayment(req, userModel.getToken());
    }

    @ApiOperation("协商还款-申请补发短信")
    @PostMapping("/repayment/sms/send")
    public CommonResult<?> sendNegotiateRepaymentSms(@Valid @RequestBody NegotiateRepaymentSmsSendReq req,
                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.sendNegotiateRepaymentSms(req, userModel.getToken());
    }

    @ApiOperation("协商还款-申请重试赋强公证")
    @PostMapping("/repayment/notary/retry")
    public CommonResult<?> retryNegotiateRepaymentNotary(@Valid @RequestBody NegotiateRepaymentNotaryRetryReq req,
                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.retryNegotiateRepaymentNotary(req, userModel.getToken());
    }

    @ApiOperation("协商还款-申请查询")
    @PostMapping("/repayment/list")
    public PageResponse<NegotiateRepaymentListResp> getNegotiateRepaymentList(@Valid @RequestBody NegotiateRepaymentListReq req,
                                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.getNegotiateRepaymentList(req, userModel.getToken());
    }

    @ApiOperation("协商还款-申请详情")
    @GetMapping("/repayment/detail")
    public NegotiateRepaymentDetailResp getNegotiateRepaymentDetail(@Valid NegotiateRepaymentDetailReq req,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return negotiateRepaymentFeignClient.getNegotiateRepaymentDetail(req, userModel.getToken());
    }

}
