package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.reduction.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.reduction.*;
import cn.caijiajia.aresplus.feignclient.ReductionFeignClient;
import cn.caijiajia.collection.common.resp.ReductionUserDataResp;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.AsyncDataRequest;
import cn.fintecher.fplms.service.model.request.ReductionRecordRequest;
import cn.fintecher.fplms.service.model.response.AsyncDataResponse;
import cn.fintecher.fplms.service.service.reduction.ReductionService;
import cn.fintecher.fplms.service.service.AsyncService;
import cn.fintecher.fplms.service.utils.FeignClientUtils;
import com.github.pagehelper.PageInfo;
import feign.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api("减免")
@RestController
@RequestMapping("/api/reduction")
public class ReductionV2Controller {
    @Resource
    private ReductionFeignClient reductionFeignClient;
    @Resource
    private ReductionService reductionService;
    @Resource
    private AsyncService asyncService;
    @Resource(name = "accountingTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 减免账户信息获取V2
     *
     * @param userModel userModel
     * @return ReductionUserDataResp
     */
    @ApiOperation(value = "减免账户信息获取V2", notes = "减免账户信息获取V2")
    @GetMapping("/account/data/v2")
    public ReductionUserDataResp getAccountDataV2(@ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        return reductionService.getAccountDataV2(userModel);
    }

    /**
     * 获取减免额度(异步化)
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<AsyncDataResponse>
     */
    @PostMapping("/getAmount/v2")
    @ApiOperation("获取减免额度(异步化)")
    public CommonResult<AsyncDataResponse> getAmountV2(@RequestBody GetAmountReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> reductionFeignClient.getAmount(req, userModel.getToken()));
    }

    /**
     * 获取减免额度结果
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<GetAmountRes>
     */
    @PostMapping("/getAmount/v2/result")
    @ApiOperation("获取减免额度结果")
    public CommonResult<GetAmountRes> getAmountV2Result(@RequestBody AsyncDataRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 试算(异步化)
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<AsyncDataResponse>
     */
    @PostMapping("/trial/v2")
    @ApiOperation("试算(异步化)")
    public CommonResult<AsyncDataResponse> trialV2(@RequestBody TrialReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> reductionFeignClient.trial(req, userModel.getToken()));
    }

    /**
     * 试算结果
     *
     * @param req       req
     * @param userModel userModel
     * @return CommonResult<List < TrialRes>>
     */
    @PostMapping("/trial/v2/result")
    @ApiOperation("试算结果")
    public CommonResult<List<TrialRes>> trialV2Result(@RequestBody AsyncDataRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    /**
     * 发起减免申请(异步化)
     *
     * @param req req
     * @param userModel userModel
     * @return CommonResult<AsyncDataResponse>
     */
    @PostMapping("/apply/v2")
    @ApiOperation("发起减免申请(异步化)")
    public CommonResult<AsyncDataResponse> applyV2(@RequestBody ApplyReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> reductionFeignClient.apply(req, userModel.getToken()));
    }

    /**
     * 发起减免申请结果
     *
     * @param req req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    @PostMapping("/apply/v2/result")
    @ApiOperation("发起减免申请结果")
    public CommonResult<?> applyV2Result(@RequestBody AsyncDataRequest req, @ApiIgnore @CurrentOperator UserModel userModel) {
        String requestSerial = req.getRequestSerial();
        return asyncService.getAsyncCallResult(requestSerial);
    }

    @PostMapping("/getApplyRecord")
    @ApiOperation("减免申请查询")
    public PageInfo<ReductionRecordResponse> getApplyRecord(@RequestBody ApplyRecordReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return reductionFeignClient.getApplyRecord(req, userModel.getToken());
    }

    @ApiOperation("减免-申请补发签署协议短信")
    @PostMapping("/contract/sms/send")
    public CommonResult<?> sendContractSignSms(@Valid @RequestBody ReductionReq req,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        return reductionFeignClient.sendContractSignSms(req, userModel.getToken());
    }

    @GetMapping("/getEnumConfig")
    @ApiOperation("查询枚举")
    public CommonResult<List<ApplyRecordRes>> getEnumConfig() {
        return reductionFeignClient.getEnumConfig();
    }

    @PostMapping("/uploadFile")
    @ApiOperation("上传文件")
    public CommonResult<Map<String, String>> uploadFile(@RequestPart("file") MultipartFile file, @RequestParam("fileSource") String fileSource) {
        CommonResult<UploadFileResponse> commonResult = reductionFeignClient.uploadFile(file, fileSource);
        if (commonResult == null) {
            return null;
        }
        UploadFileResponse resp = commonResult.getData();
        if (resp == null) {
            return null;
        }
        Map<String, String> data = new HashMap<>();
        data.put("fileId", resp.getFileIdEn());
        return CommonResultUtil.success(data);
    }

    @GetMapping("/downloadFile")
    @ApiOperation("下载文件")
    public void downloadFile(@RequestParam("id") String fileIdEn, HttpServletResponse response) {
        Response clientRes = reductionFeignClient.downloadFileByFileIdEn(fileIdEn);
        FeignClientUtils.feignRes2ServletRes2(clientRes, response);
    }

    /**
     * 减免记录列表
     *
     * @param request   request
     * @param pageable  pageable
     * @param userModel userModel
     * @return ResponseEntity<Page < cn.fintecher.fplms.service.model.response.ReductionRecordResponse>>
     */
    @ApiOperation(value = "减免记录列表", notes = "减免记录列表")
    @GetMapping("/record/list")
    public ResponseEntity<Page<cn.fintecher.fplms.service.model.response.ReductionRecordResponse>> getReductionRecordList(ReductionRecordRequest request, Pageable pageable,
                                                                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok(reductionService.getReductionRecordList(request, pageable, userModel));
    }
}
