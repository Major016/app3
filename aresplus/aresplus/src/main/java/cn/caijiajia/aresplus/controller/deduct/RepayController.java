package cn.caijiajia.aresplus.controller.deduct;

import cn.caijiajia.aresplus.application.service.AsyncService;
import cn.caijiajia.aresplus.application.service.deduct.RepayService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.AsyncDataReq;
import cn.caijiajia.aresplus.dto.req.repay.*;
import cn.caijiajia.aresplus.dto.resp.AsyncDataResp;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.repay.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 案件还款相关
 *
 * @author shijianpeng
 */
@Api(value = "案件还款相关")
@Slf4j
@RestController
public class RepayController {
    @Resource
    private RepayService repayService;
    @Resource
    private AsyncService asyncService;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 线下还款预约-银行卡流水查询
     *
     * @param req req
     * @return CommonResult<PageResponse<OfflineRepayChargeListResp>>
     */
    @ApiOperation(value = "线下还款预约-银行卡流水查询", notes = "线下还款预约-银行卡流水查询")
    @PostMapping(value = "/case/repay/offline/charge/list")
    public CommonResult<PageResponse<OfflineRepayChargeListResp>> listOfflineRepayCharge(@Valid @RequestBody OfflineRepayChargeListReq req) {
        return CommonResultUtil.success(repayService.listOfflineRepayCharge(req));
    }

    /**
     * 线下还款预约-预约列表
     *
     * @param req req
     * @return CommonResult<PageResponse<OfflineRepayListResp>>
     */
    @ApiOperation(value = "线下还款预约-预约列表", notes = "线下还款预约-预约列表")
    @PostMapping(value = "/case/repay/offline/list")
    public CommonResult<PageResponse<OfflineRepayListResp>> listOfflineRepay(@Valid @RequestBody OfflineRepayListReq req) {
        return CommonResultUtil.success(repayService.listOfflineRepay(req));
    }

    /**
     * 线下还款预约-明细
     *
     * @param req req
     * @return CommonResult<OfflineRepayGetResp>
     */
    @ApiOperation(value = "线下还款预约-明细", notes = "线下还款预约-明细")
    @PostMapping(value = "/case/repay/offline/get")
    public CommonResult<OfflineRepayGetResp> getOfflineRepay(@Valid @RequestBody OfflineRepayGetReq req) {
        return CommonResultUtil.success(repayService.getOfflineRepay(req));
    }

    /**
     * 线下还款预约-客户信息
     *
     * @param req req
     * @return CommonResult<OfflineRepayOrderGetResp>
     */
    @ApiOperation(value = "线下还款预约-客户信息", notes = "线下还款预约-客户信息")
    @PostMapping(value = "/case/repay/offline/case/get")
    public CommonResult<OfflineRepayCaseGetResp> getOfflineRepayCaseInfo(@Valid @RequestBody OfflineRepayCaseGetReq req) {
        return CommonResultUtil.success(repayService.getOfflineRepayCaseInfo(req));
    }

    /**
     * 线下还款预约-全部待还计划查询接口-订单类
     *
     * @param req req
     * @return CommonResult<OfflineRepayOrderGetResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-订单类", notes = "线下还款预约-全部待还计划查询接口-订单类")
    @PostMapping(value = "/case/repay/offline/order/get")
    public CommonResult<OfflineRepayOrderGetResp> getOfflineRepayOrder(@Valid @RequestBody OfflineRepayOrderGetReq req) {
        return CommonResultUtil.success(repayService.getOfflineRepayOrder(req));
    }

    /**
     * 线下还款预约-全部待还计划查询接口-账单类
     *
     * @param req req
     * @return CommonResult<OfflineRepayEnjoyGetResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-账单类", notes = "线下还款预约-全部待还计划查询接口-账单类")
    @PostMapping(value = "/case/repay/offline/enjoy/get")
    public CommonResult<OfflineRepayEnjoyGetResp> getOfflineRepayEnjoy(@Valid @RequestBody OfflineRepayEnjoyGetReq req) {
        return CommonResultUtil.success(repayService.getOfflineRepayEnjoy(req));
    }

    /**
     * 线下还款预约-全部待还计划查询接口-订单类-试算
     *
     * @param req req
     * @return CommonResult<OfflineRepayOrderTrialResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-订单类-试算", notes = "线下还款预约-全部待还计划查询接口-订单类-试算")
    @PostMapping(value = "/case/repay/offline/order/trail")
    public CommonResult<OfflineRepayOrderTrialResp> trialOfflineRepayOrder(@Valid @RequestBody OfflineRepayOrderTrialReq req) {
        return CommonResultUtil.success(repayService.trialOfflineRepayOrder(req));
    }

    /**
     * 线下还款预约-全部待还计划查询接口-账单类-试算
     *
     * @param req req
     * @return CommonResult<OfflineRepayEnjoyTrialResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-账单类-试算", notes = "线下还款预约-全部待还计划查询接口-账单类-试算")
    @PostMapping(value = "/case/repay/offline/enjoy/trail")
    public CommonResult<OfflineRepayEnjoyTrialResp> trialOfflineRepayEnjoy(@Valid @RequestBody OfflineRepayEnjoyTrialReq req) {
        return CommonResultUtil.success(repayService.trialOfflineRepayEnjoy(req));
    }

    /**
     * 线下还款预约-订单类-提交
     *
     * @param req req
     * @return CommonResult<AsyncDataResp>
     */
    @ApiOperation(value = "线下还款预约-订单类-提交[异步]", notes = "线下还款预约-订单类-提交[异步]")
    @PostMapping(value = "/case/repay/offline/order/apply")
    public CommonResult<AsyncDataResp> applyOfflineRepayOrder(@Valid @RequestBody OfflineRepayApplyOrderReq req) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> CommonResultUtil.success(repayService.applyOfflineRepayOrder(req)));
    }

    /**
     * 线下还款预约-账单类-提交
     *
     * @param req req
     * @return CommonResult<AsyncDataResp>
     */
    @ApiOperation(value = "线下还款预约-账单类-提交[异步]", notes = "线下还款预约-账单类-提交[异步]")
    @PostMapping(value = "/case/repay/offline/enjoy/apply")
    public CommonResult<AsyncDataResp> applyOfflineRepayEnjoy(@Valid @RequestBody OfflineRepayApplyEnjoyReq req) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> CommonResultUtil.success(repayService.applyOfflineRepayEnjoy(req)));
    }

    /**
     * 线下还款预约-订单类-提交-结果
     *
     * @param req req
     * @return CommonResult<OfflineRepayApplyResultResp>
     */
    @ApiOperation(value = "线下还款预约-订单类-提交-结果", notes = "线下还款预约-订单类-提交-结果")
    @PostMapping(value = "/case/repay/offline/order/apply/result")
    public CommonResult<OfflineRepayApplyResultResp> getOfflineRepayApplyOrderResult(@Valid @RequestBody AsyncDataReq req) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 线下还款预约-账单类-提交-结果
     *
     * @param req req
     * @return CommonResult<OfflineRepayApplyResultResp>
     */
    @ApiOperation(value = "线下还款预约-账单类-提交-结果", notes = "线下还款预约-账单类-提交-结果")
    @PostMapping(value = "/case/repay/offline/enjoy/apply/result")
    public CommonResult<OfflineRepayApplyResultResp> getOfflineRepayApplyEnjoyResult(@Valid @RequestBody AsyncDataReq req) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 线下还款预约-置为失效
     *
     * @param req req
     * @return CommonResult<OfflineRepayCancelResp>
     */
    @ApiOperation(value = "线下还款预约-置为失效", notes = "线下还款预约-置为失效")
    @PostMapping(value = "/case/repay/offline/cancel")
    public CommonResult<OfflineRepayCancelResp> cancelOfflineRepay(@Valid @RequestBody OfflineRepayCancelReq req) {
        repayService.cancelOfflineRepay(req);
        return CommonResultUtil.success();
    }

}
