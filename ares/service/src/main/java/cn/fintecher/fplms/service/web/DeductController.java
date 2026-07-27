package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualFrontDataReq;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualFrontDataResp;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualResp;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.service.DeductService;
import cn.fintecher.fplms.service.service.AsyncService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 扣款
 *
 * @author shijianpeng
 */
@Api(value = "扣款")
@RestController
public class DeductController {
    @Resource
    private DeductService deductService;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private AsyncService asyncService;
    @Resource(name = "accountingTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 策略扣款-获取策略扣款剩余次数(功能下线)
     *
     * @param caseNumber 客户号
     * @return DeductLeftCountResponse
     */
    @ApiOperation(value = "策略扣款-获取策略扣款剩余次数", notes = "策略扣款-获取策略扣款剩余次数")
    @GetMapping("/api/deduct/strategy/left/count/{caseNumber}")
    public DeductLeftCountResponse getDeductStrategyLeftCount(@PathVariable(value = "caseNumber") String caseNumber) {
        return deductService.getDeductStrategyLeftCount(caseNumber);
    }

    /**
     * 人工单个用户扣款-前置数据查询(异步化)
     *
     * @param req       req
     * @param userModel userModel
     * @return DeductSingleManualDataResponse
     */
    @ApiOperation(value = "人工单个用户扣款-前置数据查询(异步化)", notes = "人工单个用户扣款-前置数据查询(异步化)")
    @PostMapping("/api/deduct/manual/single/front/data/v2")
    public CommonResult<AsyncDataResponse> getDeductManualSingleFrontDataV3(@Valid @RequestBody DeductSingleManualFrontDataRequest req,
                                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> CommonResultUtil.success(deductService.getDeductManualSingleFrontData(req, userModel)));
    }

    /**
     * 人工单个用户扣款-前置数据查询结果
     *
     * @param req       req
     * @param userModel userModel
     * @return DeductSingleManualDataResponse
     */
    @ApiOperation(value = "人工单个用户扣款-前置数据查询结果", notes = "人工单个用户扣款-前置数据查询结果")
    @PostMapping("/api/deduct/manual/single/front/data/v2/result")
    public CommonResult<DeductSingleManualDataResponse> getDeductManualSingleFrontDataV3Result(@Valid @RequestBody AsyncDataRequest req,
                                                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 全量扣款-前置数据查询
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<DeductBatchManualFrontDataResp>
     */
    @ApiOperation(value = "全量扣款-前置数据查询", notes = "全量扣款-前置数据查询")
    @GetMapping(value = "/api/deduct/manual/batch/front/data")
    public CommonResult<DeductBatchManualFrontDataResp> getDeductManualBatchFrontData(@Valid DeductBatchManualFrontDataReq req,
                                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.getDeductManualBatchFrontData(req, userModel.getToken());
    }

    /**
     * 人工单个用户扣款-扣款试算(异步化)
     *
     * @param req       request
     * @param userModel userModel
     * @return DeductSingleManualTrialV2Response
     */
    @ApiOperation(value = "人工单个用户扣款-扣款试算(异步化)", notes = "人工单个用户扣款-扣款试算(异步化)")
    @PostMapping("/api/deduct/manual/single/trial/v2")
    public CommonResult<AsyncDataResponse> deductTrialBySingleManualV2(@RequestBody @Valid DeductSingleManualTrialRequest req,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> CommonResultUtil.success(deductService.deductTrialBySingleManual(req, userModel)));
    }

    /**
     * 人工单个用户扣款-扣款试算结果
     *
     * @param req       req
     * @param userModel userModel
     * @return DeductSingleManualTrialResponse
     */
    @ApiOperation(value = "人工单个用户扣款-扣款试算结果", notes = "人工单个用户扣款-扣款试算结果")
    @PostMapping("/api/deduct/manual/single/trial/v2/result")
    public CommonResult<DeductSingleManualTrialResponse> deductTrialBySingleManualV2Result(@RequestBody @Valid AsyncDataRequest req,
                                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 策略扣款-发起策略扣款(功能下线)
     *
     * @param request   request
     * @param userModel userModel
     * @return ResponseEntity<Void>
     */
    @ApiOperation(value = "策略扣款-发起策略扣款", notes = "策略扣款-发起策略扣款")
    @PostMapping("/api/deduct/strategy")
    public ResponseEntity<Void> deductByStrategy(@RequestBody @Valid DeductStrategyRequest request,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        DeductStrategyResponse response = deductService.tryDeductByStrategy(request, userModel);
        // 校验是否成功
        if (response != null && StringUtils.isNotBlank(response.getErrorMsg())) {
            throw new CjjClientException(ErrorResponseConstant.DEDUCT_ERROR_CODE, response.getErrorMsg());
        }
        // 成功
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * 人工单个用户扣款-扣款提交(异步化)
     *
     * @param request   request
     * @param userModel userModel
     * @return ResponseEntity<Void>
     */
    @ApiOperation(value = "人工单个用户扣款-扣款提交(异步化)", notes = "人工单个用户扣款-扣款提交(异步化)")
    @PostMapping("/api/deduct/manual/single/v2")
    public CommonResult<AsyncDataResponse> deductBySingleManualV2(@RequestBody @Valid DeductSingleManualRequest request,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> {
            deductService.tryDeductBySingleManual(request, userModel);
            return CommonResultUtil.success();
        });
    }

    /**
     * 人工单个用户扣款-扣款提交结果
     *
     * @param req       request
     * @param userModel userModel
     * @return ResponseEntity<Void>
     */
    @ApiOperation(value = "人工单个用户扣款-扣款提交结果", notes = "人工单个用户扣款-扣款提交结果")
    @PostMapping("/api/deduct/manual/single/v2/result")
    public CommonResult<Boolean> deductBySingleManualV2Result(@RequestBody @Valid AsyncDataRequest req,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 全量扣款-全量扣款提交
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<DeductBatchManualResp>
     */
    @ApiOperation(value = "全量扣款-全量扣款提交", notes = "全量扣款-全量扣款提交")
    @PostMapping(value = "/api/deduct/manual/batch")
    public CommonResult<DeductBatchManualResp> deductBatchManual(@Valid @RequestBody DeductBatchManualReq req,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        caseInfoFeignClient.deductByBatchManual(req, userModel.getToken());
        return CommonResultUtil.success();
    }

    /**
     * 扣款查询列表
     *
     * @param request   request
     * @param userModel userModel
     * @return DeductRecordListResponse
     */
    @ApiOperation(value = "扣款查询列表", notes = "扣款查询列表")
    @PostMapping("/api/deduct/record/list")
    public DeductRecordListResponse getDeductRecordList(@Valid @RequestBody DeductRecordListRequest request,
                                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        return deductService.getDeductRecordList(request, userModel);
    }

}
