package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.negotiate.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.negotiate.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import javax.validation.Valid;

/**
 * 协商还款
 *
 * @author shijianpeng
 */
@FeignClient(name = "aresplus", path = "/aresplus")
public interface NegotiateRepaymentFeignClient {

    @ApiOperation("协商还款-申请展示")
    @PostMapping("/negotiate/repayment/apply/view")
    NegotiateRepaymentApplyViewResp viewNegotiateRepaymentApply(@Valid @RequestBody NegotiateRepaymentApplyViewReq req,
                                                                @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-试算订单")
    @PostMapping("/negotiate/repayment/trial/order")
    NegotiateRepaymentTrailOrderResp trialNegotiateRepaymentOrder(@Valid @RequestBody NegotiateRepaymentTrailOrderReq req,
                                                                  @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-试算分期")
    @PostMapping("/negotiate/repayment/trial/plan")
    NegotiateRepaymentTrailOrderPlanResp trialNegotiateRepaymentPlan(@Valid @RequestBody NegotiateRepaymentTrailOrderPlanReq req,
                                                                     @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-申请文件上传")
    @PostMapping("/negotiate/repayment/upload")
    NegotiateRepaymentUploadResp uploadNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentUploadReq req,
                                                          @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-申请提交")
    @PostMapping("/negotiate/repayment/submit")
    CommonResult<?> submitNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentSubmitReq req,
                                             @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-批量取消并且发送短信")
    @PostMapping("/negotiate/repayment/batch/cancel/send")
    void batchCancelAndSendSms(@Valid @RequestBody NegotiateRepaymentCancelReq req);

    @ApiOperation("协商还款-批量取消")
    @PostMapping("/negotiate/repayment/batch/cancel")
    void cancelNegotiateRepayment(@Valid @RequestBody NegotiateRepaymentCancelReq req);

    @ApiOperation("协商还款-申请补发短信")
    @PostMapping("/negotiate/repayment/sms/send")
    CommonResult<?> sendNegotiateRepaymentSms(@Valid @RequestBody NegotiateRepaymentSmsSendReq req,
                                              @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-申请重试赋强公证")
    @PostMapping("/negotiate/repayment/notary/retry")
    CommonResult<?> retryNegotiateRepaymentNotary(@Valid @RequestBody NegotiateRepaymentNotaryRetryReq req,
                                                  @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-申请查询")
    @PostMapping("/negotiate/repayment/list")
    PageResponse<NegotiateRepaymentListResp> getNegotiateRepaymentList(@Valid @RequestBody NegotiateRepaymentListReq req,
                                                                       @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-申请详情")
    @PostMapping("/negotiate/repayment/detail")
    NegotiateRepaymentDetailResp getNegotiateRepaymentDetail(@Valid @RequestBody NegotiateRepaymentDetailReq req,
                                                             @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation("协商还款-获取签署信息")
    @PostMapping("/negotiate/repayment/sign/info")
    NegotiateRepaymentSignInfoResp getNegotiateRepaymentSignInfo(@Valid @RequestBody NegotiateRepaymentSignInfoReq req);

    @ApiOperation("协商还款-获取协议目录")
    @PostMapping("/negotiate/repayment/contract/list")
    NegotiateRepaymentContractListResp getNegotiateRepaymentContractList(@Valid @RequestBody NegotiateRepaymentContractListReq req);

    @ApiOperation("协商还款-获取协议信息")
    @PostMapping("/negotiate/repayment/contract/info")
    NegotiateRepaymentContractInfoResp getNegotiateRepaymentContractInfo(@Valid @RequestBody NegotiateRepaymentContractInfoReq req);

    @ApiOperation("协商还款-签署协议")
    @PostMapping("/negotiate/repayment/contract/sign")
    void signNegotiateRepaymentContract(@Valid @RequestBody NegotiateRepaymentContractSignReq req);

    @ApiOperation("协商还款-协议签署状态")
    @PostMapping("/negotiate/repayment/contract/status")
    NegotiateRepaymentContractStatusResp getNegotiateRepaymentContractStatus(@Valid @RequestBody NegotiateRepaymentContractStatusReq req);

}
