package cn.fintecher.fplms.service.web;


import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.AsyncDataReq;
import cn.caijiajia.aresplus.dto.req.repay.*;
import cn.caijiajia.aresplus.dto.resp.AsyncDataResp;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.repay.*;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 案件还款相关
 *
 * @author shijianpeng
 */
@Api(value = "案件还款相关")
@RestController
public class RepayController {
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 线下还款预约-银行卡流水查询
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<PageResponse<OfflineRepayChargeListResp>>
     */
    @ApiOperation(value = "线下还款预约-银行卡流水查询", notes = "线下还款预约-银行卡流水查询")
    @PostMapping(value = "/api/repay/offline/charge/list")
    public CommonResult<PageResponse<OfflineRepayChargeListResp>> listOfflineRepayCharge(@RequestBody OfflineRepayChargeListReq req,
                                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.listOfflineRepayCharge(req);
    }

    /**
     * 线下还款预约-预约列表
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<PageResponse<OfflineRepayListResp>>
     */
    @ApiOperation(value = "线下还款预约-预约列表", notes = "线下还款预约-预约列表")
    @PostMapping(value = "/api/repay/offline/list")
    public CommonResult<PageResponse<OfflineRepayListResp>> listOfflineRepay(@RequestBody OfflineRepayListReq req,
                                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.listOfflineRepay(req);
    }

    /**
     * 线下还款预约-明细
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayGetResp>
     */
    @ApiOperation(value = "线下还款预约-明细", notes = "线下还款预约-明细")
    @GetMapping(value = "/api/repay/offline/get")
    public CommonResult<OfflineRepayGetResp> getOfflineRepay(OfflineRepayGetReq req,
                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getOfflineRepay(req);
    }

    /**
     * 线下还款预约-客户信息
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayOrderGetResp>
     */
    @ApiOperation(value = "线下还款预约-客户信息", notes = "线下还款预约-客户信息")
    @GetMapping(value = "/api/repay/offline/case/get")
    public CommonResult<OfflineRepayCaseGetResp> getOfflineRepayCaseInfo(OfflineRepayCaseGetReq req,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getOfflineRepayCaseInfo(req);
    }

    /**
     * 线下还款预约-全部待还计划查询接口-订单类
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayOrderGetResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-订单类", notes = "线下还款预约-全部待还计划查询接口-订单类")
    @GetMapping(value = "/api/repay/offline/order/get")
    public CommonResult<OfflineRepayOrderGetResp> getOfflineRepayOrder(OfflineRepayOrderGetReq req,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getOfflineRepayOrder(req);
    }

    /**
     * 线下还款预约-全部待还计划查询接口-账单类
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayEnjoyGetResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-账单类", notes = "线下还款预约-全部待还计划查询接口-账单类")
    @GetMapping(value = "/api/repay/offline/enjoy/get")
    public CommonResult<OfflineRepayEnjoyGetResp> getOfflineRepayEnjoy(OfflineRepayEnjoyGetReq req,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getOfflineRepayEnjoy(req);
    }

    /**
     * 线下还款预约-全部待还计划查询接口-订单类-试算
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayOrderTrialResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-订单类-试算", notes = "线下还款预约-全部待还计划查询接口-订单类-试算")
    @PostMapping(value = "/api/repay/offline/order/trail")
    public CommonResult<OfflineRepayOrderTrialResp> trialOfflineRepayOrder(@RequestBody OfflineRepayOrderTrialReq req,
                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.trialOfflineRepayOrder(req);
    }

    /**
     * 线下还款预约-全部待还计划查询接口-账单类-试算
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayEnjoyTrialResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-账单类-试算", notes = "线下还款预约-全部待还计划查询接口-账单类-试算")
    @PostMapping(value = "/api/repay/offline/enjoy/trail")
    public CommonResult<OfflineRepayEnjoyTrialResp> trialOfflineRepayEnjoy(@RequestBody OfflineRepayEnjoyTrialReq req,
                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.trialOfflineRepayEnjoy(req);
    }

    /**
     * 线下还款预约-订单类-提交
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<AsyncDataResp>
     */
    @ApiOperation(value = "线下还款预约-订单类-提交[异步]", notes = "线下还款预约-订单类-提交[异步]")
    @PostMapping(value = "/api/repay/offline/order/apply")
    public CommonResult<AsyncDataResp> applyOfflineRepayOrder(@RequestBody OfflineRepayApplyOrderReq req,
                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.applyOfflineRepayOrder(req);
    }

    /**
     * 线下还款预约-账单类-提交
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<AsyncDataResp>
     */
    @ApiOperation(value = "线下还款预约-账单类-提交[异步]", notes = "线下还款预约-账单类-提交[异步]")
    @PostMapping(value = "/api/repay/offline/enjoy/apply")
    public CommonResult<AsyncDataResp> applyOfflineRepayEnjoy(@RequestBody OfflineRepayApplyEnjoyReq req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.applyOfflineRepayEnjoy(req);
    }

    /**
     * 线下还款预约-订单类-提交-结果
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayApplyResultResp>
     */
    @ApiOperation(value = "线下还款预约-订单类-提交-结果", notes = "线下还款预约-订单类-提交-结果")
    @GetMapping(value = "/api/repay/offline/order/apply/result")
    public CommonResult<OfflineRepayApplyResultResp> getOfflineRepayApplyOrderResult(AsyncDataReq req,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getOfflineRepayApplyOrderResult(req);
    }

    /**
     * 线下还款预约-账单类-提交-结果
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayApplyResultResp>
     */
    @ApiOperation(value = "线下还款预约-账单类-提交-结果", notes = "线下还款预约-账单类-提交-结果")
    @GetMapping(value = "/api/repay/offline/enjoy/apply/result")
    public CommonResult<OfflineRepayApplyResultResp> getOfflineRepayApplyEnjoyResult(AsyncDataReq req,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.getOfflineRepayApplyEnjoyResult(req);
    }

    /**
     * 线下还款预约-置为失效
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<OfflineRepayCancelResp>
     */
    @ApiOperation(value = "线下还款预约-置为失效", notes = "线下还款预约-置为失效")
    @PostMapping(value = "/api/repay/offline/cancel")
    public CommonResult<OfflineRepayCancelResp> cancelOfflineRepay(@RequestBody OfflineRepayCancelReq req,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseInfoFeignClient.cancelOfflineRepay(req);
    }

}
